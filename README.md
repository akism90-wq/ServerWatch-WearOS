# ServerWatch

ServerWatch is a Wear OS companion for self-hosted servers.

It was built to answer one simple question:

> **Does my server need me?**

Instead of opening multiple web dashboards on your phone, ServerWatch gives you an at-a-glance view of your home server directly from your wrist.

Monitor downloads, storage, services and system health, and remotely remove problematic qBittorrent downloads without leaving the sofa.

ServerWatch consists of two separate projects:

- [ServerWatch Wear OS](https://github.com/akism90-wq/ServerWatch-WearOS)
- [ServerWatch Agent](https://github.com/akism90-wq/ServerWatch-Agent)

---

## What ServerWatch Can Do

## 🐱 Healthy-state sleeping cat mascot
<p align="center">
  <img src="docs/images/home-healthy.png" width="220" alt="Healthy home screen">
</p>

## Healthy-State Behaviour

When the server is connected and no issues require attention, ServerWatch displays its sleeping cat mascot alongside:

```text
☕ System Healthy
Everything is OK.
```
The mascot disappears automatically when ServerWatch detects:

- Connection loss
- A service failure
- A storage warning
- A suspiciously large download
- Any backend-generated alert

### ⚠️ Attention card 

<p align="center">
  <img src="docs/images/attention-screen-issues.png" width="220" alt="Healthy home screen">
</p>

The Attention screen brings together every active alert in one place, allowing problems to be identified at a glance.

---

## 🖥️ Live server health and operating-system information
<p align="center">
  <img src="docs/images/home-healthy2.png" width="220" alt="Healthy home screen">
</p>

### 📊 CPU, RAM, temperature, load and uptime 
<p align="center">
  <img src="docs/images/server-monitor-screen-1.jpg" width="220" alt="Healthy home screen">
</p>

### 🧩 Service monitoring for Jellyfin, qBittorrent, Sonarr, Radarr, Prowlarr and Immich
<p align="center">
  <img src="docs/images/server-monitor-screen-2.jpg" width="220" alt="Healthy home screen">
</p>

## 💾 Storage capacity and category breakdown
<p align="center">
  <img src="docs/images/storage-screen-summary.jpg" width="220" alt="Healthy home screen">
</p>

Storage usage is broken down into Movies, TV Shows, Photos (Immich), Downloads and Other, making it easy to understand where disk space is being consumed.

<p align="center">
  <img src="docs/images/downloads-screen-1.jpg" width="220" alt="Healthy home screen">
</p>

## ⬇️ Active qBittorrent download monitoring

<p align="center">
  <img src="docs/images/downloads-screen.jpg" width="220" alt="Healthy home screen">
</p>

### ⚠️ Suspiciously large download warnings

<p align="center">
  <img src="docs/images/large-download-card.png" width="220" alt="Healthy home screen">
</p>

### 🗑️ Authenticated remote deletion of torrents and downloaded files

<p align="center">
  <img src="docs/images/delete-download.jpg" width="220" alt="Healthy home screen">
</p>

### Download Control notes
ServerWatch can securely delete an active qBittorrent download from the watch.

The flow is:

```text
Downloads
    │
    ▼
Tap active download
    │
    ▼
Confirmation dialog
    │
    ├── Cancel
    │
    └── Confirm
            │
            ▼
Authenticated Agent request
            │
            ▼
qBittorrent removes torrent and files
```

Deletion is protected by:

- HTTPS
- API-key authentication
- A confirmation dialog
- Torrent hash validation

---

## 📡 Connection-loss awareness and cached-data handling

<p align="center">
  <img src="docs/images/connection-lost.png" width="220" alt="Healthy home screen">
</p>

<p align="center">
  <img src="docs/images/cached-data.png" width="220" alt="Healthy home screen">
</p>

When in this state the system continues and attempts **automatic polling and reconnection** 🔄


## Additional Features 

- 🔒 API-key authentication
- 🌐 HTTPS access through Tailscale Funnel
- ⚡ Lightweight .NET Agent
- ⌚ Native Kotlin and Compose for Wear OS application

---



---

## Architecture

```text
                         Wear OS Watch
                              │
                              │ HTTPS
                              │ X-ServerWatch-Api-Key
                              ▼
                       Tailscale Funnel
                              │
                              │ /serverwatch
                              ▼
                 ServerWatch Agent on Linux
                    ASP.NET Core / .NET 10
                              │
          ┌───────────────────┼────────────────────┐
          │                   │                    │
          ▼                   ▼                    ▼
   Linux system data    qBittorrent API     Service health checks
   ─────────────────    ───────────────     ─────────────────────
   CPU usage            Active torrents    Jellyfin
   RAM usage            Progress           qBittorrent
   Temperature          Speed              Sonarr
   Load average         ETA                Radarr
   Uptime               Size               Prowlarr
   Storage usage        Delete action      Immich
          │                   │                    │
          └───────────────────┼────────────────────┘
                              │
                              ▼
                    Authenticated JSON API
                              │
                              ▼
               Home / Storage / Downloads /
                  Attention / Server screens
```

The Wear OS application communicates only with the ServerWatch Agent.

It does not communicate directly with qBittorrent, Sonarr, Radarr, Jellyfin, Immich or the Linux filesystem.

This keeps infrastructure-specific behaviour behind a stable API and allows future clients, including a Pebble application, to reuse the same backend.

---





## Requirements

### Server

- Linux server
- .NET 10 runtime, or the self-contained Agent build
- qBittorrent Web UI enabled
- Network access to monitored services
- A storage path accessible by the Agent
- HTTPS exposure for remote watch access

The reference deployment uses:

- Debian
- systemd
- Tailscale Funnel
- qBittorrent
- Jellyfin
- Sonarr
- Radarr
- Prowlarr
- Immich

### Wear OS

- Wear OS device
- Android API level 30 or newer
- Internet connectivity
- Access to the ServerWatch Agent HTTPS endpoint

The application has been tested using:

- Android Studio Wear OS emulator
- Samsung Galaxy Watch

---

## Installation

ServerWatch requires both repositories.

### 1. Install the Agent

Clone the Agent repository:

```bash
git clone https://github.com/akism90-wq/ServerWatch-Agent.git
cd ServerWatch-Agent
```

Copy the example configuration:

```bash
cp appsettings.example.json appsettings.json
```

Edit `appsettings.json` and configure:

- API key
- Storage path
- Storage warning threshold
- qBittorrent address and credentials
- Service health-check URLs
- Download warning thresholds
- Storage categories

Run the Agent:

```bash
dotnet run
```

The main endpoint is:

```text
GET /status
```

Requests must include:

```http
X-ServerWatch-Api-Key: your-api-key
```

For permanent Linux deployment, see the Agent repository documentation.

### 2. Configure the Wear OS Application

Clone this repository:

```bash
git clone https://github.com/akism90-wq/ServerWatch-WearOS.git
```

Open the project in Android Studio.

Add the required values to `local.properties`:

```properties
SERVERWATCH_DEBUG_API_KEY=your-development-api-key
SERVERWATCH_RELEASE_API_KEY=your-production-api-key
```

Configure the development and production Agent URLs in:

```text
app/build.gradle.kts
```

The debug build normally targets a development Agent on the local network.

The release build should target an HTTPS endpoint.

### 3. Build and Install

Build and run from Android Studio using either:

- Wear OS emulator
- Connected physical Wear OS watch

A signed release deployment script is included:

```powershell
.\scripts\deploy-watch-release.ps1
```

Release signing configuration and API keys must remain outside Git.

---

## Configuration

The Wear OS application consumes the Agent's `/status` response.

Current data contract:

```text
ServerStatus
├── server
├── systemMetrics
├── storage
│   └── categories[]
├── downloads[]
├── services[]
└── alerts[]
```

Example high-level response:

```json
{
  "server": {
    "name": "grey-area",
    "online": true
  },
  "systemMetrics": {
    "cpuUsagePercent": 4.2,
    "memoryUsedGb": 5.3,
    "memoryTotalGb": 15.5,
    "temperatureCelsius": 42,
    "loadAverage": 0.61,
    "uptimeSeconds": 864000
  },
  "storage": {
    "path": "/data",
    "usedPercent": 16,
    "warning": false,
    "categories": []
  },
  "downloads": [],
  "services": [],
  "alerts": []
}
```

---

## Security

Do not commit:

- API keys
- qBittorrent credentials
- Production configuration
- `local.properties`
- `release-signing.properties`
- Keystores
- Signing passwords

The production architecture expects:

```text
Wear OS
   │
   │ HTTPS + API key
   ▼
ServerWatch Agent
```

Tailscale Funnel provides HTTPS routing in the reference deployment.

The API key provides request authentication.

Both are required.

---

## Building from Source

### Wear OS

Requirements:

- Android Studio
- Android SDK
- Wear OS emulator or physical watch
- JDK supplied by Android Studio

Build from Android Studio or with Gradle:

```powershell
.\gradlew.bat assembleDebug
```

### Agent

Requirements:

- .NET 10 SDK
- Linux development or deployment target

Build:

```bash
dotnet build
```

Publish for Linux:

```bash
dotnet publish -c Release -r linux-x64 --self-contained true
```

---

## Project Status

The Wear OS application is feature complete for its first public release.

Current capabilities include:

- Server monitoring
- System metrics
- Storage monitoring
- Service health
- Download monitoring
- Suspicious download detection
- Remote download deletion
- Connection awareness
- Cached-data presentation
- Automatic recovery
- Healthy-state branding

---

## Roadmap

### v1.0.0

- Final documentation
- Screenshots and physical-watch images
- Installation verification
- Public GitHub release
- Community announcement

### Next

- Pebble client using the existing ServerWatch Agent API

### Possible future work

- Notifications
- Additional service integrations
- Multiple-server support
- More detailed diagnostics
- Wear OS tile and complication support

---

## Repositories

- Wear OS application:  
  `https://github.com/akism90-wq/ServerWatch-WearOS`

- ServerWatch Agent:  
  `https://github.com/akism90-wq/ServerWatch-Agent`

---

## License

ServerWatch is released under the MIT License.
