# 插件安装与验证指南

本指南提供了详细的步骤，用于在本地 IntelliJ IDEA 中安装和验证 my-idea-plugin 插件的功能。

## 前置要求

### 1. Java 环境

插件需要 **Java 17 或更高版本** 来构建。

检查当前 Java 版本：
```bash
java -version
```

如果版本低于 17，需要安装更高版本的 JDK。推荐使用：
- **OpenJDK 21**（项目配置的版本）
- Eclipse Temurin
- Azul Zulu

### 2. 设置 JAVA_HOME

**macOS/Linux:**
```bash
# 使用系统中的 Java 21（示例路径，请根据实际情况调整）
export JAVA_HOME=/opt/homebrew/Cellar/openjdk/21.0.2/libexec/openjdk.jdk/Contents/Home

# 或者如果使用 SDKMAN
export JAVA_HOME=~/.sdkman/candidates/java/21.0.x-tem

# 或者使用 Qoder 内置的 JDK
export JAVA_HOME=~/.qoder/extensions/redhat.java-*/jre/*-macosx-aarch64
```

**Windows:**
```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-21
```

### 3. 验证 Gradle 环境

项目使用 Gradle Wrapper，无需单独安装 Gradle。但需要确保网络畅通以下载依赖。

## 方式一：使用 Gradle runIde 任务（推荐开发调试）

此方式会启动一个独立的 IntelliJ IDEA 沙箱环境，插件自动加载。

### 执行步骤

1. **配置 Java 环境**（每次打开新终端都需要）
   ```bash
   cd /Users/fransico.wang/Desktop/gitworkspace/my-idea-plugin
   export JAVA_HOME=/opt/homebrew/Cellar/openjdk/21.0.2/libexec/openjdk.jdk/Contents/Home
   ```

2. **运行插件**
   ```bash
   ./gradlew runIde
   ```

3. **等待构建和启动**
   - 首次运行会下载 IDEA 平台和所有依赖（可能需要 5-15 分钟）
   - 下载完成后会自动启动 IntelliJ IDEA 新实例
   - 插件已预装在此实例中

### 使用便捷脚本

为了简化操作，项目提供了运行脚本：

**macOS/Linux:**
```bash
./run-plugin.sh
```

**Windows:**
```cmd
run-plugin.bat
```

### 优势

- ✅ 无需手动安装插件
- ✅ 独立沙箱环境，不影响日常 IDEA
- ✅ 代码修改后可快速重新运行
- ✅ 支持调试模式

### 调试模式

如需断点调试插件代码：
```bash
./gradlew runIde --debug-jvm
```

然后在 IntelliJ IDEA 中配置 Remote JVM Debug，端口为 5005。

## 方式二：构建并手动安装插件包

此方式将插件安装到您日常使用的 IntelliJ IDEA 中。

### 构建插件

1. **配置 Java 环境**
   ```bash
   cd /Users/fransico.wang/Desktop/gitworkspace/my-idea-plugin
   export JAVA_HOME=/opt/homebrew/Cellar/openjdk/21.0.2/libexec/openjdk.jdk/Contents/Home
   ```

2. **执行构建**
   ```bash
   ./gradlew buildPlugin
   ```

3. **查找生成的插件包**
   ```bash
   ls -lh build/distributions/
   ```
   
   生成的文件名类似：`my-idea-plugin-0.0.1.zip`

### 安装插件

1. **打开 IntelliJ IDEA**

2. **进入插件管理界面**
   - macOS: `IntelliJ IDEA > Preferences > Plugins`
   - Windows/Linux: `File > Settings > Plugins`

3. **从磁盘安装**
   - 点击设置图标 ⚙️
   - 选择 "Install Plugin from Disk..."
   - 浏览到 `build/distributions/my-idea-plugin-0.0.1.zip`
   - 点击 OK

4. **重启 IDEA**
   - 安装完成后会提示重启
   - 点击 "Restart IDE" 按钮

