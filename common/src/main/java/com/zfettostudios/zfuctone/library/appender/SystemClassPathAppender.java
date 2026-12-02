package com.zfettostudios.zfuctone.library.appender;

import com.zfettostudios.zfuctone.exception.LibraryLoadException;
import com.zfettostudios.zfuctone.library.InstrumentationProvider;

import java.io.IOException;
import java.lang.instrument.Instrumentation;
import java.nio.file.Path;
import java.util.jar.JarFile;

public final class SystemClassPathAppender implements ClassPathAppender {
    private final InstrumentationProvider instrumentation;

    public SystemClassPathAppender(InstrumentationProvider instrumentation) {
        this.instrumentation = instrumentation;
    }

    @Override
    public void append(Path file) {
        Instrumentation agent = instrumentation.instrumentation();

        try {
            agent.appendToSystemClassLoaderSearch(new JarFile(file.toFile()));
        } catch (IOException e) {
            throw new LibraryLoadException("Could not append " + file + " to the system class path", e);
        }
    }
}
