package org.logger.sink;

import org.logger.core.LogMessage;
import org.logger.core.LogLevel;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.Set;
import java.util.zip.GZIPOutputStream;

public class FileSink implements Sink {
    private final Path logFile;
    private final DateTimeFormatter tsFormat;
    private final Set<LogLevel> levels;
    private final long maxBytes;
    private final int maxBackups;

    // Non-rotating constructor
    public FileSink(String filePath,
                    String tsFormatPattern,
                    Set<LogLevel> levels) {
        this(filePath, tsFormatPattern, levels, 0, 0);
    }

    public FileSink(String filePath, String tsFormatPattern, Set<LogLevel> levels, long maxBytes, int maxBackups) {
        this.logFile = Paths.get(filePath);
        this.tsFormat = DateTimeFormatter.ofPattern(tsFormatPattern);
        this.levels = EnumSet.copyOf(levels);
        this.maxBytes   = maxBytes;
        this.maxBackups = maxBackups;
        try {
            Files.createDirectories(logFile.getParent());if (!Files.exists(logFile)) {
                Files.createFile(logFile);
            }
        } catch (IOException e) {
            System.err.println("Failed to prepare log file: " + e.getMessage());
        }
    }

    @Override
    public void log(LogMessage message) {
        if (!levels.contains(message.getLevel())) return;

        // Rotates only if rotation is enabled (maxBytes > 0)
        if (maxBytes > 0) {
            try {
                rotateIfNeeded();
            } catch (IOException e) {
                System.err.println("Rotation failed: " + e.getMessage());
            }
        }

        String formattedMessage = String.format("%s [%s] %s - %s",
                message.getTimestamp().format(tsFormat),
                message.getLevel(),
                message.getNamespace(),
                message.getContent()
        );

        try (BufferedWriter writer = Files.newBufferedWriter(logFile, StandardOpenOption.APPEND)) {
            writer.write(formattedMessage);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Failed to write log: " + e.getMessage());
        }
    }

    private void rotateIfNeeded() throws IOException {
        if (!Files.exists(logFile) || Files.size(logFile) < maxBytes) {
            return;
        }

        // Delete oldest backup if needed
        Path oldest = logFile.resolveSibling(logFile.getFileName() + "." + maxBackups + ".gz");
        Files.deleteIfExists(oldest);

        // Shift each backup: .(n-1) -> .n.gz
        for (int i = maxBackups - 1; i >= 1; i--) {
            Path src = rotatePath(i, true);
            Path dst = rotatePath(i + 1, true);
            if (Files.exists(src)) {
                Files.move(src, dst, StandardCopyOption.REPLACE_EXISTING);
            }
        }

        // Move current log -> .1
        Path firstPlain = rotatePath(1, false);
        Files.move(logFile, firstPlain, StandardCopyOption.REPLACE_EXISTING);


        // Compress the plain ".1"
        Path firstGz = rotatePath(1, true);
        if (Files.exists(firstPlain)) {
            compressFile(firstPlain, firstGz);
        }

        // Recreate empty logFile
        Files.createFile(logFile);
    }

    private void compressFile(Path src, Path dst) throws IOException {
        try (InputStream in = Files.newInputStream(src);
             GZIPOutputStream out = new GZIPOutputStream(Files.newOutputStream(dst))) {
            in.transferTo(out);
        }
        Files.delete(src);
    }

    private Path rotatePath(int index, boolean gzipped) {
        String name = logFile.getFileName().toString() + "." + index + (gzipped ? ".gz" : "");
        return logFile.resolveSibling(name);
    }
}