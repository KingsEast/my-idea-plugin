# 项目结构说明

## 新增功能模块

### navigation 包
位置: `src/main/kotlin/com/github/kingseast/myideaplugin/navigation/`

该包包含测试方法与 YAML 配置文件双向跳转的所有实现:

1. **PathMappingConfig.kt** - 路径映射配置
   - 定义包路径前缀
   - 定义源码和配置文件目录
   - 定义文件扩展名

2. **PathMapper.kt** - 路径映射工具类
   - mapJavaToYaml(): Java 方法 → YAML 文件路径转换
   - mapYamlToJava(): YAML 文件 → Java 方法路径转换
   - 路径验证和文件存在性检查

3. **TestToYamlLineMarkerProvider.kt** - Gutter 图标提供者
   - 在 @Test 方法旁显示跳转图标
   - 处理点击事件
   - 支持创建不存在的 YAML 文件

4. **YamlToTestGotoRelatedProvider.kt** - 反向跳转提供者
   - 提供 YAML → Java 的关联导航
   - 查找对应的测试方法
   - 定位到方法定义行

### 测试文件
位置: `src/test/kotlin/com/github/kingseast/myideaplugin/navigation/`

- **PathMapperTest.kt** - 路径映射单元测试

## 配置文件修改

### plugin.xml
新增扩展点注册:
- codeInsight.lineMarkerProvider
- gotoRelatedProvider

新增依赖:
- com.intellij.modules.java
- org.jetbrains.plugins.yaml

### gradle.properties
新增平台插件依赖:
- com.intellij.java
- org.jetbrains.plugins.yaml

### build.gradle.kts
新增测试依赖:
- mockito-core:5.14.2
- mockito-kotlin:5.4.0

## 文档

- **README_NAVIGATION.md** - 功能使用说明
- **IMPLEMENTATION_SUMMARY.md** - 实现总结文档
- **PROJECT_STRUCTURE.md** - 本文档

## 完整文件清单

```
src/main/kotlin/com/github/kingseast/myideaplugin/
├── navigation/
│   ├── PathMappingConfig.kt
│   ├── PathMapper.kt
│   ├── TestToYamlLineMarkerProvider.kt
│   └── YamlToTestGotoRelatedProvider.kt
├── services/
│   └── MyProjectService.kt
├── startup/
│   └── MyProjectActivity.kt
├── toolWindow/
│   └── MyToolWindowFactory.kt
└── MyBundle.kt

src/test/kotlin/com/github/kingseast/myideaplugin/
├── navigation/
│   └── PathMapperTest.kt
└── MyPluginTest.kt

src/main/resources/META-INF/
└── plugin.xml (已更新)

gradle.properties (已更新)
build.gradle.kts (已更新)
settings.gradle.kts (已更新)

README_NAVIGATION.md (新增)
IMPLEMENTATION_SUMMARY.md (新增)
PROJECT_STRUCTURE.md (新增)
```

## 代码统计

- 新增 Kotlin 源文件: 4 个
- 新增测试文件: 1 个
- 新增代码行数: 约 430 行
- 新增文档: 3 个

## 依赖关系

```
TestToYamlLineMarkerProvider
    ↓ 使用
PathMapper
    ↓ 使用
PathMappingConfig

YamlToTestGotoRelatedProvider
    ↓ 使用
PathMapper
    ↓ 使用
PathMappingConfig
```

## 技术栈

- Kotlin 2.0.0
- IntelliJ Platform SDK 2025.2.5
- JUnit 4.13.2
- Mockito 5.14.2
- Gradle 9.2.1
