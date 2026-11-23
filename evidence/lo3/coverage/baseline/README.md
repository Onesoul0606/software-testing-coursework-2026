# Coverage baseline

`drone-service-jacoco.csv` and `area-editor-service-jacoco.csv` are unmodified copies of each service's `target/site/jacoco/jacoco.csv` from the first JaCoCo measurement of the Java tests. Each row is one class with its missed and covered instruction, branch, line, complexity and method counts. This is the measurement the branch-coverage target in LO4.md was set against.

Measured on 22 November 2026 at commit fc6eb6d with `mvnw clean verify` for each service (31 drone-service and 18 area-editor-service tests, all passing; Windows 11, OpenJDK 21.0.4, Maven 3.9.11, JaCoCo 0.8.13). Only code run inside the Maven test JVM is counted, because the HTTP suites start the services as separate processes without the agent. The generated HTML report is not kept. Commit fc6eb6d added JaCoCo to both `pom.xml` files and changed no test or production code since 0dd2288.
