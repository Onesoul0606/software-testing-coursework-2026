# Mutation testing with PIT, 22 November 2026

- **Date:** 22 November 2026, local runs.
- **Tool:** pitest-maven 1.30.2 with pitest-junit5-plugin 1.2.3, default mutators, configured in the `mutation` profile of each `pom.xml`. The profile is not bound to a lifecycle phase.
- **Environment:** Windows 11, 16 logical CPUs, OpenJDK 21.0.4 (Zulu), Maven 3.9.11 through the wrapper.
- **Command**, from the repository root, for each service:

      .\drone-service\mvnw.cmd -f drone-service/pom.xml --batch-mode -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage
      .\area-editor-service\mvnw.cmd -f area-editor-service/pom.xml --batch-mode -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage

- **Mutated classes:** `PathPlanningService`, `GeometryService`, `RestrictedAreaProvider`, `AreaNormalizer` and `EditorAreaAdapter` in the drone service; `ValidationService`, `AreaService` and `AreaController` in the editor.
- **Tests used:** the JUnit tests of each service only. The Python HTTP suites cannot kill mutants because PIT does not run them.
- **Files:** `*-mutations-before.csv` are PIT's `mutations.csv` at commit 8683727; `*-mutations-after.csv` are the same file at commit 450d9f8, after six test methods were added in response to surviving mutants. Each row is one mutant: source file, class, mutator, method, line, status and the killing test. The HTML report is not kept; the command recreates it under `target/pit-reports`.

## Results

"Detected" counts killed and timed-out mutants. Mutation score is detected divided by all mutants; test strength is detected divided by the mutants that some test executes.

| Service | Run | Mutants | Killed | Timed out | Survived | No coverage | Mutation score | Test strength | PIT run time |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| drone-service | before | 468 | 264 | 12 | 141 | 51 | 59.0% | 66.2% | 3 min 1 s |
| drone-service | after | 468 | 265 | 13 | 139 | 51 | 59.4% | 66.7% | 3 min 7 s |
| area-editor-service | before | 183 | 118 | 0 | 33 | 32 | 64.5% | 78.1% | 17 s |
| area-editor-service | after | 175 | 135 | 0 | 36 | 4 | 77.1% | 78.9% | 18 s |

PIT generated 183 editor mutants in the first run and 175 in the second although the production code was the same. I did not establish why, so the two editor scores are not computed over an identical set.

| Class | Before: detected / mutants | After: detected / mutants |
| --- | --- | --- |
| `PathPlanningService` | 117/217 (53.9%) | 118/217 (54.4%) |
| `GeometryService` | 68/118 (57.6%) | 69/118 (58.5%) |
| `AreaNormalizer` | 71/111 (64.0%) | 71/111 (64.0%) |
| `EditorAreaAdapter` | 12/14 (85.7%) | 12/14 (85.7%) |
| `RestrictedAreaProvider` | 8/8 (100.0%) | 8/8 (100.0%) |
| `ValidationService` | 75/134 (56.0%) | 93/127 (73.2%) |
| `AreaService` | 27/30 (90.0%) | 26/29 (89.7%) |
| `AreaController` | 16/19 (84.2%) | 16/19 (84.2%) |

## Sample of surviving mutants

Thirteen survivors of the first run were read against the source. Line numbers are those of commit 450d9f8.

| Mutant | Classification | Reason |
| --- | --- | --- |
| `AreaService:41` negated `!searchTerm.isEmpty()` | Equivalent | An empty search term matches every name, so filtering with it returns the same list. |
| `AreaController:61` removed call that closes the ring | Equivalent | `AreaService:69` closes the ring again before storing it. |
| `AreaController:74` negated validity check on update | Test gap | No Java test makes an accepted update that changes vertices; only the HTTP suite does. |
| `AreaService:64` `nextId++` changed | Test gap, out of scope | Tests require identifiers to be unique, not increasing; R2 treats them as opaque. |
| `AreaService:93` removed `setUpdatedAt` | Test gap | No test checks that an accepted update refreshes the timestamp. |
| `ValidationService:46` `>` changed to `>=` | Not equivalent, no practical test | Only a ring whose doubled area is exactly 1e-18 distinguishes it. |
| `ValidationService:43` negated intersection check | Test gap, now closed | Every valid polygon in the tests was a triangle. Killed by `PolygonValidityTests`. |
| `ValidationService:39` arithmetic in the area sum | Test gap, now closed | The only collinear case started at the origin. Killed by `PolygonValidityTests`. |
| `PathPlanningService:502` point-in-zone result forced to false | Test gap, now closed | Edge crossing alone blocked every earlier case. Killed by `EnclosingZoneTests`. |
| `PathPlanningService:79` arithmetic in the cost | Test gap, out of scope | Every fixture that checks cost uses a cost per move of 1.0. Cost accounting is not in R1-R7. |
| `PathPlanningService:430` loop bound and increment | Test gap, no known input | No test reaches the 50,000-iteration limit. |
| `PathPlanningService:483` `>=` changed to `>` | Not equivalent, no practical test | It needs a candidate position exactly on longitude -180. |
| `GeometryService:119-126` and `AreaNormalizer:62-67` (44 survivors) | Test gap | Point-on-segment and segment-intersection arithmetic has few direct tests; it carries R3. |

Two of the thirteen are equivalent and two more cannot be distinguished by any practical input. The other nine are real gaps, three of which were closed on the same day.

## Limits

The "after" scores are biased upwards as a measure of the suite, because six methods were written after reading survivors. The "before" scores are the fairer description of the suite as it stood. Mutants are small syntactic changes; the score estimates how well the Java tests detect that kind of fault, not every fault that matters.

Moved on 23 Nov 2026 from `evidence/coursework/lo34-mutation-2026-11-22/`; content unchanged.
