
# Signing workflow registration — 2026-11-30

Default branch contains only a fail-closed workflow registration so GitHub Actions can discover the manually dispatched workflow on development branch 1.0. It never reads signing secrets, builds or publishes. Select 1.0 for actual candidate signing; see that branch's SIGNING_HANDOFF.md. Historical runtime and published refs unchanged. No key access. This deliberately limited main-branch change is for workflow discoverability only.
