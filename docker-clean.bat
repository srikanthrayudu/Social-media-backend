@echo off
echo ======================================
echo Cleaning Docker Environment
echo ======================================
echo.

echo Stopping and removing all containers, networks, and volumes...
docker-compose down -v

echo.
echo Removing all unused Docker images...
docker image prune -f

echo.
echo Docker environment cleaned.
echo.

