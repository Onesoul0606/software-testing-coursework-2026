# Coverage after the first additions

The second JaCoCo measurement of the Java tests, taken after the first tests and the fix added on 22 November 2026. The two CSV files are unmodified copies of each service's `target/site/jacoco/jacoco.csv`.

Measured on 22 November 2026 at commit 8406866 with `mvnw clean verify` for each service (34 drone-service and 21 area-editor-service tests, all passing; Windows 11, OpenJDK 21.0.4, Maven 3.9.11, JaCoCo 0.8.13). Only code run inside the Maven test JVM is counted, because the HTTP suites start the services as separate processes without the agent. The generated HTML report is not kept. The figures moved very little from the baseline, and the editor figures not at all, because the new CRUD and failure-class tests run editor branches that the October tests had already executed.
