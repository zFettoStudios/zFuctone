# zFuctone

[![Publish](https://github.com/zFettoStudios/zFuctone/actions/workflows/publish.yml/badge.svg)](https://github.com/zFettoStudios/zFuctone/actions/workflows/publish.yml)
[![Pull Request Build](https://github.com/zFettoStudios/zFuctone/actions/workflows/pull-request.yml/badge.svg)](https://github.com/zFettoStudios/zFuctone/actions/workflows/pull-request.yml)
[![Latest Release](https://img.shields.io/github/v/release/zFettoStudios/zFuctone)](https://github.com/zFettoStudios/zFuctone/releases)

**A powerful cross-platform core for easily creating your own Minecraft extensions.**

`zFuctone` provides a unified, asynchronous, and platform-agnostic API that allows developers to write modular extensions once and run them across backend servers and proxies without platform-specific boilerplate.

Inspired by the **[FlectonePulse](https://github.com/Flectone/FlectonePulse)** project.

> **Note:** The API design is taking shape, but the implementation is still rough around the edges. Expect breaking changes and rough spots until the `1.0` release.

## Supported Platforms

| Platform | Version |
| :--- | :--- |
| **Bukkit / Spigot / Paper / Purpur / Folia** | `1.8` - `latest` |
| **Velocity** | `latest` |
| **BungeeCord / Waterfall** | `latest` |
| **zFuctone Core** | Planned |
| **Sponge / Fabric / NeoForge / Forge / Hytale** | Planned |

---

## Key Features

* **Unified Cross-Platform API:** Write commands, event listeners, permissions, placeholders, and scheduled tasks once using platform-independent abstractions (`PlatformPlayer`, `CommandRegistry`, `TaskScheduler`).
* **Modular Lifecycle (`SimpleModule` & `ExtendedModule`):** Structured module registration, enabling, disabling, and hot-reloading via `ModuleController`.
* **Cached & Reactive Core References (`LazyInstance`):** Lightweight versioned lazy wrappers with built-in instance caching that automatically refresh references if the core instance is reloaded or replaced via `ZFuctoneProvider`.
* **Asynchronous YAML Configuration (`FileFacade`):** Declarative configuration mapping powered by Jackson 3 and `@FilePath`.

---

## Integrations

- 🛡️ **[LuckPerms](https://github.com/LuckPerms/LuckPerms)** - permissions manager
- 🧩 **[PlaceholderAPI](https://github.com/PlaceholderAPI/PlaceholderAPI) / [MiniPlaceholders](https://github.com/MiniPlaceholders/MiniPlaceholders)** - processes placeholders from other plugins and adds its own
- 🗣️ **[Floodgate](https://github.com/GeyserMC/floodgate) / [Geyser](https://github.com/GeyserMC/Geyser)** - support for Bedrock players
- 💬 **[FlectonePulse](https://github.com/Flectone/FlectonePulse)** - message manager
- 🔀 **[ViaVersion](https://github.com/ViaVersion/ViaVersion) / [ViaRewind](https://github.com/ViaVersion/ViaRewind) / [ViaBackwards](https://github.com/ViaVersion/ViaBackwards)** - multi-version support

---

## Built on these projects

- 📦 **[Jackson](https://github.com/FasterXML/jackson)** - data serialization
- 🧙 **[PacketEvents](https://github.com/Flectone/PacketEventsModern)** – packet-level event handling
- 🎨 **[Adventure](https://github.com/KyoriPowered/adventure)** – text component formatting
- ⌨️ **[Cloud](https://github.com/Incendo/cloud)** – commands with tab completion