## 常见问题处理

### 问题1：Gradle 报错 "requires JVM 17 or later"

**原因：** 当前环境使用的是 Java 8 或更低版本。

**解决：**
```bash
# 1. 查找系统中可用的 Java 版本
/usr/libexec/java_home -V   # macOS
# 或
ls ~/.sdkman/candidates/java/  # 如果使用 SDKMAN

# 2. 设置 JAVA_HOME 为 Java 17+ 版本
export JAVA_HOME=/path/to/jdk-21

# 3. 验证
java -version
```

### 问题2：插件依赖下载失败

**原因：** 网络问题或防火墙阻止访问 Maven 仓库。

**解决方案 A - 配置代理：**
```bash
# 在 gradle.properties 文件中添加
systemProp.http.proxyHost=your.proxy.host
systemProp.http.proxyPort=8080
systemProp.https.proxyHost=your.proxy.host
systemProp.https.proxyPort=8080
```

**解决方案 B - 使用国内镜像：**

编辑 `settings.gradle.kts`，添加阿里云镜像：
```kotlin
pluginManagement {
    repositories {
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        gradlePluginPortal()
        mavenCentral()
    }
}
```

**解决方案 C - 清理缓存重试：**
```bash
rm -rf ~/.gradle/caches
./gradlew buildPlugin --refresh-dependencies
```

### 问题3：Kotlin 插件无法解析

**错误信息：**
```
Plugin [id: 'org.jetbrains.kotlin.jvm', version: '2.0.0'] was not found
```

**解决：**

确保 `settings.gradle.kts` 配置正确：
```kotlin
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://plugins.gradle.org/m2/")
    }
}

rootProject.name = "my-idea-plugin"
```

然后清理并重新构建：
```bash
rm -rf .gradle build
./gradlew buildPlugin --no-configuration-cache
```

### 问题4：IDEA 启动后看不到插件

**检查步骤：**

1. 打开 `Settings > Plugins`，搜索 "my-idea-plugin"
2. 确认插件已启用（勾选框已选中）
3. 查看 IDEA 日志：`Help > Show Log in Finder/Explorer`
4. 检查是否有错误信息

**常见原因：**
- IDEA 版本不兼容（需要 2025.2 或更高版本）
- 缺少必需的依赖插件（Java、YAML）

## 功能验证

### 1. 基础验证

#### 1.1 确认插件已加载

1. 打开 `Settings > Plugins`
2. 搜索 "my-idea-plugin"
3. 验证：
   - ✅ 插件名称：`my-idea-plugin`
   - ✅ 版本号：`0.0.1`
   - ✅ ID：`com.github.kingseast.myideaplugin`
   - ✅ 状态：已启用

#### 1.2 查看事件日志

打开 `View > Tool Windows > Event Log`，检查是否有插件相关的错误或警告。

### 2. 工具窗口验证

1. 查找工具窗口入口
   - 在 IDE 右侧或底部工具栏查找 "MyToolWindow"
   - 或通过 `View > Tool Windows > MyToolWindow` 菜单打开

2. 验证功能
   - ✅ 工具窗口能正常打开
   - ✅ 界面内容正常显示
   - ✅ 关闭后可以重新打开

### 3. 启动活动验证

MyProjectActivity 会在项目打开时执行。

**验证方法：**

1. 查看 IDEA 日志（`Help > Show Log in Finder`）
2. 搜索 "MyProjectActivity" 相关日志
3. 确认启动方法被调用

### 4. 导航功能验证

这是插件的核心功能，需要准备测试文件。

#### 4.1 准备测试环境

项目已提供测试文件模板（参见下一节）。您需要：

1. 创建符合路径映射规则的 Java 测试类
2. 创建对应的 YAML 配置文件

#### 4.2 Java → YAML 导航测试

1. **打开 Java 测试类**
   - 示例：`com.nio.dd.naf.otdbff.cases.api.UserApiTest`

