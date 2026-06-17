# Requirements — Automated Documentation Sync
**Jira Story:** SCRUM (My Software Team)  
**Date:** 2026-06-17  
**Status:** In Progress

---

## User Story

> As a **Java developer**, I want the project `README.md` to be automatically
> updated whenever I commit code changes, so that documentation is always in
> sync with the codebase without any manual effort.

---

## Clarification Q&A (Copilot Interview)

| # | Question (Copilot) | Answer (User) |
|---|---|---|
| 1 | How should documentation sync be triggered? | Git post-commit hook |
| 2 | Which output files should be generated? | README.md only |
| 3 | Which Javadoc elements should be extracted? | Public classes and public methods only |
| 4 | What should happen if Javadoc is missing/malformed? | Log a warning and continue |

---

## Functional Requirements

| ID | Requirement |
|---|---|
| FR-01 | The system SHALL install a Git post-commit hook that fires automatically after every `git commit` |
| FR-02 | The system SHALL scan all `.java` files under `src/main/java` recursively |
| FR-03 | The system SHALL extract Javadoc comments from public classes only |
| FR-04 | The system SHALL extract Javadoc comments from public methods only |
| FR-05 | The system SHALL generate/overwrite `README.md` with the extracted documentation |
| FR-06 | The system SHALL log a WARNING message for any source file with missing or malformed Javadoc |
| FR-07 | The system SHALL continue processing remaining files after a warning (no fail-fast) |
| FR-08 | The system SHALL be invokable manually via CLI command `java -jar doc-syncer.jar` |

---

## Non-Functional Requirements

| ID | Requirement |
|---|---|
| NFR-01 | The tool SHALL complete a full sync of 100 Java files in under 5 seconds |
| NFR-02 | No credentials, tokens, or secrets SHALL appear in the generated README.md |
| NFR-03 | The tool SHALL require only Java 11+ (no additional runtime dependencies for core function) |
| NFR-04 | All public APIs SHALL have Javadoc; violations logged as warnings |
| NFR-05 | JUnit 5 tests SHALL cover the happy path and the missing-Javadoc edge case |

---

## Out of Scope

- Private or package-private class/method documentation
- Confluence or Wiki sync (README.md only)
- OAuth or Jira integration in the Java tool itself
- HTML Javadoc site generation
