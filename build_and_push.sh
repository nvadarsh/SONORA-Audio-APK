#!/data/data/com.termux/files/usr/bin/bash
set -e

REPO_NAME="${1:-SONORA-Global-Audio}"

echo "==> Initializing SONORA Git repository..."
git init -b main

if [ -z "$(git config --global user.name)" ]; then
  git config --global user.name "nvadarsh"
fi
if [ -z "$(git config --global user.email)" ]; then
  git config --global user.email "nvadarsh@users.noreply.github.com"
fi

git add .
git commit -m "Update v1.2.0: Fix Home banner, TWS Normal toggle, Customization tabs & styles, Visualizer slider, insets, dynamic receiver & media callback" || true

if git remote get-url origin >/dev/null 2>&1; then
  echo "==> Pushing to existing origin..."
  git push -u origin main --force
else
  echo "==> Creating GitHub repo $REPO_NAME and pushing..."
  gh repo create "$REPO_NAME" --public --source=. --remote=origin --push
fi

echo "==> Triggered GitHub Actions APK build! Watching progress..."
sleep 4
gh run watch || true

echo "==> Downloading APK to /sdcard/Download/SONORA ..."
mkdir -p /sdcard/Download/SONORA
gh run download --dir /sdcard/Download/SONORA || true
APK_FOUND="$(find /sdcard/Download/SONORA -name '*.apk' | head -n 1 || true)"
if [ -n "$APK_FOUND" ] && [ "$APK_FOUND" != "/sdcard/Download/SONORA/SONORA-v1.2.0-Pro.apk" ]; then
  cp -f "$APK_FOUND" /sdcard/Download/SONORA/SONORA-v1.2.0-Pro.apk
fi
echo "Done! Check /sdcard/Download/SONORA/SONORA-v1.2.0-Pro.apk"
