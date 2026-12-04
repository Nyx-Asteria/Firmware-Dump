<p align="center"><img src="artwork/tile.png" alt="Firmware Dumper" width="600"></p>

# Firmware Dumper — 1.2.0
     
Read-only K5 USA firmware collector, successor to HMG-IconDump. ID firmware-dumper; remove conflicting legacy collectors before installing. HMG-API >=1.1.0. All three collection settings default OFF; startup, restarting the service and inserting USB alone do not start a collection. To request any export, insert USB, leave the desired toggle OFF for at least one five-second service poll, then turn it ON. One request per edge; turn OFF to cancel a waiting request (not an in-flight export). Turn OFF then ON again to repeat. Persisted ON at service startup is not a request. Firmware and icon captures retry up to three times after USB interruption in new directories. Keep OEM resources private.

## Collection options

- Dump firmware now: existing reviewed incremental firmware manifest, font resources and integrity checks retained.
- Dump launcher icons: restores the original runtime drawable rendering using AssetManager and Resources, discovers drawable and mipmap names from launcher APKs plus resource-table aliases and the original name list. Exports normal and disabled named drawables, no filtering by _66, retaining original resource names. Output is HMGAPI/FirmwareDumper/icon-capture-*/icons/launcher-N/*.png with inventory.txt identifying source APK, resource ID, dimensions and SHA-256. This is a runtime-rendered PNG collection, not a byte-for-byte APK extraction. Active device configuration selects resource variants; unavailable/unrenderable entries may be absent. No firmware copy is triggered.
- Export private firmware resources: existing isolated opt-in exporter unchanged. Use a dedicated USB, keep output offline; never share with routine dumps or logs.

Ultra runtime log export has been removed: NCPU owns its own diagnostic logging and USB export. Each remaining request is independent; multiple requests are serviced sequentially. The 1.1.1 approved manifest, OEM framework and font discovery, product gate, archive exclusions and SDK pin remain unchanged. See HANDOFF.md and SIGNING_HANDOFF.md. Device behavior, including resource alias resolution, requires parked vehicle testing.

## Historical 1.1.1 notes

Read-only K5 USA firmware collector, successor to HMG-IconDump. ID firmware-dumper; legacy ID hmg-k5-firmware-dump must be removed before installation. HMG-API >=1.1.0. Source folder and repository retain historical names until owner renames repository. Install signed candidate only. Historical behavior (superseded in 1.2.0). Results: HMGAPI/FirmwareDumper/capture-*/firmware and inventory.txt.

Exact reviewed manifest, full product match and local SHA-256/size for incremental exclusions, new recognized firmware collects approved baseline, verified USB readback, mount continuity and bounded retries. Exact stock engineering package path query adds APK and adjacent ODEX when available; no other package discovery. Only private-data exception is the exact stock navigation engine binary. Keep proprietary files private. Inaccessible files and unresolved package lookup recorded; actual device behavior pending. Historical legacy Ultra diagnostic export removed in 1.2.0. No new firmware compatibility claim.

See SIGNING_HANDOFF.md and HANDOFF.md. 1.1.1 is not yet signed, released or vehicle-tested; 1.0.0 remains available in the NCPU testing distribution.

## Private firmware research export (1.1.0)
Use a dedicated USB. Once the service is running, switch Export private firmware resources OFF, allow the service to observe it (five-second poll), then ON. One request writes only documented Gen5W firmware resources readable by the existing service user into PRIVATE-firmware-resources-*. OFF cancels a pending request; startup ON alone does not export. Never upload this directory with normal dumps/logs. USB files are not encrypted; store securely offline. No privilege escalation or firmware writes. Resource availability and 260903 compatibility unverified.

## 1.1.1 — OEM UI resources
Adds framework-res.apk, exact candidate system/vendor font XML configuration and bounded direct font discovery under /system/fonts and /vendor/fonts (.ttf/.otf/.ttc only; no symlinks, recursion or unrelated files). Existing 37 verified archive skips remain. Fonts and framework candidates are not present in the research archive; Settings/Launcher APKs already archived are not newly added. Existing 1.1.0 opt-in private research export remains unchanged and isolated. Missing directories/files recorded. Keep OEM dumps private. Device availability and access unverified.


## SPARK support

Add [this repository](https://github.com/Nyx-Asteria/Firmware-Dump) in [SPARK](https://github.com/Nyx-Asteria/HMG-API-Utilities), or import [Spark-Manifest.json](Spark-Manifest.json). Select Latest Prerelease. See [Releases](https://github.com/Nyx-Asteria/Firmware-Dump/releases) for signed testing candidates. Main contains the latest reviewed runtime. No vehicle acceptance claimed.
