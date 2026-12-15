package com.zfettostudios.zfuctone.exception;

import com.zfettostudios.zfuctone.util.Utils;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.lang.annotation.Annotation;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class AnnotationNotFoundException extends RuntimeException {

    public AnnotationNotFoundException(@NonNull Class<?> target, @NonNull Class<? extends Annotation> annotationClass) {
        super(format(target, annotationClass));
    }

    public AnnotationNotFoundException(@NonNull Class<?> target, @NonNull Class<? extends Annotation> annotationClass,
                                       @NonNull Throwable cause) {
        super(format(target, annotationClass), cause);
    }

    private static @NonNull String format(@NonNull Class<?> target, @NonNull Class<? extends Annotation> annotationClass) {
        requireNonNull(annotationClass, "annotationClass");
        requireNonNull(target, "target");

        return Utils.format("Annotation @{} was not found on {}", annotationClass.getName(), target.getName());
    }
}