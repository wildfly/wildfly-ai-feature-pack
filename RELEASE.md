# Releasing

Before preparing a release:

1. Update the versions in `docs/content/getting-started.md` and `docs/content/index.html` to the release version and commit those changes. Maven only updates versions in POM files. These files intentionally keep the release version on `main` after the release, so the documentation always points to a published artifact; do not reset them to the next development version.
2. Run the integration and conformance tests and check that they pass; the release build does not run them:

   ```bash
   ./mvnw clean install -Pintegration-test
   ./mvnw clean verify -Pmcp-conformance -pl testsuite/mcp-conformance/
   ```

   Alternatively, run both test suites in a single build:

   ```bash
   ./mvnw clean install -Pintegration-test,mcp-conformance
   ```

To release, prepare with the `release-versioning` profile so the documentation and optional test modules receive the release and next development versions:

```bash
./mvnw release:prepare -Prelease-versioning
./mvnw release:perform
git push origin main
git push origin --tags
```

Artifacts are published to Maven Central via the `central-release` profile (activated automatically by `maven-release-plugin`). Auto-publish is disabled; after `release:perform`, log in to [central.sonatype.com](https://central.sonatype.com) to review and publish the deployment.

Also activate `-Prelease-versioning` when using other commands that change project versions, such as `release:update-versions`, `release:branch`, and `versions:set`.
