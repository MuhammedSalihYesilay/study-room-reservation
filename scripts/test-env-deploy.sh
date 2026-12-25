#!/usr/bin/env bash
# SRR-24: deploy one released image to the test environment and check its health.
#
# The test environment is the GitHub-hosted runner that runs this script:
# the released image is pulled from GitHub Container Registry, started with
# Docker Compose (compose.yaml of the same tag) together with PostgreSQL,
# checked through /actuator/health and stopped again (docker compose down -v).
#
# Usage (from the repository root, in a GitHub Actions job):
#   bash scripts/test-env-deploy.sh <image> <tag>
# Example:
#   bash scripts/test-env-deploy.sh ghcr.io/muhammedsalihyesilay/study-room-reservation:v0.1.0 v0.1.0
#
# Environment: GITHUB_TOKEN (packages: read), GITHUB_ACTOR, GITHUB_STEP_SUMMARY.
# Optional: SRR_KEEP_UP=true leaves the environment running after a successful check
# (SRR-37 load test); the job must then run `docker compose down -v` itself. The database
# password is passed to later steps through GITHUB_ENV (masked).
# Exit code: 0 when the health check reports UP, 1 otherwise.
# Used by .github/workflows/release.yml and .github/workflows/test-env-health.yml.

set -euo pipefail

if [ "$#" -ne 2 ]; then
  echo "Usage: $0 <image> <tag>" >&2
  exit 2
fi

image="$1"
tag="$2"
health_url="http://localhost:8080/actuator/health"
wait_seconds=120
summary_file="${GITHUB_STEP_SUMMARY:-/dev/stdout}"

status="DOWN"
seconds_to_up="-"
response_time="-"

write_summary() {
  {
    echo "### Test environment health check"
    echo
    echo "| Checked at (Europe/Istanbul) | Tag | Image | Status | Time to UP | Response time |"
    echo "|---|---|---|---|---|---|"
    echo "| $(TZ=Europe/Istanbul date '+%Y-%m-%d %H:%M:%S') | ${tag} | \`${image}\` | **${status}** | ${seconds_to_up} | ${response_time} |"
  } >> "$summary_file"
}

cleanup() {
  exit_code=$?
  write_summary
  if [ "$status" != "UP" ]; then
    echo "::group::Application logs"
    docker compose logs app || true
    echo "::endgroup::"
  fi
  docker compose ps || true
  if [ "${SRR_KEEP_UP:-false}" = "true" ] && [ "$status" = "UP" ]; then
    echo "SRR_KEEP_UP=true: the environment keeps running for the next steps"
  else
    docker compose down -v || true
  fi
  exit "$exit_code"
}
trap cleanup EXIT

# Throwaway database password for this run only, masked in the log.
SRR_DB_PASSWORD="$(openssl rand -hex 16)"
echo "::add-mask::${SRR_DB_PASSWORD}"
export SRR_DB_PASSWORD
export SRR_IMAGE="$image"
if [ "${SRR_KEEP_UP:-false}" = "true" ] && [ -n "${GITHUB_ENV:-}" ]; then
  # Later steps of the same job need it to run docker compose against this environment.
  echo "SRR_DB_PASSWORD=${SRR_DB_PASSWORD}" >> "$GITHUB_ENV"
  echo "SRR_IMAGE=${SRR_IMAGE}" >> "$GITHUB_ENV"
fi

echo "${GITHUB_TOKEN:?GITHUB_TOKEN is required}" \
  | docker login ghcr.io -u "${GITHUB_ACTOR:?GITHUB_ACTOR is required}" --password-stdin

docker compose pull app
docker image inspect "$image" > /dev/null
docker compose up -d --no-build

start=$(date +%s)
while [ $(( $(date +%s) - start )) -lt "$wait_seconds" ]; do
  if curl -fsS -o health.json -w '%{time_total}' "$health_url" > response_time.txt 2>/dev/null \
      && grep -q '"status":"UP"' health.json; then
    status="UP"
    seconds_to_up="$(( $(date +%s) - start )) s"
    response_time="$(cat response_time.txt) s"
    echo "Health check UP after ${seconds_to_up}:"
    cat health.json; echo
    exit 0
  fi
  sleep 2
done

echo "Health check did not report UP within ${wait_seconds} seconds"
exit 1