2. **检查行标记**
   - 在带有 `@Test` 注解的方法左侧查看
   - 应该显示一个导航图标（通常是箭头或链接图标）

3. **测试跳转**
   - 点击导航图标
   - 应该跳转到对应的 YAML 文件
   - 路径格式：`naf-xx-case/src/test/resources/case/UserApiTest/{methodName}.yaml`

4. **验证提示信息**
   - 悬停在导航图标上
   - 应显示目标 YAML 文件的路径或相关提示

#### 4.3 YAML → Java 导航测试

1. **打开 YAML 配置文件**
   - 示例：`naf-xx-case/src/test/resources/case/UserApiTest/testCreateUser.yaml`

2. **触发"转到相关"功能**
   - 方法 1：右键菜单选择 "Go To > Related Symbol..."
   - 方法 2：使用快捷键（macOS: `Cmd+Ctrl+Up`, Windows: `Ctrl+Alt+Home`）

3. **验证跳转**
   - 应显示相关的 Java 测试方法列表
   - 选择目标方法
   - 应正确跳转到 Java 类的对应方法

#### 4.4 双向导航验证

1. 从 Java 方法跳转到 YAML 文件
2. 再从 YAML 文件跳转回 Java 方法
3. 确认能正确返回原位置

## 测试文件准备

### 目录结构示例

```
my-idea-plugin/
├── naf-xx-case/
│   ├── src/
│   │   ├── main/
│   │   │   └── java/
│   │   │       └── com/
│   │   │           └── nio/
│   │   │               └── dd/
│   │   │                   └── naf/
│   │   │                       └── otdbff/
│   │   │                           └── cases/
│   │   │                               └── api/
│   │   │                                   └── UserApiTest.java
│   │   └── test/
│   │       └── resources/
│   │           └── case/
│   │               └── UserApiTest/
│   │                   ├── testCreateUser.yaml
│   │                   ├── testUpdateUser.yaml
│   │                   └── testDeleteUser.yaml
```

### Java 测试类示例

文件路径：`naf-xx-case/src/main/java/com/nio/dd/naf/otdbff/cases/api/UserApiTest.java`

```java
package com.nio.dd.naf.otdbff.cases.api;

import org.junit.Test;

/**
 * User API 测试类
 */
public class UserApiTest {
    
    @Test
    public void testCreateUser() {
        // 创建用户测试
        // 对应 YAML: naf-xx-case/src/test/resources/case/UserApiTest/testCreateUser.yaml
    }
    
    @Test
    public void testUpdateUser() {
        // 更新用户测试
        // 对应 YAML: naf-xx-case/src/test/resources/case/UserApiTest/testUpdateUser.yaml
    }
    
    @Test
    public void testDeleteUser() {
        // 删除用户测试
        // 对应 YAML: naf-xx-case/src/test/resources/case/UserApiTest/testDeleteUser.yaml
    }
}
```

### YAML 配置文件示例

文件路径：`naf-xx-case/src/test/resources/case/UserApiTest/testCreateUser.yaml`

```yaml
# 创建用户测试配置
testCase:
  name: "创建用户"
  description: "测试创建新用户的API接口"
  
request:
  url: "/api/v1/users"
  method: POST
  headers:
    Content-Type: "application/json"
  body:
    username: "testuser"
    email: "test@example.com"
    password: "password123"

expectedResponse:
  status: 201
  body:
    success: true
    userId: "${DYNAMIC}"
```

## 路径映射规则说明

插件使用固定的路径映射规则来关联 Java 测试方法和 YAML 配置文件。

### Java → YAML 映射

**Java 类路径：**
```
{PACKAGE_PREFIX}.{module}.{ClassName}
```

**对应 YAML 路径：**
```
{YAML_ROOT_DIR}/{module}/{ClassName}/{MethodName}.yaml
```

**配置常量：**
- `PACKAGE_PREFIX` = `com.nio.dd.naf.otdbff.cases.api`
- `JAVA_SOURCE_DIR` = `naf-xx-case/src/main/java`
- `YAML_ROOT_DIR` = `naf-xx-case/src/test/resources/case`

