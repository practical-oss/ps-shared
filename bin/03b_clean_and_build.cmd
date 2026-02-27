@echo off

cd ../module
call ..\gradlew clean
call ..\gradlew build

pause
