package com.zfettostudios.zfuctone.platform.cloud.parser;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import io.leangen.geantyref.TypeToken;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;

public interface WorldParser extends ParserDescriptor<PlatformPlayer, Object> {
    static @NonNull WorldParser worldParser() {
        return new WorldParser() {
            @Override
            public @org.checkerframework.checker.nullness.qual.NonNull ArgumentParser<PlatformPlayer, Object> parser() {
                return null;
            }

            @Override
            public @org.checkerframework.checker.nullness.qual.NonNull TypeToken<Object> valueType() {
                return null;
            }
        };
    }
}
