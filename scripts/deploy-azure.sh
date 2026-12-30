#!/usr/bin/env bash
# Manual promotion (or rollback) of a trusted, successful GitHub Actions build.
set -euo pipefail
if [[ $# -ne 2 || ! "$1" =~ ^[0-9]+$ || ! "$2" =~ ^[0-9a-f]{40}$ ]]; then
  echo "Usage: $0 RUN_ID TRUSTED_FULL_COMMIT" >&2
  exit 2
fi
: "${AZURE_SUBSCRIPTION:?Choose an Azure subscription explicitly}"
: "${AZURE_GROUP:?Set the target resource group}"
: "${AZURE_APP:?Set the target App Service name}"
REPO=ColinHouse/personal_ledger_api
run=$1
commit=$2
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
umask 077

gh api "repos/$REPO/actions/runs/$run" | jq -e --arg sha "$commit" --arg repo "$REPO" '
    .head_sha == $sha and .head_repository.full_name == $repo
    and (.head_branch == "main" or .head_branch == "feat/ledger-agent")
    and .event == "push" and .path == ".github/workflows/ci.yml" and .conclusion == "success"
  ' >/dev/null
gh run download "$run" --repo "$REPO" --name "ledger-$commit" --dir "$work"
(
  cd "$work"
  expected=$(awk 'NR == 1 && $2 == "app.jar" {print $1}' SHA256SUMS)
  observed=$(shasum -a 256 app.jar | awk '{print $1}')
  [[ "$observed" == "$expected" ]]
  unzip -p app.jar BOOT-INF/classes/build-revision.properties | grep -Fx "ledger.revision=$commit"
)
target=(--subscription "$AZURE_SUBSCRIPTION" --resource-group "$AZURE_GROUP" --name "$AZURE_APP")
host=$(az webapp show "${target[@]}" --query defaultHostName -o tsv)
[[ "$host" == *.azurewebsites.net ]]
az webapp config appsettings list "${target[@]}" --query "[?name=='SPRING_PROFILES_ACTIVE'].value" -o tsv | grep -Fxq cloud
az webapp deploy "${target[@]}" --type jar --src-path "$work/app.jar" --clean false \
  --restart true --track-status false --only-show-errors -o none
for _ in {1..45}; do
  if curl -fsS --max-time 8 "https://$host/api/health" 2>/dev/null | \
      jq -e --arg sha "$commit" '.status == "UP" and .revision == $sha' >/dev/null; then
    EXPECT_REVISION="$commit" node "$(dirname "$0")/smoke.mjs" "https://$host"
    echo "Verified https://$host at $commit"
    exit 0
  fi
  sleep 4
done
echo "Deployment not verified. Inspect the App Service logs before retrying." >&2
exit 1
