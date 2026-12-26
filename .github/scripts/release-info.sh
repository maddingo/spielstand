#!/usr/bin/env bash
# Usage: release-info.sh v1.2.3 notes.md
# Checks the tag, prints version=1.2.3 and code=10203, and writes the release notes.
set -euo pipefail

tag=$1
notes=$2

if [[ ! $tag =~ ^v(0|[1-9][0-9]*)\.(0|[1-9][0-9]?)\.(0|[1-9][0-9]?)$ ]]; then
  echo "Tag $tag must look like v1.2.3, with minor and patch below 100." >&2
  exit 1
fi
# Android needs a whole number that grows with every version.
code=$((BASH_REMATCH[1] * 10000 + BASH_REMATCH[2] * 100 + BASH_REMATCH[3]))
if ((code == 0)); then
  echo "v0.0.0 cannot be released; Android version codes start at 1." >&2
  exit 1
fi

if ! git merge-base --is-ancestor "$tag^{commit}" origin/master; then
  echo "Tag $tag is not on master." >&2
  exit 1
fi

written=fastlane/metadata/android/en-US/changelogs/$code.txt
previous=$(git describe --tags --abbrev=0 --match 'v[0-9]*' "$tag^" 2>/dev/null || true)
{
  if [[ -f $written ]]; then
    cat "$written"
    echo
  fi
  if [[ -n $previous ]]; then
    echo "## Changes since $previous"
    echo
    git log --no-merges --pretty='- %s' "$previous..$tag"
  elif [[ ! -f $written ]]; then
    echo "First release."
  fi
} >"$notes"

echo "version=${tag#v}"
echo "code=$code"
