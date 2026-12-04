# Firmware Dumper 1.0.1 — testing prerelease

Read-only collection of reviewed firmware files, OEM UI resources and fonts with incremental, hash-verified USB export.

**Compatibility:** Kia K5 DL322 USA only, HMG-API >=1.1.0. Vehicle testing is pending. Do not assume compatibility with other models or regions.

- Adds framework-res.apk and reviewed system/vendor font configuration and bounded font discovery.
- Retains full product matching, exact manifest, local SHA-256 and size checks, verified USB readback, mount continuity and bounded retries.
- Output: HMGAPI/FirmwareDumper/capture-*/firmware and inventory.txt.
- Remove conflicting legacy collectors hmg-k5-firmware-dump and hmg-icon-dump using supported package management. Preserve previous USB dumps. Keep proprietary captures private.

## Downloads

- firmware-dumper-1.0.1.zip: permanent-signed HMG-API update and preferred SPARK distribution.
- firmware-dumper-1.0.1-hmgapi-usb.zip: identical signed package under HMGAPI/updates/.
- SHA256SUMS and BUILD-PROVENANCE.txt: verification and build provenance.

This is a testing prerelease, not a vehicle acceptance claim. No NEMESIS package is advertised.
