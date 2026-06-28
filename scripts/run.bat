@echo off
REM ============================================================
REM  run.bat — Compiler et lancer Club Vidéo (Windows)
REM ============================================================

echo.
echo  ===================================
echo   CLUB VIDEO — Compilation + Lancement
echo  ===================================
echo.

REM Créer le dossier de sortie
if not exist out mkdir out

REM Compilation
echo  [1/2] Compilation en cours...
javac -encoding UTF-8 -cp "lib/mysql-connector-j-9.6.0.jar" -d out -sourcepath src src/clubvideo/Main.java

if %ERRORLEVEL% neq 0 (
    echo.
    echo  [ERREUR] La compilation a échoué. Vérifiez que Java JDK est installé.
    echo  Téléchargez JDK 17+ sur : https://adoptium.net
    pause
    exit /b 1
)

echo  [2/2] Lancement de l'application...
echo.
java -cp "out;lib/mysql-connector-j-9.6.0.jar" clubvideo.Main

pause
