#!/usr/bin/env bash
# verify.sh — the checks AGENTS.md asks for, in one command.
#
#   1. compile and run every test (in-process instrumentation included)
#   2. regenerate docs/08-api-reference.md and fail if it was stale
#   3. (optional) end-to-end run under the real agent when AGENT_JAR is set, asserting the output
#
# Usage:
#   ./tools/verify.sh
#   AGENT_JAR=/path/to/weaver-girl-agent.jar ./tools/verify.sh
#
# Extra Maven arguments (for example a clean local repository while the core working tree has
# uncommitted changes) go in MAVEN_ARGS:
#   MAVEN_ARGS="-Dmaven.repo.local=/tmp/clean-m2" ./tools/verify.sh
set -euo pipefail
cd "$(dirname "$0")/.."

echo "== build and test =="
# shellcheck disable=SC2086
mvn -B --no-transfer-progress ${MAVEN_ARGS:-} verify

echo "== regenerate the API reference =="
# Derive the local repository from MAVEN_ARGS so the page covers both contracts (api and
# annotation) from the same repository the build just used.
GENERATOR_REPO_ARG=""
for arg in ${MAVEN_ARGS:-}; do
  case "$arg" in
    -Dmaven.repo.local=*) GENERATOR_REPO_ARG="--repository ${arg#-Dmaven.repo.local=}" ;;
  esac
done
python3 -I tools/generate_api_reference.py $GENERATOR_REPO_ARG ${GENERATOR_ARGS:-}
if ! git diff --exit-code -- docs/08-api-reference.md >/dev/null 2>&1; then
  echo "docs/08-api-reference.md is stale; commit the regenerated file" >&2
  git diff --stat -- docs/08-api-reference.md >&2 || true
  exit 1
fi

if [ -n "${AGENT_JAR:-}" ]; then
  echo "== end-to-end run under the agent =="
  rm -rf target/e2e-plugins
  mkdir -p target/e2e-plugins
  cp target/weaver-girl-plugin-demo-*.jar target/e2e-plugins/

  out=$(java -javaagent:"${AGENT_JAR}"=plugins=target/e2e-plugins \
             -cp target/classes com.example.weaverplugin.demo.DemoApplication 2>/dev/null \
        | grep -E '^(placeOrder|preview|owner|report|trucks|cancelOrder|toSql|render|refundOrder|\[demo-raw\])' || true)

  expected=$(cat <<'EOF'
[demo-raw] method placeOrder
placeOrder -> confirmed:A-1001
[demo-raw] method placeOrder
placeOrder -> confirmed:A-1002
preview -> preview(cached):A-1004
[demo-raw] read owner = alice
owner -> ***
[demo-raw] read owner = bob
owner -> ***
report -> quarterly
trucks -> 3
cancelOrder -> cancelled:cancelOrder
toSql -> SELECT * FROM items WHERE name = 'pen'
refundOrder -> queued:A-1005-3
render -> printable(OrderService)
EOF
)

  if [ "$out" != "$expected" ]; then
    echo "end-to-end output did not match the expected sequence" >&2
    diff <(printf '%s\n' "$expected") <(printf '%s\n' "$out") >&2 || true
    exit 1
  fi
  echo "end-to-end output matches"
else
  echo "== end-to-end skipped (set AGENT_JAR to run it) =="
fi
