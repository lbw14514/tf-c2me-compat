# 第二部分 开发者

## 需要什么

- **JDK 25** 构建脚本写死 `release = 25` 本机 JAVA_HOME 指到 21 会直接编译失败
- 联网 第一次构建要下 Gradle 分发与 JUnit 从 Maven Central 取
- 一套 `libs/` 的 jar 见下

## 先把 libs 备齐

`libs/*.jar` 已在 `.gitignore` 里 不入库 C2ME 是 ARR 不许再分发 自己去拿

| jar | 来源 |
|---|---|
| `twilightforest-26.2.jar` | 自行构建 Twilightforest-Re26 26.2.x-Fabric 分支 `gradlew build` 其余分支绑定类一致 可复用 |
| `c2me-fabric-opts-dfc.jar` | C2ME 主 jar 解包 `META-INF/jars/` |
| `c2me-fabric-base.jar` | 同上 `-all.jar` |
| `c2me-fabric-opts-accel-opencl.jar` | C2ME OpenCL 模块 可选 只有 OpenCL 路径需要 |
| `minecraft-common-26.2.jar` | 任意 loom 26.2 项目缓存 或 MC 26.2 服务端 jar |
| `fabric-loader-0.19.3.jar` | [FabricMC maven](https://maven.fabricmc.net/net/fabricmc/fabric-loader/) |
| `fml-loader-11.0.16.jar` | [NeoForge maven](https://maven.neoforged.net/) |
| `asm-9.10.1.jar` `asm-commons-9.10.1.jar` `slf4j-api-2.0.16.jar` | Maven Central |

## 构建

```bash
./gradlew build
```

产出 `build/libs/` 下 `-fabric` 与 `-neoforge` 两个 jar

版本号只有 `gradle.properties` 的 `mod_version` 一处 两个模组元数据用 `${mod_version}` 占位符 由 `processResources` 和 `processNeoforgeResources` 展开

## 测试

```bash
./gradlew test
```

用例只覆盖不需要启动游戏的纯逻辑 一个是反射断言 `BeardBoxMath` 存在与发射器 `COMPUTE_DESC` 对应的方法 一个是 `OpenclFallbackEnabler.setKey` 的 TOML 段内改写

跑测试同样需要 `libs/` 齐全 否则 main 都编不过

## CI

**还没有** 卡在 `libs/` 上 流水线要跑构建就得先准备那 8 个 jar 其中 C2ME 和暮色森林要从公开发布解包 属于联网下载步骤 没做完之前不写一个假装能过的 workflow

## 代码结构

| 路径 | 干什么 |
|---|---|
| `CompatInit` | 两个加载器共用的入口 注册绑定再开 OpenCL 兜底 |
| `bind/TfDfBindings` | 把暮色森林的自定义密度函数映射到 dfc 的 AST |
| `ast/BeardBoxNode` `ast/ExpNode` | dfc 里没有的节点类型 |
| `gen/*BytecodeEmitter` | 节点到 JVM 字节码 |
| `gen/*OpenCLCEmitter` | 节点到 OpenCL C |
| `OpenclFallbackEnabler` | 打开 C2ME 的 OpenCL 兜底开关 |
