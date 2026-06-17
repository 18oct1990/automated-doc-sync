package com.docsyncer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Recursively scans a source root directory and returns all {@code .java} files found.
 * Only files (not directories) with the {@code .java} extension are returned.
 * If the root does not exist or cannot be read, an empty list is returned and a
 * warning is logged.
 */
public class JavaSourceScanner {

    private final WarningLogger logger;

    /**
     * Creates a scanner that uses the supplied logger for warnings.
     *
     * @param logger the warning logger to use
     */
    public JavaSourceScanner(WarningLogger logger) {
        this.logger = logger;
    }

    /**
     * Walks {@code root} recursively and collects all {@code .java} file paths.
     *
     * @param root the directory to scan (typically {@code src/main/java})
     * @return immutable list of paths to {@code .java} files; empty if none found
     */
    public List<Path> scan(Path root) {
        if (root == null || !Files.isDirectory(root)) {
            logger.warn("JavaSourceScanner: root path does not exist or is not a directory: " + root);
            return Collections.emptyList();
        }

        try (Stream<Path> stream = Files.walk(root)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            logger.warn("JavaSourceScanner: failed to walk directory " + root + " — " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
