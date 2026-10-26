# WeightLossHelper 源码目录

本项目后续的 Android 源码、资源和测试代码统一放在 `src` 下。

## 目录约定

```text
src/
├─ main/
│  ├─ java/com/weightloss/helper/
│  │  ├─ data/
│  │  │  ├─ local/           Room 数据库、Entity、DAO
│  │  │  ├─ remote/          DeepSeek 与 Qwen-VL 接口
│  │  │  └─ repository/      数据仓库实现
│  │  ├─ domain/
│  │  │  ├─ model/           业务模型
│  │  │  └─ usecase/         跨页面业务用例
│  │  ├─ ui/
│  │  │  ├─ onboarding/      首次建档
│  │  │  ├─ chat/            对话记录
│  │  │  ├─ chart/           体重与热量图表
│  │  │  ├─ settings/        档案、API Key、数据清除
│  │  │  └─ common/          通用 UI 组件
│  │  └─ util/               日志、时间、校验等工具
│  ├─ res/                   Android 布局、字符串、主题等资源
│  └─ AndroidManifest.xml
├─ test/                     本地 JVM 单元测试
└─ androidTest/              设备与界面测试
```

## 分层约束

- `ui` 只负责展示和用户操作，不直接访问网络或数据库。
- `domain` 不依赖 Android UI，承载记录新增、修正、查询等业务规则。
- `repository` 对上层屏蔽 Room 与 API 的差异。
- `data/local` 保存需求文档规定的用户档案、体重、饮食和聊天记录。
- `data/remote` 封装 DeepSeek 与 Qwen-VL，不在界面层直接发起请求。
- API Key 不得写入源码、日志或测试样例。

## 技术基线

项目以需求文档为准，使用 Java、XML 传统视图、Room、OkHttp/Retrofit、Gson 或 Moshi，以及 MPAndroidChart。
