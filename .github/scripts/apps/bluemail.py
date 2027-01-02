"""BlueMail's part of check_app.py: the emulator runs x86_64 and translates ARM code, but the tested
bundle only has arm64 libraries and the app doesn't extract them (extractNativeLibs false). React
Native's SoLoader then looks for them in the APK under lib/x86_64 only and the app crashes at start
("couldn't find DSO to load: libreactnative.so"), the original app as well. On a phone it works.
So after the install the arm64 libraries are copied into the app's native library folder, where
SoLoader looks first. Needs adb root, which the google_apis emulator images allow."""
import pathlib
import tempfile
import zipfile


def after_install(check, apks):
    libs = pathlib.Path(tempfile.mkdtemp(prefix="bluemail-libs-"))
    for apk in apks:
        with zipfile.ZipFile(apk) as z:
            for name in z.namelist():
                if name.startswith("lib/arm64-v8a/") and name.endswith(".so"):
                    (libs / pathlib.Path(name).name).write_bytes(z.read(name))
    found = sorted(libs.glob("*.so"))
    if not found:
        print("  No arm64 libraries in the APK to copy.")
        return
    check.shell("root", timeout=60)
    check.shell("wait-for-device", timeout=60)
    path = check.shell("shell", "pm", "path", check.target).stdout.splitlines()[0].split(":", 1)[1].strip()
    target = str(pathlib.PurePosixPath(path).parent / "lib" / "arm64")
    check.shell("shell", "mkdir", "-p", target)
    for lib in found:
        check.shell("push", str(lib), f"{target}/{lib.name}", timeout=120)
    owner = check.shell("shell", "stat", "-c", "%u:%g", str(pathlib.PurePosixPath(path).parent)).stdout.strip()
    check.shell("shell", f"chmod 755 {target} && chmod 644 {target}/*.so && chown -R {owner} {target} && restorecon -R {target}")
    print(f"  Copied {len(found)} arm64 libraries into {target} (the emulator can't load them from the APK).")
