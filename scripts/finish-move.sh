#!/usr/bin/env bash
# Run once from the host after closing the IDE, when backend/.git is still present.
set -euo pipefail
cd "$(dirname "$0")/.."
root=$(pwd -P)
if [[ -d .git && ! -e backend/.git ]]; then
  git status -sb
  exit 0
fi
[[ -d backend/.git && ! -L backend/.git ]] || { echo "Falta backend/.git"; exit 1; }
[[ ! -e .git && ! -L .git ]] || { echo "Destino .git ocupado o protegido. No se modificó nada."; exit 1; }
[[ $(git -C backend rev-parse --show-toplevel) == "$root" ]]
[[ $(git -C backend worktree list --porcelain | grep -c '^worktree ') == 1 ]]
[[ $(git -C backend branch --show-current) == feature/inventory-orders ]]
[[ -z $(git -C backend status --porcelain) && ! -e backend/.git/index.lock ]]
before=$(git -C backend show-ref)
remote=$(git -C backend remote -v)
git -C backend fsck --full
mv -nT backend/.git .git
[[ ! -e backend/.git && -d .git ]]
git config --local --unset core.worktree
[[ $(git rev-parse --show-toplevel) == "$root" ]]
[[ $(git show-ref) == "$before" && $(git remote -v) == "$remote" ]]
git worktree list
git status -sb
