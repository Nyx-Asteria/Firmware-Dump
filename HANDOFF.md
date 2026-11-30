# Firmware Dumper 1.0.0 — current development handoff

2026-11-30. Active branch 1.0, derived from 55e8de065f32776ab9eb466207364e0bb66bf29b (identical historical 3.0.0 and k5-firmware-dump). Original main and historical branches preserved. Owner approved independent Firmware Dumper reconstruction, proposed ID firmware-dumper, preserve permanent signing. Repository rename deferred until references and migration plan checked. Existing runtime manifest remains RC4 and is not a stable Firmware Dumper release.

## Current milestone
Added host-only collection planner, initial deliberately limited K5 manifest, and six regression tests. Explicitly match operator-supplied archive build identity to current build before skipping; verify actual nonempty archive members by SHA-256 and bytes, reject conflicting same-path evidence, reject unapproved paths and duplicates, do not extract archives. New build requests all approved targets. Candidate menu package is known but exact APK/ODEX paths unresolved. This is a first planning layer, not yet integrated into Android service. The 260507 label in the sample manifest is the established project baseline, not inferred from ZIP filename or inventory. Confirm capture provenance before passing --evidence-build.

## Existing source audit
Existing collector already supports exact file copy, system/vendor path validation, free space checks, partial file handling, inventory and writable USB discovery. Current limitations: hardcoded targets and archived filename exclusions across firmware; SHA-256 deferred to host; inconsistent mount validation; clears pending work on exception; legacy CPUL exporter identity; test.sh only compiles/dexes. No changes to runtime in this commit. Attached RC3 capture inventory lists 35 copied, six missing, zero failed; no hashes recorded by collector. Do not repeat already verified 260507 evidence; fresh firmware can require fresh targets. Never collect credentials or unrelated private data. Raw firmware remains private.

## Next
Validate host planner CI, extend reviewed manifests from actual archived inventory and new firmware requirements, implement runtime manifest selection, exact firmware fingerprint, checksum and mount-safe resumable export with Android API19-compatible testing. Resolve OEM menu package path; include launcher and RightScreenHome evidence. Confirm US K5 new firmware before making a 260903 baseline. Remove legacy CPUL diagnostic exporter only after replacement is verified. Keep one logging toggle default off if needed; no new stable release until signed internal and vehicle validation. Update handoff every commit and mirror private evidence. No NWP/NCPU runtime changes.

## Validation
Host planner tests added; CI pending, not locally executed in this checkpoint. Existing runtime untouched. No package or release.
