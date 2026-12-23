@echo off
cd /d "%~dp0"
call gradlew.bat build
if errorlevel 1 (
    echo No se pudo compilar. Revisa que tengas JDK 17 instalado.
) else (
    echo Listo: build\libs\waterinventory-1.0.0.jar
)
pause
