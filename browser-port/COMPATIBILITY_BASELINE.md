# Browser-port compatibility baseline

## Scope and safety

This work is being done on the `browser-port` branch. The existing `master`
branch is the source of truth and is not modified. No gameplay or content code
is changed by this baseline commit.

The target is the exact source currently in this repository. A browser runtime
must be added around this source; replacing the game with a prebuilt web build
or copying an older Mindustry source tree is not acceptable.

## Target source

- Mindustry repository: `sheffafflack/Mindustry`
- Target branch: `master`
- Target commit at the start of this work: `19a0f40d44514f4802a8b79770456e7e32e34da0`
- Mindustry Java source level: Java 17
- Arc dependency pin in `gradle.properties`: `7445105cd2`
- Current Gradle modules include `core`, `desktop`, `server`, `ios`,
  `annotations`, `tools`, and `tests`; no browser module exists.

## Existing browser-port research

A public TeaVM browser port exists at
https://github.com/Drmedkit/mindustry-web-public. Its implementation is useful
as a technical reference, but it is **not a drop-in port of this repository's
current revision**.

Its dependency manifest pins Mindustry commit
`439799ce8ff1480d1d169c5ba7ff3def422999de` (2026-07-09) and Arc commit
`6a97615f6fd9f8e9af573d810fe8591ad483224c`. The current target Mindustry
commit is 704 commits ahead of that Mindustry base (300 changed files in the
GitHub compare result). The Arc version pinned by this repository,
`7445105cd2683daf5b9ac7033ebb07265d3e814d`, is 77 commits ahead of the
browser port's Arc base (58 changed files).

Therefore, importing the old port's modified Mindustry or Arc source wholesale
would violate the exact-source requirement and risks losing newer fixes,
features, and API changes. Its architecture and narrowly selected browser
adapters may be studied and forward-ported only after compatibility checks.

## Architecture direction

- Keep the existing Mindustry simulation, content, and game rules.
- Add browser-specific code in isolated modules and platform adapters.
- Treat Arc as a separately versioned dependency; do not assume libGDX or an
  older Arc backend is binary/source compatible.
- Use TeaVM only after a compile probe against the exact Arc/Mindustry pins.
- Keep desktop/server compilation as a regression gate.
- Do not enable GitHub Pages deployment until the browser build emits a real
  playable distribution and browser smoke tests pass.

## First verification gate

`.github/workflows/browser-port-check.yml` compiles the existing desktop and
server Java source on pushes to this branch. This is a regression check only;
it does not claim that a browser build exists or works yet.

## References

- Mindustry browser-port reference: https://github.com/Drmedkit/mindustry-web-public
- Its pinned dependency manifest:
  https://github.com/Drmedkit/mindustry-web-public/blob/main/DEPENDENCIES.md
- TeaVM browser compiler: https://github.com/konsoletyper/teavm
