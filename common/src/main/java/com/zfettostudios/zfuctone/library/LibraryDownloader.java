package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;
import com.alessiodp.libby.Util;
import com.zfettostudios.zfuctone.exception.LibraryLoadException;
import com.zfettostudios.zfuctone.library.maven.MavenMetadata;
import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;

import static java.lang.System.Logger.Level.DEBUG;
import static java.lang.System.Logger.Level.WARNING;

final class LibraryDownloader {
    private static final String USER_AGENT = BuildConstant.PROJECT_NAME + '/' + BuildConstant.PROJECT_VERSION;
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration REQUEST_TIMEOUT = Duration.ofMinutes(1);
    private static final Duration SNAPSHOT_CACHE_TTL = Duration.ofMinutes(5);
    private static final int MAX_CONCURRENT_REQUESTS = 6;
    private static final String SNAPSHOT_SUFFIX = "-SNAPSHOT";

    private final HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(CONNECT_TIMEOUT)
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();
    private final Semaphore requestPermits = new Semaphore(MAX_CONCURRENT_REQUESTS);
    private final Map<String, CachedSnapshotVersion> snapshotCache = new ConcurrentHashMap<>();
    private final LibraryLogger logger;

    LibraryDownloader(LibraryLogger logger) {
        this.logger = logger;
    }

    static void moveAtomically(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    static Path temporary(Path destination) {
        return destination.resolveSibling(destination.getFileName() + "." + UUID.randomUUID() + ".tmp");
    }

    void clearCaches() {
        snapshotCache.clear();
    }

    Path download(Library library, Collection<String> urls, Path destination) {
        return tryDownload(library.toString(), urls, destination, library.getChecksum())
            .orElseThrow(() -> new LibraryLoadException("Library " + library + " could not be downloaded from any repository"));
    }

    Optional<Path> tryDownload(String description, Collection<String> urls, Path destination, byte @Nullable [] checksum) {
        for (String url : urls) {
            Path temporary = temporary(destination);
            try {
                Files.createDirectories(destination.getParent());
                if (!transfer(url, temporary)) continue;

                if (checksum != null && !checksumMatches(temporary, checksum)) {
                    logger.log(WARNING, "*** INVALID CHECKSUM *** Library: " + description + ", URL: " + url);
                    continue;
                }

                moveAtomically(temporary, destination);
                logger.log(DEBUG, "Downloaded " + description + " from " + url);
                return Optional.of(destination);
            } catch (IOException e) {
                logger.log(DEBUG, "Could not download " + description + " from " + url, e);
            } finally {
                deleteQuietly(temporary);
            }
        }

        return Optional.empty();
    }

    Optional<byte[]> fetch(String url) {
        try {
            if (url.startsWith("file:")) {
                Path source = Path.of(URI.create(url));
                return Files.isRegularFile(source) ? Optional.of(Files.readAllBytes(source)) : Optional.empty();
            }

            return execute(url, HttpResponse.BodyHandlers.ofByteArray()).map(HttpResponse::body);
        } catch (IOException | IllegalArgumentException e) {
            logger.log(DEBUG, "Could not fetch " + url, e);
            return Optional.empty();
        }
    }

    /**
     * Builds the URL of an artifact file. Snapshot versions are replaced with the timestamped version from the repository.
     */
    Optional<String> resolveFileUrl(String repository, String groupId, String artifactId, String version,
                                    @Nullable String classifier, String extension) {
        String partialPath = Util.craftPartialPath(artifactId, groupId, version);

        String fileVersion = version;
        if (version.endsWith(SNAPSHOT_SUFFIX)) {
            Optional<String> resolved = resolveSnapshotVersion(repository, partialPath, groupId, artifactId, version);
            if (resolved.isEmpty()) return Optional.empty();

            fileVersion = resolved.get();
        }

        String suffix = classifier == null || classifier.isEmpty() ? "" : "-" + classifier;
        return Optional.of(repository + partialPath + artifactId + '-' + fileVersion + suffix + '.' + extension);
    }

    private Optional<String> resolveSnapshotVersion(String repository, String partialPath,
                                                    String groupId, String artifactId, String version) {
        String metadataName = repository.startsWith("file:") ? "maven-metadata-local.xml" : "maven-metadata.xml";
        String metadataUrl = repository + partialPath + metadataName;
        String cacheKey = groupId + ':' + artifactId + ':' + version + '@' + metadataUrl;

        long now = System.nanoTime();
        CachedSnapshotVersion cached = snapshotCache.get(cacheKey);
        if (cached != null && (now - cached.loadedAtNanos()) < SNAPSHOT_CACHE_TTL.toNanos()) {
            return Optional.of(cached.resolvedVersion());
        }

        Optional<String> resolved = fetch(metadataUrl).flatMap(metadata -> snapshotVersion(metadata, version));
        resolved.ifPresent(ver -> snapshotCache.put(cacheKey, new CachedSnapshotVersion(ver, System.nanoTime())));
        return resolved;
    }

    private Optional<String> snapshotVersion(byte[] metadata, String version) {
        try {
            return MavenMetadata.snapshotVersion(metadata, version);
        } catch (IOException e) {
            logger.log(DEBUG, "Invalid maven-metadata.xml for " + version, e);
            return Optional.empty();
        }
    }

    private boolean transfer(String url, Path temporary) throws IOException {
        if (url.startsWith("file:")) {
            Path source = Path.of(URI.create(url));
            if (!Files.isRegularFile(source)) return false;

            Files.copy(source, temporary, StandardCopyOption.REPLACE_EXISTING);
            return true;
        }

        return execute(url, HttpResponse.BodyHandlers.ofFile(temporary)).isPresent();
    }

    private <T> Optional<HttpResponse<T>> execute(String url, HttpResponse.BodyHandler<T> handler) throws IOException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
            .timeout(REQUEST_TIMEOUT)
            .header("User-Agent", USER_AGENT)
            .GET()
            .build();

        HttpResponse<T> response;
        try {
            requestPermits.acquire();
            try {
                response = httpClient.send(request, handler);
            } finally {
                requestPermits.release();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while requesting " + url, e);
        }

        int status = response.statusCode();
        if (status == 200) return Optional.of(response);

        if (status == 404 || status == 410) {
            logger.log(DEBUG, "Not found: " + url);
        } else {
            logger.log(WARNING, "Unexpected HTTP " + status + " from " + url);
        }
        return Optional.empty();
    }

    private static boolean checksumMatches(Path file, byte[] expected) throws IOException {
        MessageDigest digest = sha256();
        try (InputStream in = new DigestInputStream(Files.newInputStream(file), digest)) {
            in.transferTo(OutputStream.nullOutputStream());
        }

        return MessageDigest.isEqual(digest.digest(), expected);
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not supported by this JVM", e);
        }
    }

    private void deleteQuietly(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            logger.log(DEBUG, "Could not delete temporary file " + file, e);
        }
    }

    private record CachedSnapshotVersion(String resolvedVersion, long loadedAtNanos) {
    }
}