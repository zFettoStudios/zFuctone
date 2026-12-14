package com.zfettostudios.zfuctone.resolver;

import com.zfettostudios.zfuctone.exception.AnnotationNotFoundException;
import com.zfettostudios.zfuctone.exception.ReflectionException;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ReflectionResolverImpl implements ReflectionResolver {
    @Override
    public boolean hasClass(@NonNull String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException _) {
            return false;
        }
    }

    @Override
    public @NonNull Class<?> loadClass(@NonNull String className, @NonNull ClassLoader classLoader) {
        try {
            return Class.forName(className, false, classLoader);
        } catch (ClassNotFoundException e) {
            throw new ReflectionException("Class " + className + " was not found", e);
        }
    }

    @Override
    public @NonNull Method getMethod(@NonNull Class<?> owner, @NonNull String name, @NonNull Class<?>... parameterTypes) {
        try {
            return owner.getMethod(name, parameterTypes);
        } catch (NoSuchMethodException e) {
            throw new ReflectionException("Public method " + describe(owner, name, parameterTypes) + " was not found", e);
        }
    }

    @Override
    public @NonNull Method getDeclaredMethod(@NonNull Class<?> owner, @NonNull String name, @NonNull Class<?>... parameterTypes) {
        try {
            return owner.getDeclaredMethod(name, parameterTypes);
        } catch (NoSuchMethodException e) {
            throw new ReflectionException("Method " + describe(owner, name, parameterTypes) + " was not found", e);
        }
    }

    @Override
    public @NonNull Method makeAccessible(@NonNull Method method) {
        try {
            method.setAccessible(true);
            return method;
        } catch (RuntimeException e) {
            throw new ReflectionException("Cannot make " + method + " accessible", e);
        }
    }

    @Override
    public boolean isPackageOpen(@NonNull Class<?> owner, @NonNull Class<?> accessor) {
        return owner.getModule().isOpen(owner.getPackageName(), accessor.getModule());
    }

    @Override
    public @Nullable Object invoke(@NonNull Method method, @Nullable Object target, @NonNull Object... arguments) {
        try {
            return method.invoke(target, arguments);
        } catch (IllegalAccessException e) {
            throw new ReflectionException("Cannot invoke " + method, e);
        } catch (InvocationTargetException e) {
            throw new ReflectionException("Invocation of " + method + " failed", e.getCause());
        }
    }

    @Override
    public <T extends Annotation> @NonNull T getAnnotation(@NonNull Class<T> annotationClass, @NonNull Class<?> target) {
        T annotation = target.getAnnotation(annotationClass);
        if (annotation == null) throw new AnnotationNotFoundException(target, annotationClass);

        return annotation;
    }

    @Override
    public <T extends Annotation> @NonNull T getAnnotation(@NonNull Class<T> annotationClass, @NonNull Object target) {
        T annotation = target.getClass().getAnnotation(annotationClass);
        if (annotation == null) throw new AnnotationNotFoundException(target.getClass(), annotationClass);

        return annotation;
    }

    private static String describe(Class<?> owner, String name, Class<?>... parameterTypes) {
        StringBuilder signature = new StringBuilder(owner.getName()).append('#').append(name).append('(');
        for (int i = 0; i < parameterTypes.length; i++) {
            if (i > 0) signature.append(", ");
            signature.append(parameterTypes[i].getName());
        }
        return signature.append(')').toString();
    }
}
