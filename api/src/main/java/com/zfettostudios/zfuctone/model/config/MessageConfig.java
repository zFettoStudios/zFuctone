package com.zfettostudios.zfuctone.model.config;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.config.FilePath;
import com.zfettostudios.zfuctone.model.config.setting.EnableSetting;
import com.zfettostudios.zfuctone.model.config.setting.SoundSetting;
import com.zfettostudios.zfuctone.model.value.Range;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.DestinationImpl;

@Getter
@Setter
@Accessors(fluent = true)
@FilePath(path = "message")
public class MessageConfig implements EnableSetting {
    private Boolean enable = true;
    private final Format format = new Format();
    private final Join join = new Join();
    private final Quit quit = new Quit();

    @Getter
    @Setter
    public static class Format implements EnableSetting {
        private Boolean enable = true;
        private Boolean convertLegacyColor = true;
    }

    @Getter
    @Setter
    public static class Join implements EnableSetting {
        private Boolean enable = true;
        private Destination destination = new DestinationImpl();
        private Range range = new Range();
        private final SoundSetting sound = new SoundSetting();
    }

    @Getter
    @Setter
    public static class Quit implements EnableSetting {
        private Boolean enable = true;
        private Destination destination = new DestinationImpl();
        private Range range = new Range();
        private final SoundSetting sound = new SoundSetting();
    }
}
