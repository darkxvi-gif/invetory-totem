@echo off
setlocal
set WRAPPER_JAR=%~dp0gradle\wrapper\gradle-wrapper.jar
if not exist "%WRAPPER_JAR%" (
    echo Downloading Gradle wrapper...
    powershell -Command "Invoke-WebRequest -Uri 'https://github.com/nicowillis/gradle-wrapper/raw/main/gradle-wrapper.jar' -OutFile '%WRAPPER_JAR%'"
)
java -jar "%WRAPPER_JAR%" %*