### 示例映射

| Java 类 | Java 方法 | YAML 文件路径 |
|---------|----------|--------------|
| `com.nio.dd.naf.otdbff.cases.api.UserApiTest` | `testCreateUser` | `naf-xx-case/src/test/resources/case/UserApiTest/testCreateUser.yaml` |
| `com.nio.dd.naf.otdbff.cases.api.auth.LoginTest` | `testLogin` | `naf-xx-case/src/test/resources/case/auth/LoginTest/testLogin.yaml` |

### 带模块路径的映射

如果 Java 类在 `api` 包之后还有子包（模块），YAML 路径会包含该模块：

**Java 类：**
```
com.nio.dd.naf.otdbff.cases.api.user.profile.ProfileTest
```

**模块路径：**
```
user/profile
```

**YAML 路径：**
```
naf-xx-case/src/test/resources/case/user/profile/ProfileTest/{methodName}.yaml
```

## 验证成功标准

完成以下所有检查项即表示验证成功：

- [ ] 插件在 IDEA 中成功加载，无错误日志
- [ ] 插件信息（名称、版本、ID）显示正确
- [ ] MyToolWindow 工具窗口可以正常打开和使用
- [ ] MyProjectActivity 在项目启动时正确执行（日志中可见）
- [ ] Java 测试方法左侧显示导航图标
- [ ] 点击导航图标能跳转到正确的 YAML 文件
- [ ] YAML 文件中可以触发"转到相关"功能
- [ ] 从 YAML 可以正确跳转到 Java 测试方法
- [ ] Java ↔ YAML 双向导航功能正常工作
- [ ] 无对应 YAML 的 Java 方法不显示导航图标（或显示但提示文件不存在）
- [ ] 无对应 Java 的 YAML 文件不显示相关项（或显示空列表）

## 性能测试

### 大型项目测试

在包含大量测试类和 YAML 文件的项目中测试：

1. 创建 100+ 个测试类
2. 创建 1000+ 个 YAML 文件
3. 观察：
   - 行标记显示速度
   - 跳转响应时间
   - IDE 整体性能影响

### 预期性能指标

- ✅ 行标记显示延迟 < 500ms
- ✅ 跳转响应时间 < 200ms
- ✅ 内存占用增加 < 50MB

## 故障诊断

### 查看日志

**IDEA 日志位置：**
- macOS: `~/Library/Logs/JetBrains/IdeaIC{version}/idea.log`
- Windows: `%USERPROFILE%\AppData\Local\JetBrains\IdeaIC{version}\log\idea.log`
- Linux: `~/.cache/JetBrains/IdeaIC{version}/log/idea.log`

**或通过菜单：**
`Help > Show Log in Finder/Explorer`

### 关键日志搜索词

- `MyProjectActivity` - 启动活动日志
- `PathMapper` - 路径映射日志
- `TestToYamlLineMarkerProvider` - Java→YAML 导航日志
- `YamlToTestGotoRelatedProvider` - YAML→Java 导航日志
- `ERROR` 或 `Exception` - 错误信息

### 启用调试日志

在 `Help > Diagnostic Tools > Debug Log Settings` 中添加：
```
#com.github.kingseast.myideaplugin
```

然后重新执行操作，查看详细日志。

## 下一步

### 功能扩展建议

- [ ] 支持自定义路径映射规则配置
- [ ] 添加批量创建 YAML 文件的工具
- [ ] 支持 YAML 文件模板自动生成
- [ ] 添加路径映射规则验证工具

### 贡献指南

如果您在使用过程中发现问题或有改进建议：

1. 查看项目 Issues
2. 提交 Bug Report 或 Feature Request
3. 贡献代码通过 Pull Request

---

**文档版本：** 1.0  
**最后更新：** 2025-12-24  
**维护者：** kingseast
# 插件安装与验证指南

