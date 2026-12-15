package com.zfettostudios.zfuctone.model.config.localization;

import com.zfettostudios.zfuctone.annotation.config.FilePath;
import com.zfettostudios.zfuctone.model.constant.path.DirectoryType;

@FilePath(path = "en_us", directory = DirectoryType.LOCALIZATIONS)
public class EnUsLocalization extends Localization {
    public EnUsLocalization() {
        super();
    }
}
