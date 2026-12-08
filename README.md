# Curios API — Fabric port

This is a **Fabric port** of [Curios API](https://github.com/TheIllusiveC4/Curios),
based on Curios **17.0.2+26.3** (NeoForge 26.3.0.97), modified for
Minecraft **26.3** + Fabric Loader + Fabric API.

- Upstream author and copyright: **C4 / TheIllusiveC4** (2018-2024)
- Original project: https://github.com/TheIllusiveC4/Curios
- License: **LGPL-3.0-or-later** (see `LICENSE`, `COPYING`, `COPYING.LESSER`)
- This port keeps the `curios` mod id and the `top.theillusivec4.curios` package
  names so that third-party Fabric mods can use the public API surface.

Changes from upstream are limited to replacing NeoForge-specific facilities
(capabilities, attachments, event bus, payload registration, config system and
client render hooks) with their Fabric API equivalents. See `CHANGELOG.md`.