本指南提供了详细的步骤，用于在本地 IntelliJ IDEA 中安装和验证 my-idea-plugin 插件的功能。

## 前置要求

### 1. Java 环境

插件需要 **Java 17 或更高版本** 来构建。

检查当前 Java 版本：
```bash
java -version
```

如果版本低于 17，需要安装更高版本的 JDK。推荐使用：
- **OpenJDK 21**（项目配置的版本）
- Eclipse Temurin
- Azul Zulu

### 2. 设置 JAVA_HOME

**macOS/Linux:**
```bash
# 使用系统中的 Java 21（示例路径，请根据实际情况调整）
export JAVA_HOME=/opt/homebrew/Cellar/openjdk/21.0.2/libexec/openjdk.jdk/Contents/Home

# 或者如果使用 SDKMAN
export JAVA_HOME=~/.sdkman/candidates/java/21.0.x-tem

# 或者使用 Qoder 内置的 JDK
export JAVA_HOME=~/.qoder/extensions/redhat.java-*/jre/*-macosx-aarch64
```

**Windows:**
```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-21
```

### 3. 验证 Gradle 环境

项目使用 Gradle Wrapper，无需单独安装 Gradle。但需要确保网络畅通以下载依赖。

## 方式一：使用 Gradle runIde 任务（推荐开发调试）

此方式会启动一个独立的 IntelliJ IDEA 沙箱环境，插件自动加载。

### 执行步骤

1. **配置 Java 环境**（每次打开新终端都需要）
   ```bash
   cd /Users/fransico.wang/Desktop/gitworkspace/my-idea-plugin
   export JAVA_HOME=/opt/homebrew/Cellar/openjdk/21.0.2/libexec/openjdk.jdk/Contents/Home
   ```

2. **运行插件**
   ```bash
   ./gradlew runIde
   ```

3. **等待构建和启动**
   - 首次运行会下载 IDEA 平台和所有依赖（可能需要 5-15 分钟）
   - 下载完成后会自动启动 IntelliJ IDEA 新实例
   - 插件已预装在此实例中

### 使用便捷脚本

为了简化操作，项目提供了运行脚本：

**macOS/Linux:**
```bash
./run-plugin.sh
```

**Windows:**
```cmd
run-plugin.bat
```

### 优势

- ✅ 无需手动安装插件
- ✅ 独立沙箱环境，不影响日常 IDEA
- ✅ 代码修改后可快速重新运行
- ✅ 支持调试模式

### 调试模式

如需断点调试插件代码：
```bash
./gradlew runIde --debug-jvm
```

然后在 IntelliJ IDEA 中配置 Remote JVM Debug，端口为 5005。

## 方式二：构建并手动安装插件包

此方式将插件安装到您日常使用的 IntelliJ IDEA 中。

### 构建插件

1. **配置 Java 环境**
   ```bash
   cd /Users/fransico.wang/Desktop/gitworkspace/my-idea-plugin
   export JAVA_HOME=/opt/homebrew/Cellar/openjdk/21.0.2/libexec/openjdk.jdk/Contents/Home
   ```

2. **执行构建**
   ```bash
   ./gradlew buildPlugin
   ```

3. **查找生成的插件包**
   ```bash
   ls -lh build/distributions/
   ```
   
   生成的文件名类似：`my-idea-plugin-0.0.1.zip`

### 安装插件

1. **打开 IntelliJ IDEA**

2. **进入插件管理界面**
   - macOS: `IntelliJ IDEA > Preferences > Plugins`
   - Windows/Linux: `File > Settings > Plugins`

3. **从磁盘安装**
   - 点击设置图标 ⚙️
   - 选择 "Install Plugin from Disk..."
   - 浏览到 `build/distributions/my-idea-plugin-0.0.1.zip`
   - 点击 OK

4. **重启 IDEA**
   - 安装完成后会提示重启
   - 点击 "Restart IDE" 按钮

