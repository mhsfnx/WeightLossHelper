# 功能说明

## AI 对话

应用通过 DeepSeek `deepseek-chat` 处理文本消息。聊天区域支持多轮上下文、图片待发送预览、文字描述、发送状态以及常见错误提示。

AI 可以通过 Function Calling 执行以下操作：

- `insert_weight_record`
- `insert_diet_record`
- `insert_exercise_record`
- `update_weight_record`
- `update_diet_record`
- `update_exercise_record`
- `update_user_profile`

修改记录时，App 会向 AI 提供最近 10 条本地记录的数据库 ID 和摘要，避免修改其他记录。

## 图片识别

用户可以拍照或从相册选择图片。图片首先进入输入框上方的待发送区域，用户可以继续添加或取消，点击发送后才开始分析。

处理流程：

1. 图片在设备上压缩到最长边 1024 像素、JPEG 质量 80%。
2. 最多 4 张图片以 Base64 发送给 Qwen-VL。
3. Qwen-VL 返回严格 JSON 识别结果。
4. 食物图片返回名称、组成、份量、估算重量、热量和宏量营养素。
5. 非食物图片返回场景、物体、颜色、文字等客观特征。
6. 识别结果以文本形式交给 DeepSeek，继续生成回复或执行记录工具。

图片本身不会上传给 DeepSeek。

## 记录页

记录页读取 Room 数据库并展示：

- 最新体重
- 当前 BMI
- 每日基础代谢
- 近 7 天或 30 天体重与 BMI 双轴折线图
- 近 7 天或 30 天每日热量摄入柱状图
- 近 7 天或 30 天运动热量消耗柱状图

BMI 不单独存储，而是根据体重记录和当前身高动态计算。BMR 使用 Mifflin-St Jeor 公式，TDEE 根据活动量系数计算。

用户也可以点击“修改”手动编辑档案并新增体重记录。

## 本地数据库

Room 数据库当前版本为 3，包含：

- `user_profiles`
- `weight_records`
- `diet_records`
- `chat_history`
- `user_food_preferences`
- `exercise_records`

数据库支持从版本 1 和版本 2 自动迁移，不会因升级删除已有数据。

## 设置与账户

- DeepSeek API Key 和 Qwen-VL API Key 保存在应用私有存储。
- DeepSeek 余额通过官方接口查询。
- Qwen-VL API Key 不支持查询百炼账户余额，因此余额区域显示“暂不支持，请期待后续开发”。
- 提供应用介绍和本地数据说明。

## 隐私边界

应用没有自建服务器，但 AI 功能仍需要联网：

- 文本和聊天上下文发送给 DeepSeek。
- 食物和不含食物图片发送给 Qwen-VL。
- Qwen 的识别结果发送给 DeepSeek。
- 本地数据库和聊天记录不上传到开发者服务器。
