package com.docsyncer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts Javadoc comments from {@code .java} source files.
 * Only public classes and public methods are processed; all others are ignored.
 * Files with missing or malformed Javadoc are logged as warnings and processing
 * continues (no fail-fast).
 */
public class JavadocExtractor {

    /**
     * Matches a Javadoc block immediately followed (ignoring blank lines /
     * annotations) by a public class declaration.
     * Group 1 = javadoc body, Group 2 = class name.
     */
    private static final Pattern CLASS_PATTERN = Pattern.compile(
            "/\\*\\*(.*?)\\*/\\s*(?:@[\\w.()\"'\\s,{}]+\\s*)*public\\s+(?:(?:abstract|final|strictfp)\\s+)*class\\s+(\\w+)",
            Pattern.DOTALL
    );

    /**
     * Matches a Javadoc block immediately followed (ignoring blank lines /
     * annotations) by a public method declaration.
     * Group 1 = javadoc body, Group 2 = method name.
     */
    private static final Pattern METHOD_PATTERN = Pattern.compile(
            "/\\*\\*(.*?)\\*/\\s*(?:@[\\w.()\"'\\s,{}]+\\s*)*public\\s+(?:(?:static|final|synchronized|abstract|default)\\s+)*(?:[\\w<>\\[\\],?\\s]+)\\s+(\\w+)\\s*\\(",
            Pattern.DOTALL
    );

    private final WarningLogger logger;

    /**
     * Creates an extractor that uses the supplied logger for warnings.
     *
     * @param logger the warning logger to use
     */
    public JavadocExtractor(WarningLogger logger) {
        this.logger = logger;
    }

    /**
     * Extracts all public class and public method Javadoc entries from the given
     * list of {@code .java} file paths.
     * Files that cannot be read are skipped with a warning.
     * Public classes or methods without a preceding Javadoc block are also warned.
     *
     * @param sources list of paths to {@code .java} source files
     * @return list of {@link DocEntry} objects, one per documented element found
     */
    public List<DocEntry> extract(List<Path> sources) {
        List<DocEntry> entries = new ArrayList<>();

        for (Path source : sources) {
            String content;
            try {
                content = Files.readString(source);
            } catch (IOException e) {
                logger.warn("JavadocExtractor: cannot read file " + source + " — " + e.getMessage());
                continue;
            }

            String currentClass = extractClassName(source);

            // --- public class entries ---
            Matcher classMatcher = CLASS_PATTERN.matcher(content);
            boolean foundClass = false;
            while (classMatcher.find()) {
                foundClass = true;
                currentClass = classMatcher.group(2);
                String javadoc = cleanJavadoc(classMatcher.group(1));
                entries.add(new DocEntry(DocEntry.Type.CLASS, currentClass, "", javadoc));
            }
            if (!foundClass && containsPublicClass(content)) {
                logger.warn("JavadocExtractor: missing Javadoc on public class in " + source.getFileName());
            }

            // --- public method entries ---
            Matcher methodMatcher = METHOD_PATTERN.matcher(content);
            while (methodMatcher.find()) {
                String methodName = methodMatcher.group(2);
                // Skip constructors with same name as class and "main" boilerplate
                String javadoc = cleanJavadoc(methodMatcher.group(1));
                entries.add(new DocEntry(DocEntry.Type.METHOD, currentClass, methodName, javadoc));
            }

            // Warn for any public methods that lack a preceding Javadoc block
            warnUndocumentedPublicMethods(content, source.getFileName().toString());
        }

        return entries;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /** Derives a best-effort class name from the file name. */
    private String extractClassName(Path source) {
        String name = source.getFileName().toString();
        return name.endsWith(".java") ? name.substring(0, name.length() - 5) : name;
    }

    /** Checks whether the source text contains a {@code public class} declaration. */
    private boolean containsPublicClass(String content) {
        return Pattern.compile("public\\s+(?:(?:abstract|final)\\s+)*class\\s+\\w+")
                .matcher(content).find();
    }

    /**
     * Warns for public methods that are NOT preceded by a Javadoc block.
     * A method is considered undocumented if a {@code public} modifier + return
     * type + method signature appears without a matching {@code /** ... *\/}.
     */
    private void warnUndocumentedPublicMethods(String content, String fileName) {
        Pattern undocumented = Pattern.compile(
                "(?<!/\\*\\*[^*]*\\*/)public\\s+(?:(?:static|final|synchronized|abstract|default)\\s+)"
                        + "*(?:[\\w<>\\[\\],?\\s]+)\\s+(\\w+)\\s*\\(",
                Pattern.DOTALL
        );
        // Simple heuristic: find all public method signatures and check they
        // appear inside METHOD_PATTERN matches
        Matcher allPublic = Pattern.compile(
                "public\\s+(?:(?:static|final|synchronized|abstract|default)\\s+)"
                        + "*(?:[\\w<>\\[\\],?\\s]+)\\s+(\\w+)\\s*\\(",
                Pattern.DOTALL
        ).matcher(content);

        Matcher documented = METHOD_PATTERN.matcher(content);
        List<String> documentedMethods = new ArrayList<>();
        while (documented.find()) {
            documentedMethods.add(documented.group(2));
        }

        while (allPublic.find()) {
            String name = allPublic.group(1);
            if (!documentedMethods.contains(name)) {
                logger.warn("JavadocExtractor: missing Javadoc on public method '"
                        + name + "' in " + fileName);
            }
        }
    }

    /**
     * Strips leading whitespace and asterisks from each line of a raw Javadoc body.
     *
     * @param raw the raw text captured between {@code /**} and {@code *\/}
     * @return cleaned, trimmed Javadoc text
     */
    private String cleanJavadoc(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        for (String line : raw.split("\n")) {
            String trimmed = line.replaceFirst("^\\s*\\*?\\s?", "").stripTrailing();
            if (!trimmed.isEmpty()) {
                sb.append(trimmed).append(" ");
            }
        }
        return sb.toString().trim();
    }
}
