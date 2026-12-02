#!/bin/bash

# Fails when the generated documentation (docs/modules/ROOT/nav.adoc and docs/modules/ROOT/pages/includes)
# differs from what is committed. Run it after './mvnw -pl docs -am install -DskipTests'.
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"

if [[ -n "$(git status --porcelain -- docs)" ]]; then
  echo "::error::The generated documentation is out of date. Run './mvnw -pl docs -am install -DskipTests' and commit the result."
  git status --porcelain -- docs
  git diff -- docs
  exit 1
fi
