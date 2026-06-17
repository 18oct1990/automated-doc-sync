package com.docsyncer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Entry point for the doc-syncer tool.
 *
 * <p>Usage:
 * <pre>
 *   java -jar doc-syncer.jar [rootPath]
 * </pre>
 *
 * <p>If {@code rootPath} is supplied it is used as the project root; otherwise
 * the current working directory ({@code user.dir}) is used. The tool scans
 * {@code <rootPath>/src/main/java}, extracts public Javadoc, and writes
 * {@code <rootPath>/README.md}.
 *
 * <p>Exits with code {@code 0} on success, {@code 1} on fatal error.
 */
public class DocSyncer {

    /**
     * Main method — wires all components together and runs the sync pipeline.
     *
     * @param args optional: args[0] is the project root path
     */
    public static void main(String[] args) {
        WarningLogger logger = new WarningLogger();

        try {
            Path root = resolveRoot(args);
            Path sourceRoot = root.resolve("src/main/java");
            Path readmeOutput = root.resolve("README.md");

            JavaSourceScanner scanner = new JavaSourceScanner(logger);
            JavadocExtractor extractor = new JavadocExtractor(logger);
            ReadmeGenerator generator = new ReadmeGenerator();

            List<Path> sources = scanner.scan(sourceRoot);
            List<DocEntry> entries = extractor.extract(sources);
            generator.generate(entries, readmeOutput);

            System.out.println("doc-syncer: README.md updated successfully ("
                    + entries.size() + " entries from "
                    + sources.size() + " source files).");
            System.exit(0);

        } catch (Exception e) {
            logger.error("doc-syncer: fatal error — " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Resolves the project root from CLI arguments or falls back to the JVM
     * working directory.
     *
     * @param args CLI arguments array (may be empty)
     * @return resolved root {@link Path}
     */
    static Path resolveRoot(String[] args) {
        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            return Paths.get(args[0]).toAbsolutePath().normalize();
        }
        return Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
    }
}
