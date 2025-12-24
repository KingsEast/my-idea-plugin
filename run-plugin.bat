@echo off
REM 插件开发环境启动脚本 (Windows)
REM 此脚本用于快速启动 IntelliJ IDEA 沙箱环境并加载插件

echo ===================================
echo  my-idea-plugin 开发环境启动脚本
echo ===================================
echo.

REM 检查 Java 版本
echo 🔍 检查 Java 环境...

REM 查找可用的 Java 17+ 版本
set JAVA_17_PLUS=

REM 检查常见的 Java 安装路径
set JAVA_CANDIDATES=C:\Program Files\Java\jdk-21;C:\Program Files\Java\jdk-17;C:\Program Files\Eclipse Adoptium\jdk-21;%USERPROFILE%\.sdkman\candidates\java\21.0.2-tem

for %%p in (%JAVA_CANDIDATES%) do (
    if exist "%%p\bin\java.exe" (
        set JAVA_17_PLUS=%%p
        goto :found_java
    )
)

REM 如果没有找到 Java 17+
echo ⚠️  未找到 Java 17+ 安装
echo.
echo 请手动设置 JAVA_HOME 环境变量，例如：
echo   set JAVA_HOME=C:\Program Files\Java\jdk-21
echo.
echo 或者下载并安装 Java 17+：
echo   https://adoptium.net/
echo.
pause
exit /b 1

:found_java
set JAVA_HOME=%JAVA_17_PLUS%
echo ✅ 找到 Java 安装：%JAVA_HOME%

REM 显示 Java 版本
"%JAVA_HOME%\bin\java" -version

echo.
echo 📦 准备启动 IntelliJ IDEA 开发环境...
echo    - 首次运行会下载 IDEA 平台和依赖（可能需要 5-15 分钟）
echo    - 插件将自动加载到沙箱 IDEA 实例中
echo    - 使用 Ctrl+C 可以停止 IDEA
echo.

REM 询问是否需要调试模式
set /p DEBUG_MODE="是否启用调试模式？(y/N): "

if /i "%DEBUG_MODE%"=="y" (
    echo 🐛 调试模式已启用
    echo    - 调试端口：5005
    echo    - 在 IDE 中配置 Remote JVM Debug 连接到 localhost:5005
    echo.
    gradlew.bat runIde --debug-jvm
) else (
    echo 🚀 启动 IDEA...
    echo.
    gradlew.bat runIde
)

pause
@echo off
REM 插件开发环境启动脚本 (Windows)
REM 此脚本用于快速启动 IntelliJ IDEA 沙箱环境并加载插件

echo ===================================
echo  my-idea-plugin 开发环境启动脚本
echo ===================================
echo.

REM 检查 Java 版本
echo 🔍 检查 Java 环境...

REM 查找可用的 Java 17+ 版本
set JAVA_17_PLUS=

REM 检查常见的 Java 安装路径
set JAVA_CANDIDATES=C:\Program Files\Java\jdk-21;C:\Program Files\Java\jdk-17;C:\Program Files\Eclipse Adoptium\jdk-21;%USERPROFILE%\.sdkman\candidates\java\21.0.2-tem

for %%p in (%JAVA_CANDIDATES%) do (
    if exist "%%p\bin\java.exe" (
        set JAVA_17_PLUS=%%p
        goto :found_java
    )
)

REM 如果没有找到 Java 17+
echo ⚠️  未找到 Java 17+ 安装
echo.
echo 请手动设置 JAVA_HOME 环境变量，例如：
echo   set JAVA_HOME=C:\Program Files\Java\jdk-21
echo.
echo 或者下载并安装 Java 17+：
echo   https://adoptium.net/
echo.
pause
exit /b 1

:found_java
set JAVA_HOME=%JAVA_17_PLUS%
echo ✅ 找到 Java 安装：%JAVA_HOME%

REM 显示 Java 版本
"%JAVA_HOME%\bin\java" -version

echo.
echo 📦 准备启动 IntelliJ IDEA 开发环境...
echo    - 首次运行会下载 IDEA 平台和依赖（可能需要 5-15 分钟）
echo    - 插件将自动加载到沙箱 IDEA 实例中
echo    - 使用 Ctrl+C 可以停止 IDEA
echo.

REM 询问是否需要调试模式
set /p DEBUG_MODE="是否启用调试模式？(y/N): "

if /i "%DEBUG_MODE%"=="y" (
    echo 🐛 调试模式已启用
    echo    - 调试端口：5005
    echo    - 在 IDE 中配置 Remote JVM Debug 连接到 localhost:5005
    echo.
    gradlew.bat runIde --debug-jvm
) else (
    echo 🚀 启动 IDEA...
    echo.
    gradlew.bat runIde
)

pause
