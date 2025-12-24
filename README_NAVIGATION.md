# 测试方法与配置文件双向跳转功能 - 使用说明

## 功能简介

本插件为 IntelliJ IDEA 提供了测试方法与 YAML 配置文件之间的双向导航能力。

## 路径映射规则

### Java 测试类路径
```
naf-xx-case/src/main/java/com/nio/dd/naf/otdbff/cases/api/{业务模块}/{ClassName}.java
```

### YAML 配置文件路径
```
naf-xx-case/src/test/resources/case/{业务模块}/{ClassName}/{MethodName}.yaml
```

## 映射示例

**Java 类:**
```
naf-xx-case/src/main/java/com/nio/dd/naf/otdbff/cases/api/cetus/V1InOrderDetailGetCase.java
```

**YAML 文件:**
```
naf-xx-case/src/test/resources/case/cetus/V1InOrderDetailGetCase/V1InOrderDetailGet.yaml
```

## 使用方法

### 1. 从 Java 方法跳转到 YAML 文件

在 Java 测试类中,带有 `@Test` 注解的方法左侧会显示一个图标:

- ✅ **绿色图标**: 对应的 YAML 文件存在,点击直接跳转
- ⚠️ **灰色图标**: YAML 文件不存在,点击会提示创建文件

**操作步骤:**
1. 在测试方法的行号旁找到图标
2. 点击图标
3. 如果文件存在,直接在编辑器中打开
4. 如果文件不存在,会弹出对话框询问是否创建

### 2. 从 YAML 文件跳转回 Java 方法

在 YAML 配置文件中,可以使用 "Go to Related" 功能跳转回对应的测试方法。

**操作步骤:**
1. 在 YAML 文件编辑器中
2. 使用快捷键 `Ctrl+Cmd+Up` (Mac) 或 `Ctrl+Alt+Home` (Windows/Linux)
3. 选择相关的测试方法
4. 光标自动定位到 Java 方法定义处

## 支持的测试框架

- JUnit 4 (`org.junit.Test`)
- JUnit 5 (`org.junit.jupiter.api.Test`)

## 配置项

当前版本使用硬编码的路径配置,默认值如下:

| 配置项 | 默认值 |
|-------|-------|
| 包路径前缀 | `com.nio.dd.naf.otdbff.cases.api` |
| Java 源码目录 | `naf-xx-case/src/main/java` |
| YAML 配置根目录 | `naf-xx-case/src/test/resources/case` |
| 文件扩展名 | `.yaml` 或 `.yml` |

## 示例代码

### Java 测试类示例

```java
package com.nio.dd.naf.otdbff.cases.api.cetus;

import org.junit.Test;

public class V1InOrderDetailGetCase {
    
    @Test
    public void V1InOrderDetailGet() {
        // 这个方法左侧会显示跳转图标
        // 点击可跳转到: naf-xx-case/src/test/resources/case/cetus/V1InOrderDetailGetCase/V1InOrderDetailGet.yaml
    }
}
```

### YAML 配置文件示例

```yaml
# naf-xx-case/src/test/resources/case/cetus/V1InOrderDetailGetCase/V1InOrderDetailGet.yaml
# 在此文件中使用 "Go to Related" 可跳转回 V1InOrderDetailGet 方法

testCase:
  name: V1InOrderDetailGet
  description: 测试订单详情获取接口
```

## 注意事项

1. **路径必须符合约定**: 只有符合路径映射规则的文件才能正常跳转
2. **必须有 @Test 注解**: 只有带 `@Test` 注解的方法才会显示跳转图标
3. **单一映射关系**: 一个测试方法只对应一个 YAML 文件
4. **文件创建**: 如果 YAML 文件不存在,插件会提示创建,并自动创建父目录

## 故障排查

### 图标不显示
- 检查方法是否有 `@Test` 注解
- 检查类的包路径是否以 `com.nio.dd.naf.otdbff.cases.api` 开头
- 检查项目是否正确配置 Java 支持

### 无法跳转
- 检查文件路径是否符合约定
- 检查项目结构是否正确
- 查看 IDE 日志获取详细错误信息

## 技术实现

本功能使用以下 IntelliJ IDEA 平台 API:

- **LineMarkerProvider**: 在编辑器行号旁显示图标
- **GotoRelatedProvider**: 提供文件间的关联导航
- **PSI (Program Structure Interface)**: 解析 Java 代码结构
- **Virtual File System**: 访问和操作文件系统
