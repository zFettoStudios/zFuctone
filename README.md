# zFuctone

**A powerful cross-platform core for easily creating your own Minecraft extensions.**

`zFuctone` provides a unified, asynchronous, and platform-agnostic API that allows developers to write modular extensions once and run them across backend servers and proxies without platform-specific boilerplate.

---

## Supported Platforms

| Platform | Version |
| :--- | :--- |
| **Bukkit / Spigot / Paper / Purpur / Folia** | `1.8` - `latest` |
| **Velocity** | `latest` |
| **BungeeCord / Waterfall** | `latest` |
| **zFuctone Core** | - |
| **Sponge / Fabric / NeoForge / Forge** | - |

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
- 🧙 **[PacketEvents](https://github.com/retrooper/packetevents)** – packet-level event handling
- 🎨 **[Adventure](https://github.com/KyoriPowered/adventure)** – text component formatting
- ⌨️ **[Cloud](https://github.com/Incendo/cloud)** – commands with tab completion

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