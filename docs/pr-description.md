# Pull Request: Automated Documentation Sync — doc-syncer v1.0.0

**Jira Story:** SCRUM (My Software Team)  
**Branch:** `feature/automated-doc-sync` → `main`  
**Date:** 2026-06-17  
**Author:** GitHub Copilot Agentic SDLC Pipeline

---

## Summary

Implements the `doc-syncer` tool — a self-contained Java 11 CLI that automatically
keeps `README.md` in sync with the public Javadoc of all Java source files under
`src/main/java`. The tool is wired to a Git post-commit hook so documentation
updates happen without any manual effort, fulfilling the User Story captured in
`docs/requirements.md`.

---

## Changes Made

| File | Action | Reason |
|---|---|---|
| `docs/requirements.md` | Added | Step 1 — collaborative requirements definition |
| `docs/architecture.md` | Added | Step 2 — component diagram, technology choices, data flow |
| `docs/design-review.md` | Added | Step 3 — senior review findings, 4 risks resolved |
| `docs/impl-plan.md` | Added | Step 4 — 13-task dependency-ordered implementation plan |
| `docs/code-review.md` | Added | Step 6 — peer code review with FR trace and NFR compliance |
| `pom.xml` | Added | Maven build; JUnit 5 + Mockito; fat-jar via assembly plugin |
| `src/main/java/com/docsyncer/DocEntry.java` | Added | Immutable model: CLASS/METHOD type, class name, member name, Javadoc |
| `src/main/java/com/docsyncer/WarningLogger.java` | Added | Centralised JUL-backed warning/error logger |
| `src/main/java/com/docsyncer/JavaSourceScanner.java` | Added | Recursively finds `.java` files under `src/main/java` |
| `src/main/java/com/docsyncer/JavadocExtractor.java` | Added | Regex-based extraction of public class and method Javadoc |
| `src/main/java/com/docsyncer/ReadmeGenerator.java` | Added | Renders `List<DocEntry>` to Markdown; overwrites `README.md` |
| `src/main/java/com/docsyncer/DocSyncer.java` | Added | Main entry point; wires pipeline; handles I/O errors; exits 0/1 |
| `src/test/java/com/docsyncer/JavaSourceScannerTest.java` | Added | 5 tests: happy path, recursion, empty dir, null root, non-existent root |
| `src/test/java/com/docsyncer/JavadocExtractorTest.java` | Added | 4 tests: happy path, missing Javadoc, empty input, cleaned text |
| `src/test/java/com/docsyncer/ReadmeGeneratorTest.java` | Added | 4 tests: happy path, empty entries, overwrite, multi-class |
| `src/test/resources/fixtures/SampleSource.java` | Added | Well-documented test fixture |
| `src/test/resources/fixtures/EdgeCaseSource.java` | Added | Missing-Javadoc + comment-in-string edge case fixture |
| `.git/hooks/post-commit` | Added | Shell hook: resolves repo root via `git rev-parse`, runs fat jar |

---

## Test Evidence

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0  — JavadocExtractorTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0  — JavaSourceScannerTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0  — ReadmeGeneratorTest
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0  (all tests)
[INFO] BUILD SUCCESS

Coverage:
  JavaSourceScanner  : 86.4%  (uncovered: IOException catch block — disk failure)
  JavadocExtractor   : 93.1%  (uncovered: IOException catch block — unreadable file)
  ReadmeGenerator    : 98.3%  (uncovered: single branch — empty method-list guard)
  DocEntry           : 89.5%  (uncovered: toString() — debug helper, not in pipeline)

Smoke test:
  java -jar target/doc-syncer.jar .
  → doc-syncer: README.md updated successfully (16 entries from 6 source files).
  → Exit code: 0
```

---

## Known Limitations

- **Regex-based parsing**: Javadoc inside string literals (e.g. `"/** fake */"`) will
  not be mistaken for real Javadoc because the pattern requires an immediately
  following `public class/method` declaration. Documented in `design-review.md` (RES-01).
- **Single-process, sequential**: Files are processed one at a time. NFR-01 (100 files
  < 5 s) is comfortably met; parallel processing is out of scope.
- **Post-commit hook not blocking**: The hook always exits `0` so a sync failure never
  blocks a commit. This is intentional per FR-07 (no fail-fast).
- **Java tool does not write to Confluence/Wiki**: README.md only, per Out of Scope.
- **Hook requires manual `chmod +x`** on Linux/macOS (Windows Git Bash handles
  permissions automatically).

---

## Reviewer Checklist

Before approving, the reviewer must confirm each item:

- [ ] `requirements.md` accurately reflects the User Story and Q&A answers
- [ ] `architecture.md` component diagram matches the actual source structure
- [ ] `design-review.md` risks (RES-01 through RES-04) are acknowledged
- [ ] All 13 unit tests pass locally (`mvn test`)
- [ ] Fat jar builds successfully (`mvn package`)
- [ ] Smoke test produces a non-empty `README.md` (`java -jar target/doc-syncer.jar .`)
- [ ] `README.md` contains no credentials, tokens, or secrets
- [ ] Post-commit hook is present at `.git/hooks/post-commit`
- [ ] No third-party runtime dependencies added (Java 11+ only)
- [ ] All public classes and public methods in `src/main/java` have Javadoc
- [ ] Code review findings (CR-01 through CR-03) reviewed and accepted
