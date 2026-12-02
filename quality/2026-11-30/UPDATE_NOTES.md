# WeightLossHelper v1.1.0 更新留存

- 记录日期：2026-11-30
- 版本：`1.1.0`
- Room Schema：4
- 回归结论：通过

本文记录本轮 v1.1 功能更新以及为后续扩展大模型、维护数据库和降低耦合度所做的架构调整。测试结果另见 [TEST_REPORT.md](TEST_REPORT.md)。

## 1. 用户可见更新

### 1.1 减重目标卡

记录页“身体数据”下方新增紧凑型减重目标卡，展示：

- 目标体重
- 期望达成日期
- 每日热量额度

用户档案和 Room 数据库同步扩展：

- `target_date`
- `daily_calorie_limit`

热量摄入图优先使用用户设置的每日热量额度作为推荐线。

### 1.2 图表数据点交互

三个图表均支持点击数据点查看具体值：

- 体重与 BMI 双折线图：显示日期、体重和 BMI。
- 热量摄入柱状图：显示日期和摄入热量。
- 运动消耗柱状图：显示日期和消耗热量。

月视图会稀疏显示横轴日期，避免标签重叠。

### 1.3 AI 饮食分析增强

记录或修改饮食时，AI 提示词要求：

- 按主要食材拆解热量组成。
- 尽量给出食材估算重量和对应热量。
- 说明估算误差。
- 在结果末尾给出当天累计总摄入。
- 根据当天饮食给出简短的下一餐建议。

应用会在请求前读取当天已有饮食与累计热量，作为 AI 上下文。

## 2. 架构更新

### 2.1 拆分数据访问

删除了单体 `LocalDataRepository`，改为按职责定义接口：

- `ProfileRepository`
- `WeightRepository`
- `DietRepository`
- `ExerciseRepository`
- `ChatRepository`
- `FoodPreferenceRepository`
- `AiRecordRepository`
- `LocalDataAdminRepository`

具体 Room 实现位于 `data/repository`。UI 和用例通过接口访问数据。

### 2.2 引入组合根

新增 `AppContainer`，统一创建：

- Room 数据库
- Repository 实现
- AI 服务与模型注册表
- API Key 存储
- AI 工具执行器
- 余额服务

`MainActivity` 不再直接构造 Repository 或 Room 数据库。

### 2.3 降低 Activity 复杂度

`MainActivity` 从约 1,085 行缩减到 261 行，当前由两个控制器承担细分职责：

- `ChatController`：聊天历史、AI 请求、图片识别编排、工具执行和聊天界面更新。
- `ImageAttachmentController`：拍照、相册选择、待发送图片预览、临时文件和取消逻辑。

### 2.4 大模型调用与厂商解耦

新增与厂商无关的 AI 边界：

- `TextAiService`
- `VisionAiService`
- `AiChatRequest`
- `AiChatResponse`
- `AiToolInvocation`
- `AiErrorCode`
- `AiProviderIds`

新增具体适配器：

- `DeepSeekTextAiService`
- `QwenVisionAiService`

新增：

- `AiModelRegistry`：按 Provider ID 获取可用 AI 服务。
- `AiModelPreferences`：保存用户或后续界面选择的模型偏好。
- Provider 维度的 `ApiKeyStore`：为以后增加其他文本模型或视觉模型保留扩展点。

`ChatController` 不直接依赖具体 HTTP 请求类和响应类。

### 2.5 工具执行与数据映射分层

新增 `AiToolExecutor`，负责：

- 解析 AI 工具调用。
- 校验参数。
- 写入对应 Repository。
- 对错误进行分类和返回。

新增 Domain Model：

- `UserProfile`
- `WeightEntry`
- `DietEntry`
- `ExerciseEntry`

新增 `EntityMapper`，在 Repository 边界完成 Room Entity 与 Domain Model 转换。UI 不再直接引用 Room Entity。

## 3. 数据库兼容

- Room 数据库升级到版本 4。
- 保留用户档案、体重、饮食、运动、聊天历史和喜爱食物画像表。
- 用户档案新增减重目标日期和每日热量额度字段。
- 模拟器使用覆盖安装后仍能读取升级前已有数据。

## 4. 本轮测试结果

- `clean testDebugUnitTest assembleDebug lintDebug`：成功。
- JUnit：5/5 通过。
- Lint：0 errors，39 warnings。
- API 35 模拟器：安装、启动、旧数据保留、三个 Tab、余额和图片入口均通过。
- 应用进程：未发现崩溃、Room 迁移错误或 SQLite 异常。

完整证据、命令、APK 哈希和源码快照哈希见 [TEST_REPORT.md](TEST_REPORT.md)。

## 5. 本次留存内容

- `artifacts/app`：本次验证的 Debug APK。
- `artifacts/source`：去除 IDE、VCS、构建输出和本机配置后的源码快照。
- `artifacts/tests`：原始 JUnit XML。
- `artifacts/reports`：Lint 和 Gradle 问题报告。
- `artifacts/screenshots`：AI、记录、用户页面及图片入口截图。
- `TEST_LOG.txt`：可检索的文本测试记录。
- `SHA256SUMS.txt`：归档文件完整性校验。

## 6. 后续建议

1. 在至少一台真实 Android 设备上验证相机、相册、网络切换和后台恢复。
2. 增加 Repository 和 AI 适配器测试，尤其是模型回退和错误映射。
3. 逐步处理 Lint 的 RTL、过度绘制和依赖版本提示。
4. 在新增其他大模型时只增加适配器并注册 Provider，避免修改 `ChatController`。
5. 正式发布前完成 Release 签名、API Key 安全存储和完整的隐私合规说明。
