#!/usr/bin/env python3
"""Prepare a firmware-aware collection plan from an approved manifest and reviewed ZIP evidence.

Host-only tool; never extracts archives or accesses the vehicle. Build identity is an
explicit operator assertion, not inferred from an archive name. No archive is
trusted merely because a path appears in an inventory.
"""
import argparse
import hashlib
import json
import posixpath
import zipfile

def approved_path(path):
    return (isinstance(path, str) and (path.startswith(("/system/", "/vendor/")) or path == "/data/data/com.mnsoft.navi/BIN/libExSLNavi.so")
            and posixpath.normpath(path) == path and not path.endswith("/")
            and not any(c in path for c in ("\\", "\x00", "\n", "\r")))

def plan(manifest, current_build, archives=(), evidence_build=None):
    if manifest.get("schema") != 1 or not current_build:
        raise ValueError("unsupported schema or empty build identity")
    if archives and not evidence_build:
        raise ValueError("archive build identity must be explicitly supplied")
    paths = [t["path"] for t in manifest["targets"]]
    if any(not approved_path(p) for p in paths) or len(set(paths)) != len(paths):
        raise ValueError("unsafe or duplicate target")
    evidence = {}
    if current_build == evidence_build:
        for filename in archives:
            with zipfile.ZipFile(filename) as z:
                for entry in z.infolist():
                    if entry.is_dir() or not ("/firmware/" in entry.filename or entry.filename.startswith("firmware/")):
                        continue
                    suffix = "/" + (entry.filename.split("/firmware/", 1)[1] if "/firmware/" in entry.filename else entry.filename[len("firmware/"):])
                    if suffix not in paths or entry.file_size == 0:
                        continue
                    digest = hashlib.sha256()
                    with z.open(entry) as stream:
                        for block in iter(lambda: stream.read(65536), b""):
                            digest.update(block)
                    item = {"sha256": digest.hexdigest(), "bytes": entry.file_size}
                    if suffix in evidence and evidence[suffix] != item:
                        raise ValueError("conflicting evidence for " + suffix)
                    evidence[suffix] = item
    return {"schema": 1, "profile": manifest["profile"], "build": current_build,
            "evidence_build": evidence_build, "targets": [
                dict(t, action="skip_archived" if t["path"] in evidence else "collect",
                     **({"evidence": evidence[t["path"]]} if t["path"] in evidence else {}))
                for t in manifest["targets"]], "unresolved": manifest.get("unresolved", [])}

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("manifest")
    p.add_argument("--build", required=True)
    p.add_argument("--evidence-build")
    p.add_argument("--archive", action="append", default=[])
    a = p.parse_args()
    with open(a.manifest, encoding="utf-8") as f:
        result = plan(json.load(f), a.build, a.archive, a.evidence_build)
    print(json.dumps(result, indent=2))

if __name__ == "__main__":
    main()
