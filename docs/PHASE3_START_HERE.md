# 第三阶段：ISS Lab

这次不需要下载 ZIP，也不需要重新导入项目。

1. 在克隆的 Android Studio 项目点击 **Git → Pull**，分支选择 `origin/main`。
2. 等待 Gradle Sync，再 Run。首页应出现 **ISS Lab → Explore ISS Lab**。
3. 打开后先显示连接说明；此时不应弹出定位权限。点击 **Get ISS position** 才联网。
4. 成功后显示 UTC 数据时间、坐标网格、经纬度和高度。每次得到的是快照，不会自动刷新。
5. 回答南北半球问题：首次选项锁定并出现解释。相同快照保持答案；新快照重新作答。
6. 30 秒内重复刷新使用缓存；30 秒后刷新才请求新位置。数据源也可能返回相同时间的数据。
7. 断网时尝试刷新：第一次加载失败应有错误文字并可重试；已有快照时保留旧数据并标出刷新失败。
8. 恢复网络后等待至少五秒重试。若出现服务限流提示，等待一分钟。
9. Learn 的离线题库和 Progress 记录仍应正常。ISS 小挑战是探索，不计入测验统计。
10. 测试：`gradlew.bat testDebugUnitTest`；设备测试：`gradlew.bat connectedDebugAndroidTest`。

GitHub Actions 会检查编译和 JVM 测试。设备交互测试仍需模拟器/真机；请按实际结果记录。
若 Pull 提示本地有修改，先保留修改，复制提示给我；不要直接点强制覆盖或 reset。

本阶段尚未实现：ISS 轨迹/预测挑战、天气、APOD、音效和删除全部学习数据。
