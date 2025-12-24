# 测试示例文件说明

本目录包含了用于验证 my-idea-plugin 插件导航功能的测试示例文件。

## 目录结构

```
test-examples/
└── naf-xx-case/
    ├── src/
    │   ├── main/
    │   │   └── java/
    │   │       └── com/nio/dd/naf/otdbff/cases/api/
    │   │           └── UserApiTest.java          # Java 测试类
    │   └── test/
    │       └── resources/
    │           └── case/
    │               └── UserApiTest/               # YAML 配置目录
    │                   ├── testCreateUser.yaml
    │                   ├── testUpdateUser.yaml
    │                   ├── testDeleteUser.yaml
    │                   ├── testGetUser.yaml
    │                   └── testListUsers.yaml
```

## 如何使用

### 方式一：在 IntelliJ IDEA 中直接测试

1. **启动插件开发环境**
   ```bash
   ./run-plugin.sh
   ```

2. **在新打开的 IDEA 实例中：**
   - 打开此项目（my-idea-plugin）作为测试项目
   - 或将 `test-examples/naf-xx-case` 目录复制到您的实际项目中

3. **测试 Java → YAML 导航**
   - 打开 `UserApiTest.java` 文件
   - 在 `@Test` 方法左侧查看导航图标
   - 点击图标跳转到对应的 YAML 文件

4. **测试 YAML → Java 导航**
   - 打开任意 YAML 文件（如 `testCreateUser.yaml`）
   - 使用 "Go To Related" 功能（macOS: `Cmd+Ctrl+Up`, Windows: `Ctrl+Alt+Home`）
   - 或右键菜单选择 "Go To > Related Symbol..."
   - 跳转到对应的 Java 测试方法

### 方式二：复制到实际项目

如果您有实际的项目需要使用此插件：

1. **复制目录结构到您的项目**
   ```bash
   # 复制到您的项目根目录
   cp -r test-examples/naf-xx-case /path/to/your/project/
   ```

2. **确保路径符合插件配置**
   
   插件使用以下路径配置（定义在 `PathMappingConfig.kt`）：
   - Java 源码目录: `naf-xx-case/src/main/java`
   - YAML 资源目录: `naf-xx-case/src/test/resources/case`
   - 包前缀: `com.nio.dd.naf.otdbff.cases.api`

3. **根据需要修改路径配置**
   
   如果您的项目路径不同，需要修改插件源码中的配置：
   - 编辑 `src/main/kotlin/.../navigation/PathMappingConfig.kt`
   - 修改 `PACKAGE_PREFIX`、`JAVA_SOURCE_DIR`、`YAML_ROOT_DIR` 常量
   - 重新构建插件

## 文件说明

### UserApiTest.java

这是一个示例 Java 测试类，包含 5 个测试方法：

| 方法名 | 功能 | 对应 YAML |
|--------|------|-----------|
| `testCreateUser` | 创建用户 | `testCreateUser.yaml` |
| `testUpdateUser` | 更新用户 | `testUpdateUser.yaml` |
| `testDeleteUser` | 删除用户 | `testDeleteUser.yaml` |
| `testGetUser` | 查询用户 | `testGetUser.yaml` |
| `testListUsers` | 用户列表 | `testListUsers.yaml` |

### YAML 配置文件

每个 YAML 文件都遵循相同的结构：

```yaml
testCase:
  name: "测试用例名称"
  description: "测试描述"
  tags: [标签列表]

setup:
  # 前置准备步骤

request:
  url: "API端点"
  method: HTTP方法
  headers:
    # 请求头
  body:
    # 请求体

expectedResponse:
  status: HTTP状态码
  body:
    # 期望的响应体

validation:
  # 验证规则
```

## 路径映射规则

### Java 到 YAML

**规则：**
```
Java: {PACKAGE_PREFIX}.{module}.{ClassName}.{methodName}()
  ↓
YAML: {YAML_ROOT_DIR}/{module}/{ClassName}/{methodName}.yaml
```

