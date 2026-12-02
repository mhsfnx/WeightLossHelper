# WeightLossHelper

WeightLossHelper（减重助手）是一款无广告、无社交的 Android 个人减重记录工具。应用使用自然语言对话、食物图片识别和本地数据库完成体重、饮食与运动记录，并将数据展示在记录页。

当前应用版本：`1.2.0`。

项目不使用开发者服务器。用户档案、体重、饮食、运动和聊天记录保存在手机本地数据库中；AI 请求由 App 直接调用 DeepSeek 和 Qwen-VL 官方接口。

## 当前功能

- AI、记录、用户三页底部导航。
- DeepSeek 多轮文本对话、Function Calling 和聊天历史恢复。
- AI 使用温和、自然、有边界的“减重搭子”语气，避免机械模板化和说教。
- 每次 AI 请求都会注入手机系统时间快照，用于解析今天、昨天、刚才等相对时间。
- 通过自然语言新增或修改体重、饮食、运动记录。
- 通过自然语言新增或修改身高、年龄、性别、目标体重和活动量。
- Room 本地数据库，包含用户档案、体重、饮食、聊天、食物偏好和运动表。
- 记录页显示当前体重、BMI、每日基础代谢、体重与 BMI 双折线、热量摄入柱状图和运动消耗柱状图。
- 营养摄入柱状图支持今日/本周切换，展示蛋白质、脂肪和碳水累计克数。
- 减重目标卡显示目标体重、期望达成日期和每日热量额度。
- 三个记录图表均支持点击数据点查看日期和具体数值。
- 系统相机拍照和系统相册选图，支持最多 4 张待发送图片、取消和继续添加。
- 已发送图片会复制到 App 私有目录并与聊天消息关联，重新进入聊天后仍可查看。
- Qwen-VL 图片识别，自动区分食物和非食物；识别结果交给 DeepSeek 继续处理。
- 食物识别信息包含名称、组成、份量、重量、热量和宏量营养素估算。
- DeepSeek 账户余额查询。
- 用户页提供“清除全部数据”，二次确认后会删除聊天、图片、健康记录、API Keys 和模型选择。

详细说明见 [FEATURES.md](FEATURES.md)。

## 仅使用版：直接安装 APK

如果你只想在 Android 手机上使用，不想参与开发，不需要安装 Android Studio、JDK 或 Gradle。

1. 下载 [减重助手-v1.2.0.apk](releases/current/减重助手-v1.2.0.apk)。
2. 将 APK 发送到 Android 8.0 及以上手机。
3. 点击 APK，按系统提示允许“安装未知应用”。
4. 安装后打开“减重助手”，在“用户”页配置自己的 API Keys。

完整步骤见 [仅使用版-直接安装说明.txt](仅使用版-直接安装说明.txt)。如果需要压缩包下载，也可以使用 [APK 安装压缩包](releases/current/WeightLossHelper-v1.2-apk-install-2026-12-02.zip)。

## 运行环境

- Android 8.0（API 26）及以上
- Android SDK 35
- JDK 17
- Android Studio 或 Gradle 8.13

## 构建和安装

在项目根目录运行：

```bat
gradlew.bat assembleDebug
```

连接已开启 USB 调试的 Android 设备后，双击：

```text
安装减重助手app.bat
```

脚本会编译 Debug APK、选择已授权设备、安装应用并启动主界面。

## API Key

首次使用 AI 前，在应用“用户”页设置：

- DeepSeek API Key：文本对话、记录解析和 DeepSeek 余额查询。
- Qwen-VL API Key：食物和非食物图片识别。

Key 保存在 App 私有 `SharedPreferences`，不会写入源码或日志。当前尚未使用系统密钥库加密。

## 数据与隐私

- 持久化数据只保存在设备本地 Room 数据库中。
- 图片不会发送给 DeepSeek；图片会压缩后发送给 Qwen-VL。
- Qwen 返回的结构化识别文本会发送给 DeepSeek。
- DeepSeek 会接收用户文字、聊天上下文、最近记录摘要和少量食物偏好。
- 项目没有自建后端服务器。

## 已知限制

- AI 热量和份量均为估算值，不应作为精确营养测量。
- Qwen-VL 余额暂时显示“暂不支持，请期待后续开发”。
- API Key 存储尚未加密。
- 图片保存在 App 私有目录，卸载应用或清除数据后会一并删除。

## 版本归档

历史版本和当前源码压缩包位于 [releases](releases)。

- 当前完整源码包：`releases/current/WeightLossHelper-v1.2-2026-12-02.zip`
- 当前最小源码包：`releases/current/WeightLossHelper-v1.2-minimal-2026-12-02.zip`
- 当前直接安装 APK：`releases/current/减重助手-v1.2.0.apk`
- 当前 Debug APK：`releases/current/WeightLossHelper-v1.2-debug.apk`
- 当前 APK 安装压缩包：`releases/current/WeightLossHelper-v1.2-apk-install-2026-12-02.zip`
- 历史版本：`releases/history/WeightLossHelper-v1.0.rar`

## 质量与更新记录

- v1.1.0 回归测试报告：[quality/2026-11-30/TEST_REPORT.md](quality/2026-11-30/TEST_REPORT.md)
- 本轮功能与架构更新留存：[quality/2026-11-30/UPDATE_NOTES.md](quality/2026-11-30/UPDATE_NOTES.md)
