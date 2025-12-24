# YAML到Java导航

<cite>
**本文引用的文件**
- [YamlToTestGotoRelatedProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/YamlToTestGotoRelatedProvider.kt)
- [PathMapper.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMapper.kt)
- [PathMappingConfig.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMappingConfig.kt)
- [plugin.xml](file://src/main/resources/META-INF/plugin.xml)
- [TestToYamlLineMarkerProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/TestToYamlLineMarkerProvider.kt)
- [PathMapperTest.kt](file://src/test/kotlin/com/github/kingseast/myideaplugin/navigation/PathMapperTest.kt)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向IntelliJ平台开发者，系统性解析YamlToTestGotoRelatedProvider如何实现“转到相关”（Goto Related）扩展点，使用户能够从YAML配置文件反向导航到对应的Java测试方法。文档重点覆盖：
- getItems方法的执行流程与控制分支
- PathMapper.mapYamlToJava的路径解析与验证规则
- findJavaClass如何基于映射结果定位PsiClass
- findTestMethod如何在类中筛选带@Test注解的方法
- GotoRelatedItem的创建与IDE展示
- 数据流从YAML虚拟文件路径到Java方法PsiElement的完整转换过程
- 日志记录、空值处理与调试信息输出
- 与PathMapper路径验证规则（如/src/test/resources/case/路径约定）的协同机制

## 项目结构
导航相关的核心代码位于navigation包内，插件通过plugin.xml注册扩展点，形成双向导航链路：
- plugin.xml注册了gotoRelatedProvider与lineMarkerProvider两个扩展点
- PathMappingConfig集中定义路径约定（包前缀、源码目录、YAML根目录、文件扩展名）
- PathMapper负责双向路径映射与路径合法性校验
- YamlToTestGotoRelatedProvider实现从YAML到Java的“转到相关”
- TestToYamlLineMarkerProvider实现从Java到YAML的行标记导航

```mermaid
graph TB
subgraph "插件扩展点"
GRP["gotoRelatedProvider<br/>YamlToTestGotoRelatedProvider"]
LMP["lineMarkerProvider<br/>TestToYamlLineMarkerProvider"]
end
subgraph "导航工具"
PMC["PathMappingConfig<br/>路径约定"]
PM["PathMapper<br/>mapYamlToJava / isValidYamlConfigFile"]
end
subgraph "IDE PSI"
PSI["PsiManager / LocalFileSystem"]
PJC["PsiJavaFile / PsiClass / PsiMethod"]
end
GRP --> PM
PM --> PMC
GRP --> PSI
PSI --> PJC
LMP --> PM
```

图表来源
- [plugin.xml](file://src/main/resources/META-INF/plugin.xml#L13-L26)
- [PathMappingConfig.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMappingConfig.kt#L1-L35)
- [PathMapper.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMapper.kt#L83-L170)
- [YamlToTestGotoRelatedProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/YamlToTestGotoRelatedProvider.kt#L19-L94)
- [TestToYamlLineMarkerProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/TestToYamlLineMarkerProvider.kt#L1-L136)

章节来源
- [plugin.xml](file://src/main/resources/META-INF/plugin.xml#L13-L26)
- [PathMappingConfig.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMappingConfig.kt#L1-L35)

## 核心组件
- YamlToTestGotoRelatedProvider：实现GotoRelatedProvider接口，提供从YAML文件到Java测试方法的“转到相关”能力
- PathMapper：提供双向路径映射与路径合法性校验，其中mapYamlToJava用于将YAML路径解析为Java类与方法元信息
- PathMappingConfig：集中管理路径约定（包前缀、源码目录、YAML根目录、文件扩展名）
- TestToYamlLineMarkerProvider：提供从Java测试方法到YAML文件的行标记导航（补充双向导航）

章节来源
- [YamlToTestGotoRelatedProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/YamlToTestGotoRelatedProvider.kt#L19-L94)
- [PathMapper.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMapper.kt#L83-L170)
- [PathMappingConfig.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMappingConfig.kt#L1-L35)
- [TestToYamlLineMarkerProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/TestToYamlLineMarkerProvider.kt#L1-L136)

## 架构总览
YamlToTestGotoRelatedProvider通过以下步骤完成从YAML到Java的导航：
1. 获取当前元素所属的psiFile与virtualFile
2. 使用PathMapper.isValidYamlConfigFile进行路径合法性校验
3. 调用PathMapper.mapYamlToJava解析出Java类与方法的元信息
4. 通过findJavaClass根据元信息构造Java源文件路径并定位PsiClass
5. 通过findTestMethod在类中查找名称匹配且带@Test注解的方法
6. 创建GotoRelatedItem并返回给IDE，IDE以“Test Method: {methodName}”形式展示

```mermaid
sequenceDiagram
participant IDE as "IDE"
participant Provider as "YamlToTestGotoRelatedProvider"
participant Mapper as "PathMapper"
participant FS as "LocalFileSystem"
participant PSI as "PsiManager"
participant Java as "PsiJavaFile/PsiClass/PsiMethod"
IDE->>Provider : 调用 getItems(psiElement)
Provider->>Provider : 校验 psiFile/virtualFile
Provider->>Mapper : isValidYamlConfigFile(virtualFile)
alt 合法
Provider->>Mapper : mapYamlToJava(virtualFile, project)
Mapper-->>Provider : YamlToJavaResult
Provider->>FS : 构造Java文件路径并查找VirtualFile
FS-->>Provider : VirtualFile
Provider->>PSI : 打开PsiJavaFile
PSI-->>Provider : PsiJavaFile
Provider->>Java : 查找PsiClass
Java-->>Provider : PsiClass
Provider->>Java : 查找带@Test注解的方法
Java-->>Provider : PsiMethod
Provider-->>IDE : 返回 GotoRelatedItem("Test Method : ...")
else 非法
Provider-->>IDE : 返回空列表
end
```

图表来源
- [YamlToTestGotoRelatedProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/YamlToTestGotoRelatedProvider.kt#L19-L94)
- [PathMapper.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMapper.kt#L83-L170)

## 详细组件分析

### YamlToTestGotoRelatedProvider组件分析
- getItems方法的职责与流程
  - 获取psiFile与virtualFile，若为空直接返回空列表
  - 使用PathMapper.isValidYamlConfigFile进行路径合法性校验，不合法则返回空列表
  - 调用PathMapper.mapYamlToJava获取YamlToJavaResult，失败则返回空列表
  - findJavaClass根据结果构造Java源文件路径，通过LocalFileSystem与PsiManager定位PsiClass；失败则记录调试日志并返回空列表
  - findTestMethod在类中按名称匹配并筛选带@Test注解的方法；失败则记录调试日志并返回空列表
  - 成功后创建GotoRelatedItem，标签为“Test Method: {methodName}”，返回给IDE

- findJavaClass的实现要点
  - 使用项目basePath拼接javaFilePath，通过LocalFileSystem查找VirtualFile
  - 通过PsiManager打开PsiJavaFile，并在其中按类名精确匹配PsiClass

- findTestMethod的实现要点
  - 先按名称过滤，再检查注解集合，支持JUnit 4与JUnit 5的@Test注解

- GotoRelatedItem的创建与展示
  - 将PsiMethod作为目标元素，标签文本为“Test Method: {methodName}”，IDE会将其显示在“转到相关”菜单中

```mermaid
flowchart TD
Start(["进入 getItems"]) --> GetFiles["获取 psiFile 与 virtualFile"]
GetFiles --> CheckValid{"isValidYamlConfigFile 合法?"}
CheckValid --> |否| ReturnEmpty["返回空列表"]
CheckValid --> |是| MapJava["调用 mapYamlToJava 解析元信息"]
MapJava --> MapOk{"解析成功?"}
MapOk --> |否| ReturnEmpty
MapOk --> |是| FindClass["findJavaClass 构造路径并定位 PsiClass"]
FindClass --> ClassFound{"找到 PsiClass?"}
ClassFound --> |否| LogClass["记录调试日志并返回空列表"]
ClassFound --> |是| FindMethod["findTestMethod 查找带@Test注解的方法"]
FindMethod --> MethodFound{"找到 PsiMethod?"}
MethodFound --> |否| LogMethod["记录调试日志并返回空列表"]
MethodFound --> |是| BuildItem["创建 GotoRelatedItem('Test Method: ...')"]
BuildItem --> Done(["返回列表"])
```

图表来源
- [YamlToTestGotoRelatedProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/YamlToTestGotoRelatedProvider.kt#L19-L94)

章节来源
- [YamlToTestGotoRelatedProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/YamlToTestGotoRelatedProvider.kt#L19-L94)

### PathMapper组件分析
- mapYamlToJava的路径解析与验证
  - 路径必须包含“/src/test/resources/case/”片段，否则记录调试日志并返回null
  - 去除文件扩展名（支持.yaml与.yml），按“/”拆分为模块路径、类名、方法名
  - 若拆分后的部分少于2个，记录调试日志并返回null
  - 构造包名（模块路径替换“/”为“.”并拼接包前缀）
  - 构造Java源文件相对路径（模块路径与包前缀对应）
  - 返回包含packageName、className、methodName、javaFilePath的YamlToJavaResult

- isValidYamlConfigFile的路径验证
  - 必须包含“/src/test/resources/case/”且扩展名为.yaml或.yml

- 与PathMappingConfig的协作
  - 使用PACKAGE_PREFIX、JAVA_SOURCE_DIR、YAML_ROOT_DIR、YAML_FILE_EXTENSION、YML_FILE_EXTENSION等常量统一约束路径格式

```mermaid
flowchart TD
MStart(["mapYamlToJava 入口"]) --> CheckCase["检查包含 '/src/test/resources/case/'"]
CheckCase --> CaseOk{"包含?"}
CaseOk --> |否| LogDebug1["记录调试日志并返回 null"]
CaseOk --> |是| ExtractRel["提取 case/ 之后的相对路径"]
ExtractRel --> StripExt["去除 .yaml 或 .yml 扩展名"]
StripExt --> Parts["按 '/' 分割为 {module}/{ClassName}/{MethodName}"]
Parts --> PartsOk{"parts.length >= 2 ?"}
PartsOk --> |否| LogDebug2["记录调试日志并返回 null"]
PartsOk --> |是| BuildPkg["构造包名: PACKAGE_PREFIX + 模块路径"]
BuildPkg --> BuildPath["构造 Java 源文件相对路径"]
BuildPath --> ReturnRes["返回 YamlToJavaResult"]
```

图表来源
- [PathMapper.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMapper.kt#L83-L170)
- [PathMappingConfig.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMappingConfig.kt#L1-L35)

章节来源
- [PathMapper.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMapper.kt#L83-L170)
- [PathMappingConfig.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMappingConfig.kt#L1-L35)

### PathMappingConfig组件分析
- PACKAGE_PREFIX：Java测试类的固定包前缀
- JAVA_SOURCE_DIR：Java源码相对模块根目录的路径
- YAML_ROOT_DIR：YAML配置文件相对模块根目录的路径
- YAML_FILE_EXTENSION / YML_FILE_EXTENSION：支持两种YAML扩展名

章节来源
- [PathMappingConfig.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMappingConfig.kt#L1-L35)

### TestToYamlLineMarkerProvider组件分析（补充）
- 作用：为带@Test注解的Java测试方法提供行标记，点击可导航到对应YAML文件或提示创建
- 关键流程：校验@Test注解与有效测试类，调用PathMapper.mapJavaToYaml生成YAML路径与存在性，根据存在性选择图标与提示文本，处理导航或创建逻辑

章节来源
- [TestToYamlLineMarkerProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/TestToYamlLineMarkerProvider.kt#L1-L136)

## 依赖关系分析
- YamlToTestGotoRelatedProvider依赖PathMapper进行路径解析与合法性校验
- PathMapper依赖PathMappingConfig中的路径约定常量
- YamlToTestGotoRelatedProvider通过LocalFileSystem与PsiManager访问Java源文件并解析为PsiJavaFile/PsiClass/PsiMethod
- plugin.xml注册了gotoRelatedProvider与lineMarkerProvider扩展点，使上述组件生效

```mermaid
graph LR
Provider["YamlToTestGotoRelatedProvider"] --> Mapper["PathMapper"]
Mapper --> Config["PathMappingConfig"]
Provider --> FS["LocalFileSystem"]
Provider --> PSI["PsiManager"]
PSI --> Java["PsiJavaFile/PsiClass/PsiMethod"]
Plugin["plugin.xml"] --> Provider
Plugin --> LMarker["TestToYamlLineMarkerProvider"]
```

图表来源
- [YamlToTestGotoRelatedProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/YamlToTestGotoRelatedProvider.kt#L19-L94)
- [PathMapper.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMapper.kt#L83-L170)
- [PathMappingConfig.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMappingConfig.kt#L1-L35)
- [plugin.xml](file://src/main/resources/META-INF/plugin.xml#L13-L26)

章节来源
- [plugin.xml](file://src/main/resources/META-INF/plugin.xml#L13-L26)

## 性能考虑
- 路径解析与字符串操作均为O(n)级别，整体复杂度较低
- PSI文件查找与注解扫描在当前实现中仅限于单个类内的方法集合，复杂度与方法数量线性相关
- 建议在高目录层级或大量测试类场景下，避免频繁触发getItems；可通过IDE缓存策略减少重复解析

## 故障排查指南
- YAML路径不合法
  - 现象：getItems直接返回空列表
  - 排查：确认路径包含“/src/test/resources/case/”且扩展名为.yaml或.yml
  - 参考：PathMapper.isValidYamlConfigFile与mapYamlToJava中的调试日志

- Java类未找到
  - 现象：调试日志输出“Java类未找到: 包名.类名”
  - 排查：确认javaFilePath与项目实际源码结构一致；检查LocalFileSystem能否定位到对应文件
  - 参考：findJavaClass中的调试日志

- 测试方法未找到
  - 现象：调试日志输出“测试方法未找到: 方法名 in 类全限定名”
  - 排查：确认方法名与YAML文件名一致；确保方法带有@Test注解（支持JUnit 4与JUnit 5）
  - 参考：findTestMethod与hasTestAnnotation

- 日志与错误处理
  - PathMapper在异常时记录错误日志并返回null
  - YamlToTestGotoRelatedProvider在关键步骤记录调试日志，便于定位问题

章节来源
- [YamlToTestGotoRelatedProvider.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/YamlToTestGotoRelatedProvider.kt#L19-L94)
- [PathMapper.kt](file://src/main/kotlin/com/github/kingseast/myideaplugin/navigation/PathMapper.kt#L83-L170)

## 结论
YamlToTestGotoRelatedProvider通过严格的路径验证与清晰的解析流程，实现了从YAML配置文件到Java测试方法的可靠导航。其与PathMapper、PathMappingConfig以及IDE PSI系统的协作，保证了良好的扩展性与可维护性。配合TestToYamlLineMarkerProvider，形成了完整的双向导航闭环。

## 附录
- 数据流示例（概念性说明）
  - 输入：YAML虚拟文件路径（满足/src/test/resources/case/约定）
  - 中间：PathMapper.mapYamlToJava解析出packageName、className、methodName、javaFilePath
  - 输出：GotoRelatedItem指向PsiMethod，IDE展示“Test Method: {methodName}”

- 单元测试参考
  - PathMapperTest覆盖了无模块路径、嵌套模块路径、非法路径等边界场景，建议对照验证自定义路径约定

章节来源
- [PathMapperTest.kt](file://src/test/kotlin/com/github/kingseast/myideaplugin/navigation/PathMapperTest.kt#L61-L92)