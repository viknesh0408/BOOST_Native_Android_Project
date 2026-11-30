@echo off
title BOOST Multiplayer Backend
echo ===================================================
echo   Starting BOOST Multiplayer Backend Server...
echo   Running at http://localhost:8085
echo ===================================================
cd /d "%~dp0backend"
mvn spring-boot:run
pause
