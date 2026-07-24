# ServerWatch User Guide

Current operating and development guide for ServerWatch. Last updated: **19 July 2026**.

## What ServerWatch Is

ServerWatch is a personal Wear OS operations dashboard for the `grey-area` home server. Its purpose is to answer one question quickly:

> Is `grey-area` behaving, and is anything stupid happening?

It consists of two independent repositories:

- **ServerWatch Agent:** a .NET 10 ASP.NET Core service that runs on `grey-area`, gathers server state, and exposes an authenticated JSON API.
- **ServerWatch Wear OS:** a Kotlin/Compose application that polls the Agent and presents the result on a Galaxy Watch.

The watch never communicates directly with qBittorrent, Sonarr, Radarr, Jellyfin, Immich, Docker, or the filesystem. Those details remain behind the Agent’s API contract.

## Current Release State

| Component | Current tag | Repository state at last inspection |
|---|---:|---|
| Wear OS application | `v0.2.0` | `main` matched `origin/main`; authentication support committed after the tag |
| ServerWatch Agent | `v0.2.0` | `main`, `origin/main`, and tag `v0.2.0` aligned |

The Android Gradle file currently declares `versionName = "1.0"` and `versionCode = 1`; the project’s Git release/tag is `v0.2.0`. Treat the Git tag as the current project release until Android package versioning is aligned deliberately.

## Current Capabilities

### Agent

- Reports hostname and operating-system description.
- Monitors `/data` capacity and an 80 GB free-space warning threshold.
- Performs HTTP reachability checks for Jellyfin, qBittorrent, Sonarr, Radarr, Prowlarr, and Immich.
- Authenticates to qBittorrent and returns active downloads.
- Reports friendly download titles, progress, speed, ETA, total size, amount remaining, and state.
- Flags Sonarr downloads over 5 GB and Radarr downloads over 30 GB as suspicious.
- Requires an API key on every HTTP endpoint.
- Runs permanently under systemd on `grey-area`.

### Wear OS application

- Polls the Agent every five seconds.
- Shows the server, storage, downloads, and attention summaries.
- Shows live download progress, speed, ETA, size, and state.
- Warns about suspiciously large downloads.
- Retains cached data during a temporary connection failure.
- Clearly labels cached data instead of presenting it as live.
- Reconnects and resumes live updates automatically.
- Works through Tailscale Funnel on a physical Galaxy Watch.

### Not yet complete

- The Attention details screen is still a placeholder.
- The Server details screen is still a placeholder.
- The Agent returns an empty `alerts` list; warning aggregation is not yet implemented there.
- The generated Wear OS Tile and complication are placeholders, not functional ServerWatch displays.
- CPU, RAM, temperatures, notifications, and a Pebble client remain roadmap items.

## Architecture

```text
Galaxy Watch
    |
    | HTTPS + X-ServerWatch-Api-Key
    v
Tailscale Funnel
    |
    | /serverwatch -> http://127.0.0.1:5189
    v
ServerWatch Agent on grey-area
    |-- /data filesystem usage
    |-- qBittorrent Web API
    |-- Jellyfin HTTP reachability
    |-- Sonarr HTTP reachability
    |-- Radarr HTTP reachability
    |-- Prowlarr HTTP reachability
    `-- Immich HTTP reachability
```

The Agent is platform-neutral. A future Pebble, web, or desktop client can consume the same authenticated API without inheriting Wear OS code.

## Machines and Project Locations

### ASCOLTARE — development

| Project | Location |
|---|---|
| Wear OS application | `C:\Users\akism\AndroidStudioProjects\ServerWatch` |
| ServerWatch Agent | `\\wsl.localhost\Debian\home\akism\Documents\serverwatch\ServerWatchAgent` |

Development roles:

- Android Studio and the Wear emulator run on Windows.
- The Agent is developed and published from Debian WSL.
- The debug watch build calls the Agent on ASCOLTARE.
- Production Agent deployments are sent from ASCOLTARE to `grey-area`.

### grey-area — production

| Item | Value |
|---|---|
| LAN IP | `192.168.0.126` |
| Tailscale IP | `100.82.187.56` |
| Agent port | `5189` |
| systemd unit | `serverwatch-agent.service` |
| Installed application | `/opt/serverwatch/app` |
| Production configuration | `/opt/serverwatch/app/appsettings.json` |
| Service account | `serverwatch` |
| Monitored storage | `/data` |

## Networking

### Debug build

The Android debug build targets:

```text
http://192.168.0.225:5189/status
```

This requires the development Agent to be running on ASCOLTARE and reachable from the emulator/watch network.

### Release build

The release build targets:

```text
https://grey-area.tail27a9c3.ts.net/serverwatch/status
```

The Galaxy Watch is not a Tailscale node, so it cannot use the server’s Tailnet IP directly. Tailscale Funnel provides the HTTPS path to the local Agent.

The Funnel routing is conceptually:

```text
https://grey-area.tail27a9c3.ts.net/
    -> Jellyfin

