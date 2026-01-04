#!/bin/bash
################################################################################
# Run Social Graph Service Locally (for debugging)
################################################################################
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
SERVICE_NAME="social-graph-service"
SERVICE_DIR="$PROJECT_ROOT/$SERVICE_NAME"
LOG_DIR="$PROJECT_ROOT/logs/local"
LOG_FILE="$LOG_DIR/$SERVICE_NAME.log"
PID_FILE="$LOG_DIR/$SERVICE_NAME.pid"
PORT=8086

source "$SCRIPT_DIR/_common.sh"

case "${1:-}" in
    --background|-b) do_run_background ;;
    --stop|-s) do_stop ;;
    --logs|-l) do_logs ;;
    --status) do_status ;;
    --help|-h) show_help ;;
    *) do_run_foreground ;;
esac

