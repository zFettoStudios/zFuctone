package com.zfettostudios.zfuctone.util;

import org.jspecify.annotations.NonNull;
import lombok.experimental.UtilityClass;

@UtilityClass
public class StringUtil {
    public String format(@NonNull String format, @NonNull Object... arguments) {
        if (arguments == null || arguments.length == 0) return format;

        StringBuilder sb = new StringBuilder(format.length() + arguments.length * 16);
        int argIndex = 0;
        int searchFrom = 0;

        while (argIndex < arguments.length) {
            int placeholderIndex = format.indexOf("{}", searchFrom);
            if (placeholderIndex == -1) break;

            sb.append(format, searchFrom, placeholderIndex);
            sb.append(arguments[argIndex++]);
            searchFrom = placeholderIndex + 2;
        }

        sb.append(format, searchFrom, format.length());
        return sb.toString();
    }
}