https://grey-area.tail27a9c3.ts.net/serverwatch
    -> http://127.0.0.1:5189
```

Funnel makes the endpoint reachable from the public internet. The API key provides request authentication. Both HTTPS and authentication are required parts of the production design.

## Authentication and Secrets

Every Agent endpoint requires this header:

```http
X-ServerWatch-Api-Key: <secret>
```

Expected responses:

| Situation | Response |
|---|---:|
| Header missing | `401 Unauthorized` |
| Header present but incorrect | `403 Forbidden` |
| Header correct | Endpoint’s normal response |

The Agent compares keys using a constant-time comparison and refuses to start if no API key is configured.

### Secret locations

| Secret | Local location | Git status |
|---|---|---|
| Debug and release watch API keys | Wear project `local.properties` | Must remain ignored |
| Release signing settings | Wear project `release-signing.properties` | Must remain ignored |
| Release keystore | `Documents\AndroidKeys\serverwatch-release.jks` | Outside repository |
| Agent deployment API key | Agent project `deploy.local` | Must remain ignored |
| Production Agent configuration | Agent project `deploy/appsettings.production.json` and server copy | Must remain ignored |

Never place real API keys, qBittorrent credentials, signing passwords, cookies, or production configuration in documentation, screenshots, commits, or shared command output.

## Using the Watch

### Home screen

The home screen shows:

- **Attention:** connection loss, low storage, or suspicious downloads.
- **Home Server:** `grey-area` and the aggregate service state.
- **Storage:** percentage used or “Unable to assess” while disconnected.
- **Downloads:** active download count and a large-download warning where applicable.

### Downloads screen

Each active download can show:

- Friendly title and subtitle/year/episode information.
- Progress bar and percentage.
- Current speed.
- ETA.
- Total size.
- Friendly qBittorrent state.
- A large-download warning.

Only active qBittorrent states are returned. Completed and seeding torrents are intentionally omitted.

### When disconnected

- The app keeps the last successfully received data where useful.
- It labels the information as cached.
- It displays how long ago the last successful update occurred.
- It retries every five seconds and reconnects automatically.
- On a first launch with no cached result, it shows a connection failure rather than fabricated server state.

## Agent API

### Primary endpoint

```http
GET /status
```

The response contains:

```text
ServerStatus
|-- server
|-- storage
|-- downloads[]
|-- services[]
`-- alerts[]
```

The production client should use only `/status`.

### Temporary diagnostic endpoints

The following authenticated development endpoints still exist in the current Agent code:

- `GET /qbittorrent/version`
- `GET /qbittorrent/torrents`
- `GET /qbittorrent/models`
- `GET /qbittorrent/downloads`

They expose increasing levels of qBittorrent detail and were created during integration work. They should be removed when no longer needed; they are not part of the intended stable client contract.

## Routine Production Operations

All production commands below run on **`grey-area`** unless stated otherwise.

### Check the service

```bash
sudo systemctl status serverwatch-agent.service
```

### View recent logs

```bash
sudo journalctl -u serverwatch-agent.service -n 50 --no-pager
```

### Restart the Agent

```bash
sudo systemctl restart serverwatch-agent.service
```

### Confirm it is listening

```bash
ss -ltnp | grep ':5189'
```

### Authenticated health check from ASCOLTARE

Run inside the Agent project in Debian WSL:

```bash
cd ~/Documents/serverwatch/ServerWatchAgent
source ./deploy.local
curl --fail --silent --show-error \
  --header "X-ServerWatch-Api-Key: ${SERVERWATCH_RELEASE_API_KEY}" \
  http://192.168.0.126:5189/status
```

