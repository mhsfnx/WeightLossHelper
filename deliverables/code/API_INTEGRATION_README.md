# API 服务集成代码说明

本目录是《减重助手》的 API 集成代码摘录，不是独立 Android 工程。完整可构建工程请使用 `02_前端及后台模块开发_源码.zip`。

## 包含内容

- DeepSeek 对话、Function Calling、余额查询和响应解析。
- Qwen-VL 图片分析请求、Base64 图片压缩、模型回退和错误解析。
- Retrofit 与 OkHttp 客户端配置。
- API Key 私有存储。
- AI 工具调用解释器和记录草稿模型。

## 安全说明

- 包内不包含 API Key。
- 实际 Key 从应用的“用户”页输入。
- 当前 Key 使用应用私有 SharedPreferences，尚未加密。
- 第三方请求均使用 HTTPS。

## 主要外部接口

- DeepSeek Chat：`https://api.deepseek.com/chat/completions`
- DeepSeek Balance：`https://api.deepseek.com/user/balance`
- Qwen-VL：`https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions`
