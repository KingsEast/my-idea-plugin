#!/bin/bash

# 插件开发环境启动脚本
# 此脚本用于快速启动 IntelliJ IDEA 沙箱环境并加载插件

set -e

echo "==================================="
echo " my-idea-plugin 开发环境启动脚本"
echo "==================================="
echo

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# 检查 Java 版本
echo "🔍 检查 Java 环境..."

# 查找可用的 Java 17+ 版本
JAVA_17_PLUS=""

# 检查常见的 Java 安装路径
JAVA_CANDIDATES=(
    "/opt/homebrew/Cellar/openjdk/21.0.2/libexec/openjdk.jdk/Contents/Home"
    "/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
    "$HOME/.sdkman/candidates/java/21.0.2-tem"
    "$HOME/.sdkman/candidates/java/17.0.6-zulu"
    "$HOME/.qoder/extensions/redhat.java-1.50.0-darwin-arm64/jre/21.0.9-macosx-aarch64"
    "/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home"
    "/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home"
)

# 遍历候选路径
for java_path in "${JAVA_CANDIDATES[@]}"; do
    if [ -d "$java_path" ]; then
        JAVA_17_PLUS="$java_path"
        break
    fi
done

# 如果找到了 Java 17+，设置 JAVA_HOME
if [ -n "$JAVA_17_PLUS" ]; then
    export JAVA_HOME="$JAVA_17_PLUS"
    echo "✅ 找到 Java 安装：$JAVA_HOME"
else
    echo "⚠️  未找到 Java 17+ 安装"
    echo
    echo "请手动设置 JAVA_HOME 环境变量，例如："
    echo "  export JAVA_HOME=/path/to/jdk-21"
    echo
    echo "或者安装 Java 17+："
    echo "  brew install openjdk@21"
    echo
    exit 1
fi

# 显示 Java 版本
"$JAVA_HOME/bin/java" -version

echo
echo "📦 准备启动 IntelliJ IDEA 开发环境..."
echo "   - 首次运行会下载 IDEA 平台和依赖（可能需要 5-15 分钟）"
echo "   - 插件将自动加载到沙箱 IDEA 实例中"
echo "   - 使用 Ctrl+C 可以停止 IDEA"
echo

# 询问是否需要调试模式
read -p "是否启用调试模式？(y/N) " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "🐛 调试模式已启用"
    echo "   - 调试端口：5005"
    echo "   - 在 IDE 中配置 Remote JVM Debug 连接到 localhost:5005"
    echo
    ./gradlew runIde --debug-jvm
else
    echo "🚀 启动 IDEA..."
    echo
    ./gradlew runIde
fi
#!/bin/bash

# 插件开发环境启动脚本
# 此脚本用于快速启动 IntelliJ IDEA 沙箱环境并加载插件

set -e

echo "==================================="
echo " my-idea-plugin 开发环境启动脚本"
echo "==================================="
echo

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "$SCRIPT_DIR"

# 检查 Java 版本
echo "🔍 检查 Java 环境..."

# 查找可用的 Java 17+ 版本
JAVA_17_PLUS=""

# 检查常见的 Java 安装路径
JAVA_CANDIDATES=(
    "/opt/homebrew/Cellar/openjdk/21.0.2/libexec/openjdk.jdk/Contents/Home"
    "/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
    "$HOME/.sdkman/candidates/java/21.0.2-tem"
    "$HOME/.sdkman/candidates/java/17.0.6-zulu"
    "$HOME/.qoder/extensions/redhat.java-1.50.0-darwin-arm64/jre/21.0.9-macosx-aarch64"
    "/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home"
    "/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home"
)

# 遍历候选路径
for java_path in "${JAVA_CANDIDATES[@]}"; do
    if [ -d "$java_path" ]; then
        JAVA_17_PLUS="$java_path"
        break
    fi
done

# 如果找到了 Java 17+，设置 JAVA_HOME
if [ -n "$JAVA_17_PLUS" ]; then
    export JAVA_HOME="$JAVA_17_PLUS"
    echo "✅ 找到 Java 安装：$JAVA_HOME"
else
    echo "⚠️  未找到 Java 17+ 安装"
    echo
    echo "请手动设置 JAVA_HOME 环境变量，例如："
    echo "  export JAVA_HOME=/path/to/jdk-21"
    echo
    echo "或者安装 Java 17+："
    echo "  brew install openjdk@21"
    echo
    exit 1
fi

# 显示 Java 版本
"$JAVA_HOME/bin/java" -version

echo
echo "📦 准备启动 IntelliJ IDEA 开发环境..."
echo "   - 首次运行会下载 IDEA 平台和依赖（可能需要 5-15 分钟）"
echo "   - 插件将自动加载到沙箱 IDEA 实例中"
echo "   - 使用 Ctrl+C 可以停止 IDEA"
echo

# 询问是否需要调试模式
read -p "是否启用调试模式？(y/N) " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "🐛 调试模式已启用"
    echo "   - 调试端口：5005"
    echo "   - 在 IDE 中配置 Remote JVM Debug 连接到 localhost:5005"
    echo
    ./gradlew runIde --debug-jvm
else
    echo "🚀 启动 IDEA..."
    echo
    ./gradlew runIde
fi
