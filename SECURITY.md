# Security policy

## Reporting a problem

If you find a security issue in this repository, for example a committed secret or a vulnerable
dependency, please use GitHub's **Report a vulnerability** button on the Security tab rather than
opening a public issue.

## What this project does

- No real credentials are stored. The login used by the tests is the public demo account that
  the-internet.herokuapp.com prints on its own login page. It can be replaced with the
  `LOGIN_USERNAME` and `LOGIN_PASSWORD` environment variables.
- Real secrets, such as a cloud grid key, belong in environment variables or the CI secret store,
  never in `config.properties`.
- Test data in `src/test/resources/testdata` is invented sample data.
- Dependabot and the dependency-review workflow watch for vulnerable dependencies.

## Older history

Earlier versions of this repository contained a demo-site login and a browser extension file.
They were removed from the current code in December 2026; they remain in the Git history.

## Supported versions

Only the latest commit on `master` is maintained.
