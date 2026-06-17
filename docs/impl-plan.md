# Implementation Plan — Automated Documentation Sync
**Version:** 1.0  
**Date:** 2026-06-17  
**Input:** docs/architecture.md + docs/design-review.md  
**Status:** Approved

---

## 1. Dependency-Ordered Task List

Tasks are ordered so that no task starts before its dependencies are complete.

| # | Task | Deliverable | Depends On | Blocked? |
|---|---|---|---|---|
| T-01 | Create `pom.xml` (Maven build, fat-jar config, JUnit 5 dep) | `pom.xml` | — | No |
| T-02 | Create `DocEntry.java` (immutable model: type, className, memberName, javadoc) | `DocEntry.java` | T-01 | No |
| T-03 | Create `WarningLogger.java` (wraps JUL, `warn(String)` method) | `WarningLogger.java` | T-01 | No |
| T-04 | Create `JavaSourceScanner.java` (`scan(Path root)` → `List<Path>`) | `JavaSourceScanner.java` | T-01 | No |
| T-05 | Create `JavadocExtractor.java` (`extract(List<Path>)` → `List<DocEntry>`) | `JavadocExtractor.java` | T-02, T-03 | No |
| T-06 | Create `ReadmeGenerator.java` (`generate(List<DocEntry>, Path out)`) | `ReadmeGenerator.java` | T-02 | No |
| T-07 | Create `DocSyncer.java` (`main()`, wires T-04 → T-05 → T-06, error handling per D-08, optional root arg per D-07) | `DocSyncer.java` | T-04, T-05, T-06 | No |
| T-08 | Create `JavaSourceScannerTest.java` (happy path: finds `.java` files; edge: empty dir) | `JavaSourceScannerTest.java` | T-04 | No |
| T-09 | Create `JavadocExtractorTest.java` (happy path: extracts class+method Javadoc; edge: missing Javadoc warns; edge: `EdgeCaseSource.java` fixture) | `JavadocExtractorTest.java` | T-05 | No |
| T-10 | Create `ReadmeGeneratorTest.java` (happy path: README contains class/method names and Javadoc; edge: empty list → minimal README) | `ReadmeGeneratorTest.java` | T-06 | No |
| T-11 | Create test fixtures: `SampleSource.java` (well-documented), `EdgeCaseSource.java` (missing Javadoc + comment-in-string) | fixture files | T-09 | No |
| T-12 | Create `post-commit` hook script (resolves repo root via `git rev-parse`, executes fat-jar, per D-09) | `.git/hooks/post-commit` | T-07 | No |
| T-13 | Build and smoke-test: `mvn clean package`, run `java -jar target/doc-syncer.jar`, verify `README.md` created | — | T-07, T-08, T-09, T-10 | No |

---

## 2. Task Groups

### Group A — Foundation (no dependencies, run in parallel)
- T-01 `pom.xml`
- T-02 `DocEntry.java`
- T-03 `WarningLogger.java`
- T-04 `JavaSourceScanner.java`

### Group B — Core Logic (depends on Group A)
- T-05 `JavadocExtractor.java`  ← needs T-02, T-03
- T-06 `ReadmeGenerator.java`   ← needs T-02

### Group C — Entry Point (depends on Group B)
- T-07 `DocSyncer.java`         ← needs T-04, T-05, T-06

### Group D — Tests (depends on respective component)
- T-08 Scanner tests            ← needs T-04
- T-09 Extractor tests          ← needs T-05
- T-10 Generator tests          ← needs T-06
- T-11 Test fixtures            ← needed by T-09

### Group E — Delivery
- T-12 Post-commit hook         ← needs T-07
- T-13 Build + smoke test       ← needs all of the above

---

## 3. Implementation Order (sequential)

```
T-01 → T-02 → T-03 → T-04
                  ↓       ↓
               T-05 ← T-06
                  ↓
               T-07
                  ↓
     T-08, T-09, T-10, T-11 (parallel)
                  ↓
               T-12
                  ↓
               T-13
```

---

## 4. Blocked Tasks

None. All tasks have their dependencies available within this project.

---

## 5. File Locations

| File | Path |
|---|---|
| `pom.xml` | `automated-doc-sync/pom.xml` |
| `DocEntry.java` | `src/main/java/com/docsyncer/DocEntry.java` |
| `WarningLogger.java` | `src/main/java/com/docsyncer/WarningLogger.java` |
| `JavaSourceScanner.java` | `src/main/java/com/docsyncer/JavaSourceScanner.java` |
| `JavadocExtractor.java` | `src/main/java/com/docsyncer/JavadocExtractor.java` |
| `ReadmeGenerator.java` | `src/main/java/com/docsyncer/ReadmeGenerator.java` |
| `DocSyncer.java` | `src/main/java/com/docsyncer/DocSyncer.java` |
| `JavaSourceScannerTest.java` | `src/test/java/com/docsyncer/JavaSourceScannerTest.java` |
| `JavadocExtractorTest.java` | `src/test/java/com/docsyncer/JavadocExtractorTest.java` |
| `ReadmeGeneratorTest.java` | `src/test/java/com/docsyncer/ReadmeGeneratorTest.java` |
| `SampleSource.java` (fixture) | `src/test/resources/fixtures/SampleSource.java` |
| `EdgeCaseSource.java` (fixture) | `src/test/resources/fixtures/EdgeCaseSource.java` |
| `post-commit` | `.git/hooks/post-commit` |
