# Firmware Dumper 1.2.0 — signing handoff

Branch 1.2, base f423e148, same signing identity and SDK. Sign internal candidate workflow accepts branch 1.2 and checks expected signer UUID and firmware-dumper-1.2.0.zip. Host/package tests and signing results must be checked before installing. The final 1.2.0 candidate removes the obsolete Ultra export; use only the latest branch HEAD's verified signed artifact. No public release or vehicle validation claimed.

---

# Firmware Dumper 1.1.1 — signing handoff

Branch 1.1, base 1.1.0 8b83a7d. Same mod ID, SDK pin and existing author verification. After host and package CI pass, manual signing workflow on branch 1.1 expects firmware-dumper-1.1.1.zip and produces verified internal artifact with SHA256SUMS. No signing or publication performed here. 1.0.1 is superseded; retain existing signed packages. No vehicle data in signing secrets. See HANDOFF.md for collection tests.

---

# Firmware Dumper 1.1.0 — signing handoff
Branch 1.1, base signed 1.0.0 6fc9c7b3950927ca68e459283caac3bf20016095; same author, mod ID and SDK pin. CI host and SDK package tests must pass before signing. Manual workflow on 1.1 verifies existing mod signing secrets and produces firmware-dumper-1.1.0.zip. No vehicle resource belongs in GitHub secrets. No permanent 1.1 signing or publication authorized in this checkpoint. See HANDOFF.md for parked validation. No changes to 1.0 or other repositories.

Historical 1.0 signing handoff:

# Firmware Dumper 1.0.0 — signing handoff

Branch 1.0, repo HMG-IconDump pending owner rename to Firmware-Dumper. Sign exact commit containing this file after CI passes. Prior 282cfb4 host/package passed. New ID firmware-dumper, HMG-API >=1.1.0, SDK final 03e6f251f9abb61b140ee46b4a29876ebd1de541. Legacy ID hmg-k5-firmware-dump conflicts. No APK certificate.

Set Actions secrets MOD_KEY/MOD_KEY_PUB to outer-base64 encoded NCPU key files and variable NCPU_SIGNER_UUID to independently verified public UUID. Run Sign internal candidate on branch 1.0. Output firmware-dumper-SIGNED-INTERNAL-<SHA> with firmware-dumper-1.0.0.zip and SHA256SUMS; verify source and checksum, install using HMG-API Updates. No automatic release. Remove prior collector and apply/restart first, preserve old USB dumps; never install disposable key build or bypass signer validation.

Changelog: read-only reviewed manifest, 61 explicit targets, 37 known hashes, exact engineering package APK/ODEX lookup, product-scoped skips, SHA-256 readback, mount identity guards and retry, new package identity/output folder, opt-in legacy Ultra diagnostic filter recognizes both names. Parked test: stock 260507 product and archive skips, verify inventory hashes host-side, menu path result, USB removal/reconnect and bounded retries, manual trigger, no writes outside USB, uninstall. Later new recognized firmware collection only after actual update confirmed. Some paths may be missing or unreadable. No vehicle validation or production signature yet.


Main is now the publisher branch. The exact 1.2.0 signed source is 53729019ddf5fb0224f900e585f78d8d7df7c3da; run 46805433823 and artifact 15568821497. Main promotion preserves these bytes.