Do not paste the expanded header or secret value into chat or logs.

### Test public production routing

From ASCOLTARE, using the same loaded environment variable:

```bash
curl --fail --silent --show-error \
  --header "X-ServerWatch-Api-Key: ${SERVERWATCH_RELEASE_API_KEY}" \
  https://grey-area.tail27a9c3.ts.net/serverwatch/status
```

This verifies the entire external path: HTTPS, Funnel routing, Agent authentication, and `/status`.

## Agent Development and Deployment

Commands in this section run on **ASCOLTARE**, in Debian WSL:

```bash
cd ~/Documents/serverwatch/ServerWatchAgent
```

### Run the development Agent

```bash
make run
```

It listens on:

```text
http://0.0.0.0:5189
```

The local development configuration must contain the required API key and valid qBittorrent settings.

### Deploy Agent code

```bash
make deploy
```

The deployment script:

1. Loads the ignored `deploy.local` file.
2. Publishes a self-contained `linux-x64` build.
3. Excludes development and production settings from the archive.
4. Uploads the archive to `grey-area`.
5. Invokes `/usr/local/bin/serverwatch-deploy` with sudo.
6. Restarts the production service through the server-side installer.
7. Performs an authenticated health check.

Application deployment intentionally preserves the production configuration already installed on `grey-area`.

### Deploy production configuration

```bash
make deploy-config
```

This uploads the ignored `deploy/appsettings.production.json`, installs it as:

```text
/opt/serverwatch/app/appsettings.json
```

with owner/group `serverwatch` and mode `600`, then restarts qBittorrent and the Agent.

**Current tooling caveat:** the checked-in `deploy-config-grey-area.sh` health check does not send the required API-key header. Under authenticated v0.2.0 behavior, the deployment may update and restart successfully but still finish with a health-check failure. Verify with the authenticated health-check command above until the script is corrected.

### Makefile caveat

The current `make status` target also calls `/status` without the required API-key header. Use the authenticated curl command instead until the target is updated.

### Repository safety

Commit source only. Never commit:

- `appsettings.json`
- `appsettings.Development.json` when it contains secrets
- `deploy/appsettings.production.json`
- `deploy.local`
- qBittorrent cookies or credentials
- `bin/`, `obj/`, or `publish/`

## Wear OS Development and Deployment

Commands in this section run on **ASCOLTARE (Windows)** from:

```text
C:\Users\akism\AndroidStudioProjects\ServerWatch
```

### Debug development

1. Start the development Agent in WSL with `make run`.
2. Open the Wear project in Android Studio.
3. Select the emulator or connected watch.
4. Run the debug build.

The debug build uses `SERVERWATCH_DEBUG_API_KEY` from `local.properties` and the ASCOLTARE URL compiled into `BuildConfig`.

### Deploy a signed release to the watch

```powershell
.\scripts\deploy-watch-release.ps1
```

The script:

1. Uses Android Studio’s bundled JDK.
2. Builds the signed release APK.
3. Detects connected ADB devices.
4. Prefers the normal watch mDNS entry when Samsung exposes a duplicate.
5. Uninstalls the existing `com.akism90.serverwatch` package.
6. Installs the new release APK.

Because the existing package is uninstalled first, local app data is removed during release deployment. ServerWatch currently obtains its operational state from the Agent, so this is acceptable, but it should remain an intentional behavior.

The release build uses `SERVERWATCH_RELEASE_API_KEY` from `local.properties` and the Funnel URL compiled into `BuildConfig`.

### Signing safety

Never commit:

- `release-signing.properties`
- `*.jks`
- `*.keystore`
- `local.properties`

## Troubleshooting

### Watch says “Connection failed”

Check in this order:

1. Confirm `serverwatch-agent.service` is active on `grey-area`.
2. Run the authenticated LAN health check from ASCOLTARE.
3. Run the authenticated Funnel health check.
4. Confirm the watch release build contains the correct production URL and API key.
5. Confirm the watch itself has internet connectivity.

Do not point the watch at `100.82.187.56`; the Galaxy Watch is not a Tailnet endpoint.

### LAN works but Funnel fails

