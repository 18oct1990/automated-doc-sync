package com.docsyncer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests for {@link ReadmeGenerator}.
 */
class ReadmeGeneratorTest {

    private final ReadmeGenerator generator = new ReadmeGenerator();

    @Test
    void generate_happyPath_writesClassAndMethodSections(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path output = tempDir.resolve("README.md");
        List<DocEntry> entries = List.of(
                new DocEntry(DocEntry.Type.CLASS, "MyService", "", "Handles business logic."),
                new DocEntry(DocEntry.Type.METHOD, "MyService", "process", "Processes the request."),
                new DocEntry(DocEntry.Type.METHOD, "MyService", "validate", "Validates the input.")
        );

        // Act
        generator.generate(entries, output);

        // Assert
        String content = Files.readString(output);
        assertTrue(content.contains("## MyService"), "Should contain class section header");
        assertTrue(content.contains("Handles business logic."), "Should contain class Javadoc");
        assertTrue(content.contains("process"), "Should contain method name 'process'");
        assertTrue(content.contains("Processes the request."), "Should contain method Javadoc");
        assertTrue(content.contains("validate"), "Should contain method name 'validate'");
        assertFalse(content.isEmpty(), "README should not be empty");
    }

    @Test
    void generate_emptyEntries_writesMinimalReadme(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path output = tempDir.resolve("README.md");

        // Act
        generator.generate(List.of(), output);

        // Assert
        String content = Files.readString(output);
        assertFalse(content.isBlank(), "README should not be blank even with no entries");
        assertTrue(content.contains("No public Javadoc"), "Should note that no Javadoc was found");
    }

    @Test
    void generate_overwritesPreviousContent(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path output = tempDir.resolve("README.md");
        Files.writeString(output, "# Old content that should be replaced\n");

        List<DocEntry> entries = List.of(
                new DocEntry(DocEntry.Type.CLASS, "NewClass", "", "Brand new class.")
        );

        // Act
        generator.generate(entries, output);

        // Assert
        String content = Files.readString(output);
        assertFalse(content.contains("Old content"), "Old content should be overwritten");
        assertTrue(content.contains("NewClass"), "New class should appear in README");
    }

    @Test
    void generate_multipleClasses_eachHasOwnSection(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path output = tempDir.resolve("README.md");
        List<DocEntry> entries = List.of(
                new DocEntry(DocEntry.Type.CLASS, "Alpha", "", "Alpha class."),
                new DocEntry(DocEntry.Type.CLASS, "Beta", "", "Beta class."),
                new DocEntry(DocEntry.Type.METHOD, "Beta", "run", "Runs beta.")
        );

        // Act
        generator.generate(entries, output);

        // Assert
        String content = Files.readString(output);
        assertTrue(content.contains("## Alpha"), "Should have Alpha section");
        assertTrue(content.contains("## Beta"), "Should have Beta section");
    }
}
