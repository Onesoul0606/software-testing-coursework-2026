# Coverage after all additions

The third JaCoCo measurement of the Java tests, taken after the scenario tests and the tests written from surviving mutants. The two CSV files are unmodified copies of each service's `target/site/jacoco/jacoco.csv`. LO3.md and LO4.md quote the figures of this snapshot.

Measured on 22 November 2026 at commit 450d9f8 with `mvnw clean verify` for each service (37 drone-service and 26 area-editor-service tests, all passing; Windows 11, OpenJDK 21.0.4, Maven 3.9.11, JaCoCo 0.8.13). Only code run inside the Maven test JVM is counted, because the HTTP suites start the services as separate processes without the agent. The generated HTML report is not kept.
