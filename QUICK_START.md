# 快速入门指南

5 分钟快速上手 my-idea-plugin 插件的安装和使用。

## 前置准备（1 分钟）

### 检查 Java 版本

```bash
java -version
```

**要求：** Java 17 或更高版本

**如果版本过低：**
```bash
# macOS 使用 Homebrew
brew install openjdk@21

# 设置 JAVA_HOME
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
```

## 方式 1：快速运行（推荐，2 分钟）

### 步骤 1：运行脚本

```bash
cd /Users/fransico.wang/Desktop/gitworkspace/my-idea-plugin
./run-plugin.sh
```

**Windows 用户：**
```cmd
run-plugin.bat
```

### 步骤 2：等待启动

- 首次运行会下载依赖（5-15 分钟）
- 后续运行只需 30 秒左右
- 自动启动 IntelliJ IDEA 沙箱环境

### 步骤 3：验证插件

IDEA 启动后：
1. 检查 `Settings > Plugins`，确认 "my-idea-plugin" 已安装
2. 打开测试文件验证功能（见下方）

## 方式 2：手动安装（3 分钟）

### 步骤 1：构建插件

```bash
cd /Users/fransico.wang/Desktop/gitworkspace/my-idea-plugin
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
./gradlew buildPlugin
```

### 步骤 2：找到插件包

```bash
ls -lh build/distributions/
# 查找 my-idea-plugin-0.0.1.zip
```

### 步骤 3：在 IDEA 中安装

1. 打开 IntelliJ IDEA
2. `Settings > Plugins > ⚙️ > Install Plugin from Disk...`
3. 选择 `build/distributions/my-idea-plugin-0.0.1.zip`
4. 重启 IDEA

## 功能验证（2 分钟）

### 准备测试文件

插件已提供测试示例，位于 `test-examples/` 目录。

### Java → YAML 导航

1. **打开文件：**
   ```
   test-examples/naf-xx-case/src/main/java/com/nio/dd/naf/otdbff/cases/api/UserApiTest.java
   ```

2. **查看导航图标：**
   - 在 `@Test` 方法（如 `testCreateUser`）左侧
   - 应显示一个导航图标（箭头或链接图标）

3. **点击跳转：**
   - 点击导航图标
   - 自动跳转到对应 YAML 文件：
     ```
     test-examples/naf-xx-case/src/test/resources/case/UserApiTest/testCreateUser.yaml
     ```

### YAML → Java 导航

1. **打开 YAML 文件：**
   ```
   test-examples/naf-xx-case/src/test/resources/case/UserApiTest/testCreateUser.yaml
   ```

2. **触发跳转：**
   - **macOS:** `Cmd + Ctrl + Up`
   - **Windows/Linux:** `Ctrl + Alt + Home`
   - **或右键菜单:** `Go To > Related Symbol...`

3. **选择目标：**
   - 显示相关的 Java 方法列表
   - 选择 `testCreateUser()` 方法
   - 跳转到 Java 文件

## 常见问题

### ❌ Gradle 报错 "requires JVM 17"

**解决：**
```bash
export JAVA_HOME=/path/to/jdk-21
./run-plugin.sh
```

### ❌ 看不到导航图标

**检查：**
1. Java 类包名是否以 `com.nio.dd.naf.otdbff.cases.api` 开头
2. 方法是否有 `@Test` 注解
3. YAML 文件路径是否符合规范

### ❌ 依赖下载失败

**解决：**

编辑 `settings.gradle.kts`，使用镜像：
```kotlin
pluginManagement {
    repositories {
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        gradlePluginPortal()
        mavenCentral()
    }
}
```

## 下一步

- 📖 阅读完整的 [验证指南](VERIFICATION_GUIDE.md)
- 📁 查看 [测试示例说明](test-examples/README.md)
- 🔧 了解如何自定义路径映射规则

## 需要帮助？

- 查看 [VERIFICATION_GUIDE.md](VERIFICATION_GUIDE.md) 获取详细故障排除
- 查看 IDEA 日志：`Help > Show Log in Finder/Explorer`
- 提交 Issue：https://github.com/KingsEast/my-idea-plugin/issues

---

**文档版本：** 1.0  
**最后更新：** 2025-12-24
