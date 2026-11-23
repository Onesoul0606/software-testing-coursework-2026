# Route scenarios and fault cells added on 22 November 2026

- **Date:** 22 November 2026, local runs.
- **Commit:** 6a215f6 (tests and fixture changes; the application code is unchanged since 8406866).
- **Environment:** Windows 11, OpenJDK 21.0.4 (Zulu), Python 3.13.5, Node 25.6.1. Both services were started from JARs built at this commit.
- **Commands**, from the repository root, after building both JARs and running `npm ci` in `frontend`:

      python -B tests/ci/run_suite.py --suite coursework-http --timeout 300 --output .build/<new-folder>
      .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode "-Dtest=FailedReturnTests" "-Dst.technique.evidence.dir=<dir>" test

- **Files:**
  - Eight `test_cw_*.json` files: the observation records that the eight new System methods wrote (requests, public responses, route reports, fixture journals). The records of the eleven older methods from the same run are not kept; their October records are under [http-observations](../http-observations/).
  - Two `planner-*.json` files: the failed-return construction and its control at Integration level, with the wall geometry and the response.
  - `test-results.txt`: the result lines of the full suite run (19 methods) and of `FailedReturnTests`.

## What each record supports

| Record | Scenario or cell |
| --- | --- |
| `test_cw_bounded_zone_across_the_direct_route_does_not_block.json` | Route scenario: bounded restriction |
| `test_cw_blocked_start_withholds_the_assigned_path.json` | Route scenario: blocked start |
| `test_cw_blocked_target_withholds_the_assigned_path.json` | Route scenario: blocked target |
| `test_cw_zone_edge_on_the_direct_line_forces_a_detour.json` | Route scenario: exact contact |
| `test_cw_safe_outward_leg_with_blocked_return_withholds_the_whole_trip.json` and the two `planner-*.json` files | Route scenario: failed return |
| `test_cw_refused_ilp_restriction_connection_after_healthy_prerequisites.json` | Fault cell: ILP, refused connection |
| `test_cw_refused_editor_connection_after_healthy_ilp_sources.json` | Fault cell: editor, refused connection |
| `test_cw_editor_read_timeout_refuses_before_fixture_body_is_released.json` | Fault cell: editor, held-body timeout |

A refused connection cannot be recorded by the server that refuses it. For those two cells the record shows that the listener was closed before the call, that a direct connection attempt to the same address failed, that the earlier endpoints had answered, and that the public response was the generic 503.

Moved on 23 Nov 2026 from `evidence/coursework/lo3-scenarios-2026-11-22/`; content unchanged.
