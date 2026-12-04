# 第二部分 开发者

## 需要什么

- **JDK 25** 构建脚本写死 `release = 25` 本机 JAVA_HOME 指到 21 会直接编译失败
- 联网 第一次构建要下 Gradle 分发 以及其他依赖 见下面的仓库清单
- 一套 `libs/` 的 jar 见下

## 依赖从哪来

有公开坐标的直接走 Gradle 版本固定在 `build.gradle`

| 依赖 | 坐标 | 版本 |
|---|---|---|
| ASM | `org.ow2.asm:asm` | 9.10.1 |
| ASM Commons | `org.ow2.asm:asm-commons` | 9.10.1 |
| SLF4J | `org.slf4j:slf4j-api` | 2.0.16 |
| Fabric Loader | `net.fabricmc:fabric-loader` | 0.19.3 |
| NeoForge FML | `net.neoforged.fancymodloader:loader` | 11.0.16 |

`fabric-loader` 的 POM `packaging` 是 `pom` 所以 `build.gradle` 用 `@jar` 直接取 jar 不解析传递依赖
仓库是 Maven Central Fabric maven 和 NeoForge maven 三处 不需要别的镜像

## 先把 libs 备齐

`libs/*.jar` 已在 `.gitignore` 里 不入库 C2ME 与暮色森林都不许再分发 自己按下面的地址拿
CI 会按同样的地址和 sha256 自动下载 本地手工准备时也建议校验一遍

| jar | 来源 | sha256 |
|---|---|---|
| `twilightforest-26.2.jar` | GitHub Release `Fabric-26.2-4.8.4208` 的 `twilightforest.re26-26.2-4.8.4208-fabric.jar` | `bbf07beee998f3b252af00d5c837ec0e265a029133aa24533487ee46504ad0fd` |
| `c2me-fabric-base.jar` | Modrinth `c2me-fabric` 的 `0.4.2-alpha.0.43+26.2` 主 jar 内 `META-INF/jars/c2me-fabric-base-mc26.2-0.4.2-alpha.0.43-all.jar` | `734d62aad5440acffd3bbcb6a8c76904261ac250c223cbf90b90396d0fe377eb` |
| `c2me-fabric-opts-dfc.jar` | 同一主 jar 内 `META-INF/jars/c2me-fabric-opts-dfc-mc26.2-0.4.2-alpha.0.43.jar` | `10b5d237bd92fb673614b6db8f9cdc27728fac5d80710ae4970c17134dece50a` |
| `c2me-fabric-opts-accel-opencl.jar` | Modrinth `c2me-ocl` 的 `0.4.2-alpha.0.43+26.2` | `22df09ba549ab5d82d465812b5fb5a0ff11f6f096b5fd80ee79de4eea627ed9e` |
| `minecraft-common-26.2.jar` | 见下 | 见下 |

完整的主 jar 与官方 server jar 校验值

- C2ME 主 jar `c2me-fabric-mc26.2-0.4.2-alpha.0.43.jar` `b013229383f51789c57684cbcfc12981c8d791206f3b594866dfeb74aed3770b`
- 官方 26.2 `server.jar` `cdacdfb25898de5e4b4b0e5ddcc2722f77067e46605709c2d886c000ebb63ec5`
- 从 server.jar 解出的 `META-INF/versions/26.2/server-26.2.jar` `183c0499c5f855570ee487dd38e141a53f0121f83a0b07a3bac2d8b6698823e8`

### minecraft-common 为什么不能直接拿官方 server jar

26.2 官方 jar 里 `Beardifier.getBuryContribution` 与 `Beardifier.getBeardContribution` 都是 `private static` 直接编译会报 private 访问错误
暮色森林的 access widener 在游戏运行时会把这俩方法打开 所以编译用的 MC jar 也必须是加宽过的

两条都能通过 `./gradlew build` 的路线

1. 从任意 Twilightforest-Re26 26.2 的 Loom 项目缓存里拿 `minecraft-common-26.2.jar` 内容是加宽后的
   我们验证过的这份 sha256 是 `3a5fedaf9155d638a3124ebda8bf1a5924ad5f6924824b61c06036152cff4668`
2. 下载官方 26.2 `server.jar` 取出 `META-INF/versions/26.2/server-26.2.jar` 再把上面两个方法的 `access_flags` 从 `private static` 改成 `public static`
   CI 里的做法就是这一条 脚本片段在 `.github/workflows/build.yml` 的 Prepare libs 步骤
   补完的 jar 我们本机验证可编译 但 zip 重写后的哈希依赖 Python 版本 不写成固定校验值

## 构建

```bash
./gradlew build
```

Gradle wrapper 是 9.9.3 正式版 `distributionSha256Sum` 写在 `gradle-wrapper.properties`

产出 `build/libs/` 下 `-fabric` 与 `-neoforge` 两个 jar

版本号只有 `gradle.properties` 的 `mod_version` 一处 两个模组元数据用 `${mod_version}` 占位符 由 `processResources` 和 `processNeoforgeResources` 展开

## 测试

```bash
./gradlew test
```

两个用例类共 7 条

- `BeardBoxMathSignatureTest` 反射断言发射器的 `COMPUTE_DESC` 能落到 `BeardBoxMath` 上 并断言重载是 static
- `OpenclFallbackEnablerTomlTest` 覆盖 `c2me.toml` 的段内改写

`expandedOverloadMatchesNodeOverload` 默认跳过 它真的会调原版 `Beardifier` 触发整个原版注册表静态初始化 需要完整游戏运行时依赖 有游戏环境时加 `-Dtfc2me.fullRuntime=true` 打开

跑测试同样需要 `libs/` 齐全 否则 main 都编不过

## CI

`.github/workflows/build.yml` 在 push pull request 和手动触发时跑

1. `setup-java` 装 Temurin JDK 25
2. 按上表的公开地址 `curl` 下载 5 个 jar 每个都用写死的 sha256 校验
3. 官方 26.2 server jar 解包后把 `Beardifier` 两个方法改成 public 供编译
4. `./gradlew build --no-daemon --console=plain` 编出两个 jar 并跑用例

覆盖不到的部分 不启动游戏 不测 OpenCL 设备路径 默认跳过需要完整游戏运行时的那一条用例
Gradle 分发 Maven 依赖与下载的 jar 仍然要联网 这不是离线构建

## 代码结构

| 路径 | 干什么 |
|---|---|
| `CompatInit` | 两个加载器共用的入口 注册绑定再开 OpenCL 兜底 |
| `bind/TfDfBindings` | 把暮色森林的自定义密度函数映射到 dfc 的 AST |
| `ast/BeardBoxNode` `ast/ExpNode` | dfc 里没有的节点类型 |
| `gen/*BytecodeEmitter` | 节点到 JVM 字节码 |
| `gen/*OpenCLCEmitter` | 节点到 OpenCL C |
| `OpenclFallbackEnabler` | 打开 C2ME 的 OpenCL 兜底开关 |
