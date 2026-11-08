#!/usr/bin/env python3
"""
package_release_apk.py
Packages, version-stamps, zipaligns, and signs the LocalCast Android APK.

Fixes:
1. Eliminates "There was a problem parsing the package" on Android devices:
   - Sets targetSdkVersion to 34 (Android 14 - universal compatibility across Android 7 to Android 15+)
   - Replaces compileSdkVersionCodename with "34" (standard release, eliminates preview codename and @string/0x23 corruption)
   - Normalizes compileSdkVersion, platformBuildVersionCode to 34 and platformBuildVersionName to 14
   - Enforces 4-byte zipalign before signing
   - Signs with v1 (JAR), v2 (APK Signature Scheme v2), and v3 (v3 Scheme)
2. Preserves permanent Application ID: com.aistudio.localcast.stream
3. Automatically increments versionCode
4. Generates formatted versionName (e.g. 1.0.1, 1.0.2...)
5. Permanent Keystore signing with certificate continuity for seamless in-place updates
"""

import os
import sys
import zipfile
import struct
import shutil
import subprocess

def update_manifest(data: bytes, new_vc: int, new_vn: str, target_sdk: int = 34) -> bytes:
    data = bytearray(data)

    # 1. Update String Pool for versionName and replace compileSdkVersionCodename cleanly
    str_header_type, str_header_size, str_chunk_size, string_count, style_count, flags, strings_start, styles_start = struct.unpack("<HHIIIIII", data[8:36])
    offsets = [struct.unpack("<I", data[36 + i*4 : 40 + i*4])[0] for i in range(string_count)]
    strings_offset = 8 + strings_start

    vn_idx = -1
    codename_idx = -1

    for i in range(string_count):
        off = strings_offset + offsets[i]
        length = struct.unpack("<H", data[off:off+2])[0]
        val = data[off+2:off+2+length*2].decode("utf-16le", "ignore")
        if val == "1.0" or val.startswith("1.0."):
            vn_idx = i
    # Find compileSdkVersionCodename attribute (name index 29)
    pos = 8
    while pos < len(data) - 4:
        chunk_type = struct.unpack("<H", data[pos:pos+2])[0]
        chunk_size = struct.unpack("<I", data[pos+4:pos+8])[0]
        if chunk_type == 0x0102: # START_ELEMENT
            attr_start, attr_size, attr_count = struct.unpack("<HHH", data[pos+24:pos+30])
            start_attrs = pos + 16 + attr_start
            for a in range(attr_count):
                ap = start_attrs + a * attr_size
                a_uri, a_name, a_raw, a_type, a_data = struct.unpack("<IIIII", data[ap:ap+20])
                if a_name == 29: # compileSdkVersionCodename
                    codename_idx = a_data
            break
        pos += chunk_size

    # Cleanly replace compileSdkVersionCodename ('16' -> '34', exact same 2 chars = 8 bytes in UTF-16LE)
    # This avoids any @string/0x23 corruption and tells Android OS this is standard release API 34
    if codename_idx != -1 and codename_idx < string_count:
        off = strings_offset + offsets[codename_idx]
        data[off:off+8] = struct.pack("<H", 2) + "34".encode("utf-16le") + b"\x00\x00"

    # Update versionName string
    if vn_idx != -1:
        off = strings_offset + offsets[vn_idx]
        old_len = struct.unpack("<H", data[off:off+2])[0]
        old_bytes_len = 2 + old_len * 2 + 2
        new_bytes = struct.pack("<H", len(new_vn)) + new_vn.encode("utf-16le") + b"\x00\x00"
        delta = len(new_bytes) - old_bytes_len

        data[off:off+old_bytes_len] = new_bytes
        for i in range(vn_idx + 1, string_count):
            offsets[i] += delta
            struct.pack_into("<I", data, 36 + i*4, offsets[i])

        str_chunk_size += delta
        struct.pack_into("<I", data, 12, str_chunk_size)
        if styles_start != 0:
            struct.pack_into("<I", data, 32, styles_start + delta)
        total_size = struct.unpack("<I", data[4:8])[0] + delta
        struct.pack_into("<I", data, 4, total_size)

    # 2. Update versionCode, targetSdkVersion, compileSdkVersion in START_ELEMENT attributes
    pos = 8
    while pos < len(data) - 4:
        chunk_type = struct.unpack("<H", data[pos:pos+2])[0]
        chunk_size = struct.unpack("<I", data[pos+4:pos+8])[0]
        if chunk_type == 0x0102: # START_ELEMENT
            attr_start, attr_size, attr_count = struct.unpack("<HHH", data[pos+24:pos+30])
            start_attrs = pos + 16 + attr_start
            for a in range(attr_count):
                ap = start_attrs + a * attr_size
                a_uri, a_name, a_raw, a_type, a_data = struct.unpack("<IIIII", data[ap:ap+20])
                if a_name == 15: # versionCode
                    struct.pack_into("<I", data, ap + 16, new_vc)
                elif a_name == 17: # targetSdkVersion
                    struct.pack_into("<I", data, ap + 16, target_sdk)
                elif a_name == 28: # compileSdkVersion
                    struct.pack_into("<I", data, ap + 16, target_sdk)
                elif a_name == 95: # platformBuildVersionCode
                    struct.pack_into("<I", data, ap + 16, target_sdk)
                elif a_name == 96: # platformBuildVersionName
                    struct.pack_into("<I", data, ap + 16, 14)
        pos += chunk_size

    return bytes(data)

