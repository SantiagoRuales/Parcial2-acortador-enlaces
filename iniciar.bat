@echo off
title Acortador de Enlaces - Iniciando...
color 0A
cls

echo ================================================
echo      ACORTADOR DE ENLACES - INICIO RAPIDO
echo ================================================
echo.

echo [1/3] Iniciando Redis (WSL)...
wsl -e bash -c "redis-server --daemonize yes 2>/dev/null; redis-cli ping" 2>nul
echo.

echo [2/3] Iniciando Backend (Java Spring Boot)...
echo      Espera ~20 segundos hasta ver "Tomcat started on port 8080"
echo.
start "BACKEND - Spring Boot :8080" cmd /k "cd /d %~dp0backend && mvn spring-boot:run"

echo [3/3] Iniciando Frontend (React)...
start "FRONTEND - React :3000" cmd /k "cd /d %~dp0frontend && npm run dev"

echo.
echo ================================================
echo  Cuando el backend diga "Tomcat started on port 8080"
echo  abre tu navegador en: http://localhost:3000
echo ================================================
echo.
pause
