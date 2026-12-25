# Etude

A clean HUD mod for Minecraft. Named after the practice piece:
short, sharp, repeated inputs, played cleanly.

## Modules

- **Keystrokes** — W/A/S/D, LMB/RMB with CPS, and jump, lit while held.
  Labels and held state follow your actual key bindings.
- **FPS** / **Ping** / **Coordinates** (with facing)
- **Armor** — equipped pieces with remaining durability
- **Effects** — active potion effects with level and remaining time

Every module has its own anchor corner, X/Y offset, and 50-200% scale.
Style (background, opacity, text color, shadow) is shared, Horizon-style
by default: black 47% background, white text, white held key.

## Config

All config is through Cloth Config (required dependency). Open it from
ModMenu (Fabric), the mod list config button (NeoForge), or the
unbound-by-default "Open Etude Config" key binding. A toggle key binding
is also available (unbound by default). Config file: `config/etude.json`.

## Updates

Etude checks `https://etude.i14a.workers.dev/version.json` on startup
(configurable, can be disabled) and posts a clickable chat message when a
newer version is available. Releases are on
[GitHub](https://github.com/i14a-dsc/etude/releases).

## Targets

| Minecraft | Loaders | Java |
| --- | --- | --- |
| 1.21.1 | NeoForge | 21 |
| 1.21.11 | Fabric, NeoForge | 21 |
| 26.3 | Fabric, NeoForge | 25 |
| 26.4.1 | Fabric, NeoForge | 25 |

All targets require Architectury API and Cloth Config for their
Minecraft version; Fabric targets also require Fabric API.

## Building

Shared code lives in `common-src/`; each `versions/<mc>/` directory is an
Architectury multi-loader project whose `common` module compiles the shared
sources plus a small per-version `VersionShim` (rendering/input API changes).

```sh
./build-all.sh        # builds every target into dist/
cd versions/1.21.11 && gradle build   # or one target
```

## Site

`site/` is the Cloudflare Pages site (landing page + `version.json` for
the update checker). The release workflow updates `site/version.json`
when a `v*` tag is pushed; Cloudflare Pages redeploys from the repo.
