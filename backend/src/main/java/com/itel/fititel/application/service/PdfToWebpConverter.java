package com.itel.fititel.application.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Converts a PDF into one WebP image per page by shelling out to native tools:
 * {@code pdftoppm} (poppler) renders each page to PNG, then {@code cwebp}
 * (libwebp) encodes it to WebP. Keeping the heavy image work in mature native
 * binaries avoids a fragile in-JVM WebP encoder; the binaries ship in the
 * runtime Docker image (poppler-utils + webp).
 */
@Service
public class PdfToWebpConverter {

    private final String pdftoppmPath;
    private final String cwebpPath;
    private final int quality;
    private final int dpi;

    public PdfToWebpConverter(
            @Value("${flipbook.pdftoppm-path:pdftoppm}") String pdftoppmPath,
            @Value("${flipbook.cwebp-path:cwebp}") String cwebpPath,
            @Value("${flipbook.webp-quality:80}") int quality,
            @Value("${flipbook.render-dpi:150}") int dpi) {
        this.pdftoppmPath = pdftoppmPath;
        this.cwebpPath = cwebpPath;
        this.quality = quality;
        this.dpi = dpi;
    }

    /**
     * Renders every page of {@code pdf} to WebP. Returns the images in page
     * order (index 0 = page 1).
     *
     * @throws IOException if a tool is missing or exits abnormally
     */
    public List<byte[]> toWebpPages(File pdf) throws IOException {
        Path workDir = Files.createTempDirectory("flipbook-");
        try {
            // pdftoppm writes <prefix>-<n>.png, zero-padded to a fixed width per
            // run, so lexical filename order equals page order.
            Path prefix = workDir.resolve("page");
            run(pdftoppmPath, "-png", "-r", String.valueOf(dpi),
                    pdf.getAbsolutePath(), prefix.toString());

            List<Path> pngs = listPngsInOrder(workDir);
            if (pngs.isEmpty()) {
                throw new IOException("pdftoppm produced no pages for " + pdf.getName());
            }

            List<byte[]> pages = new ArrayList<>(pngs.size());
            for (Path png : pngs) {
                Path webp = workDir.resolve(
                        png.getFileName().toString().replaceFirst("\\.png$", ".webp"));
                run(cwebpPath, "-quiet", "-q", String.valueOf(quality),
                        png.toString(), "-o", webp.toString());
                pages.add(Files.readAllBytes(webp));
            }
            return pages;
        } finally {
            deleteRecursively(workDir);
        }
    }

    private List<Path> listPngsInOrder(Path dir) throws IOException {
        try (Stream<Path> entries = Files.list(dir)) {
            return entries
                    .filter(p -> p.getFileName().toString().endsWith(".png"))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .toList();
        }
    }

    private void run(String... command) throws IOException {
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        String output;
        try (InputStream in = process.getInputStream()) {
            output = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        int exit;
        try {
            exit = process.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
            throw new IOException("Interrupted while running " + command[0], e);
        }
        if (exit != 0) {
            throw new IOException("%s exited with code %d: %s"
                    .formatted(command[0], exit, output.strip()));
        }
    }

    private void deleteRecursively(Path dir) {
        try (Stream<Path> entries = Files.walk(dir)) {
            entries.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    // best-effort cleanup of a temp working directory
                }
            });
        } catch (IOException ignored) {
            // best-effort cleanup
        }
    }
}
