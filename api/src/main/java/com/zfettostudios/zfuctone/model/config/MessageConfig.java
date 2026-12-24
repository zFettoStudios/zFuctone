package com.zfettostudios.zfuctone.model.config;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.config.FilePath;
import com.zfettostudios.zfuctone.model.config.setting.EnableSetting;
import com.zfettostudios.zfuctone.annotation.NonNull;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@FilePath(path = "message")
public class MessageConfig implements EnableSetting {
    private boolean enable = true;
    private final Format format = new Format();
    private final Player player = new Player();

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    public static class Format implements EnableSetting {
        private boolean enable = true;
        private boolean convertLegacyColor = true;
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    public static class Player implements EnableSetting {
        private boolean enable = true;
        private final Edition edition = new Edition();
        private final Version version = new Version();

        @Getter(onMethod_ = @NonNull)
        @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
        public static class Edition implements EnableSetting {
            private boolean enable = true;
            private String java = "player.edition.java";
            private String bedrock = "player.edition.bedrock";
        }

        @Getter(onMethod_ = @NonNull)
        @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
        public static class Version implements EnableSetting {
            private boolean enable = true;
            private String java = "player.version.java";
            private String bedrock = "player.version.bedrock";
        }
    }
}
