package com.zfettostudios.zfuctone.library;

import com.zfettostudios.zfuctone.exception.LibraryLoadException;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;

import java.io.IOException;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

public  class UrlClassPathAppender implements ClassPathAppender {
    private final URLClassLoader classLoader;
    private final Method addUrl;
    private final InstrumentationProvider instrumentation;
    private final ReflectionResolver reflection;
    private boolean accessible;

    public  UrlClassPathAppender(URLClassLoader classLoader, InstrumentationProvider instrumentation, ReflectionResolver reflection) {
        this.classLoader = classLoader;
        this.instrumentation = instrumentation;
        this.reflection = reflection;
        this.addUrl = reflection.getDeclaredMethod(URLClassLoader.class, "addURL", URL.class);
    }

    @Override
    public void append(Path file) {
        ensureAccessible();

        try {
            reflection.invoke(addUrl, classLoader, file.toUri().toURL());
        } catch (IOException e) {
            throw new LibraryLoadException("Could not convert " + file + " to a URL", e);
        }
    }

    private void ensureAccessible() {
        if (accessible) return;

        if (!reflection.isPackageOpen(URLClassLoader.class, getClass())) {
            Instrumentation agent = instrumentation.instrumentation();
            Module accessor = getClass().getModule();
            agent.redefineModule(
                URLClassLoader.class.getModule(),
                Set.of(),
                Map.of(),
                Map.of(URLClassLoader.class.getPackageName(), Set.of(accessor)),
                Set.of(),
                Map.of()
            );
        }

        reflection.makeAccessible(addUrl);
        accessible = true;
    }
}
