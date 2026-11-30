@echo off
title Build BOOST Backend
echo ===================================================
echo   Packaging BOOST Multiplayer Backend JAR...
echo ===================================================
cd /d "%~dp0backend"
mvn clean package
echo.
echo Backend JAR generated in backend\target\boost-backend-1.0.0.jar
pause
