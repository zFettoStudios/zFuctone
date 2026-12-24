package com.zfettostudios.zfuctone.model.config;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.config.FilePath;
import com.zfettostudios.zfuctone.model.config.setting.EnableSetting;
import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@FilePath(path = "integration")
public class IntegrationConfig implements EnableSetting {
    private boolean enable = true;
    private final PlaceholderAPI placeholderapi = new PlaceholderAPI();
    private final MiniPlaceholders miniplaceholders = new MiniPlaceholders();
    private final Floodgate floodgate = new Floodgate();
    private final Geyser geyser = new Geyser();
    private final ViaVersion viaversion = new ViaVersion();
    private final FlectonePulse flectonepulse = new FlectonePulse();
    private final LuckPerms luckperms = new LuckPerms();
    private final SkinsRestorer skinsrestorer = new SkinsRestorer();

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    public static class PlaceholderAPI implements EnableSetting {
        private boolean enable = true;
        private String identifier = BuildConstant.PROJECT_NAME.toLowerCase();
        private boolean processNestedPlaceholders = true;
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    public static class MiniPlaceholders implements EnableSetting {
        private boolean enable = true;
        private String identifier = BuildConstant.PROJECT_NAME.toLowerCase();
    }


    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    public static class Floodgate implements EnableSetting {
        private boolean enable = true;
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    public static class Geyser implements EnableSetting {
        private boolean enable = true;
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    public static class ViaVersion implements EnableSetting {
        private boolean enable = true;
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    public static class SkinsRestorer implements EnableSetting {
        private boolean enable = true;
        private boolean loadMojangSkin = true;
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    public static class LuckPerms implements EnableSetting {
        private boolean enable = true;
        private final List<String> tabGroupOrder = new CopyOnWriteArrayList<>();
        private final List<String> groupOrder = new CopyOnWriteArrayList<>();
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    public static class FlectonePulse implements EnableSetting {
        private boolean enable = true;
        private final Map<String, ModuleSetting> modules = new ConcurrentHashMap<>();

        @Getter(onMethod_ = @NonNull)
        @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
        public static class ModuleSetting {
            private boolean disableFlectonepulseModule = true;
            private boolean disableZfuctoneModule = false;
        }
    }
}
