#!/data/data/com.termux/files/usr/bin/bash
set -e

REPO_NAME="${1:-SONORA-Global-Audio}"
ARTIFACT_NAME="SONORA-v1.3.0-Pro-APK"
APK_FILE="SONORA-v1.3.0-Pro.apk"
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
git commit -m "Update v1.3.0 Pro: Pure Compose 3D knobs, beveled tiles, Visualizer wave ribbon/dropdown/fullscreen, XML vector branding, Node 24 CI" || true

if git remote get-url origin >/dev/null 2>&1; then
  echo "==> Pushing to existing origin..."
  git push -u origin main --force
else
  echo "==> Creating GitHub repo $REPO_NAME and pushing..."
  gh repo create "$REPO_NAME" --public --source=. --remote=origin --push
fi

echo "==> Triggered GitHub Actions APK build! Waiting for run ID..."
sleep 6
RUN_ID="$(gh run list --branch main --limit 1 --json databaseId --jq '.[0].databaseId' || true)"

if [ -n "$RUN_ID" ]; then
  echo "==> Watching workflow run $RUN_ID..."
  gh run watch "$RUN_ID" --exit-status
else
  echo "==> Watching latest workflow run..."
  gh run watch --exit-status
fi

echo "==> Downloading $ARTIFACT_NAME non-interactively to $DEST_DIR ..."
mkdir -p "$DEST_DIR"
rm -f "$DEST_DIR/$APK_FILE"

if [ -n "$RUN_ID" ]; then
  gh run download "$RUN_ID" -n "$ARTIFACT_NAME" --dir "$DEST_DIR" || true
fi

APK_FOUND="$(find "$DEST_DIR" -name '*.apk' -type f | head -n 1 || true)"
if [ -z "$APK_FOUND" ]; then
  echo "==> Falling back to latest GitHub Release download..."
  gh release download latest --pattern '*.apk' --dir "$DEST_DIR" --clobber || true
  APK_FOUND="$(find "$DEST_DIR" -name '*.apk' -type f | head -n 1 || true)"
fi

if [ -n "$APK_FOUND" ] && [ "$APK_FOUND" != "$DEST_DIR/$APK_FILE" ]; then
  cp -f "$APK_FOUND" "$DEST_DIR/$APK_FILE"
fi

if [ -f "$DEST_DIR/$APK_FILE" ]; then
  echo "==> Done! APK saved to $DEST_DIR/$APK_FILE"
  ls -lh "$DEST_DIR/$APK_FILE"
else
  echo "==> Warning: APK file not found in $DEST_DIR. Check GitHub Releases."
  exit 1
fi
