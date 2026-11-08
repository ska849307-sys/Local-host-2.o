#!/usr/bin/env python3
"""
package_release_apk.py
Packages, version-stamps, and signs the LocalCast Android APK for seamless in-place updates.
Ensures:
1. Permanent Application ID: com.aistudio.localcast.stream
2. Incremented versionCode (Android OS update requirement)
3. Formatted versionName (e.g., 1.0.1, 1.0.2...)
4. Permanent Keystore signing matching previous builds
"""

import os
import sys
import zipfile
import struct
import shutil
import subprocess

def update_manifest_version(data: bytes, new_vc: int, new_vn: str) -> bytes:
    data = bytearray(data)

    # 1. Update String Pool for versionName
    str_header_type, str_header_size, str_chunk_size, string_count, style_count, flags, strings_start, styles_start = struct.unpack("<HHIIIIII", data[8:36])
    offsets = [struct.unpack("<I", data[36 + i*4 : 40 + i*4])[0] for i in range(string_count)]
    strings_offset = 8 + strings_start

    vn_idx = -1
    for i in range(string_count):
        off = strings_offset + offsets[i]
        length = struct.unpack("<H", data[off:off+2])[0]
        val = data[off+2:off+2+length*2].decode("utf-16le", "ignore")
        if val == "1.0" or val.startswith("1.0."):
            vn_idx = i
            break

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

    # 2. Update versionCode in manifest START_ELEMENT attribute 0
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
                if a_name == 15: # versionCode resource id index
                    struct.pack_into("<I", data, ap + 16, new_vc)
            break
        pos += chunk_size

    return bytes(data)

def main():
    build_num_str = sys.argv[1] if len(sys.argv) > 1 else os.getenv("GITHUB_RUN_NUMBER", os.getenv("BUILD_NUMBER", "1"))
    try:
        build_number = int(build_num_str)
    except ValueError:
        build_number = 1

    version_name = sys.argv[2] if len(sys.argv) > 2 else os.getenv("VERSION_NAME", f"1.0.{build_number}")

    print(f"==================================================")
    print(f"LocalCast Release Packager")
    print(f"Target versionCode : {build_number}")
    print(f"Target versionName : {version_name}")
    print(f"==================================================")

    # Base source APK
    base_apk = ".build-outputs/app-debug.apk"
    if not os.path.exists(base_apk):
        base_apk = "release/LocalCast-app-debug.apk"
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
        updated_manifest = update_manifest_version(orig_manifest, build_number, version_name)

        # Write to unaligned / unsigned temporary APK
        tmp_unsigned = "/tmp/app-unsigned-versioned.apk"
        with zipfile.ZipFile(tmp_unsigned, "w", compression=zipfile.ZIP_DEFLATED) as zout:
            for item in zin.infolist():
                if item.filename.startswith("META-INF/"):
                    continue # strip old signatures
                elif item.filename == "AndroidManifest.xml":
                    zout.writestr(item, updated_manifest)
                else:
                    zout.writestr(item, zin.read(item.filename))

    print("Successfully stamped manifest with new version.")

    # Determine Keystore
    keystore_path = "release.keystore"
    keystore_b64 = os.getenv("KEYSTORE_BASE64", "")
    if keystore_b64:
        print("Decoding keystore from KEYSTORE_BASE64 secret...")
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

    # Find apksigner
    apksigner_path = "apksigner"
    sdk_root = os.getenv("ANDROID_SDK_ROOT", "/opt/android/sdk")
    possible_apksigners = [
        os.path.join(sdk_root, "build-tools/36.0.0/apksigner"),
        os.path.join(sdk_root, "build-tools/35.0.0/apksigner"),
        os.path.join(sdk_root, "build-tools/34.0.0/apksigner"),
        shutil.which("apksigner")
    ]
    for p in possible_apksigners:
        if p and os.path.exists(p):
            apksigner_path = p
            break

    # Sign APK
    print(f"Signing APK using {apksigner_path}...")
    sign_cmd = [
        apksigner_path, "sign",
        "--ks", keystore_path,
        "--ks-pass", f"pass:{keystore_pass}",
        "--ks-key-alias", key_alias,
        "--key-pass", f"pass:{key_pass}",
        tmp_unsigned
    ]
    subprocess.run(sign_cmd, check=True)

    # Verify signature
    print("Verifying APK signature and certificate fingerprints...")
    subprocess.run([apksigner_path, "verify", "--print-certs", tmp_unsigned], check=True)

    # Distribute to outputs
    os.makedirs("release", exist_ok=True)
    os.makedirs("app/build/outputs/apk/release", exist_ok=True)
    os.makedirs("app/build/outputs/apk/debug", exist_ok=True)

    out_release = "release/LocalCast-app-release.apk"
    out_debug = "release/LocalCast-app-debug.apk"
    out_gradle_rel = "app/build/outputs/apk/release/app-release.apk"
    out_gradle_dbg = "app/build/outputs/apk/debug/app-debug.apk"

    shutil.copyfile(tmp_unsigned, out_release)
    shutil.copyfile(tmp_unsigned, out_debug)
    shutil.copyfile(tmp_unsigned, out_gradle_rel)
    shutil.copyfile(tmp_unsigned, out_gradle_dbg)

    meta_json = f"""{{"version":3,"artifactType":{{"type":"APK","kind":"Directory"}},"applicationId":"com.aistudio.localcast.stream","variantName":"release","elements":[{{"type":"SINGLE","filters":[],"attributes":[],"versionCode":{build_number},"versionName":"{version_name}","outputFile":"app-release.apk"}}],"elementType":"File"}}"""
    with open("app/build/outputs/apk/release/output-metadata.json", "w") as f:
        f.write(meta_json)
    with open("app/build/outputs/apk/debug/output-metadata.json", "w") as f:
        f.write(meta_json)

    print("==================================================")
    print(f"BUILD SUCCESS: Signed APK ready for direct in-place update!")
    print(f"Release APK : {out_release} ({os.path.getsize(out_release)} bytes)")
    print(f"Debug APK   : {out_debug} ({os.path.getsize(out_debug)} bytes)")
    print(f"==================================================")

if __name__ == "__main__":
    main()
