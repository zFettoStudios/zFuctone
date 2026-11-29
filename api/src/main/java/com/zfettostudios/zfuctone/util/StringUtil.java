package com.zfettostudios.zfuctone.util;

import lombok.experimental.UtilityClass;

import org.slf4j.helpers.MessageFormatter;

@UtilityClass
public class StringUtil {
    public String format(String format, Object... arguments) {
        return MessageFormatter.arrayFormat(format, arguments).getMessage();
    }
}
