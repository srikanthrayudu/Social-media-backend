#!/usr/bin/env bash
set -euo pipefail

# Setup helper to prefetch Maven dependencies for all modules and
# create/refresh a Python venv for ml-model so IntelliJ can show
# External Libraries reliably.
#
# Usage:
#   scripts/setup-external-libs.sh [--dry-run] [--sources] [--no-python]
#
# Flags:
#   --dry-run   Print actions without executing heavy network commands
#   --sources   Also download sources and javadocs for Maven deps
#   --no-python Skip Python venv and requirements installation

DRY_RUN=false
WITH_SOURCES=false
PYTHON_ENABLED=true

for arg in "$@"; do
  case "$arg" in
    --dry-run) DRY_RUN=true ;;
    --sources) WITH_SOURCES=true ;;
    --no-python) PYTHON_ENABLED=false ;;
    *) echo "Unknown option: $arg" >&2; exit 1 ;;
  esac
done

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")"/.. && pwd)"
echo "Repo root: $ROOT_DIR"

# Helper to run or echo a command based on DRY_RUN
run_or_echo() {
  if $DRY_RUN; then
    echo "DRY-RUN> $*"
  else
    eval "$@"
  fi
}

# Discover Maven modules (pom.xml up to depth 2 from root)
# Exclude .idea and .git
readarray -t POMS < <(find "$ROOT_DIR" \
  -mindepth 2 -maxdepth 2 \
  -type f -name pom.xml \
  -not -path '*/.git/*' -not -path '*/.idea/*' \
  | sort)

if ((${#POMS[@]}==0)); then
  echo "No Maven pom.xml files found. Skipping Maven setup." >&2
else
  echo "Found ${#POMS[@]} Maven modules:"
  for p in "${POMS[@]}"; do
    echo " - ${p#$ROOT_DIR/}"
  done

  echo "\nPrefetching Maven dependencies (go-offline, skipTests)"
  for POM in "${POMS[@]}"; do
    MOD_DIR="$(dirname "$POM")"
    if [[ -x "$MOD_DIR/mvnw" ]]; then
      MVN_CMD="cd \"$MOD_DIR\" && ./mvnw -q -DskipTests -T 1C dependency:go-offline"
    else
      MVN_CMD="cd \"$MOD_DIR\" && mvn -q -DskipTests -T 1C dependency:go-offline"
    fi
    run_or_echo "$MVN_CMD"

    if $WITH_SOURCES; then
      if [[ -x "$MOD_DIR/mvnw" ]]; then
        SRC_CMD="cd \"$MOD_DIR\" && ./mvnw -q -DdownloadSources -DdownloadJavadocs dependency:resolve"
      else
        SRC_CMD="cd \"$MOD_DIR\" && mvn -q -DdownloadSources -DdownloadJavadocs dependency:resolve"
      fi
      run_or_echo "$SRC_CMD"
    fi
  done
fi

# Python environment for ml-model
if $PYTHON_ENABLED; then
  ML_DIR="$ROOT_DIR/ml-model"
  if [[ -d "$ML_DIR" ]]; then
    echo "\nSetting up Python venv for ml-model"
    VENV_DIR="$ML_DIR/.venv"
    if [[ ! -d "$VENV_DIR" ]]; then
      run_or_echo "python3 -m venv \"$VENV_DIR\""
    fi
    # shellcheck disable=SC1090
    run_or_echo ". \"$VENV_DIR/bin/activate\""
    run_or_echo "pip install --upgrade pip setuptools wheel"
    if [[ -f "$ML_DIR/requirements.txt" ]]; then
      run_or_echo "pip install -r \"$ML_DIR/requirements.txt\""
    else
      echo "requirements.txt not found under ml-model; skipping package install"
    fi
  else
    echo "ml-model directory not found; skipping Python setup"
  fi
else
  echo "Python setup disabled via --no-python"
fi

cat <<'EOF'

Next steps in IntelliJ IDEA (so External Libraries populate):
1) File > Open > select the repo root.
2) View > Tool Windows > Maven > '+' (Attach Maven Project) and add each pom.xml you want indexed.
   - Alternatively enable Auto-Reload in the Maven tool window.
3) For Python: Settings (Ctrl+Alt+S) > Python Interpreter > Add > Existing env,
   point to ml-model/.venv/bin/python and apply.

Verification:
- Maven: In the Maven tool window, each module should list Dependencies; also check External Libraries.
- Python: In Project view, External Libraries should show the venv site-packages.
EOF

