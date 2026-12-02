@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
  echo Ошибка: для сборки нужна Java 21 JDK.
  exit /b 1
)
where mvn >nul 2>nul
if errorlevel 1 (
  echo Ошибка: для сборки нужен Maven 3.9 или новее.
  exit /b 1
)

java -version
call mvn -B clean package
if errorlevel 1 exit /b %errorlevel%

set "JAR=%~dp0target\ParticleEffects-1.0.0.jar"
if not exist "%JAR%" (
  echo Ошибка: не найден собранный JAR: %JAR%
  exit /b 1
)
echo Сборка готова: %JAR%

if not "%~1"=="" (
  if not exist "%~1\plugins" mkdir "%~1\plugins"
  copy /Y "%JAR%" "%~1\plugins\ParticleEffects-1.0.0.jar" >nul
  if errorlevel 1 exit /b 1
  echo Плагин установлен в: %~1\plugins\ParticleEffects-1.0.0.jar
  echo Перезапустите сервер. LuckPerms должен быть установлен; EssentialsX нужен для vanish-интеграции.
)
endlocal
