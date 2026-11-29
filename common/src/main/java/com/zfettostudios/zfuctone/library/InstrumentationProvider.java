package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.classloader.IsolatedClassLoader;
import com.zfettostudios.zfuctone.exception.LibraryLoadException;
import com.zfettostudios.zfuctone.exception.ReflectionException;
import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;

import java.lang.instrument.Instrumentation;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.stream.Stream;

/**
 * Obtains an {@link Instrumentation} instance by attaching ByteBuddy's agent. The agent is downloaded on first use and
 * loaded into an isolated class loader, so it is never bundled into the plugin and never shadows the server's classes.
 */
final class InstrumentationProvider {
    private static final String AGENT_CLASS = "net.bytebuddy.agent.ByteBuddyAgent";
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

    synchronized Instrumentation instrumentation() {
        if (instrumentation == null) {
            instrumentation = attach(agentJar());
        }

        return instrumentation;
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
