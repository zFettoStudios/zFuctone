package com.zfettostudios.zfuctone.platform.cloud.parser;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.provider.FactoryProvider;
import org.incendo.cloud.parser.ParserDescriptor;

public interface PlayerParser extends ParserDescriptor<PlatformUser, Object> {
    static @NonNull PlayerParser playerParser() {
        return FactoryProvider.generalFactory().buildPlayerParser();
    }
}
