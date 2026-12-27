# Contributing

This is a personal learning repository, but issues and pull requests are welcome.

## Workflow

1. Create a branch: `git switch -c feature/short-description`.
2. Make the change and run `./mvnw verify` in the `project-pom-letcode` folder.
3. Open a pull request into `main`; the template lists the checks. CI must pass on Linux and Windows.

## Adding a learning module

- Add the page object in `src/main/java/io/github/logeshlodi/letcode/pages/practice`, extending `BasePage`.
- Add a local copy of the practice page in `src/test/resources/practice-site` and an entry in
  `PracticePage`, so the module runs offline. Write your own sample content; do not copy text,
  images or files you do not have the right to use.
- Add the test class in `src/test/java/io/github/logeshlodi/letcode/learning/lessonNN_topic`, with
  `groups = {"ui", "live"}` and a one-line `description` on each `@Test`.
- Add the module to `suites/learning.xml`, the README table, `docs/learning-roadmap.md` and
  `docs/interview-prep.md`.

## Style

- Java naming conventions, 4-space indentation (`.editorconfig`).
- AssertJ for assertions; explicit waits only.
- No real credentials, tokens or personal data anywhere, including test data and logs.
- Keep each test to one idea.
