package com.zfettostudios.zfuctone.util;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.annotation.config.FilePath;
import com.zfettostudios.zfuctone.annotation.config.LocaleName;
import com.zfettostudios.zfuctone.exception.AnnotationNotFoundException;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.jspecify.annotations.NonNull;
import lombok.experimental.UtilityClass;

@UtilityClass
public class StringUtil {
    private final LazyInstance<ReflectionResolver> reflectionResolver = LazyInstance.build(ReflectionResolver.class,
        ZFuctone::reflectionResolver);

    public @NonNull String format(@NonNull String format, @NonNull Object... arguments) {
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

    public @NonNull String getLocaleName(Class<?> type) {
        String locale;

        try {
            locale = reflectionResolver.get().getAnnotation(LocaleName.class, type).value();
        } catch (AnnotationNotFoundException _) {
            try {
                locale = reflectionResolver.get().getAnnotation(FilePath.class, type).path();
            } catch (AnnotationNotFoundException _) {
                throw new AnnotationNotFoundException(type, LocaleName.class);
            }
        }

        return locale;
    }
}
