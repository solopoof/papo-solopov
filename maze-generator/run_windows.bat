@echo off
chcp 65001 >nul
cd /d "%~dp0"
java -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -jar "..\dist\maze-generator.jar"
pause
