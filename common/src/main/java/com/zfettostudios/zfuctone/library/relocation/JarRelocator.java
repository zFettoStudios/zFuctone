package com.zfettostudios.zfuctone.library.relocation;

import com.alessiodp.libby.relocation.Relocation;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.regex.Pattern;

/**
 * Rewrites a jar so that its packages, class references, string constants and resources live under the relocated
 * names. Signatures and {@code module-info} descriptors are dropped because they cannot stay valid after relocation.
 */
public final class JarRelocator {
    private static final String MANIFEST = "META-INF/MANIFEST.MF";
    private static final String SERVICES = "META-INF/services/";
    private static final Pattern SKIPPED_ENTRY = Pattern.compile(
        "META-INF/INDEX\\.LIST"
            + "|META-INF/(?:[^/]+\\.(?:SF|DSA|RSA|EC)|SIG-[^/]+)"
            + "|(?:META-INF/versions/\\d+/)?module-info\\.class"
    );
    private static final Pattern DIGEST_ATTRIBUTE = Pattern.compile(".+-Digest(?:-Manifest)?");

    private JarRelocator() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void relocate(Path input, Path output, Collection<Relocation> relocations) throws IOException {
        RelocationRules rules = new RelocationRules(relocations);
        RelocatingRemapper remapper = new RelocatingRemapper(rules);
        Map<String, Set<String>> services = new LinkedHashMap<>();
        Set<String> written = new HashSet<>();

        try (JarFile jar = new JarFile(input.toFile());
             OutputStream stream = Files.newOutputStream(output);
             JarOutputStream out = createOutput(stream, jar)) {
            written.add(MANIFEST);

            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (entry.isDirectory() || name.equals(MANIFEST) || SKIPPED_ENTRY.matcher(name).matches()) continue;

                try (InputStream in = jar.getInputStream(entry)) {
                    if (name.endsWith(".class")) {
                        writeClass(out, remapper, name, in.readAllBytes(), written);
                    } else if (name.startsWith(SERVICES) && name.length() > SERVICES.length()) {
                        collectService(rules, name, in.readAllBytes(), services);
                    } else {
                        writeEntry(out, rules.relocatePath(name), in.readAllBytes(), written);
                    }
                }
            }

            for (Map.Entry<String, Set<String>> service : services.entrySet()) {
                String content = String.join("\n", service.getValue()) + '\n';
                writeEntry(out, service.getKey(), content.getBytes(StandardCharsets.UTF_8), written);
            }
        }
    }

    private static JarOutputStream createOutput(OutputStream stream, JarFile jar) throws IOException {
        Manifest manifest = jar.getManifest();
        if (manifest == null) return new JarOutputStream(stream);

        Manifest sanitized = new Manifest();
        sanitized.getMainAttributes().putAll(manifest.getMainAttributes());
        for (Map.Entry<String, Attributes> section : manifest.getEntries().entrySet()) {
            Attributes attributes = new Attributes(section.getValue());
            attributes.keySet().removeIf(key -> DIGEST_ATTRIBUTE.matcher(key.toString()).matches());
            sanitized.getEntries().put(section.getKey(), attributes);
        }

        return new JarOutputStream(stream, sanitized);
    }

    private static void writeClass(JarOutputStream out, RelocatingRemapper remapper, String name, byte[] bytes, Set<String> written) throws IOException {
        ClassReader reader;
        try {
            reader = new ClassReader(bytes);
        } catch (IllegalArgumentException e) {
            throw new IOException("Unsupported class file " + name, e);
        }

        ClassWriter writer = new ClassWriter(0);
        reader.accept(new ClassRemapper(writer, remapper), 0);

        String prefix = name.startsWith("META-INF/versions/") ? name.substring(0, name.indexOf('/', "META-INF/versions/".length()) + 1) : "";
        String relocated = remapper.map(reader.getClassName()) + ".class";
        writeEntry(out, prefix + relocated, writer.toByteArray(), written);
    }

    private static void collectService(RelocationRules rules, String name, byte[] bytes, Map<String, Set<String>> services) {
        String service = name.substring(SERVICES.length());
        String relocatedService = rules.relocatePath(service.replace('.', '/')).replace('/', '.');

        Set<String> implementations = services.computeIfAbsent(SERVICES + relocatedService, key -> new LinkedHashSet<>());
        for (String line : new String(bytes, StandardCharsets.UTF_8).split("\\R")) {
            String implementation = line.strip();
            int comment = implementation.indexOf('#');
            if (comment >= 0) implementation = implementation.substring(0, comment).strip();
            if (implementation.isEmpty()) continue;

            implementations.add(rules.relocateInternalName(implementation.replace('.', '/')).map(relocated -> relocated.replace('/', '.')).orElse(implementation));
        }
    }

    private static void writeEntry(JarOutputStream out, String name, byte[] bytes, Set<String> written) throws IOException {
        if (!written.add(name)) return;

        out.putNextEntry(new JarEntry(name));
        out.write(bytes);
        out.closeEntry();
    }
}
