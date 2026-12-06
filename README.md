<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="Side Logo" width="96" />
</p>

<h1 align="center">Side</h1>

<p align="center">
  一款温柔、私密、去性别化的个人体验手帐与复盘安卓 App
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-brightgreen" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Kotlin-2.3.21-7F52FF" alt="Kotlin 2.3.21" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/License-GPL--3.0-blue" alt="GPL-3.0" />
</p>

---

**Side** 帮助你无压力地记录当下的感受、珍藏开心的回忆，并在日后复盘最适合自己的节奏与偏好。数据完全保存在本机并加密存储，无任何云端追踪或说教式提示。

> 本项目基于 [sky22333/luleme](https://github.com/sky22333/luleme) 进行二次开发与全面界面重构。

## 应用截图

<div align="center">
  <img src=".github/demo/1.png" alt="手帐时间流" width="180" />
  <img src=".github/demo/2.png" alt="月历视图" width="180" />
  <img src=".github/demo/3.png" alt="全选填记录表单" width="180" />
  <img src=".github/demo/4.png" alt="四维回忆与评估" width="180" />
  <img src=".github/demo/5.png" alt="主题外观与偏好设置" width="180" />
</div>

## 功能特点

- **手帐双视图**：
  - **时间流视图**：按日期倒序展示回忆卡片，支持点击展开详情、编辑或删除；右上角内置低调「轻计时」秒表，结束后一键带入分钟数。
  - **月历视图**：今日高亮标记，有记录的日期直接展示对应的黄豆表情；同日多条记录默认显示体验最高分的表情并附带次数角标，点选任意日期即可查看或补录。
- **全选填分组表单**：
  - 支持常用 + 情绪分组扩展的黄豆表情、1–5 颗爱心满足度评分与时长填写。
  - 「准备与环境」「过程与道具」「感受与复盘」三组可折叠表单，涵盖事前准备、环境、体力/口渴、服装、体位、道具/工具、润滑剂与效果、流程、释放/高潮感、氛围/心情、不适感及来源与自由备注。
  - 每项均支持 **常用标签点选 + 自定义标签新增 + 文本框补充**。
  - 全屏防误触编辑页，自动避让输入法，支持草稿自动暂存、手动「存为草稿」与退出二次确认。
- **去性别化与按需备选项**：
  - 在「我的 → 性别与备选项偏好」中提供可折叠下拉菜单，支持 **通用 / 不设定、男性、女性、多元 / 男娘 / 跨性别、全部显示** 预设及各部位模块自由微调。
  - 仅控制填表时的候选标签展示，不影响历史记录与用户自定义标签。
- **四维回忆与评估**：
  - 支持横向滑动翻页、纵向滚动查看明细，包含 **高光回忆**、**体验关联**、**不适复盘** 与 **温和趋势**，客观呈现偏好组合与节奏。
- **多套主题与夜间沉浸**：
  - 内置 **粉色、粉蓝白、多巴胺、性冷淡** 四套日间配色方案，以及柔和不刺眼的 **深莓紫夜间沉浸模式**（支持跟随系统、日间、夜间切换）。
- **隐私安全与伪装模式**：
  - **本地加密**：记录详情与备注采用 Android Keystore (`AES/GCM/NoPadding`) 加密存储。
  - **隐私伪装模式**：在「我的 → 安全与隐私」中开启后，每次打开或从后台切回仅展示纯日历与每日表情，隐藏所有导航与文字详情；**连续点击右上角 😍 表情 5 次**即可进入真实页面。
  - **系统应用锁**：支持调用系统锁屏密码或生物识别解锁。
- **数据备份与迁移**：
  - 在「我的 → 数据管理」下拉菜单中集成 **本地 JSON 备份/恢复、清空数据与 WebDAV 云同步**，兼容导入旧版 `luleme` v1 JSON 备份。
  - > 注意：导出的本地和 WebDAV JSON 文件为未加密明文，包含所填完整详情，请妥善保管。

## 技术栈

| 模块 | 技术选型 |
| :--- | :--- |
| 开发语言 | Kotlin 2.3.21 |
| UI 框架 | Jetpack Compose + Material Design 3 |
| 应用架构 | MVVM + Hilt（依赖注入）+ Kotlin Coroutines / Flow |
| 本地数据库 | Room 2.8.4（含无损迁移 `MIGRATION_1_2`、`MIGRATION_2_3`） |
| 加密与安全 | Android Keystore (`AES/GCM/NoPadding`) + AndroidX Biometric |
| 序列化与云同步 | Gson 2.13.2 + 原生 WebDAV 客户端 |
| 构建与兼容 | AGP 9.2.0 / Gradle 9.4.1 / KSP / minSdk 26 (Android 8.0+) / targetSdk 36 |

## 本地构建

1. 安装 **JDK 17+** 与 **Android SDK**（需安装 `platforms;android-36.1` 与 `build-tools;36.0.0`）。
2. 在项目根目录执行：

```bash
# 构建 Debug APK
gradle :app:assembleDebug

# 构建 Release APK（如需正式签名，可按 .github/workflows/build-release.yml 配置签名环境变量）
gradle :app:assembleRelease
```

## 开源许可

本项目遵循 **GNU General Public License v3.0 (GPL-3.0)** 协议开源，详见 [LICENSE](LICENSE) 文件。

- 原项目版权归属：`Copyright (C) 2025 github.com/sky22333`（[sky22333/luleme](https://github.com/sky22333/luleme)）
- 本项目在原项目基础上进行了大量功能重构与界面设计，衍生代码同样遵循 **GPL-3.0** 协议发布。你可以自由使用、修改和再分发，但分发时须保持 GPL-3.0 协议、保留原作者与本项目的版权及修改声明，并公开完整源代码。
