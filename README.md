# Software Testing coursework

This repository holds the system I tested for the Software Testing course: the area editor, the drone-delivery service and the React map. It combines the ILP V2 drone project with the V3 editor and frontend project. The planner combines the original ILP restrictions with the areas accepted by the editor. Only limits 0/-1 block its 2D routes.

## Where things are

- `docs/Software_Testing_LO1.pdf` to `Software_Testing_LO5.pdf`: one document per learning outcome. `docs/Software_Testing_LO3_Test_Results.pdf` lists every test method with its result.
- `evidence/`: recorded results. `evidence/README.md` lists the folders.
- `drone-service/`, `area-editor-service/`, `frontend/`: the application with its Java and Node tests.
- `tests/`: the Python HTTP suites, the route reference, the CI gate runner and the response-time script.
- `.github/workflows/ci.yml`: the CI pipeline. The Software Testing LO5 document (5.4) describes a passing hosted run and a deliberately failing control run.

The suite has 101 test methods: 63 Java, three Node, nine calibration, seven baseline HTTP and nineteen coursework HTTP.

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

Build both JARs and install the frontend dependencies before the HTTP tests and the response-time measurement. Use fresh output names. On POSIX, use `sh drone-service/mvnw`, `sh area-editor-service/mvnw`, npm and python3. The HTTP tests own their local processes and replace the external ILP service with a fixture.

`clean verify` also writes a JaCoCo coverage report to `target/site/jacoco/index.html` in each service. It counts only the Java tests, because the HTTP suites start the services as separate processes.

Mutation testing is run by hand through a Maven profile that is not bound to `verify`, so normal builds and CI do not run it. It writes its report to `target/pit-reports`:

    .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode -Pmutation clean test-compile org.pitest:pitest-maven:mutationCoverage
    .\area-editor-service\mvnw.cmd -f area-editor-service/pom.xml --batch-mode -Pmutation clean test-compile org.pitest:pitest-maven:mutationCoverage

The R6 response-time measurement is also run by hand:

    python -B tests/performance/measure_response_time.py --output .build/new-perf-run

It starts the same services as the coursework HTTP suite and exits with 1 if a workload misses its limit.

## Running the services

The planner and editor ports are 8080 and 8081. `ILP_ENDPOINT` selects the original source and `AREA_EDITOR_URL` selects the editor. `docker-compose.yml` and its fixture overlay `tests/integration/docker-compose.fixture.yml` support the deployment smoke check, `tests/integration/verify_container_deployment.py`.
