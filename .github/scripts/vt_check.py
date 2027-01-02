"""Looks up the original APKs the patches are tested with on VirusTotal, by their SHA-256 only (no
file is uploaded). For a bundle (.apks, .apkm, .xapk) it looks up base.apk and the CPU splits, the
APKs with code; the language and density splits have none. These are the developer's own files,
byte for byte as Google Play hands them out, so VirusTotal usually knows them.

An APK fails the check when at least --fail-at engines (default 2) call it malicious: one engine
alone is often a false positive for apps like these, so it only gives a warning. An APK VirusTotal
doesn't know is reported but doesn't fail.

The key is read from the VT_API_KEY environment variable and never printed. A free key allows 4
lookups a minute, so the lookups are spaced 15.5 seconds apart.

Usage:
    python .github/scripts/vt_check.py [--fail-at N] <name>=<file> ...
"""
import argparse
import hashlib
import json
import os
import pathlib
import sys
import time
import urllib.error
import urllib.request
import zipfile

CODE_SPLIT = ("arm64", "armeabi", "x86")


def apks_in(path):
    """(name, bytes) of each APK with code in the file."""
    if not zipfile.is_zipfile(path):
        sys.exit(f"{path} is missing or isn't an APK or a bundle.")
    with zipfile.ZipFile(path) as z:
        inner = [n for n in z.namelist() if n.endswith(".apk")]
        if not inner:  # a plain APK
            yield path.name, path.read_bytes()
            return
        for n in inner:
            base = pathlib.PurePosixPath(n).name
            if "base" in base or "split" not in base and "config" not in base or any(c in base for c in CODE_SPLIT):
                yield base, z.read(n)


def lookup(key, sha256):
    request = urllib.request.Request(f"https://www.virustotal.com/api/v3/files/{sha256}",
                                     headers={"x-apikey": key})
    for attempt in range(3):
        try:
            with urllib.request.urlopen(request, timeout=60) as response:
                attributes = json.load(response)["data"]["attributes"]
                stats = attributes["last_analysis_stats"]
                flagged = sorted(engine for engine, result in attributes.get("last_analysis_results", {}).items()
                                 if result.get("category") == "malicious")
                return stats, flagged
        except urllib.error.HTTPError as e:
            if e.code == 404:
                return None, []
            if e.code == 429 and attempt < 2:
                time.sleep(60)
                continue
            if e.code in (401, 403):
                sys.exit("VirusTotal refused the key (HTTP %d): check the VT_API_KEY secret." % e.code)
            raise


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--fail-at", type=int, default=2)
    parser.add_argument("files", nargs="+", metavar="name=file")
    args = parser.parse_args()
    key = os.environ.get("VT_API_KEY", "").strip()
    if not key:
        sys.exit("VT_API_KEY isn't set.")
    rows, failed, first = [], [], True
    for item in args.files:
        app, _, file = item.partition("=")
        for name, data in apks_in(pathlib.Path(file)):
            if not first:
                time.sleep(15.5)
            first = False
            sha256 = hashlib.sha256(data).hexdigest()
            stats, flagged = lookup(key, sha256)
            if stats is None:
                verdict = "not known to VirusTotal"
            else:
                bad = stats.get("malicious", 0)
                verdict = f"{bad} malicious, {stats.get('suspicious', 0)} suspicious, " \
                          f"{stats.get('undetected', 0) + stats.get('harmless', 0)} clean"
                if flagged:
                    verdict += " (" + ", ".join(flagged) + ")"
                if bad >= args.fail_at:
                    failed.append(f"{app} {name}")
                    print(f"::error::{app} {name}: {verdict}")
                elif bad:
                    print(f"::warning::{app} {name}: {verdict}")
            print(f"{app} / {name}: {verdict}  sha256 {sha256}", flush=True)
            rows.append(f"| {app} | {name} | {verdict} | [{sha256[:12]}…](https://www.virustotal.com/gui/file/{sha256}) |")
    summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary:
        with open(summary, "a", encoding="utf-8") as out:
            out.write("## VirusTotal\n\n| App | APK | Result | File |\n| --- | --- | --- | --- |\n")
            out.write("\n".join(rows) + "\n")
    if failed:
        sys.exit(f"{len(failed)} APKs were called malicious by {args.fail_at} or more engines: " + ", ".join(failed))
    print(f"All {len(rows)} APKs passed.")


if __name__ == "__main__":
    main()
