@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ============================================
echo   QuickClick Suite 一键构建
echo   QuickCommons + QuickClick + QuickRunner
echo ============================================
echo.

echo [1/3] 构建 QuickCommons 共享模块...
cd QuickCommons
call mvn clean install -DskipTests -q
if %ERRORLEVEL% NEQ 0 ( echo [ERROR] QuickCommons 构建失败! & exit /b 1 )
echo [OK] QuickCommons 完成
cd ..

echo.
echo [2/3] 构建 QuickClick 录制器...
cd QuickClick
call mvn clean package -DskipTests -q
if %ERRORLEVEL% NEQ 0 ( echo [ERROR] QuickClick 构建失败! & exit /b 1 )
echo [OK] QuickClick 完成
cd ..

echo.
echo [3/3] 构建 QuickRunner 执行器...
cd QuickRunner
call mvn clean package -DskipTests -q
if %ERRORLEVEL% NEQ 0 ( echo [ERROR] QuickRunner 构建失败! & exit /b 1 )
echo [OK] QuickRunner 完成
cd ..

echo.
echo ============================================
echo   全部构建完成!
echo.
echo   QuickClick:  QuickClick\target\quick-click-1.1.0.jar
echo   QuickRunner: QuickRunner\target\quick-runner-1.1.0.jar
echo.
echo   打包 .exe:
echo     cd QuickClick ^&^& build-exe.bat
echo     cd QuickRunner ^&^& build-exe.bat
echo ============================================
