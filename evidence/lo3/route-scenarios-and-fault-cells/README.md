# Records of the route scenarios and fault cells added on 22 November 2026

Eight `test_cw_*.json` records written by the eight new coursework HTTP tests (requests, public responses, route reports, fixture journals), two `planner-*.json` records of the failed-return construction and its control at Integration level, with the wall geometry and the response, and `test-results.txt` with the result lines of the full HTTP suite (19 methods) and of `FailedReturnTests`. The records of the eleven older HTTP tests from the same run were not kept. Their October records are in `../http-observations/`.

Local runs on 22 November 2026 at commit 6a215f6, which changes tests and the fixture only (the application code is unchanged since 8406866). Both services were started from JARs built at that commit, on Windows 11 with OpenJDK 21.0.4, Python 3.13.5 and Node 25.6.1:

    python -B tests/ci/run_suite.py --suite coursework-http --timeout 300 --output .build/<new-folder>
    .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode "-Dtest=FailedReturnTests" "-Dst.technique.evidence.dir=<dir>" test

A refused connection cannot be recorded by the server that refuses it. For those two cells the record shows that the listener was closed before the call, that a direct connection attempt to the same address failed, that the earlier endpoints had answered and that the public response was the generic 503.
