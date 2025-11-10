@echo off
echo ========================================
echo Verifying Java 25 Configuration
echo ========================================
echo.

echo 1. Checking Java Version...
java -version 2>&1 | findstr "version"
echo.

echo 2. Checking JAVA_HOME...
echo JAVA_HOME=%JAVA_HOME%
echo.

echo 3. Checking pom.xml Java version...
findstr /C:"<java.version>" pom.xml
echo.

echo 4. Checking Dockerfile base images...
findstr /C:"eclipse-temurin" Dockerfile
echo.

echo 5. Checking for any Java 17 references in docs...
findstr /S /I "Java 17" *.md
if %ERRORLEVEL% NEQ 0 (
    echo ✅ No Java 17 references found - All clear!
) else (
    echo ⚠️ Found some Java 17 references - Check output above
)
echo.

echo 6. Verifying Maven can compile with Java 25...
echo Running: mvnw.cmd clean compile
call mvnw.cmd clean compile -DskipTests
if %ERRORLEVEL% EQU 0 (
    echo ✅ Maven compilation successful with Java 25!
) else (
    echo ❌ Maven compilation failed - Check errors above
)
echo.

echo ========================================
echo Verification Complete!
echo ========================================
echo.
echo Summary:
echo - Java Version: Should be 25
echo - pom.xml: Should show ^<java.version^>25^</java.version^>
echo - Dockerfile: Should use eclipse-temurin:25-jdk-alpine
echo - Documentation: Should reference Java 25+ only
echo - Compilation: Should succeed with Java 25
echo.
echo Next Steps:
echo 1. If Java version is not 25, install from: https://adoptium.net/
echo 2. Set JAVA_HOME to Java 25 installation directory
echo 3. Run: mvnw.cmd spring-boot:run
echo 4. Test: curl http://localhost:8087/api/health
echo.
pause

