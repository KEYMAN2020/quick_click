@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion
cd /d "%~dp0"
set "JDK_HOME=D:\work\java\jdk-17.0.17_windows-x64_bin\jdk-17.0.17"
set "JAVA_HOME=%JDK_HOME%"
set "PATH=%JDK_HOME%\bin;%PATH%"

:: 自动下载 Maven（如未安装）
set "MVN_ZIP=maven-3.9.9-bin.zip"
set "MVN_DIR=%TEMP%\apache-maven-3.9.9"
set "MVN=%MVN_DIR%\bin\mvn.cmd"
if not exist "%MVN%" (
    echo [INFO] 下载 Maven 3.9.9 ...
    curl -sL "https://dlcdn.apache.org/maven/maven-3/3.9.9/binaries/%MVN_ZIP%" -o "%TEMP%\%MVN_ZIP%"
    powershell -Command "Expand-Archive -Path '%TEMP%\%MVN_ZIP%' -DestinationPath '%TEMP%' -Force"
)

echo [1/4] 编译 QuickCommons ...
cd /d "%~dp0..\QuickCommons"
call "%MVN%" -q clean install
if %ERRORLEVEL% NEQ 0 ( echo [FAIL] QuickCommons 编译失败 && exit /b 1 )

echo [2/4] 编译 QuickClick ...
cd /d "%~dp0"
call "%MVN%" -q clean package
if %ERRORLEVEL% NEQ 0 ( echo [FAIL] QuickClick 编译失败 && exit /b 1 )

echo [3/4] 创建 JRE ...
set "JRE_DIR=target\jre"
if exist "%JRE_DIR%" rmdir /s /q "%JRE_DIR%"
call "%JDK_HOME%\bin\jlink" --no-header-files --no-man-pages --compress=2 ^
    --add-modules java.desktop,java.logging,java.management,java.naming,jdk.unsupported,java.net.http ^
    --output "%JRE_DIR%" 2>nul
if %ERRORLEVEL% NEQ 0 ( echo [WARN] jlink 失败，跳过 )

echo [4/4] 打包 .exe ...
if exist "target\pkg-input" rmdir /s /q "target\pkg-input"
mkdir "target\pkg-input"
copy "target\QuickClick.jar" "target\pkg-input\" >nul
if exist "target\installer" rmdir /s /q "target\installer"
call "%JDK_HOME%\bin\jpackage" --name QuickClick ^
    --input target\pkg-input --main-jar QuickClick.jar --main-class com.quickclick.CliMain ^
    --type app-image --win-console --dest target\installer ^
    --runtime-image "%JRE_DIR%" ^
    --app-version 1.1.0 --description "QuickClick 交互式元素录制器" --vendor "QuickClick"
if %ERRORLEVEL% NEQ 0 (
    echo [WARN] jpackage 失败
    echo 可以直接运行: java -jar target\QuickClick.jar
    exit /b 0
)
echo [5/5] 复制 chromedriver ...
set "CD_DIR=%~dp0..\tools\chromedriver"
if exist "%CD_DIR%\chromedriver.exe" (
    copy "%CD_DIR%\chromedriver.exe" "target\installer\QuickClick\" >nul
    echo [OK] chromedriver 已复制到 exe 同目录
)
echo [OK] QuickClick 构建完成! target\installer\QuickClick\QuickClick.exe
echo    可以直接双击 target\installer\QuickClick\QuickClick.exe 启动
exit /b 0
