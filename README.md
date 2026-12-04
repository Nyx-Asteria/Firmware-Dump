<p align="center"><img src="artwork/tile.png" alt="Firmware Dumper" width="600"></p>

# Firmware Dumper — 1.0.1 testing candidate

Read-only K5 USA firmware collector, successor to HMG-IconDump. ID firmware-dumper; legacy ID hmg-k5-firmware-dump must be removed before installation. HMG-API >=1.1.0. Source folder and repository retain historical names until owner renames repository. Install signed candidate only. Insert USB for automatic capture or toggle Dump firmware now off/on. Results: HMGAPI/FirmwareDumper/capture-*/firmware and inventory.txt.

Exact reviewed manifest, full product match and local SHA-256/size for incremental exclusions, new recognized firmware collects approved baseline, verified USB readback, mount continuity and bounded retries. Exact stock engineering package path query adds APK and adjacent ODEX when available; no other package discovery. Only private-data exception is the exact stock navigation engine binary. Keep proprietary files private. Inaccessible files and unresolved package lookup recorded; actual device behavior pending. Legacy opt-in Ultra diagnostic export retained until replacement validated. No new firmware compatibility claim.

See [SIGNING_HANDOFF.md](SIGNING_HANDOFF.md) and [HANDOFF.md](HANDOFF.md). See [Releases](https://github.com/Nyx-Asteria/Firmware-Dump/releases) for permanently signed testing candidates. In SPARK, select Latest Prerelease. Vehicle acceptance remains pending.

## SPARK support

Add [this repository](https://github.com/Nyx-Asteria/Firmware-Dump) in [SPARK](https://github.com/Nyx-Asteria/HMG-API-Utilities), or download and import [Spark-Manifest.json](Spark-Manifest.json). Manual installation remains supported. Only the reviewed DL322 USA product is currently declared compatible. Do not share proprietary firmware dumps publicly.

## 1.0.1 — OEM UI resources
Adds framework-res.apk, exact candidate system/vendor font XML configuration and bounded direct font discovery under /system/fonts and /vendor/fonts (.ttf/.otf/.ttc only; no symlinks, recursion or unrelated files). Existing baseline hash skips remain. Fonts and framework candidates are not present in the research archive; Settings/Launcher APKs already archived are not newly added. Missing directories/files recorded. Keep dumps private. New device firmware and accessibility remain unverified.
