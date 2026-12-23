#!/data/data/com.termux/files/usr/bin/bash
set -e

REPO_NAME="${1:-SONORA-Audio-APK}"

echo "=== SONORA GitHub Actions APK Builder ==="

if ! command -v git >/dev/null 2>&1; then
  echo "Installing git..."
  pkg install -y git
fi

if ! command -v gh >/dev/null 2>&1; then
  echo "Installing GitHub CLI (gh)..."
  pkg install -y gh
fi

if ! gh auth status >/dev/null 2>&1; then
  echo "Please log in to GitHub first:"
  gh auth login
fi

if [ -z "$(git config --global user.name)" ]; then
  git config --global user.name "SONORA Builder"
fi
if [ -z "$(git config --global user.email)" ]; then
  git config --global user.email "sonora@users.noreply.github.com"
fi

if [ ! -d ".git" ]; then
  git init -b main
fi

git add .
git commit -m "Build SONORA APK" || true

if ! git remote get-url origin >/dev/null 2>&1; then
  gh repo create "$REPO_NAME" --public --source=. --remote=origin --push
else
  git push -u origin main --force
fi

echo ""
echo "Pushed! Watching GitHub Actions build..."
sleep 4
gh run watch --exit-status || true

echo ""
echo "Done! Download your APK from GitHub Releases or run:"
echo "  gh run download -n SONORA-APK -D /sdcard/Download/SONORA"
