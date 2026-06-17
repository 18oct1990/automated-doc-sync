# Architecture — Automated Documentation Sync
**Version:** 1.0  
**Date:** 2026-06-17  
**Status:** Proposed

---

## 1. Overview

`doc-syncer` is a self-contained Java 11+ CLI tool that scans Java source files,
extracts Javadoc from public classes and public methods, and writes a `README.md`.
It is triggered automatically by a Git post-commit hook and can also be run manually.

---

## 2. Component Diagram

```
┌─────────────────────────────────────────────────────────┐
│                     doc-syncer.jar                       │
│                                                         │
│  ┌────────────┐    ┌──────────────────┐                 │
│  │ DocSyncer  │───▶│ JavaSourceScanner│                 │
│  │  (main)    │    │                  │                 │
│  └────────────┘    │  Walks src/main/ │                 │
│        │           │  java, returns   │                 │
│        │           │  List<Path>      │                 │
│        │           └──────────────────┘                 │
│        │                    │                           │
│        │                    ▼                           │
│        │           ┌──────────────────┐                 │
│        │           │ JavadocExtractor │                 │
│        │           │                  │                 │
│        │           │  Parses each .java│                │
│        │           │  file → extracts │                 │
│        │           │  public class &  │                 │
│        │           │  method Javadoc  │                 │
│        │           │  → List<DocEntry>│                 │
│        │           └──────────────────┘                 │
│        │                    │                           │
│        │                    ▼                           │
│        │           ┌──────────────────┐                 │
│        │           │  ReadmeGenerator │                 │
│        │           │                  │                 │
│        │           │  Renders DocEntry│                 │
│        │           │  list → writes   │                 │
│        │           │  README.md       │                 │
│        │           └──────────────────┘                 │
│        │                                                │
│        └──────────────▶ WarningLogger                   │
│                         (logs missing /                 │
│                          malformed Javadoc)             │
└─────────────────────────────────────────────────────────┘

  ┌──────────────────────────────┐
  │  .git/hooks/post-commit      │
  │  (shell script)              │
  │  → exec: java -jar           │
  │    doc-syncer.jar            │
  └──────────────────────────────┘
```

---

## 3. Components and Responsibilities

| Component | Type | Responsibility |
|---|---|---|
| `DocSyncer` | `public class` (main) | Entry point; wires all components together; handles CLI invocation (`java -jar doc-syncer.jar`) |
| `JavaSourceScanner` | `public class` | Recursively walks `src/main/java` using `java.nio.file.Files.walk`; returns `List<Path>` of `.java` files |
| `JavadocExtractor` | `public class` | Reads each `.java` file; uses regex to locate `/** ... */` blocks preceding `public class` and `public` method declarations; returns `List<DocEntry>` |
| `ReadmeGenerator` | `public class` | Accepts `List<DocEntry>`; renders a structured Markdown document; overwrites `README.md` via `java.nio.file.Files.writeString` |
| `DocEntry` | `public class` (model) | Immutable value object: holds `type` (CLASS / METHOD), `className`, `memberName`, `javadoc` text |
| `WarningLogger` | `public class` | Wraps `java.util.logging.Logger`; emits `WARNING` for missing or malformed Javadoc; does not throw exceptions |
| `post-commit` (hook) | Shell script | Installed under `.git/hooks/`; executes `java -jar target/doc-syncer.jar` after every commit |

---

## 4. Data Flow

```
git commit
    │
    ▼
.git/hooks/post-commit
    │  executes
    ▼
DocSyncer.main()
    │
    ├─▶ JavaSourceScanner.scan(rootPath)
    │       └─▶ returns List<Path>  (.java files)
    │
    ├─▶ JavadocExtractor.extract(List<Path>)
    │       ├─▶ per file: parse public class Javadoc → DocEntry(CLASS)
    │       ├─▶ per file: parse public method Javadoc → DocEntry(METHOD)
    │       ├─▶ missing Javadoc → WarningLogger.warn(...)
    │       └─▶ returns List<DocEntry>
    │
    └─▶ ReadmeGenerator.generate(List<DocEntry>, outputPath)
            └─▶ writes README.md
```

---

## 5. Technology Choices

| Concern | Choice | Rationale |
|---|---|---|
| Language | Java 11 | Matches NFR-03; broad availability |
| Build | Maven 3.x | Standard; produces executable fat-jar via `maven-assembly-plugin` |
| Source parsing | `java.util.regex` + `java.nio.file` | No extra runtime deps (NFR-03) |
| Logging | `java.util.logging` (JUL) | Built into JDK; no extra deps |
| Testing | JUnit 5 + Mockito | Matches NFR-05; standard Java test stack |
| Hook delivery | Shell script (`post-commit`) | Simple; works on any POSIX shell / Git Bash on Windows |

---

## 6. Key Design Decisions

| # | Decision | Reason |
|---|---|---|
| D-01 | Single fat-jar with no external runtime dependencies | NFR-03: Java 11+ only |
| D-02 | Regex-based Javadoc extraction (no AST parser) | No external deps; sufficient for public-only extraction scope |
| D-03 | Overwrite `README.md` on every run | FR-05: always in sync; simple idempotent operation |
| D-04 | Warn-and-continue on missing Javadoc (no exception thrown) | FR-06, FR-07: no fail-fast |
| D-05 | `DocEntry` is immutable | Thread safety; easier to test |
| D-06 | `WarningLogger` wraps JUL | Decouples logging; easy to swap or mock in tests |

---

## 7. Directory Structure (target state)

```
automated-doc-sync/
├── docs/
│   ├── requirements.md
│   ├── architecture.md          ← this file
│   ├── design-review.md         ← Step 3
│   └── impl-plan.md             ← Step 4
├── scripts/
│   ├── jira-setup.ps1
│   └── jira-list-projects.ps1
├── src/
│   ├── main/java/com/docsyncer/
│   │   ├── DocSyncer.java
│   │   ├── JavaSourceScanner.java
│   │   ├── JavadocExtractor.java
│   │   ├── ReadmeGenerator.java
│   │   ├── DocEntry.java
│   │   └── WarningLogger.java
│   └── test/java/com/docsyncer/
│       ├── JavaSourceScannerTest.java
│       ├── JavadocExtractorTest.java
│       └── ReadmeGeneratorTest.java
├── pom.xml
└── README.md                    ← auto-generated output
```

---

## 8. Out of Scope

- Private or package-private documentation extraction
- HTML Javadoc site generation
- Confluence / Wiki sync
- OAuth or Jira integration in the Java tool
