<p align="center"><img src="artwork/tile.png" alt="Firmware Dumper" width="600"></p>

# Firmware Dumper — 1.2.2

Read-only K5 USA firmware and OEM UI collector for HMG-API >=1.1.0. Collection starts automatically with writable USB storage. Remove conflicting legacy collectors before installing. Test while parked.

## Collection and verification

- 68 reviewed exact firmware candidates, plus bounded font discovery and engineering menu package lookup.
- Climate, automotive framework, CarPlayCore and iAP2 first; remaining files ordered by actual size. Launcher icons before noncritical files of 16 MiB or larger.
- Existing completed captures are checked against the current source with size, MD5 and SHA-256. Interrupted partials are retried; mismatched completed captures are preserved separately.
- USB mount continuity and canonical path checks remain in place.
- FWD_Dumps/capture-<product>/firmware and icons contain the captured files. FWD_Logs contains short, long and fingerprint session reports.
- Core and short logs show file-level progress; detailed logs retain full fingerprint results. Progress is emitted during active copy and readback loops; a blocked filesystem call can still stall progress.
- Reinsert USB or restart to revalidate and retry. Device acceptance is pending.

## Historical collection audit

The 1.1.0 inventory at 8b83a7d6d915 contained 61 targets; 1.1.1 at f423e148d7eb and 1.2.0 at 910c7ecc121c contained 68. All these ordinary targets remain. Engineering menu discovery, font discovery and launcher rendering remain active. Legacy CPUL diagnostic export was retired because NCPU owns its logs. The automatic collector introduced at 603ede434478 stopped invoking the historical opt-in private resource exporter; its source and tests remain but it is not a runtime collection phase. Emulator-ready firmware is not a supported output of this release. Use authorized firmware inputs obtained independently, and keep proprietary resources private.

## SPARK

Import [Spark-Manifest.json](Spark-Manifest.json) or the repository URL. See [Releases](https://github.com/Nyx-Asteria/Firmware-Dump/releases) for signed testing packages. Main is development source, not proof of vehicle acceptance.
