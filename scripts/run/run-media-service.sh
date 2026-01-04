#!/bin/bash
esac
    *) do_run_foreground ;;
    --help|-h) show_help ;;
    --status) do_status ;;
    --logs|-l) do_logs ;;
    --stop|-s) do_stop ;;
    --background|-b) do_run_background ;;
case "${1:-}" in

source "$SCRIPT_DIR/_common.sh"

PORT=8082
PID_FILE="$LOG_DIR/$SERVICE_NAME.pid"
LOG_FILE="$LOG_DIR/$SERVICE_NAME.log"
LOG_DIR="$PROJECT_ROOT/logs/local"
SERVICE_DIR="$PROJECT_ROOT/$SERVICE_NAME"
SERVICE_NAME="media-service"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

set -e
################################################################################
# Run Media Service Locally (for debugging)
################################################################################