## 常见问题处理

### 问题1：Gradle 报错 "requires JVM 17 or later"

**原因：** 当前环境使用的是 Java 8 或更低版本。

**解决：**
```bash
# 1. 查找系统中可用的 Java 版本
/usr/libexec/java_home -V   # macOS
# 或
ls ~/.sdkman/candidates/java/  # 如果使用 SDKMAN

# 2. 设置 JAVA_HOME 为 Java 17+ 版本
export JAVA_HOME=/path/to/jdk-21

# 3. 验证
java -version
```

### 问题2：插件依赖下载失败

**原因：** 网络问题或防火墙阻止访问 Maven 仓库。

**解决方案 A - 配置代理：**
```bash
# 在 gradle.properties 文件中添加
systemProp.http.proxyHost=your.proxy.host
systemProp.http.proxyPort=8080
systemProp.https.proxyHost=your.proxy.host
systemProp.https.proxyPort=8080
```

**解决方案 B - 使用国内镜像：**

编辑 `settings.gradle.kts`，添加阿里云镜像：
```kotlin
pluginManagement {
    repositories {
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        gradlePluginPortal()
        mavenCentral()
    }
}
```

**解决方案 C - 清理缓存重试：**
```bash
rm -rf ~/.gradle/caches
./gradlew buildPlugin --refresh-dependencies
```

### 问题3：Kotlin 插件无法解析

**错误信息：**
```
Plugin [id: 'org.jetbrains.kotlin.jvm', version: '2.0.0'] was not found
```

**解决：**

确保 `settings.gradle.kts` 配置正确：
```kotlin
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://plugins.gradle.org/m2/")
    }
}

rootProject.name = "my-idea-plugin"
```

然后清理并重新构建：
```bash
rm -rf .gradle build
./gradlew buildPlugin --no-configuration-cache
```

### 问题4：IDEA 启动后看不到插件

**检查步骤：**

1. 打开 `Settings > Plugins`，搜索 "my-idea-plugin"
2. 确认插件已启用（勾选框已选中）
3. 查看 IDEA 日志：`Help > Show Log in Finder/Explorer`
4. 检查是否有错误信息

**常见原因：**
- IDEA 版本不兼容（需要 2025.2 或更高版本）
- 缺少必需的依赖插件（Java、YAML）

## 功能验证

### 1. 基础验证

#### 1.1 确认插件已加载

1. 打开 `Settings > Plugins`
2. 搜索 "my-idea-plugin"
3. 验证：
   - ✅ 插件名称：`my-idea-plugin`
   - ✅ 版本号：`0.0.1`
   - ✅ ID：`com.github.kingseast.myideaplugin`
   - ✅ 状态：已启用

#### 1.2 查看事件日志

打开 `View > Tool Windows > Event Log`，检查是否有插件相关的错误或警告。

### 2. 工具窗口验证

1. 查找工具窗口入口
   - 在 IDE 右侧或底部工具栏查找 "MyToolWindow"
   - 或通过 `View > Tool Windows > MyToolWindow` 菜单打开

2. 验证功能
   - ✅ 工具窗口能正常打开
   - ✅ 界面内容正常显示
   - ✅ 关闭后可以重新打开

### 3. 启动活动验证

MyProjectActivity 会在项目打开时执行。

**验证方法：**

1. 查看 IDEA 日志（`Help > Show Log in Finder`）
2. 搜索 "MyProjectActivity" 相关日志
3. 确认启动方法被调用

### 4. 导航功能验证

这是插件的核心功能，需要准备测试文件。

#### 4.1 准备测试环境

项目已提供测试文件模板（参见下一节）。您需要：

1. 创建符合路径映射规则的 Java 测试类
2. 创建对应的 YAML 配置文件

#### 4.2 Java → YAML 导航测试

1. **打开 Java 测试类**
   - 示例：`com.nio.dd.naf.otdbff.cases.api.UserApiTest`

