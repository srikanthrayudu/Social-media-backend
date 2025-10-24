@echo off
REM Comprehensive test script to validate microservices setup

echo ========================================
echo MICROSERVICES COMMUNICATION TEST
echo ========================================
echo.
echo This script validates that all microservices
echo are properly configured to communicate.
echo.

REM Set color codes for output (if supported)
set GREEN=[92m
set RED=[91m
set YELLOW=[93m
set NC=[0m

echo Step 1: Checking Docker Compose Configuration
echo ----------------------------------------
if not exist docker-compose.yml (
    echo %RED%ERROR: docker-compose.yml not found!%NC%
    goto :end
)
echo %GREEN%OK%NC% - docker-compose.yml exists
echo.

echo Step 2: Validating Environment Variables in docker-compose.yml
echo ----------------------------------------
findstr /C:"FEED_ML_BASE_URL" docker-compose.yml >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - FEED_ML_BASE_URL configured
) else (
    echo %RED%FAIL%NC% - FEED_ML_BASE_URL missing
)

findstr /C:"FEED_USER_BASE_URL" docker-compose.yml >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - FEED_USER_BASE_URL configured
) else (
    echo %RED%FAIL%NC% - FEED_USER_BASE_URL missing
)

findstr /C:"FEED_MEDIA_BASE_URL" docker-compose.yml >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - FEED_MEDIA_BASE_URL configured
) else (
    echo %RED%FAIL%NC% - FEED_MEDIA_BASE_URL missing
)

findstr /C:"FEED_BASE_URL" docker-compose.yml >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - FEED_BASE_URL configured (user-service)
) else (
    echo %RED%FAIL%NC% - FEED_BASE_URL missing
)

findstr /C:"SPRING_PROFILES_ACTIVE: docker" docker-compose.yml >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - API Gateway docker profile configured
) else (
    echo %YELLOW%WARNING%NC% - API Gateway docker profile may not be set
)
echo.

echo Step 3: Checking Feed Service Configuration
echo ----------------------------------------
if not exist feed-service\src\main\resources\application.properties (
    echo %RED%ERROR: feed-service application.properties not found!%NC%
    goto :end
)

findstr /C:"feed.ml.base.url" feed-service\src\main\resources\application.properties >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - feed.ml.base.url property configured
) else (
    echo %RED%FAIL%NC% - feed.ml.base.url property missing
)

findstr /C:"feed.user.base.url" feed-service\src\main\resources\application.properties >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - feed.user.base.url property configured
) else (
    echo %RED%FAIL%NC% - feed.user.base.url property missing
)

findstr /C:"feed.media.base.url" feed-service\src\main\resources\application.properties >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - feed.media.base.url property configured
) else (
    echo %RED%FAIL%NC% - feed.media.base.url property missing
)

findstr /C:"management.endpoints.web.exposure.include" feed-service\src\main\resources\application.properties >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - Feed Service actuator configured
) else (
    echo %YELLOW%WARNING%NC% - Feed Service actuator may not be configured
)
echo.

echo Step 4: Checking Actuator Dependencies
echo ----------------------------------------
findstr /C:"spring-boot-starter-actuator" feed-service\pom.xml >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - Feed Service has actuator dependency
) else (
    echo %RED%FAIL%NC% - Feed Service missing actuator dependency
)

findstr /C:"spring-boot-starter-actuator" auth-service\pom.xml >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - Auth Service has actuator dependency
) else (
    echo %RED%FAIL%NC% - Auth Service missing actuator dependency
)

findstr /C:"spring-boot-starter-actuator" api-gateway\pom.xml >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - API Gateway has actuator dependency
) else (
    echo %RED%FAIL%NC% - API Gateway missing actuator dependency
)

findstr /C:"spring-boot-starter-actuator" user-service\pom.xml >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - User Service has actuator dependency
) else (
    echo %YELLOW%WARNING%NC% - User Service may be missing actuator dependency
)

findstr /C:"spring-boot-starter-actuator" media-service\pom.xml >nul 2>&1
if %errorlevel%==0 (
    echo %GREEN%OK%NC% - Media Service has actuator dependency
) else (
    echo %YELLOW%WARNING%NC% - Media Service may be missing actuator dependency
)
echo.

echo Step 5: Checking API Gateway Configuration
echo ----------------------------------------
if exist api-gateway\src\main\resources\application-docker.yml (
    echo %GREEN%OK%NC% - API Gateway docker profile exists
    findstr /C:"uri: http://feed-service" api-gateway\src\main\resources\application-docker.yml >nul 2>&1
    if %errorlevel%==0 (
        echo %GREEN%OK%NC% - Feed Service route uses service name
    ) else (
        echo %RED%FAIL%NC% - Feed Service route may use localhost
    )
    findstr /C:"uri: http://user-service" api-gateway\src\main\resources\application-docker.yml >nul 2>&1
    if %errorlevel%==0 (
        echo %GREEN%OK%NC% - User Service route uses service name
    ) else (
        echo %RED%FAIL%NC% - User Service route may use localhost
    )
) else (
    echo %RED%FAIL%NC% - API Gateway docker profile missing
)
echo.

echo Step 6: Checking Documentation Files
echo ----------------------------------------
if exist MICROSERVICES_COMMUNICATION.md (
    echo %GREEN%OK%NC% - Architecture documentation exists
) else (
    echo %YELLOW%WARNING%NC% - Architecture documentation missing
)

if exist MICROSERVICES_SETUP_SUMMARY.md (
    echo %GREEN%OK%NC% - Setup summary exists
) else (
    echo %YELLOW%WARNING%NC% - Setup summary missing
)

if exist QUICK_START.md (
    echo %GREEN%OK%NC% - Quick start guide exists
) else (
    echo %YELLOW%WARNING%NC% - Quick start guide missing
)

if exist verify-communication.bat (
    echo %GREEN%OK%NC% - Communication verification script exists
) else (
    echo %YELLOW%WARNING%NC% - Verification script missing
)

if exist rebuild-and-start.bat (
    echo %GREEN%OK%NC% - Rebuild script exists
) else (
    echo %YELLOW%WARNING%NC% - Rebuild script missing
)
echo.

echo ========================================
echo CONFIGURATION VALIDATION COMPLETE
echo ========================================
echo.
echo Next Steps:
echo 1. Run: rebuild-and-start.bat
echo 2. Run: verify-communication.bat
echo 3. Check logs: docker-compose logs -f
echo.
echo For detailed information, see:
echo - QUICK_START.md
echo - MICROSERVICES_COMMUNICATION.md
echo - MICROSERVICES_SETUP_SUMMARY.md
echo.

:end
pause

