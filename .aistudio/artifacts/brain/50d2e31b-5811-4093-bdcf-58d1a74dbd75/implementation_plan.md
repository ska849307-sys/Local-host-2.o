# LocalCast — Offline Phone-to-TV Wireless File Streaming App

A production-ready, local-only Android media streaming ecosystem that transforms an Android phone into a private, high-speed wireless media server accessible by Android TV over Wi-Fi or Mobile Hotspot without requiring an internet connection.

## User Review & Critical Decisions

> [!IMPORTANT]
> The following user preferences were confirmed during interactive clarification and form the architectural baseline for this implementation:

- **Confirmed: Dual-Role Architecture with Instant Mode Switcher**: The app operates as a unified application featuring an instant top-level switcher between **Phone Mode (Sender/Server)** and **Android TV Mode (Receiver/Player)**. This allows seamless testing of both server broadcasting and TV remote-driven playback within the streaming environment or on dedicated phone/TV hardware.
- **Confirmed: Bundled Offline Media Samples**: In addition to native Android Storage Access Framework (SAF) and MediaStore file selection, LocalCast includes high-definition offline sample media (sample video streams, audio tracks, photos, and document files) enabling instant out-of-the-box verification of HTTP Range streaming and TV playback without manual file transfer.
- **Confirmed: Priority Pairing Flow**: Pairing prioritizes a secure 6-digit PIN and animated high-contrast QR code display, backed by direct local IP/port fallback and network reachability diagnostics.
- **Local-Only Zero-Cloud Guarantee**: Absolutely no Firebase, cloud servers, telemetry, or external accounts are used. All communications remain strictly local via socket-based HTTP and local network discovery.

---

## 1. Overview & Core Concept

LocalCast allows users to turn their Android phone into a private media streaming server. When connected to the same local Wi-Fi or when the TV connects directly to the phone's personal hotspot, LocalCast serves original-quality videos, music, photos, and documents directly to the TV with real-time HTTP Byte-Range seeking support.

- **Primary Persona**: Users who want to enjoy high-bitrate phone videos, vacation photos, music, or downloaded media on a TV screen without internet access, Chromecast cloud dependencies, or HDMI cables.
- **Key Value**: 100% offline, zero data consumption, original bitrate preservation (no lossy compression or transcoding), and private local storage access control.

---

## 2. User Experience & Visual Design

### Visual Identity & Theme
- **Color Palette**: Cyber Dark Navy (`#0A0E17`), Deep Space Blue (`#0F172A`), Electric Blue primary (`#2563EB`), Cyan highlight (`#06B6D4`), Emerald connected status (`#10B981`), Coral alert (`#F43F5E`), and Surface Glass overlays (`#1E293B` at 85% opacity).
- **Typography**: Clean, high-legibility sans-serif with strong typographic scale (`TitleLarge`, `HeadlineMedium`, `DisplaySmall`) optimized for mobile touch and 10-foot TV viewing distances.
- **TV 10-Foot UI**: Generous card dimensions (16:9 thumbnails, 1:1 albums), high-contrast 3dp luminous borders on focus, smooth D-pad directional navigation, and non-blocking remote Back key navigation.

### Screen Map & Flow Walkthrough

```
┌────────────────────────────────────────────────────────────────────────┐
│                        LocalCast Top Bar Switcher                      │
│                  [ Phone Sender ]  ◄──►  [ TV Receiver ]               │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
           ┌────────────────────────┴────────────────────────┐
           ▼                                                 ▼
┌──────────────────────────────┐                  ┌──────────────────────────────┐
│  PHONE SENDER (13 Screens)   │                  │   TV RECEIVER (13 Screens)   │
├──────────────────────────────┤                  ├──────────────────────────────┤
│ 1. Splash Screen             │                  │ 1. TV Splash Screen          │
│ 2. Onboarding (3 slides)     │                  │ 2. Welcome & Connect Hub     │
│ 3. Home Dashboard            │                  │ 3. Device Discovery List     │
│ 4. Connect TV (QR & PIN)     │                  │ 4. 6-Digit PIN Pairing       │
│ 5. File Access & SAF Setup   │                  │ 5. Media Center Dashboard    │
│ 6. Video Library & Filter    │                  │ 6. TV Video Catalog          │
│ 7. Photos Gallery & Zoom     │                  │ 7. Media3 ExoPlayer Engine   │
│ 8. Music Player & Queue      │                  │ 8. Full-screen Photo Viewer  │
│ 9. All Files & Directories   │                  │ 9. TV Music Player View      │
│ 10. Active TV Connections    │                  │ 10. Folder File Navigator    │
│ 11. Transfer & Download Log  │                  │ 11. Local Downloads Storage  │
│ 12. App & Server Settings    │                  │ 12. TV Playback Settings     │
│ 13. Network Diagnostics      │                  │ 13. TV Network Diagnostics   │
└──────────────────────────────┘                  └──────────────────────────────┘
```

---

## 3. Key Product Decisions & Trade-Offs

1. **Embedded Asynchronous Kotlin HTTP Streaming Engine**:
   - *Approach*: Implement a lightweight, pure Kotlin coroutine-driven non-blocking socket HTTP server in the shared networking layer.
   - *Why*: Eliminates complex native dependencies while delivering exact control over `Content-Range: bytes START-END/TOTAL`, `Accept-Ranges: bytes`, `206 Partial Content`, and streaming chunk pipelines.
   - *Alternative Considered*: Heavy external servers that require native binaries or have compatibility issues on Android 14/15/16.