2. **检查行标记**
   - 在带有 `@Test` 注解的方法左侧查看
   - 应该显示一个导航图标（通常是箭头或链接图标）

3. **测试跳转**
   - 点击导航图标
   - 应该跳转到对应的 YAML 文件
   - 路径格式：`naf-xx-case/src/test/resources/case/UserApiTest/{methodName}.yaml`

4. **验证提示信息**
   - 悬停在导航图标上
   - 应显示目标 YAML 文件的路径或相关提示

#### 4.3 YAML → Java 导航测试

1. **打开 YAML 配置文件**
   - 示例：`naf-xx-case/src/test/resources/case/UserApiTest/testCreateUser.yaml`

2. **触发"转到相关"功能**
   - 方法 1：右键菜单选择 "Go To > Related Symbol..."
   - 方法 2：使用快捷键（macOS: `Cmd+Ctrl+Up`, Windows: `Ctrl+Alt+Home`）

3. **验证跳转**
   - 应显示相关的 Java 测试方法列表
   - 选择目标方法
   - 应正确跳转到 Java 类的对应方法

#### 4.4 双向导航验证

1. 从 Java 方法跳转到 YAML 文件
2. 再从 YAML 文件跳转回 Java 方法
3. 确认能正确返回原位置

## 测试文件准备

### 目录结构示例

```
my-idea-plugin/
├── naf-xx-case/
│   ├── src/
│   │   ├── main/
│   │   │   └── java/
│   │   │       └── com/
│   │   │           └── nio/
│   │   │               └── dd/
│   │   │                   └── naf/
│   │   │                       └── otdbff/
│   │   │                           └── cases/
│   │   │                               └── api/
│   │   │                                   └── UserApiTest.java
│   │   └── test/
│   │       └── resources/
│   │           └── case/
│   │               └── UserApiTest/
│   │                   ├── testCreateUser.yaml
│   │                   ├── testUpdateUser.yaml
│   │                   └── testDeleteUser.yaml
```

### Java 测试类示例

文件路径：`naf-xx-case/src/main/java/com/nio/dd/naf/otdbff/cases/api/UserApiTest.java`

```java
package com.nio.dd.naf.otdbff.cases.api;

import org.junit.Test;

/**
 * User API 测试类
 */
public class UserApiTest {
    
    @Test
    public void testCreateUser() {
        // 创建用户测试
        // 对应 YAML: naf-xx-case/src/test/resources/case/UserApiTest/testCreateUser.yaml
    }
    
    @Test
    public void testUpdateUser() {
        // 更新用户测试
        // 对应 YAML: naf-xx-case/src/test/resources/case/UserApiTest/testUpdateUser.yaml
    }
    
    @Test
    public void testDeleteUser() {
        // 删除用户测试
        // 对应 YAML: naf-xx-case/src/test/resources/case/UserApiTest/testDeleteUser.yaml
    }
}
```

### YAML 配置文件示例

文件路径：`naf-xx-case/src/test/resources/case/UserApiTest/testCreateUser.yaml`

```yaml
# 创建用户测试配置
testCase:
  name: "创建用户"
  description: "测试创建新用户的API接口"
  
request:
  url: "/api/v1/users"
  method: POST
  headers:
    Content-Type: "application/json"
  body:
    username: "testuser"
    email: "test@example.com"
    password: "password123"

expectedResponse:
  status: 201
  body:
    success: true
    userId: "${DYNAMIC}"
```

## 路径映射规则说明

插件使用固定的路径映射规则来关联 Java 测试方法和 YAML 配置文件。

### Java → YAML 映射

**Java 类路径：**
```
{PACKAGE_PREFIX}.{module}.{ClassName}
```

**对应 YAML 路径：**
```
{YAML_ROOT_DIR}/{module}/{ClassName}/{MethodName}.yaml
```

**配置常量：**
- `PACKAGE_PREFIX` = `com.nio.dd.naf.otdbff.cases.api`
- `JAVA_SOURCE_DIR` = `naf-xx-case/src/main/java`
- `YAML_ROOT_DIR` = `naf-xx-case/src/test/resources/case`

