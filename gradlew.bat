@echo off
setlocal
set APP_HOME=%~dp0
set CP=%APP_HOME%gradle\wrapper\gradle-wrapper-main-8.10.jar;%APP_HOME%gradle\wrapper\gradle-wrapper-shared-8.10.jar;%APP_HOME%gradle\wrapper\gradle-cli-8.10.jar;%APP_HOME%gradle\wrapper\gradle-core-8.10.jar;%APP_HOME%gradle\wrapper\gradle-files-8.10.jar
java -cp "%CP%" org.gradle.wrapper.GradleWrapperMain %*
