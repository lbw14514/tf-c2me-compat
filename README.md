# 第一部分 普通使用者

## tf-c2me-compat 暮色森林 × C2ME 兼容补丁

让暮色森林和 C2ME 一起跑得起来的兼容补丁 只补密度函数绑定 不带任何游戏内容

> **免责声明** 装之前先备份存档 本 mod 按现状提供 不承诺任何版本下都不崩 出问题先卸掉本 mod 看能不能复现 再去提 issue

作者 雾雨卢本伟

## 适用于

MC **26.1.x 26.2.x 26w14a** 三档 Fabric 与 NeoForge 双加载器 对应暮色森林 [Twilightforest-Re26](https://github.com/Lonmo0208/Twilightforest-Re26) 的 26.1.x 26.2.x 26w14a 生产分支 以及对应版本的 C2ME

**不支持** 26.3 开发线 那一支还在开发 本补丁没实测 26.3 的 c2me 自己也还在测试阶段 上游 API 一变本补丁就失效

## 装了有什么效果

- 暮色森林维度正常走 C2ME 的多线程区块生成
- 暮色森林的自定义密度函数接进 C2ME 的 dfc 编译器 不再回落到 `DelegateNode`
- 装了 OpenCL 模块的环境里 开 OpenCL 不再崩

## 版本对应表

| 下载物 | 加载器 | MC 版本 | 对应暮色森林分支 |
|---|---|---|---|
| `tfc2mecompat-*+mc26.x-fabric.jar` | Fabric | 26.1.x 26.2 26w14a | `26.1.x-Fabric` `26.2.x-Fabric` `26w14a-Fabric` |
| `tfc2mecompat-*+mc26.x-neoforge.jar` | NeoForge | 26.1.x 26.2 | `26.1.x` `26.2.x` |

每个加载器只需一个 jar 配套对应加载器与 MC 版本的 C2ME 即可

## 怎么用

1. 按版本对应表准备好这些 mod 全部放进 `mods` 文件夹
   - 暮色森林 Twilightforest-Re26 对应版本
   - C2ME [Modrinth](https://modrinth.com/mod/c2me) 对应你的加载器与 MC 版本
   - Fabric API 仅 Fabric 端需要
   - 本 mod 去 [Releases](../../releases) 下载 或自行构建
2. 要 GPU 加速就再装 [C2ME OpenCL 模块](https://modrinth.com/mod/c2me-ocl)（匹配你的 C2ME 版本）和 [ScalableLux](https://modrinth.com/mod/scalablelux)
3. 进游戏即可

日志里出现 `[TF-C2ME-Compat] Twilight Forest <-> C2ME dfc bindings active` 就说明生效了

## 它会改你的 c2me.toml

> **注意** 本 mod 启动时会改写 `config/c2me.toml` 里的两个键 都置成 `true`
>
> - `openclAccel.allowIncompatibilityFallback`
> - `openclAccel.allowGPUDevices`
>
> 本次会话还会用 Unsafe 直接改 C2ME 的 `static final` 字段 让改动立刻生效

为什么要改 `allowIncompatibilityFallback` OpenCL 模块遇到编不了的密度函数会直接崩世界 打开这个开关才会回落到正常路径

`allowGPUDevices` 是给 OpenCL 模块放开 GPU 设备授权 不想让它用 GPU 就自己把这一行改回 `false` 下次启动 C2ME 读到的是文件里的值

**卸掉本 mod 不会把这两个键改回来** 想恢复自己进文件改

## 公式来源

密度函数公式改写自 [Twilightforest-Re26](https://github.com/Lonmo0208/Twilightforest-Re26) 该仓库及其各分支的许可证 未核实 引用与再分发前请自行确认

## 许可

MIT 本 mod 不包含不修改不分发 C2ME 与暮色森林的任何代码 只通过 C2ME 的公开注册表（`McToAst` `BytecodeGenRegistry` `OpenCLCGenData`）注册兼容内容 C2ME 属其作者所有 ARR

## 想自己构建

看 [DEVELOPING.md](DEVELOPING.md) 需要 JDK 25

ASM SLF4J Fabric Loader NeoForge FML 走公开 maven 坐标 版本写在 `build.gradle`
暮色森林 C2ME C2ME OpenCL 模块和 `minecraft-common` 没有公开坐标 继续放 `libs/`
每个 jar 的下载地址与 sha256 见 DEVELOPING 的 libs 表 照表校验 不要用来源不明的 jar