- Check the active Tailscale Serve/Funnel configuration on `grey-area`.
- Confirm `/serverwatch` still proxies to `http://127.0.0.1:5189`.
- Confirm Tailscale is running.
- Confirm the public URL is exactly `https://grey-area.tail27a9c3.ts.net/serverwatch/status`.

### `401 API key required`

The request omitted `X-ServerWatch-Api-Key`.

### `403 Invalid API key`

The client and Agent keys do not match. Update the intended secret stores; do not hard-code or paste the key into source files.

### Agent will not start

```bash
sudo systemctl status serverwatch-agent.service
sudo journalctl -u serverwatch-agent.service -n 100 --no-pager
```

The current Agent deliberately fails startup if the API key is missing. Also check the production configuration file exists with ownership `serverwatch:serverwatch` and mode `600`.

### Storage capacity is wrong

ServerWatch monitors the configured path `/data`. Confirm the 12 TB `Media01` HDD is actually mounted there:

```bash
findmnt /data
df -h /data
```

If `/data` resolves to the approximately 1.8 TiB NVMe root filesystem, stop storage-dependent services and correct the mount before trusting ServerWatch’s storage reading.

### Services show Degraded or Down

The Agent performs basic HTTP reachability checks:

- A successful HTTP status is `Up`.
- A reachable non-success HTTP status is `Degraded`.
- Connection failure or timeout is `Down`.

Use the reported HTTP detail and then check the corresponding container:

```bash
docker ps
docker logs SERVICE --tail 50
```

### Downloads are missing

ServerWatch intentionally shows only active qBittorrent states. Completed and seeding torrents are excluded.

If an active download is absent:

1. Confirm qBittorrent is reachable.
2. Check the Agent logs for authentication/API errors.
3. Confirm qBittorrent credentials in the production configuration are current.
4. Confirm its state is one of the active states handled by the Agent.

### Download has an unexpected warning

Current thresholds are category-based:

- Category containing `sonarr`: suspicious above 5 GB.
- Category containing `radarr`: suspicious above 30 GB.
- Unknown/manual category: not marked suspicious.

Change thresholds in production configuration and redeploy configuration deliberately.

### Debug emulator cannot reach the Agent

- Confirm `make run` binds to `0.0.0.0:5189`.
- Confirm ASCOLTARE’s current LAN address still matches the compiled debug URL (`192.168.0.225`).
- Confirm Windows/WSL networking and firewall allow the connection.
- The code comment mentioning `10.0.2.2` is historical; the current debug build uses `192.168.0.225`.

## Known Technical Debt

- `make status` is not authentication-aware.
- Config deployment’s final health check is not authentication-aware.
- Temporary qBittorrent diagnostic endpoints remain exposed behind the API key.
- Some Agent source layout/naming is untidy (`Services/Services/ReleaseNameParser.cs`, and model filenames do not match the types they contain).
- `QBittorrentService` contains older duplicate parsing helpers alongside the extracted parser.
- Android package version fields do not match the v0.2.0 Git release.
- The release deployment script’s final printed backend line contains a stray `+`/newline artifact.
- The Wear Tile and complication are generated placeholders.

These do not invalidate the working production path, but they should be addressed deliberately rather than mistaken for intended final design.

## Roadmap

### v0.3.0

- Attention engine.
- Warning aggregation.
- Multiple simultaneous warnings.
- Attention details screen.

### Later releases

- Notifications.
- Home-screen polish.
- CPU, RAM, and temperature reporting.
- Functional Tile and complication.
- Pebble client.
- CI/CD and stronger deployment diagnostics.

## Operating Principles

- Treat the Agent’s `/status` JSON contract as the interface between server and clients.
- Preserve the watch’s honest stale-data behavior.
- Keep secrets outside Git.
- Make one logical change at a time and validate it end-to-end.
- Specify the computer and working directory for operational commands.
- Prefer functionality over speculative architecture.
- Commit before risky work and after each coherent capability.

## Change Record

### v0.2.0

- Added reliable connectivity awareness and cached-data handling to Wear OS.
- Added automatic reconnection and live five-second updates.
- Added Tailscale Funnel production routing.
- Added API-key authentication and secure deployment handling.
- Validated the complete production path on a physical Galaxy Watch.

### v0.1.0

- Established the Agent, live storage/service monitoring, qBittorrent integration, Wear OS client, systemd deployment, and physical-watch operation.
