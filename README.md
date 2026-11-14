# 空间水族馆 v1.3 项目工程

独立 PICO 空间应用，包名 cn.mindsoul.pico.aquarium，versionCode 4。
本工程是当前 v1.3 源码快照，包含 Kotlin 源码、海洋生物 GLB、图标、音频、Manifest、Gradle Wrapper、版本目录和测试源码。

## 打开与构建
1. 使用 Android Studio 打开仓库根目录。
2. 安装 Android SDK Platform 35；设置本机 SDK 路径。Android Studio 可以创建 local.properties；也可参照 local.properties.example 自行配置。
3. 构建环境使用 JDK 21；Gradle Wrapper 8.13、AGP 8.13.2、Kotlin 2.1.20、PICO Spatial BOM 6.1.9 已固定。目标 ABI 为 arm64-v8a，minSdk/targetSdk/compileSdk 为35。
4. 在仓库根目录执行：
   chmod +x gradlew
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
5. 输出 APK：app/build/outputs/apk/debug/app-debug.apk。
6. 设备测试包：./gradlew assembleDebugAndroidTest；已连接匹配的 PICO 模拟器后可运行 connectedDebugAndroidTest。

首次构建需要网络下载 Gradle 与 Maven 依赖，仓库已写在 settings.gradle.kts。没有打包 Android SDK、JDK 或 Gradle/Maven 缓存，因此不保证新机器离线构建。开发调试签名由本机 Android 工具生成；不含原开发机签名密钥，新机器生成的 APK 可能无法直接覆盖旧调试签名安装。

## 功能与当前边界
- 开屏、本机账号、游客入口、协议弹窗。
- 五种海洋生物、自由游动、沉浸模式、选中拖动/缩放/旋转、隐藏/恢复及删除。
- 上方喜爱榜与心愿墙，下方相机/模型/照片素材窗口；左右脑机模拟面板。
- 日/周/月排行榜与心愿留言、本机账号、导入素材只在本设备保存，未接入云端。
- 支持自包含 GLB 2.0 导入；照片转3D生成尚未接入。
- 当前模拟器没有系统拍照应用，相机返回提示；真实拍照需支持拍照应用的设备。

## 验收记录
- v1.3 构建成功，33项JVM单元测试与4项设备测试通过。
- SpatialUI样式检查0错误0警告。
- 用户已确认“上下窗口和隐藏恢复都正常”。
- 真机拍照、照片生成3D及全部空间手势不属于上述已确认范围。

## 目录
- 仓库根目录：Android 工程（含 gradlew），Vibe Lab 云构建直接在根目录 assembleRelease。
- docs/：版本变更、使用说明及验收记录；旧版变更文档仅作历史参考。
- deliverables/：用户提供的原始界面规范。
- FILES-SHA256.txt：工程文件校验清单。

不包含 build、.gradle、.kotlin、.idea、.scratch、本机local.properties、安装包和重复的迁移输入资源；运行所需资源全部在 android/app/src/main 下。
