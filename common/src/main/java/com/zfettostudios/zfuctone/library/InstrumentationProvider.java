package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.Util;
import com.alessiodp.libby.classloader.IsolatedClassLoader;
import com.zfettostudios.zfuctone.exception.LibraryLoadException;
import com.zfettostudios.zfuctone.exception.ReflectionException;
import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;

import java.lang.instrument.Instrumentation;
import java.lang.reflect.Method;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.stream.Stream;

public final class InstrumentationProvider {
    private static final String AGENT_CLASS = Util.replaceWithDots("net{}bytebuddy{}agent{}ByteBuddyAgent");
    private static final Library AGENT = Library.builder()
        .groupId("net{}bytebuddy")
        .artifactId("byte-buddy-agent")
        .version(BuildConstant.BYTEBUDDY_VERSION)
        .repository(BuildConstant.MAVEN_REPOSITORY)
        .fallbackRepository(BuildConstant.MAVEN_2_REPOSITORY)
        .checksumFromBase64("TXL0kbJy9GHZR2AYqtoBn6Nm3bB6b+7Ok0C7W1q2S90=")
        .build();

    private final Path saveDirectory;
    private final LibraryDownloader downloader;
    private final ReflectionResolver reflection;
    private Instrumentation instrumentation;

    InstrumentationProvider(Path saveDirectory, LibraryDownloader downloader, ReflectionResolver reflection) {
        this.saveDirectory = saveDirectory;
        this.downloader = downloader;
        this.reflection = reflection;
    }

    public synchronized Instrumentation instrumentation() {
        if (instrumentation == null) {
            instrumentation = attach(asciiSafe(agentJar()));
        }

        return instrumentation;
    }

    // The external attach process cannot open jars from paths with non-ASCII characters on Windows,
    // so such a jar is copied to a temporary file with an ASCII-only name.
    private static Path asciiSafe(Path jar) {
        if (StandardCharsets.US_ASCII.newEncoder().canEncode(jar.toAbsolutePath().toString())) return jar;

        try {
            Path copy = Files.createTempFile("zfuctone-agent-", ".jar");
            copy.toFile().deleteOnExit();
            Files.copy(jar, copy, StandardCopyOption.REPLACE_EXISTING);
            return StandardCharsets.US_ASCII.newEncoder().canEncode(copy.toAbsolutePath().toString()) ? copy : jar;
        } catch (IOException e) {
            return jar;
        }
    }

    Path jarPath() {
        return saveDirectory.resolve(AGENT.getPath()).normalize();
    }

    private Path agentJar() {
        Path jar = saveDirectory.resolve(AGENT.getPath()).normalize();
        if (Files.isRegularFile(jar)) return jar;

        Collection<String> urls = Stream.of(AGENT.getRepositories(), AGENT.getFallbackRepositories())
            .flatMap(Collection::stream)
            .map(repository -> repository + AGENT.getPath())
            .toList();

        return downloader.download(AGENT, urls, jar);
    }

    private Instrumentation attach(Path agentJar) {
        // lets the JVM attach to itself in-process, without starting an external process
        System.setProperty("jdk.attach.allowAttachSelf", "true");

        IsolatedClassLoader loader = new IsolatedClassLoader();
        loader.addPath(agentJar);

        try {
            Class<?> agentClass = reflection.loadClass(AGENT_CLASS, loader);
            Method install = reflection.getMethod(agentClass, "install");
            return (Instrumentation) reflection.invoke(install, null);
        } catch (ReflectionException e) {
            throw new LibraryLoadException("Could not attach the ByteBuddy agent. Add -XX:+EnableDynamicAgentLoading "
                + "or --add-opens java.base/java.net=ALL-UNNAMED to the JVM arguments", e);
        }
    }
}
