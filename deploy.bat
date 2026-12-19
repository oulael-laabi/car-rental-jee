@echo off
setlocal
REM ---------------------------------------------------------------------------
REM  deploy.bat - compile le projet et le déploie sur Tomcat 9
REM
REM  Utilisation (depuis n'importe quel dossier) :
REM      set JAVA_HOME=C:\chemin\vers\jdk-17
REM      set CATALINA_HOME=C:\chemin\vers\apache-tomcat-9
REM      deploy.bat
REM
REM  Prérequis : MySQL démarré (XAMPP), base car_rental importée,
REM  src\main\resources\db.properties créé à partir de db.properties.example.
REM ---------------------------------------------------------------------------

REM Toujours travailler depuis le dossier du projet (celui de ce script)
cd /d "%~dp0"

echo.
echo === Verification de l'environnement
if "%JAVA_HOME%"=="" (
  echo [erreur] JAVA_HOME n'est pas defini. Exemple : set JAVA_HOME=C:\...\jdk-17
  goto :fail
)
if not exist "%JAVA_HOME%\bin\javac.exe" (
  echo [erreur] %JAVA_HOME% ne contient pas javac.exe : il faut un JDK, pas un JRE.
  goto :fail
)
if "%CATALINA_HOME%"=="" (
  echo [erreur] CATALINA_HOME n'est pas defini. Exemple : set CATALINA_HOME=C:\...\apache-tomcat-9.0.x
  goto :fail
)
if not exist "src\main\resources\db.properties" (
  echo [erreur] src\main\resources\db.properties manquant : copiez db.properties.example et renseignez MySQL.
  goto :fail
)
echo     JAVA_HOME     = %JAVA_HOME%
echo     CATALINA_HOME = %CATALINA_HOME%

echo.
echo === Compilation (mvn clean package)
call mvn -q clean package
if errorlevel 1 (
  echo [erreur] Echec de la compilation Maven. Lisez la PREMIERE erreur ci-dessus.
  goto :fail
)
if not exist "target\car-rental-jee.war" (
  echo [erreur] target\car-rental-jee.war introuvable.
  goto :fail
)

echo.
echo === Arret de Tomcat
call "%CATALINA_HOME%\bin\shutdown.bat" >nul 2>&1
REM Laisser Tomcat liberer le port et les fichiers
ping -n 6 127.0.0.1 >nul

echo.
echo === Deploiement
if exist "%CATALINA_HOME%\webapps\car-rental-jee.war" del /q "%CATALINA_HOME%\webapps\car-rental-jee.war"
if exist "%CATALINA_HOME%\webapps\car-rental-jee" rmdir /s /q "%CATALINA_HOME%\webapps\car-rental-jee"
copy /y "target\car-rental-jee.war" "%CATALINA_HOME%\webapps\car-rental-jee.war" >nul
if errorlevel 1 (
  echo [erreur] Copie impossible : Tomcat tient peut-etre encore le fichier. Relancez le script.
  goto :fail
)
REM Attention : pas de "->" dans un echo, cmd le prendrait pour une redirection vers un fichier
echo     target\car-rental-jee.war copie dans %CATALINA_HOME%\webapps

echo.
echo === Photos des vehicules de demo (sql\photos)
REM Meme dossier que PhotoStockage par defaut ; si upload.dir est change dans db.properties,
REM faire  set UPLOAD_DIR=...  avant de lancer ce script.
if "%UPLOAD_DIR%"=="" set "UPLOAD_DIR=%USERPROFILE%\car-rental-uploads"
if not exist "%UPLOAD_DIR%" mkdir "%UPLOAD_DIR%"
REM Seulement les fichiers absents : une photo deja presente n'est jamais ecrasee
for %%F in ("sql\photos\*.jpg") do if not exist "%UPLOAD_DIR%\%%~nxF" copy /y "%%F" "%UPLOAD_DIR%\" >nul
echo     photos disponibles dans %UPLOAD_DIR%

echo.
echo === Demarrage de Tomcat
call "%CATALINA_HOME%\bin\startup.bat"

echo.
echo === Termine
echo     Ouvrez http://localhost:PORT/car-rental-jee  (PORT = 8080 par defaut, voir conf\server.xml)
echo     Comptes de demo : voir README.md
echo     En cas d'erreur 404 ou 500 : %CATALINA_HOME%\logs\catalina.*.log, premiere ligne GRAVE/SEVERE
goto :eof

:fail
echo.
echo === Deploiement annule
exit /b 1
