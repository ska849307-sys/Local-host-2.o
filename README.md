# LocalCast

LocalCast is an Android and Android TV application that lets you browse and stream local media (videos, music, photos, documents) directly over Wi-Fi without needing an internet connection.

## How to Get the APK

### Method 1: Direct Download from AI Studio (Fastest)
1. In Google AI Studio, open the **Settings** / export menu at the top right.
2. Select **Generate APK** or **Download APK**.
3. Install the APK directly on your Android phone and Android TV.

### Method 2: GitHub Releases & Actions
1. In your GitHub repository (`ska849307-sys/Local-Host-`), go to the **Actions** tab.
2. Click on **Build & Release Android APK**.
3. Click the **Run workflow** button.
4. Once completed, you can download `LocalCast-app-debug.apk` directly from the **Artifacts** section or under the **Releases** tab on GitHub!

### Method 3: Direct from Repository
The pre-compiled APK is available directly in the `release/` folder of this repository:
- `release/LocalCast-app-debug.apk`

---

## Key Features & Recent Updates
- ⚡ **Instant Resume Playback**: Fixed the 10-second resume delay so videos start immediately from where you left off.
- 🗑️ **Hold-to-Remove Continue Watching**: Hold the DPAD Center (OK) button on any Continue Watching item to remove it from the resume list.
- ⚙️ **Direct Background Settings**: Background permission button opens Android Application Details settings directly.
- 🔗 **Remember Trusted Device & Auto-Connect**: Pair or Allow once; on next connection over Wi-Fi, the TV connects automatically and opens files directly without showing an "Allow" popup on the phone!
- 🔒 **Folder Access Permission & Privacy Control**: Fixed folder sharing switches. When a folder is toggled OFF (or access is not given) on the phone, all photos, videos, and media files from that folder are strictly hidden and blocked from appearing or playing on the TV!
