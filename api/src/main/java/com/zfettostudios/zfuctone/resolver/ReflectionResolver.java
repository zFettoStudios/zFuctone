package com.zfettostudios.zfuctone.resolver;

import com.zfettostudios.zfuctone.exception.AnnotationNotFoundException;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

public interface ReflectionResolver {
    boolean hasClass(@NonNull String className);

    @NonNull Class<?> loadClass(@NonNull String className, @NonNull ClassLoader classLoader);

    @NonNull Method getMethod(@NonNull Class<?> owner, @NonNull String name, @NonNull Class<?>... parameterTypes);

    @NonNull Method getDeclaredMethod(@NonNull Class<?> owner, @NonNull String name, @NonNull Class<?>... parameterTypes);

    @NonNull Method makeAccessible(@NonNull Method method);

    boolean isPackageOpen(@NonNull Class<?> owner, @NonNull Class<?> accessor);

    @Nullable Object invoke(@NonNull Method method, @Nullable Object target, @NonNull Object... arguments);

    @NonNull <T extends Annotation> T getAnnotation(@NonNull Class<T> annotationClass, @NonNull Class<?> target)
        throws AnnotationNotFoundException;

    @NonNull <T extends Annotation> T getAnnotation(@NonNull Class<T> annotationClass, @NonNull Object target)
        throws AnnotationNotFoundException;
}
