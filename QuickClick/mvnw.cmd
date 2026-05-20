@REM Maven Wrapper Startup Script
@REM Auto-downloads Maven 3.9.6 from Maven Central
@setlocal
@cd /d %~dp0
@set JAVA_HOME=D:\work\java\jdk-17.0.17_windows-x64_bin\jdk-17.0.17
@set MAVEN_VERSION=3.9.6
@set MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%
@set MAVEN_ZIP=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%-bin.zip

@if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    @echo Downloading Maven %MAVEN_VERSION%...
    @if not exist "%MAVEN_ZIP%" (
        @powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile '%MAVEN_ZIP%'"
    )
    @echo Extracting Maven...
    @powershell -Command "Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath '%USERPROFILE%\.m2\wrapper\dists' -Force"
)
@"%MAVEN_HOME%\bin\mvn.cmd" %*
