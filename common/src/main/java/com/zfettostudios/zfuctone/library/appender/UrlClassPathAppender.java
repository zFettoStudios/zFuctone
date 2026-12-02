package com.zfettostudios.zfuctone.library.appender;

import com.zfettostudios.zfuctone.exception.LibraryLoadException;
import com.zfettostudios.zfuctone.library.InstrumentationProvider;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;

import java.io.IOException;
import java.lang.instrument.Instrumentation;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

/**
 * Adds jars to a URLClassLoader. The ways are tried from the least invasive to the most invasive one:
 * <ol>
 *     <li>the public method of Paper's plugin class loader;</li>
 *     <li>plain reflection, when the JVM was started with {@code --add-opens java.base/java.net=ALL-UNNAMED};</li>
 *     <li>a trusted method handle obtained without any JVM argument;</li>
 *     <li>the ByteBuddy agent (needs a JVM that allows dynamic agent loading).</li>
 * </ol>
 */
public final class UrlClassPathAppender implements ClassPathAppender {
    private static final String NO_WAY_MESSAGE = "Could not add libraries to the class path. Add "
        + "--add-opens java.base/java.net=ALL-UNNAMED to the JVM arguments (before -jar in your start script)";

    private final URLClassLoader classLoader;
    private final Method addUrl;
    private final InstrumentationProvider instrumentation;
    private final ReflectionResolver reflection;
    private boolean accessible;
    private RuntimeException accessFailure;
    private MethodHandle trustedAddUrl;
    private boolean trustedFailed;

    public UrlClassPathAppender(URLClassLoader classLoader, InstrumentationProvider instrumentation, ReflectionResolver reflection) {
        this.classLoader = classLoader;
        this.instrumentation = instrumentation;
        this.reflection = reflection;
        this.addUrl = reflection.getDeclaredMethod(URLClassLoader.class, "addURL", URL.class);
    }

    @Override
    public synchronized void append(Path file) {
        URL url;
        try {
            url = file.toUri().toURL();
        } catch (IOException e) {
            throw new LibraryLoadException("Could not convert " + file + " to a URL", e);
        }

        if (appendViaPaper(url)) return;
        if (!reflection.isPackageOpen(URLClassLoader.class, getClass()) && appendViaTrustedHandle(url)) return;

        ensureAccessible();
        reflection.invoke(addUrl, classLoader, url);
    }

    // Paper's plugin class loader has its own public method, so no agent or --add-opens is needed
    private boolean appendViaPaper(URL url) {
        try {
            Class<?> type = Class.forName("io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader");
            if (!type.isInstance(classLoader)) return false;

            type.getMethod("addToClasspath", URL.class).invoke(classLoader, url);
            return true;
        } catch (ReflectiveOperationException | RuntimeException _) {
            return false;
        }
    }

    // Works on many JVMs without any argument; newer JVMs may block it, then the next way is used
    private boolean appendViaTrustedHandle(URL url) {
        if (trustedFailed) return false;

        try {
            if (trustedAddUrl == null) trustedAddUrl = trustedAddUrlHandle();
            trustedAddUrl.invoke(classLoader, url);
            return true;
        } catch (Throwable _) {
            trustedFailed = true;
            return false;
        }
    }

    private MethodHandle trustedAddUrlHandle() throws ReflectiveOperationException {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);

        Field implLookup = MethodHandles.Lookup.class.getDeclaredField("IMPL_LOOKUP");
        Object base = unsafeClass.getMethod("staticFieldBase", Field.class).invoke(unsafe, implLookup);
        long offset = (long) unsafeClass.getMethod("staticFieldOffset", Field.class).invoke(unsafe, implLookup);
        MethodHandles.Lookup lookup = (MethodHandles.Lookup) unsafeClass.getMethod("getObject", Object.class, long.class)
            .invoke(unsafe, base, offset);

        return lookup.findVirtual(URLClassLoader.class, "addURL", MethodType.methodType(void.class, URL.class));
    }

    private void ensureAccessible() {
        if (accessible) return;
        if (accessFailure != null) throw accessFailure; // do not start the agent again for every library

        try {
            makeAccessible();
        } catch (RuntimeException e) {
            accessFailure = new LibraryLoadException(NO_WAY_MESSAGE, e);
            throw accessFailure;
        }
    }

    private void makeAccessible() {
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
