# K90 Performance

适用于 Android 设备的无 Root 状态监测工具示例。

## 当前功能
- 查看系统报告的总内存和可用内存
- 读取电池温度（系统提供时）
- 显示 Android 热状态（系统版本支持时）
- 显示当前屏幕刷新率
- 保持屏幕常亮开关
- 快捷打开系统电池、显示设置

## 云端编译
将本项目中的全部文件和文件夹上传到 GitHub 仓库的 main 分支，GitHub Actions 会自动编译。也可在仓库 Actions 页面手动运行 `Build K90 Performance APK`。
编译成功后，打开运行记录，在 Artifacts 区域下载 `K90Performance-debug-apk`，解压得到 `app-debug.apk`。

## 限制
无 Root 普通应用不能直接强制 CPU/GPU 最高频率、修改内核调度器或绕过系统温控。
