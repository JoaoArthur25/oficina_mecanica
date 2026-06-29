@echo off
REM Executa o sistema (precisa de Java 17+ instalado).
cd /d "%~dp0"
java -jar oficina.jar
if errorlevel 1 (
    echo.
    echo Falha ao executar. Verifique se o Java 17+ esta instalado: java -version
    pause
)