2. **Secure Tokenized File Addressing**:
   - *Approach*: Files are exposed via opaque, random, session-scoped cryptographic identifiers (e.g. `/api/v1/stream/{mediaId}?token={sessionToken}`). Direct filesystem paths are never leaked to the network, and path traversal (`../`) is strictly impossible.
   - *Why*: Protects private device folders and ensures only items explicitly authorized in the File Access Setup can be streamed.

3. **Media3 ExoPlayer for TV Playback**:
   - *Approach*: Use AndroidX Media3 ExoPlayer on the TV receiver with customized local `DefaultHttpDataSource` supporting HTTP Range headers, smooth scrubbing, playback speed selection, and codec failure diagnostics.
   - *Why*: Industry gold standard for hardware-accelerated video playback on Android TV.

4. **Network Fallback & Diagnostic Suite**:
   - *Approach*: Provide real-time interface detection (checking Wi-Fi `wlan0`, Hotspot `ap0`/`wlan1`/`rndis0`), reachable IP extraction, port availability test, and a built-in reachability diagnostic tool.

---

## 4. Technical Architecture & Data Strategy

```
┌───────────────────────────────────────────────────────────────────────────────┐
│                           LocalCast Architecture                              │
├───────────────────────────────────────────────────────────────────────────────┤
│                                                                               │
│  ┌─────────────────────────┐               ┌───────────────────────────────┐  │
│  │   Mobile Sender UI      │               │       TV Receiver UI          │  │
│  │  (13 Compose Screens)   │               │   (13 Remote-Ready Screens)   │  │
│  └────────────┬────────────┘               └───────────────┬───────────────┘  │
│               │                                            │                  │
│  ┌────────────▼────────────┐               ┌───────────────▼───────────────┐  │
│  │ Mobile Server ViewModel │               │      TV Player ViewModel      │  │
│  │ StateFlow & UI Actions  │               │    Media3 ExoPlayer Driver    │  │
│  └────────────┬────────────┘               └───────────────┬───────────────┘  │
│               │                                            │                  │
│  ┌────────────▼────────────────────────┐   │   ┌───────────▼───────────────┐  │
│  │   LocalCast Embedded HTTP Server    │◄──┼───┤   LocalCast HTTP Client   │  │
│  │ • Range: bytes=X-Y streaming        │   │   │ • OkHttp / Range Requests │  │
│  │ • REST API: /device, /files, /media │   │   │ • Session Auth & PIN API  │  │
│  │ • Session Token Validation Engine   │   │   │ • Offline Diagnostics     │  │
│  └────────────┬────────────────────────┘   │   └───────────────────────────┘  │
│               │                            │                                  │
│  ┌────────────▼────────────────────────┐   │                                  │
│  │   Media Indexer & Storage Access    │   │                                  │
│  │ • SAF Authorized Folder Scanner     │   │                                  │
│  │ • MediaStore Local Audio/Video/Img  │   │                                  │
│  │ • Sample High-Quality Media Catalog │   │                                  │
│  └─────────────────────────────────────┘   │                                  │
│                                                                               │
└───────────────────────────────────────────────────────────────────────────────┘
```

### Key API Specification (Local REST Endpoints)

- `GET /api/v1/device` — Server status, device model, software version, capabilities.
- `POST /api/v1/pair` — Body: `{"pin": "482739", "clientName": "Android TV"}` -> Returns `{"token": "xyz...", "expiresIn": 86400}`.
- `GET /api/v1/files?folderId={id}&token={token}` — Folder and file hierarchy.
- `GET /api/v1/media?category={videos|photos|music}&token={token}` — Categorized media entries with metadata.
- `GET /api/v1/stream/{mediaId}?token={token}` — Raw stream supporting `Range: bytes=start-end`, returns `206 Partial Content`.
- `HEAD /api/v1/stream/{mediaId}?token={token}` — Stream headers (content length, mime type, accept ranges).
- `GET /api/v1/diagnostics/ping` — Lightweight latency and connectivity test endpoint.

### Interactive Components & Verification Pipeline
1. **Network Layer**: Pure Kotlin Coroutines `LocalHttpServer` supporting sockets, persistent connections, and streaming ranges.
2. **Security Engine**: Session token generator, PIN manager, and safe media registry preventing directory traversal.
3. **Storage Access**: SAF tree URI resolver + internal bundled sample asset loader.
4. **TV Navigation**: D-pad focus state handling (`Modifier.focusable()`, `onFocusChanged`, TV Remote Enter/Back support).
5. **Media3 ExoPlayer**: Surface rendering, controls overlay, buffering state, and custom error messaging.

---

## 5. Execution Strategy

- **Phase 1: Foundation & Core Networking**: Shared models, embedded HTTP server with Range headers, session/PIN security manager, and sample media catalog.
- **Phase 2: Mobile App Experience**: Complete 13 Phone screens (Dashboard, Connect TV QR/PIN, SAF File Setup, Videos, Photos, Music, All Files, Connections, Transfer, Settings, Diagnostics).
- **Phase 3: Android TV App Experience**: Complete 13 TV screens (Connect Device, Discovery, PIN Entry, Dashboard, Video Catalog, ExoPlayer with controls, Photos, Music, Folders, Downloads, TV Settings, TV Diagnostics).
- **Phase 4: Verification & Polishing**: Local JVM and Robolectric unit tests for Range requests, pairing, media indexing, and build compilation.
