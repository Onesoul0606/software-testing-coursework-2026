# Software Testing coursework

This repository contains the area editor, drone-delivery service and React map used as the System Under Test (SUT). It combines the ILP V2 drone project with the V3 editor/frontend project. The planner combines original ILP restrictions with accepted editor areas. Only limits 0/-1 block its 2D routes.

Repository: [software-testing-coursework-2026](https://github.com/Onesoul0606/software-testing-coursework-2026). The [1 November hosted CI run](https://github.com/Onesoul0606/software-testing-coursework-2026/actions/runs/41258347505) passed all build, test and fixture-based container stages.

## Coursework

- [LO1 Requirements and test choices](docs/coursework/LO1.md)
- [LO2 Plan and instrumentation](docs/coursework/LO2.md)
- [LO3 Results and evaluation](docs/coursework/LO3.md)
- [LO4 Limitations and further testing](docs/coursework/LO4.md)
- [LO5 Code review and automation](docs/coursework/LO5.md)
- [Traceability matrix](docs/coursework/TRACEABILITY.md): requirement to tests, results, targets and CI stage
- [Review findings log](docs/coursework/REVIEW_FINDINGS.md)
- [Evidence index](docs/coursework/EVIDENCE.md): portfolio sub-criterion to supporting files

The portfolio and self-evaluation are separate submission documents.

## Test provenance

On 1 November the catalogue had 79 methods:

- Two context-load tests came from the original ILP projects.
- Forty-eight were added during SUT preparation and integration: 38 Java, three Node and seven HTTP methods.
- Twenty-nine were added in LO2/LO3: nine Java, nine independent-reference calibration and eleven coursework HTTP methods.

On 22 November 2026 twenty-two methods were added: fourteen Java methods (one CRUD trace, three for the R7 failure classes, two from a review finding, two for the failed-return scenario and six written from surviving mutants) and eight coursework HTTP methods for the missing route scenarios and fault cells. The catalogue then has 101 methods: 63 Java, three Node, nine calibration, seven baseline HTTP and nineteen coursework HTTP. The hosted runs named in this README took place on 1 November and cover the 79-method catalogue; the 22 November additions have only been run locally. [LO3](docs/coursework/LO3.md#additions-on-22-november-2026) reports them separately.

The preparation tests support the coursework but are not original ILP tests or later LO additions. Calibration tests check the reference, not the application. The fixed LO3 yield uses 47 behavioural Java specifications, not the complete catalogue.

Coursework additions are in the drone [instrumentation](drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkInstrumentationTests.java) and [technique](drone-service/src/test/java/ilp/ilp_submission_2/integration/CourseworkTechniqueTests.java) classes, the editor [technique class](area-editor-service/src/test/java/ilp/ilp_submission_3/CourseworkTechniqueTests.java), [HTTP tests](tests/integration/test_coursework_routes.py) and [reference calibration tests](tests/integration/test_route_reference.py).

## Build and test

Use Java 21, Node 22.20+ in the 22.x line, npm, Python 3.11+ and Git. Git is used by the gates to record identity. From the repository root on Windows:

    .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode clean verify -DfailIfNoTests=true
    .\area-editor-service\mvnw.cmd -f area-editor-service/pom.xml --batch-mode clean verify -DfailIfNoTests=true
    npm.cmd --prefix frontend ci
    npm.cmd --prefix frontend run build
    npm.cmd --prefix frontend run lint
    npm.cmd --prefix frontend test
    python -B tests/ci/run_suite.py --suite oracle --timeout 60 --output .build/new-oracle-run
    python -B -m unittest discover -s tests/integration -p 'test_system.py' -v
    python -B tests/ci/run_suite.py --suite coursework-http --timeout 300 --output .build/new-http-run

`clean verify` also writes a JaCoCo coverage report to `target/site/jacoco/index.html` in each service. It counts only the Java tests; the HTTP suites start the services as separate processes.

Mutation testing is run by hand through a Maven profile that is not bound to `verify`, so normal builds and CI do not run it. It takes about three minutes for the drone service and under half a minute for the editor, and writes its report to `target/pit-reports`:

    .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage
    .\area-editor-service\mvnw.cmd -f area-editor-service/pom.xml --batch-mode -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage

The R6 response-time measurement is also run by hand and is not part of CI:

    python -B tests/performance/measure_response_time.py --output .build/new-perf-run

It starts the same services as the coursework HTTP suite, takes about two minutes with its defaults and exits with 1 if a workload misses its limit.

Build both JARs and install frontend dependencies before the HTTP tests and the response-time measurement. Use fresh output names. On POSIX, use `sh drone-service/mvnw`, `sh area-editor-service/mvnw`, npm and python3. The HTTP tests own their local processes and replace external ILP with a fixture.

The planner/editor ports are 8080/8081. ILP_ENDPOINT selects the original source; AREA_EDITOR_URL selects the editor. [Compose](docker-compose.yml) and its [fixture overlay](tests/integration/docker-compose.fixture.yml) support the separate [deployment smoke check](tests/integration/verify_container_deployment.py).

## Recorded results

The LO notes link to selected [coursework records](evidence/coursework/). LO2 records instrumentation and HTTP observations; LO3 records input, state and Java results; LO5 records inspection and automation checks. The October records are historical. Old paths identify where they ran.

The [1 November hosted run](https://github.com/Onesoul0606/software-testing-coursework-2026/actions/runs/41258347505) tested clean commit [9abc9a4](https://github.com/Onesoul0606/software-testing-coursework-2026/commit/9abc9a410139b04e6ca3cb27753f06729c50cf32). Selected original checkout, build, gate and cleanup records are retained under [github-actions/41258347505-1](evidence/coursework/lo54/github-actions/41258347505-1/). [LO5](docs/coursework/LO5.md#hosted-execution) explains their scope.

Records made on 22 November 2026 are in separate folders whose names end in that date: three coverage snapshots ([baseline](evidence/coursework/lo34-coverage-2026-11-22-baseline/), [after the first additions](evidence/coursework/lo34-coverage-2026-11-22-after-additions/) and [final](evidence/coursework/lo34-coverage-2026-11-22-final/)), [observations of the first added tests](evidence/coursework/lo3-additions-2026-11-22/), the [records of the new route scenarios and fault cells](evidence/coursework/lo3-scenarios-2026-11-22/), the [mutation-testing results](evidence/coursework/lo34-mutation-2026-11-22/), the [before and after output for review finding F5](evidence/coursework/lo51-review-2026-11-22/) and the [R6 response-time data](evidence/coursework/lo4-performance-2026-11-22/). Each has a README with the command, environment, commit and date. No earlier record was changed.

The earlier local replay failed at Docker. Its synthetic failure cases test the automation. The saved control implementation under evidence is an archived experiment script with missing historical inputs, not a current CI entry point.

The retained Java XML copies have the local library-search-path value replaced by an omission notice. Testcase names, outcomes and durations are unchanged, and so are the application log timestamps inside `system-out`; the reports have no suite-level or testcase-level timestamp attribute. Other retained result files have not been rewritten for this submission.