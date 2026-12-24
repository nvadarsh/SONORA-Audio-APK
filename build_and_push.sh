#!/data/data/com.termux/files/usr/bin/bash
set -e

REPO_NAME="${1:-SONORA-Global-Audio}"
ARTIFACT_NAME="SONORA-v1.5.0-Pro-APK"
APK_FILE="SONORA-v1.5.0-Pro.apk"
DEST_DIR="/sdcard/Download/SONORA"

echo "==> Initializing SONORA Git repository..."
git init -b main

if [ -z "$(git config --global user.name)" ]; then
  git config --global user.name "nvadarsh"
fi
if [ -z "$(git config --global user.email)" ]; then
  git config --global user.email "nvadarsh@users.noreply.github.com"
fi

git add .
git commit -m "Update v1.5.0 Pro: Custom smooth tab transitions, XY Mood Morph Pad & compact shareable preset codes" || true

if git remote get-url origin >/dev/null 2>&1; then
  echo "==> Pushing to existing origin..."
  git push -u origin main --force
else
  echo "==> Creating GitHub repo $REPO_NAME and pushing..."
  gh repo create "$REPO_NAME" --public --source=. --remote=origin --push
fi

COMMIT_SHA="$(git rev-parse HEAD)"
echo "==> Waiting for GitHub Actions run for commit $COMMIT_SHA..."
RUN_ID=""
for i in $(seq 1 18); do
  RUN_ID="$(gh run list --branch main --commit "$COMMIT_SHA" --limit 1 --json databaseId --jq '.[0].databaseId' || true)"
  if [ -n "$RUN_ID" ]; then
    break
  fi
  sleep 4
done

if [ -z "$RUN_ID" ]; then
  echo "==> Error: Timed out waiting for workflow run for $COMMIT_SHA."
  exit 1
fi

echo "==> Watching workflow run $RUN_ID..."
gh run watch "$RUN_ID" --exit-status

echo "==> Downloading $ARTIFACT_NAME non-interactively to $DEST_DIR ..."
mkdir -p "$DEST_DIR"
rm -rf "$DEST_DIR"/*
gh run download "$RUN_ID" -n "$ARTIFACT_NAME" --dir "$DEST_DIR"

echo "==> Done! Check $DEST_DIR/$APK_FILE"
ls -lh "$DEST_DIR"