**示例：**
```
Java: com.nio.dd.naf.otdbff.cases.api.UserApiTest.testCreateUser()
  ↓
YAML: naf-xx-case/src/test/resources/case/UserApiTest/testCreateUser.yaml
```

### 带模块路径

如果 Java 类在 `api` 包后面还有子包：

```
Java: com.nio.dd.naf.otdbff.cases.api.user.profile.ProfileTest
                                            └─────┬─────┘
                                              模块路径
  ↓
YAML: naf-xx-case/src/test/resources/case/user/profile/ProfileTest/{method}.yaml
```

## 创建新的测试用例

### 步骤

1. **创建 Java 测试类**
   ```java
   package com.nio.dd.naf.otdbff.cases.api;
   
   import org.junit.Test;
   
   public class YourTest {
       @Test
       public void testYourFunction() {
           // 测试代码
       }
   }
   ```

2. **创建对应的目录**
   ```bash
   mkdir -p naf-xx-case/src/test/resources/case/YourTest
   ```

3. **创建 YAML 配置文件**
   ```bash
   touch naf-xx-case/src/test/resources/case/YourTest/testYourFunction.yaml
   ```

4. **编写 YAML 配置**
   ```yaml
   testCase:
     name: "您的测试用例"
     description: "测试描述"
   
   request:
     url: "/api/endpoint"
     method: GET
   
   expectedResponse:
     status: 200
   ```

5. **在 IDEA 中验证**
   - 打开 Java 文件，查看导航图标
   - 点击图标跳转到 YAML
   - 从 YAML 使用 "Go To Related" 跳回 Java

## 常见问题

### Q: 为什么看不到导航图标？

**可能原因：**

1. **Java 类不在正确的包下**
   - 必须以 `com.nio.dd.naf.otdbff.cases.api` 开头
   - 检查 package 声明

2. **方法没有 @Test 注解**
   - 插件只为 @Test 方法提供导航
   - 添加 `import org.junit.Test;`

3. **YAML 文件路径不正确**
   - 检查文件是否在 `naf-xx-case/src/test/resources/case/` 下
   - 检查目录名和文件名是否与类名、方法名匹配

4. **插件未正确加载**
   - 检查 Settings > Plugins 中插件是否启用
   - 查看 Event Log 是否有错误

### Q: YAML → Java 跳转不工作？

**检查：**

1. YAML 文件路径是否符合规范
2. 对应的 Java 文件是否存在
3. Java 类是否在正确的包下
4. 使用正确的快捷键或菜单项触发跳转

### Q: 如何修改路径映射规则？

编辑插件源码：

1. 打开 `src/main/kotlin/.../navigation/PathMappingConfig.kt`
2. 修改以下常量：
   ```kotlin
   const val PACKAGE_PREFIX = "your.package.prefix"
   const val JAVA_SOURCE_DIR = "your/java/source/dir"
   const val YAML_ROOT_DIR = "your/yaml/root/dir"
   ```
3. 重新构建插件：`./gradlew buildPlugin`
4. 重新安装或运行 `./run-plugin.sh`

## 扩展示例

### 带子模块的测试

创建一个在子模块下的测试类：

**Java 文件：**
```
naf-xx-case/src/main/java/com/nio/dd/naf/otdbff/cases/api/auth/LoginTest.java
```

**Java 代码：**
```java
package com.nio.dd.naf.otdbff.cases.api.auth;

import org.junit.Test;

public class LoginTest {
    @Test
    public void testLogin() {
        // 测试登录
    }
}
```

**YAML 文件：**
```
naf-xx-case/src/test/resources/case/auth/LoginTest/testLogin.yaml
```

注意 `auth` 模块路径在 Java 包和 YAML 路径中都需要体现。

## 更多信息

详细的验证指南请参考：[VERIFICATION_GUIDE.md](../VERIFICATION_GUIDE.md)

---

**版本：** 1.0  
**更新时间：** 2025-12-24