### 示例映射

| Java 类 | Java 方法 | YAML 文件路径 |
|---------|----------|--------------|
| `com.nio.dd.naf.otdbff.cases.api.UserApiTest` | `testCreateUser` | `naf-xx-case/src/test/resources/case/UserApiTest/testCreateUser.yaml` |
| `com.nio.dd.naf.otdbff.cases.api.auth.LoginTest` | `testLogin` | `naf-xx-case/src/test/resources/case/auth/LoginTest/testLogin.yaml` |

### 带模块路径的映射

如果 Java 类在 `api` 包之后还有子包（模块），YAML 路径会包含该模块：

**Java 类：**
```
com.nio.dd.naf.otdbff.cases.api.user.profile.ProfileTest
```

**模块路径：**
```
user/profile
```

**YAML 路径：**
```
naf-xx-case/src/test/resources/case/user/profile/ProfileTest/{methodName}.yaml
```

## 验证成功标准

完成以下所有检查项即表示验证成功：

- [ ] 插件在 IDEA 中成功加载，无错误日志
- [ ] 插件信息（名称、版本、ID）显示正确
- [ ] MyToolWindow 工具窗口可以正常打开和使用
- [ ] MyProjectActivity 在项目启动时正确执行（日志中可见）
- [ ] Java 测试方法左侧显示导航图标
- [ ] 点击导航图标能跳转到正确的 YAML 文件
- [ ] YAML 文件中可以触发"转到相关"功能
- [ ] 从 YAML 可以正确跳转到 Java 测试方法
- [ ] Java ↔ YAML 双向导航功能正常工作
- [ ] 无对应 YAML 的 Java 方法不显示导航图标（或显示但提示文件不存在）
- [ ] 无对应 Java 的 YAML 文件不显示相关项（或显示空列表）

## 性能测试

### 大型项目测试

在包含大量测试类和 YAML 文件的项目中测试：

1. 创建 100+ 个测试类
2. 创建 1000+ 个 YAML 文件
3. 观察：
   - 行标记显示速度
   - 跳转响应时间
   - IDE 整体性能影响

### 预期性能指标

- ✅ 行标记显示延迟 < 500ms
- ✅ 跳转响应时间 < 200ms
- ✅ 内存占用增加 < 50MB

## 故障诊断

### 查看日志

**IDEA 日志位置：**
- macOS: `~/Library/Logs/JetBrains/IdeaIC{version}/idea.log`
- Windows: `%USERPROFILE%\AppData\Local\JetBrains\IdeaIC{version}\log\idea.log`
- Linux: `~/.cache/JetBrains/IdeaIC{version}/log/idea.log`

**或通过菜单：**
`Help > Show Log in Finder/Explorer`

### 关键日志搜索词

- `MyProjectActivity` - 启动活动日志
- `PathMapper` - 路径映射日志
- `TestToYamlLineMarkerProvider` - Java→YAML 导航日志
- `YamlToTestGotoRelatedProvider` - YAML→Java 导航日志
- `ERROR` 或 `Exception` - 错误信息

### 启用调试日志

在 `Help > Diagnostic Tools > Debug Log Settings` 中添加：
```
#com.github.kingseast.myideaplugin
```

然后重新执行操作，查看详细日志。

## 下一步

### 功能扩展建议

- [ ] 支持自定义路径映射规则配置
- [ ] 添加批量创建 YAML 文件的工具
- [ ] 支持 YAML 文件模板自动生成
- [ ] 添加路径映射规则验证工具

### 贡献指南

如果您在使用过程中发现问题或有改进建议：

1. 查看项目 Issues
2. 提交 Bug Report 或 Feature Request
3. 贡献代码通过 Pull Request

---

**文档版本：** 1.0  
**最后更新：** 2025-12-24  
**维护者：** kingseast