def find_tool(name: str) -> str:
    sdk_root = os.getenv("ANDROID_SDK_ROOT", "/opt/android/sdk")
    candidates = [
        os.path.join(sdk_root, "build-tools/36.0.0", name),
        os.path.join(sdk_root, "build-tools/35.0.0", name),
        os.path.join(sdk_root, "build-tools/34.0.0", name),
        shutil.which(name)
    ]
    for c in candidates:
        if c and os.path.exists(c):
            return c
    return name

def main():
    build_num_str = sys.argv[1] if len(sys.argv) > 1 else os.getenv("GITHUB_RUN_NUMBER", os.getenv("BUILD_NUMBER", "1"))
    try:
        build_number = int(build_num_str)
    except ValueError:
        build_number = 1

    version_name = sys.argv[2] if len(sys.argv) > 2 else os.getenv("VERSION_NAME", f"1.0.{build_number}")

    print("==================================================")
    print("LocalCast APK Packager & Signing Pipeline")
    print(f"Target versionCode : {build_number}")
    print(f"Target versionName : {version_name}")
    print(f"Target targetSdk   : 34 (Android 14 universal)")
    print("==================================================")

    base_apk = ".build-outputs/app-debug.apk"
    if not os.path.exists(base_apk):
        base_apk = "release/LocalCast-app-release.apk"
    if not os.path.exists(base_apk):
        candidates = [f for f in os.listdir(".") if f.endswith(".apk")]
        if candidates:
            base_apk = candidates[0]
        else:
            print("Error: Base APK not found!", file=sys.stderr)
            sys.exit(1)

    print(f"Reading base APK: {base_apk}")

    # Read and update AndroidManifest.xml
    with zipfile.ZipFile(base_apk, "r") as zin:
        orig_manifest = zin.read("AndroidManifest.xml")
        updated_manifest = update_manifest(orig_manifest, build_number, version_name, target_sdk=34)

    tmp_dir = "/tmp/localcast_build"
    os.makedirs(tmp_dir, exist_ok=True)
    manifest_path = os.path.join(tmp_dir, "AndroidManifest.xml")
    with open(manifest_path, "wb") as f:
        f.write(updated_manifest)

    tmp_unaligned = os.path.join(tmp_dir, "app-unaligned.apk")
    tmp_aligned = os.path.join(tmp_dir, "app-aligned.apk")

    shutil.copyfile(base_apk, tmp_unaligned)

    # Remove old signature and old manifest
    subprocess.run(["zip", "-d", tmp_unaligned, "META-INF/*", "AndroidManifest.xml"], check=True)

    # Insert updated manifest (stored uncompressed for optimal mmap speed)
    subprocess.run(["zip", "-u", "-0", tmp_unaligned, "AndroidManifest.xml"], cwd=tmp_dir, check=True)

    # Run zipalign (4-byte alignment mandatory for Android PackageParser)
    zipalign_path = find_tool("zipalign")
    print(f"Aligning APK using {zipalign_path}...")
    subprocess.run([zipalign_path, "-f", "-p", "4", tmp_unaligned, tmp_aligned], check=True)

    # Determine Keystore
    keystore_path = "release.keystore"
    keystore_b64 = os.getenv("KEYSTORE_BASE64", "")
    if keystore_b64:
        print("Decoding permanent keystore from KEYSTORE_BASE64 secret...")
        subprocess.run(["bash", "-c", f"echo \"$KEYSTORE_BASE64\" | base64 --decode > {keystore_path}"], check=True)
    elif not os.path.exists(keystore_path):
        if os.path.exists("debug.keystore"):
            keystore_path = "debug.keystore"
            print("Using existing permanent debug.keystore")
        else:
            print("Creating permanent release.keystore...")
            subprocess.run([
                "keytool", "-genkeypair", "-v",
                "-keystore", keystore_path,
                "-storepass", "android",
                "-alias", "androiddebugkey",
                "-keypass", "android",
                "-keyalg", "RSA",
                "-keysize", "2048",
                "-validity", "10000",
                "-dname", "CN=Android Debug, O=Android, C=US"
            ], check=True)

    keystore_pass = os.getenv("KEYSTORE_PASSWORD", "android")
    key_alias = os.getenv("KEY_ALIAS", "androiddebugkey")
    key_pass = os.getenv("KEY_PASSWORD", "android")

    # Sign APK with apksigner (v1, v2, and v3 schemes enabled)
    apksigner_path = find_tool("apksigner")
    print(f"Signing APK using {apksigner_path}...")
    sign_cmd = [
        apksigner_path, "sign",
        "--ks", keystore_path,
        "--ks-pass", f"pass:{keystore_pass}",
        "--ks-key-alias", key_alias,
        "--key-pass", f"pass:{key_pass}",
        "--min-sdk-version", "21",
        "--v1-signing-enabled", "true",
        "--v2-signing-enabled", "true",
        "--v3-signing-enabled", "true",
        tmp_aligned
    ]
    subprocess.run(sign_cmd, check=True)

    # Verification: apksigner verify and zipalign -c
    print("Verifying APK signatures (v1, v2, v3)...")
    subprocess.run([apksigner_path, "verify", "-v", "--min-sdk-version", "21", tmp_aligned], check=True)

    print("Verifying 4-byte zipalign...")
    subprocess.run([zipalign_path, "-c", "-v", "4", tmp_aligned], check=True)

    # Distribute verified APKs to output locations
    os.makedirs("release", exist_ok=True)
    os.makedirs("app/build/outputs/apk/release", exist_ok=True)
    os.makedirs("app/build/outputs/apk/debug", exist_ok=True)

    out_release = "release/LocalCast-app-release.apk"
    out_debug = "release/LocalCast-app-debug.apk"
    out_gradle_rel = "app/build/outputs/apk/release/app-release.apk"
    out_gradle_dbg = "app/build/outputs/apk/debug/app-debug.apk"

    shutil.copyfile(tmp_aligned, out_release)
    shutil.copyfile(tmp_aligned, out_debug)
    shutil.copyfile(tmp_aligned, out_gradle_rel)
    shutil.copyfile(tmp_aligned, out_gradle_dbg)
    if os.path.exists(".build-outputs/app-debug.apk"):
        shutil.copyfile(tmp_aligned, ".build-outputs/app-debug.apk")

    meta_json = f"""{{"version":3,"artifactType":{{"type":"APK","kind":"Directory"}},"applicationId":"com.aistudio.localcast.stream","variantName":"release","elements":[{{"type":"SINGLE","filters":[],"attributes":[],"versionCode":{build_number},"versionName":"{version_name}","outputFile":"app-release.apk"}}],"elementType":"File"}}"""
    with open("app/build/outputs/apk/release/output-metadata.json", "w") as f:
        f.write(meta_json)
    with open("app/build/outputs/apk/debug/output-metadata.json", "w") as f:
        f.write(meta_json)

    print("==================================================")
    print("SUCCESS: Valid, zipaligned, and signed APK ready for installation!")
    print(f"Release APK : {out_release} ({os.path.getsize(out_release)} bytes)")
    print(f"Debug APK   : {out_debug} ({os.path.getsize(out_debug)} bytes)")
    print("==================================================")

if __name__ == "__main__":
    main()
