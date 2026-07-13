@echo off
echo ============================================
echo   HERMES - Compilando...
echo ============================================

:: Crear carpeta bin si no existe
if not exist bin mkdir bin

:: Compilar
javac -cp "lib/*" -d bin src/hermes/*.java

if %errorlevel% neq 0 (
    echo.
    echo ERROR: Fallo la compilacion. Verifica que JOGL este en lib/
    pause
    exit /b 1
)

echo.
echo ============================================
echo   HERMES - Ejecutando...
echo ============================================
java -cp "bin;lib/*" -Djava.library.path=lib hermes.Main

pause
