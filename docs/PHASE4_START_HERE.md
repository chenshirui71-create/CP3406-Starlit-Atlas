# 第四阶段：今夜天空

本阶段先完善功能和结构，不进行最终视觉、按键或音效设计。

1. 在当前克隆的项目点击 **Git → Pull → origin/main**，Sync 后 Run。
2. 首页点击 **Plan tonight**，进入 Tonight's sky。底部 Home 应保持选中。
3. 选择 Singapore 或 Brisbane，再点 **Load tonight's forecast**。不会申请定位权限。
4. 成功后应看到城市、当地日期、获取时间、18:00–06:00 窗口云量/降雨、日落和次日日出。
5. 点击 **Show hourly details** 查看逐小时数据，再收起；月相是本地近似计算，不是实时天文观测。
6. 换城市后，旧城市的数据应立即消失，点 Load 才获取新城市预报。
7. 成功获取后关闭并重开 App，再进入同一城市点 Load，应可读到15分钟内的天气缓存。
8. 断网测试：15分钟内会正常使用缓存；过了15分钟再请求，若同一晚缓存仍在24小时内，应明确提示旧缓存和刷新失败。跨日期的旧预报不作今晚预报。
9. 点击 **Delete weather cache** 应清空天气显示；Progress 的测验记录仍保留。
10. 回到 Learn 和 ISS Lab，检查原有功能；天气 API 和 ISS API 使用不同的 Repository。

缓存24小时保留是“下次加载时清理”，不是后台准时删除。月相、日落都不能保证星空可见。
本版只支持两个预设城市，没有城市搜索或 GPS；这些入口未实现前不会显示为已完成。

测试：`gradlew.bat testDebugUnitTest`；设备测试：`gradlew.bat connectedDebugAndroidTest`。
新增重点：带时区的时间处理、跨午夜的数据窗口、Room缓存生命周期、取消旧请求、缺失数据处理。
