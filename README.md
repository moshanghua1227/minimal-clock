# Minimal Clock · 极简时钟

面向 Android 手机和平板的黑白全屏时钟与专注计时器。适合在书桌上常亮使用，无广告、无账户、无需联网。

<img width="1230" height="575" alt="image" src="https://github.com/user-attachments/assets/3eb38fe2-8c43-43d1-b359-e162175a4f3d" />



图为 v1.0.0 界面预览；v1.0.1 已移除左上角 Logo 和文字。

共同开发者：ChatGPT

[English README](README.en.md)

## 下载

发布后可从本仓库的 [Releases](../../releases) 获取签名 APK。支持 Android 8.0 及以上，建议使用最新版 Android System WebView。

## 功能

- 全屏时钟，完整静态数字，12/24 小时制、日期及秒数开关。
- 横竖屏适配、屏幕常亮、沉浸模式，轻触屏幕唤出菜单。
- 可自定义的番茄钟及休息、正计时、倒计时。
- 暂停、继续、重置及计时结束提醒。
- 本地近七天专注统计，仅累计完整的专注轮次。
- Android 实时计时通知，支持通知内暂停、继续、结束及返回对应页面。

## OPPO 流体云

Android 16 或更新版本上，应用通过系统 Live Updates 实时通知请求提升展示。首次启动计时，请允许通知；也可在应用设置里打开系统通知设置。开始计时后返回桌面检查状态栏胶囊。支持情况取决于设备、系统版本、厂商规则和通知权限；不支持时仍可使用标准计时通知。无需 Root 或悬浮窗权限。

计时使用本机时间与系统闹钟。系统强制停止、重启、禁用通知、限制闹钟或省电策略可能影响后台提醒；暂停和历史记录保存于本机。本公开版没有完成真机测试，原私人版本的实时活动已由用户确认可用。

## 构建

需要 JDK 17 或 21、Android SDK Platform 36 和兼容 Gradle 8.13 的 Android Gradle Plugin 8.12.1。

```sh
gradle :app:assembleDebug
```

调试 APK 在 `app/build/outputs/apk/debug/`。正式包可运行 `gradle :app:assembleRelease` 后使用自己的密钥签名，或使用下述独立脚本。

```sh
export ANDROID_SDK_ROOT=/path/to/android-sdk
export SIGNING_KEYSTORE=/path/to/keystore.jks
export SIGNING_ALIAS=minimalclock
# 安全地在环境中设置 SIGNING_PASSWORD
bash scripts/build-release.sh
```

项目使用 Android Activity、WebView 本地资源、SharedPreferences、AlarmManager 与系统通知。未声明联网权限，不上传用户数据，不含个人资料或私有签名材料。

## 许可证

[MIT](LICENSE)

## 验证

`tests/ui.py` 使用 Python Playwright（可通过 CHROMIUM_PATH 指定 Chromium）检查六种屏幕尺寸及基本操作。`tests/timer_harness.py` 从原生计时逻辑生成独立的 JVM 测试，使用 org.json 依赖运行：

```sh
python tests/timer_harness.py
java -ea -cp /path/to/json.jar Check.java
```
