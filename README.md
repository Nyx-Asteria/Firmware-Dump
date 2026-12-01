# Firmware Dumper — 1.1.1 development

Read-only K5 USA firmware collector, successor to HMG-IconDump. ID firmware-dumper; legacy ID hmg-k5-firmware-dump must be removed before installation. HMG-API >=1.1.0. Source folder and repository retain historical names until owner renames repository. Install signed candidate only. Insert USB for automatic capture or toggle Dump firmware now off/on. Results: HMGAPI/FirmwareDumper/capture-*/firmware and inventory.txt.

Exact reviewed manifest, full product match and local SHA-256/size for incremental exclusions, new recognized firmware collects approved baseline, verified USB readback, mount continuity and bounded retries. Exact stock engineering package path query adds APK and adjacent ODEX when available; no other package discovery. Only private-data exception is the exact stock navigation engine binary. Keep proprietary files private. Inaccessible files and unresolved package lookup recorded; actual device behavior pending. Legacy opt-in Ultra diagnostic export retained until replacement validated. No new firmware compatibility claim.

See SIGNING_HANDOFF.md and HANDOFF.md. 1.1.1 is not yet signed, released or vehicle-tested; 1.0.0 remains available in the NCPU testing distribution.

## Private firmware research export (1.1.0)
Use a dedicated USB. Once the service is running, switch Export private firmware resources OFF, allow the service to observe it (five-second poll), then ON. One request writes only documented Gen5W firmware resources readable by the existing service user into PRIVATE-firmware-resources-*. OFF cancels a pending request; startup ON alone does not export. Never upload this directory with normal dumps/logs. USB files are not encrypted; store securely offline. No privilege escalation or firmware writes. Resource availability and 260903 compatibility unverified.

## 1.1.1 — OEM UI resources
Adds framework-res.apk, exact candidate system/vendor font XML configuration and bounded direct font discovery under /system/fonts and /vendor/fonts (.ttf/.otf/.ttc only; no symlinks, recursion or unrelated files). Existing 37 verified archive skips remain. Fonts and framework candidates are not present in the research archive; Settings/Launcher APKs already archived are not newly added. Existing 1.1.0 opt-in private research export remains unchanged and isolated. Missing directories/files recorded. Keep OEM dumps private. Device availability and access unverified.
