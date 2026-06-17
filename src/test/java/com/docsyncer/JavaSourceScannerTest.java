package com.docsyncer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests for {@link JavaSourceScanner}.
 */
class JavaSourceScannerTest {

    private final WarningLogger logger = new WarningLogger();
    private final JavaSourceScanner scanner = new JavaSourceScanner(logger);

    @Test
    void scan_returnsAllJavaFiles(@TempDir Path tempDir) throws IOException {
        // Arrange
        Files.createFile(tempDir.resolve("Alpha.java"));
        Files.createFile(tempDir.resolve("Beta.java"));
        Files.createFile(tempDir.resolve("notes.txt"));   // should be excluded

        // Act
        List<Path> result = scanner.scan(tempDir);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.toString().endsWith(".java")));
    }

    @Test
    void scan_recurseIntoSubdirectories(@TempDir Path tempDir) throws IOException {
        Path sub = Files.createDirectories(tempDir.resolve("com/example"));
        Files.createFile(sub.resolve("MyService.java"));
        Files.createFile(tempDir.resolve("Root.java"));

        List<Path> result = scanner.scan(tempDir);

        assertEquals(2, result.size());
    }

    @Test
    void scan_emptyDirectory_returnsEmptyList(@TempDir Path tempDir) {
        List<Path> result = scanner.scan(tempDir);
        assertTrue(result.isEmpty());
    }

    @Test
    void scan_nullRoot_returnsEmptyList() {
        List<Path> result = scanner.scan(null);
        assertTrue(result.isEmpty());
    }

    @Test
    void scan_nonExistentRoot_returnsEmptyList(@TempDir Path tempDir) {
        Path nonExistent = tempDir.resolve("does-not-exist");
        List<Path> result = scanner.scan(nonExistent);
        assertTrue(result.isEmpty());
    }
}
