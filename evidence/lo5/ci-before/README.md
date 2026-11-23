# Pipeline before the coursework changes

`ci-before.yml` is a copy of the GitHub Actions workflow as I inherited it, with four setup steps and six named steps: V2 build and tests, V3 build and tests, frontend build, lint and tests, real-service integration, container deployment check, and container logs and cleanup. It is kept for comparison with `.github/workflows/ci.yml` and does not run from here.

The date of the copy is not recorded. The file came in with the first commit, 9abc9a4.
