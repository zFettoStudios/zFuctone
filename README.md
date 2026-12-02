# zFuctone

**A powerful cross-platform core for easily creating your own Minecraft extensions.**

[![License: MIT](https://shields.io)](LICENSE)
[![Java](https://shields.io)](https://adoptium.net)
[![Version](https://shields.io)](https://github.com)

`zFuctone` provides a unified, asynchronous, and platform-agnostic API that allows developers to write modular extensions once and run them across backend servers and proxies without platform-specific boilerplate.

---

## Supported Platforms

| Platform | Module | Status |
| :--- | :--- | :--- |
| **Bukkit / Spigot** | `:minecraft-bukkit` | Supported |
| **Paper** | `:minecraft-paper` | Supported |
| **Folia** | `:minecraft-folia` | Supported |
| **Velocity** | `:minecraft-velocity` | Supported |
| **BungeeCord** | `:minecraft-bungeecord` | Supported |
| **zFuctone Core** | `:minecraft-core` | In Development |
| **Sponge / Fabric / NeoForge / Forge** | — | Planned |

---

## Key Features

* **Unified Cross-Platform API:** Write commands, event listeners, permissions, placeholders, and scheduled tasks once using platform-independent abstractions (`PlatformPlayer`, `CommandRegistry`, `TaskScheduler`).
* **Modular Lifecycle (`SimpleModule` & `ExtendedModule`):** Structured module registration, enabling, disabling, and hot-reloading via `ModuleController`.
* **Cached & Reactive Core References (`LazyInstance`):** Lightweight versioned lazy wrappers with built-in instance caching that automatically refresh references if the core instance is reloaded or replaced via `ZFuctoneProvider`.
* **Asynchronous YAML Configuration (`FileFacade`):** Declarative configuration mapping powered by Jackson 3 and `@FilePath`.
* **Modern Command Framework:** Built-in integration with [Incendo Cloud](https://github.com) and Brigadier suggestions.
* **Rich Formatting & Packet Support:** Powered by [Kyori Adventure](https://github.com) (MiniMessage) and [PacketEventsModern](https://github.com).
* **Built-in Integrations:** Out-of-the-box support for **PlaceholderAPI**, **MiniPlaceholders**, **LuckPerms**, **ViaVersion**, **Geyser**, **Floodgate**, and **FlectonePulse**.

---

## Project Structure

```text
zFuctone/
├── api/                  # Public API interfaces, annotations, events, and utilities
├── common/               # Shared core implementation, registries, and services
├── minecraft-bukkit/     # Bukkit / Spigot platform adapter
├── minecraft-paper/      # Paper platform adapter
├── minecraft-folia/      # Folia regionized scheduler & platform adapter
├── minecraft-velocity/   # Velocity proxy adapter
├── minecraft-bungeecord/ # BungeeCord proxy adapter
└── minecraft-core/       # Standalone core module (in development)
```

---

## Building from Source

### Requirements
* **Java 21** or higher
* **Git**

### Compile
```bash
git clone https://github.com
cd zFuctone
./gradlew build
```

Compiled JAR files for each platform will be generated in `build/compiled/`.

---

## Quick Start for Addon Developers

### 1. Declarative Configuration (`@FilePath`)
```java
package com.example.myaddon.config;

import com.zfettostudios.zfuctone.annotation.config.FilePath;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@FilePath(path = "addons/myaddon/config.yml")
public class AddonConfig {
    private boolean enabled = true;
    private String welcomeMessage = "<green>Welcome to the server, <yellow>%player%</yellow>!";
}
```

### 2. Creating a Module (`ExtendedModule`)
```java
package com.example.myaddon;

import com.example.myaddon.config.AddonConfig;
import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.dispatcher.GetMessage;
import com.zfettostudios.zfuctone.dispatcher.MessageDispatcher;
import com.zfettostudios.zfuctone.file.FileFacade;
import com.zfettostudios.zfuctone.logging.ZLogger;
import com.zfettostudios.zfuctone.model.config.setting.EnableSetting;
import com.zfettostudios.zfuctone.model.config.setting.PermissionSetting;
import com.zfettostudios.zfuctone.model.constant.minecraft.world.PermissionType;
import com.zfettostudios.zfuctone.module.ExtendedModule;
import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.scheduler.TaskScheduler;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.jspecify.annotations.NonNull;

public class ExampleModule extends ExtendedModule<ExampleModule> {

    private final LazyInstance<ZLogger> logger = LazyInstance.builder(ZLogger.class).get(ZFuctone::logger).build();
    private final LazyInstance<FileFacade> fileFacade = LazyInstance.builder(FileFacade.class).get(ZFuctone::fileFacade).build();
    private final LazyInstance<TaskScheduler> scheduler = LazyInstance.builder(TaskScheduler.class).get(ZFuctone::taskScheduler).build();
    private final LazyInstance<MessageDispatcher> dispatcher = LazyInstance.builder(MessageDispatcher.class).get(ZFuctone::messageDispatcher).build();

    private AddonConfig config = new AddonConfig();

    @Override
    public @NonNull ExampleModule get() {
        return this;
    }

    @Override
    public @NonNull Class<? extends Module<ExampleModule>> moduleClass() {
        return ExampleModule.class;
    }

    @Override
    public @NonNull EnableSetting config() {
        return () -> config.isEnabled();
    }

    @Override
    public @NonNull PermissionSetting permission() {
        return new PermissionSetting("myaddon.use", PermissionType.TRUE);
    }

    @Override
    protected void onEnable() {
        FileFacade files = fileFacade.get();
        this.config = scheduler.get().await(
                files.writer().saveAsync(config).thenCompose(files.loader()::loadAsync),
                config,
                "Loading ExampleModule config"
        );
        logger.get().info("ExampleModule enabled!");
    }

    @Override
    protected void registerCommands() {
        commandRegistry.get().register(ExampleModule.class, manager ->
                manager.commandBuilder("myaddon")
                        .literal("ping")
                        .permission("myaddon.use")
                        .handler(ctx -> {
                            PlatformPlayer sender = ctx.sender();
                            dispatcher.get().dispatch(
                                    sender,
                                    GetMessage.ofPlayer(p -> "<green>Your ping: <yellow>" + p.getPing() + " ms"),
                                    sender
                            );
                        })
        );
    }

    @Override
    protected void unregisterCommands() {
        commandRegistry.get().unregisterAll(ExampleModule.class);
    }
}
```

### 3. Registering Your Module
```java
LazyInstance<ModuleController> controller = LazyInstance.builder(ModuleController.class)
        .get(ZFuctone::moduleController)
        .build();

if (ZFuctoneProvider.isReady()) {
    ExampleModule module = new ExampleModule();
    controller.get().register(ExampleModule.class, module);
    module.enable();
}
```

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
