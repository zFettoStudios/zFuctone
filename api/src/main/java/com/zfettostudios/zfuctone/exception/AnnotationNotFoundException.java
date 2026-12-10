package com.zfettostudios.zfuctone.exception;

import com.zfettostudios.zfuctone.util.StringUtil;
import org.jspecify.annotations.NonNull;

import java.lang.annotation.Annotation;

import static java.util.Objects.requireNonNull;

public class AnnotationNotFoundException extends RuntimeException {

    public AnnotationNotFoundException(@NonNull Class<?> target, @NonNull Class<? extends Annotation> annotationClass) {
        super(format(target, annotationClass));
    }

    public AnnotationNotFoundException(@NonNull Class<?> target, @NonNull Class<? extends Annotation> annotationClass,
                                       @NonNull Throwable cause) {
        super(format(target, annotationClass), cause);
    }

    private static @NonNull String format(@NonNull Class<?> target, @NonNull Class<? extends Annotation> annotationClass) {
        return StringUtil.format("Annotation @{} was not found on {}",
            requireNonNull(annotationClass, "annotationClass").getName(),
            requireNonNull(target, "target").getName());
    }
}