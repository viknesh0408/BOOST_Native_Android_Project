@echo off
title BOOST Classic - Online Multiplayer Server
cd /d "%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -File "start-online-tunnel.ps1"
pause
