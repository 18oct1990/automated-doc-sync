package com.docsyncer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests for {@link JavadocExtractor}.
 */
class JavadocExtractorTest {

    private final WarningLogger logger = new WarningLogger();
    private final JavadocExtractor extractor = new JavadocExtractor(logger);

    @Test
    void extract_happyPath_classAndMethodEntries(@TempDir Path tempDir) throws IOException {
        // Arrange — write SampleSource.java fixture
        Path fixture = copySampleFixture(tempDir, "SampleSource.java",
                "/**\n * A well-documented class.\n */\n"
                + "public class SampleSource {\n\n"
                + "    /**\n     * Returns greeting.\n     * @param name name\n     * @return greeting\n     */\n"
                + "    public String greet(String name) { return \"Hello\"; }\n\n"
                + "    /**\n     * Adds two numbers.\n     */\n"
                + "    public int add(int a, int b) { return a + b; }\n"
                + "}\n");

        // Act
        List<DocEntry> entries = extractor.extract(List.of(fixture));

        // Assert
        assertFalse(entries.isEmpty(), "Should produce entries for documented class and methods");

        boolean hasClass = entries.stream().anyMatch(e -> e.getType() == DocEntry.Type.CLASS
                && e.getClassName().equals("SampleSource"));
        assertTrue(hasClass, "Expected a CLASS entry for SampleSource");

        boolean hasGreet = entries.stream().anyMatch(e -> e.getType() == DocEntry.Type.METHOD
                && e.getMemberName().equals("greet"));
        assertTrue(hasGreet, "Expected a METHOD entry for greet");

        boolean hasAdd = entries.stream().anyMatch(e -> e.getType() == DocEntry.Type.METHOD
                && e.getMemberName().equals("add"));
        assertTrue(hasAdd, "Expected a METHOD entry for add");
    }

    @Test
    void extract_missingJavadoc_doesNotThrow(@TempDir Path tempDir) throws IOException {
        // Arrange — EdgeCaseSource has no Javadoc
        Path fixture = copySampleFixture(tempDir, "EdgeCaseSource.java",
                "public class EdgeCaseSource {\n"
                + "    private static final String TRICKY = \"/** looks like javadoc */\";\n"
                + "    public void undocumentedMethod() {}\n"
                + "}\n");

        // Act — must not throw, just log warnings
        List<DocEntry> entries = assertDoesNotThrow(() -> extractor.extract(List.of(fixture)));

        // Assert — no class or method entries because there is no Javadoc block
        assertTrue(entries.stream().noneMatch(e -> e.getType() == DocEntry.Type.CLASS),
                "No CLASS entry expected for undocumented class");
    }

    @Test
    void extract_emptyList_returnsEmpty() {
        List<DocEntry> entries = extractor.extract(List.of());
        assertTrue(entries.isEmpty());
    }

    @Test
    void extract_javadocTextIsCleaned(@TempDir Path tempDir) throws IOException {
        Path fixture = copySampleFixture(tempDir, "Clean.java",
                "/**\n * Cleans whitespace and asterisks.\n */\n"
                + "public class Clean {\n"
                + "    /**\n     * Does something useful.\n     */\n"
                + "    public void doWork() {}\n"
                + "}\n");

        List<DocEntry> entries = extractor.extract(List.of(fixture));

        entries.stream()
                .filter(e -> e.getType() == DocEntry.Type.CLASS)
                .findFirst()
                .ifPresent(e -> {
                    assertFalse(e.getJavadoc().contains("*"),
                            "Cleaned Javadoc should not contain asterisks");
                    assertFalse(e.getJavadoc().isBlank(), "Javadoc text should not be blank");
                });
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Path copySampleFixture(Path dir, String fileName, String content) throws IOException {
        Path file = dir.resolve(fileName);
        Files.writeString(file, content);
        return file;
    }
}
