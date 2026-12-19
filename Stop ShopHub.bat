@echo off
cd /d "%~dp0"
docker compose down
echo ShopHub is stopped. Your orders are kept for next time.
pause
