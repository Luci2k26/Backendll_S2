@echo off
call mvnw.cmd clean verify
echo.
echo Reporte de pruebas : target\surefire-reports\
echo Cobertura (HTML)   : target\site\jacoco\index.html
