# WeightLossHelper v1.1.0 回归测试报告

- 测试日期：2026-11-30
- 测试对象：WeightLossHelper Android App
- 版本：`versionCode 2` / `versionName 1.1.0`
- 包名：`com.weightloss.helper`
- 测试基线：Git `HEAD` 为 `25a3cb3`，测试的是包含当前未提交功能与架构调整的工作区
- 结论：**通过当前回归范围**

## 1. 测试范围

本次回归覆盖以下内容：

- 从干净构建目录执行单元测试、Debug APK 构建和 Android Lint。
- AI 工具调用解析、Room Entity 与 Domain Model 映射、Qwen 图片请求序列化。
- UI 层是否仍直接依赖 Room Entity 或已删除的 `LocalDataRepository`。
- `MainActivity` 是否直接构造 Repository 或数据库。
- AI 对话控制器是否直接依赖具体厂商的请求类与网络传输类。
- API 35 模拟器安装、启动、旧数据保留、主要页面渲染和图片入口。
- 应用进程日志中的崩溃、Room 迁移和 SQLite 异常。

本次没有把真实相机硬件、真实相册内容、真实 DeepSeek/Qwen 完整问答链路和正式签名发布纳入自动化回归。

## 2. 测试环境

| 项目 | 环境 |
| --- | --- |
| 操作系统 | Windows |
| JDK | 17 |
| Gradle Wrapper | 8.13 |
| Android Gradle Plugin | 8.13.2 |
| compileSdk / targetSdk | 35 / 35 |
| minSdk | 26 |
| 模拟器 | `WeightLossHelper_API_35` |
| Android 版本 | Android 15 / API 35 |
| ADB 序列号 | `emulator-5554` |

## 3. 构建与自动化测试

执行命令：

```powershell
.\gradlew.bat clean testDebugUnitTest assembleDebug lintDebug --console=plain
```

结果：

- Gradle：`BUILD SUCCESSFUL`
- 执行任务：51 个
- JUnit：5 个测试，0 失败，0 错误，0 跳过
- Lint：0 errors，39 warnings
- Debug APK：构建成功

### 3.1 单元测试明细

| 测试类 | 测试数 | 结果 | 覆盖点 |
| --- | ---: | --- | --- |
| `AiToolCallInterpreterTest` | 3 | 通过 | 体重/饮食/运动工具调用、记录修改、用户资料事实 |
| `EntityMapperTest` | 1 | 通过 | Room Entity 到 Domain Model 的字段映射 |
| `QwenVisionRequestTest` | 1 | 通过 | 图片以 OpenAI 兼容 Data URL 序列化 |

### 3.2 Lint 结果

Lint 没有阻断错误。39 条警告主要分布如下：

| 规则 | 数量 |
| --- | ---: |
| `RtlHardcoded` | 18 |
| `TypographyDashes` | 5 |
| `NewerVersionAvailable` | 4 |
| `Overdraw` | 4 |
| 其他单项提示 | 8 |

这些警告不影响本次 Debug APK 构建和启动，但应作为后续 UI、多语言和依赖升级维护项保留。

## 4. 架构回归检查

| 检查项 | 结果 |
| --- | --- |
| UI 层不直接引用 Room Entity | 通过 |
| UI 层不引用已删除的 `LocalDataRepository` | 通过 |
| `MainActivity` 不直接构造 Repository 或数据库 | 通过 |
| `ChatController` 不包含具体厂商 Transport/Request 类型 | 通过 |
| `AppContainer` 作为组合根创建依赖 | 通过 |

说明：`ChatController` 仍包含面向用户的 Qwen 错误文案映射，`MainActivity` 仍通过 `AppContainer` 获取余额服务；这不属于直接访问厂商传输实现或绕过依赖容器。

## 5. 模拟器冒烟测试

安装方式：

```powershell
adb install -r -t build/outputs/apk/debug/WeightLossHelper-debug.apk
```

结果：

- 安装成功，使用 `-r` 保留已有应用数据。
- 应用启动成功，记录到的启动耗时约为 2.6 秒。
- 原有历史聊天和健康记录仍可显示。
- DeepSeek 余额可读取，Qwen 余额区域显示“暂不支持”。
- AI、记录、用户三个 Tab 均可正常切换和渲染。
- 记录页正确显示当前体重、BMI、基础代谢和减重目标卡。
- 点击图片按钮后，“拍照 / 从相册选择 / 取消”对话框正常打开。
- 按应用 PID 过滤日志后，未发现 `FATAL EXCEPTION`、Room 迁移错误或 SQLite 异常。

系统日志中存在与本应用无关的 Telephony/Finsky 错误，因此没有把整机所有进程日志作为应用通过依据。

## 6. 界面证据

- [AI 页面](artifacts/screenshots/ai.png)
- [记录页面](artifacts/screenshots/record.png)
- [用户页面](artifacts/screenshots/user.png)
- [添加图片对话框](artifacts/screenshots/image_dialog.png)

截图包含回归时已存在的测试健康数据，但没有显示 API Key。

## 7. 构建产物

| 项目 | 值 |
| --- | --- |
| 文件 | `artifacts/app/WeightLossHelper-v1.1.0-debug-2026-11-30.apk` |
| 大小 | 3,034,269 bytes |
| SHA-256 | `F1B60A9C1F1E65AEB5F13B86769C74595301B6D06EF5027CCA08DA14C6B35EF8` |
| Room Schema | 4 |
| Room Identity Hash | `e4d588e63a9b46163035a30439d80ecd` |

该 APK 为 Debug 构建，用于测试和个人安装，不代表已经完成正式签名或应用商店发布。

## 8. 源码快照

| 项目 | 值 |
| --- | --- |
| 文件 | `artifacts/source/WeightLossHelper-v1.1.0-source-2026-11-30.zip` |
| 大小 | 191,899 bytes |
| SHA-256 | `2C9B2C5951CE1ACDDB875D7E36D051C42819EAC1D5332590AA20D7FA34B2A60F` |

快照包含 `src`、Gradle 构建文件、Gradle Wrapper、README、功能说明、使用说明和安装脚本，不包含：

- `.git`
- `.idea`
- `.gradle`
- `build`
- `local.properties`
- `*.iml`
- `releases` 中的旧版本压缩包
- 本次 `quality` 证据目录本身

## 9. 证据文件

- JUnit：`artifacts/tests/`
- Lint HTML/TXT/XML：`artifacts/reports/`
- Gradle 问题报告：`artifacts/reports/gradle-problems-report.html`
- 界面截图：`artifacts/screenshots/`
- 测试 APK：`artifacts/app/`
- 源码快照：`artifacts/source/`
- 所有归档文件校验值：`SHA256SUMS.txt`

## 10. 遗留风险

- 尚未在真机上验证相机权限、真实拍照、不同相册权限策略和厂商系统差异。
- 本次冒烟测试没有重新消耗 API 配额执行完整的 DeepSeek + Qwen 多轮真实请求。
- 没有滚动升级测试脚本；Room 4 的升级只通过当前模拟器保留旧数据启动进行现场验证。
- Lint 仍有 39 条警告，未被本次任务处理。
- API Key 当前保存在应用私有 `SharedPreferences`，尚未接入 Android Keystore 加密。
- 当前版本是 Debug 测试分发，正式发布前仍需 Release 签名、隐私说明和真机验收。
