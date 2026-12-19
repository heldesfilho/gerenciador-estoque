@echo off
rem Compila e executa o programa. Le as credenciais do arquivo .env (se existir).
setlocal EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0"

if exist .env (
  for /f "usebackq eol=# tokens=1,* delims==" %%A in (".env") do set "%%A=%%B"
)

set JAR=
for %%F in (lib\mysql-connector-j-*.jar) do set JAR=%%F
if "%JAR%"=="" (
  echo Driver MySQL nao encontrado em lib\. Veja o README ^(secao Instalacao^).
  exit /b 1
)

if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out -cp "%JAR%" @sources.txt
del sources.txt
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "out;%JAR%" Main
