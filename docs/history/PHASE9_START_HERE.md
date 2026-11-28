# 第九阶段：完整功能扩展

先 Git → Pull → Sync Now → Run，版本 0.9.0。数据库从 v3 升到 v4，保留现有成绩；不要为了升级清除数据。

## 功能入口与预期

| 入口 | 操作与应该看到的结果 |
| --- | --- |
| Home → Update sky & ISS summary | 明确点击才联网。显示新加坡当晚规划分、天气及 ISS 快照时间；失败保留有标记的已有数据。 |
| Home → Plan tonight | 原有新加坡/布里斯班天气、近似月相与新增规划分。分数公式与限制写在页面。 |
| Tonight's sky → Search cities or use approximate area | 输入城市 → Search cities → 选择结果 → Load selected area's sky。仅选择不会加载天气。 |
| 同页 → Use approximate location | 按需申请粗略定位；拒绝后仍可城市搜索。允许后只取一次并取整到0.1度，需再点击加载才请求天气。模拟器未提供网络定位时使用城市搜索。 |
| Home → Explore daily astronomy picture | Load latest APOD 获取 NASA 最新已发布数据（显示实际日期）；图片需再点击加载，视频明确由浏览器打开。支持收藏/取消，收藏元数据本机保存，图片不离线保存。 |
| Learn → Try visual star recognition | 猎户、仙后、南十字、天蝎四种简化图形；引导/独立/旋转三种练习。完成四题并保存，在 Progress 查看每种图形的练习表现。 |
| Learn → ISS Lab → Explore the live map & 90-minute track | Load 获取10个位置；滑块选择现在至90分钟后的样本，坐标表可展开。Start live updates 在页面前台时每60秒更新；离开/后台暂停。 |
| Learn → Explore the trajectory privacy experiment | 增加已知点并切换更粗区域，观察虚构轨迹候选数量变化。不是收集用户轨迹，也不宣称几个点确定物理轨道。 |
| Progress → View badges and star patterns | 五枚徽章、连续活动天数、逐星座识别表现、最近活动日期。没有数据就显示空状态。 |
| Progress → Foreground learning time | 只累计学习页面在前台可见的时间；后台停止。与包含暂停的测验会话时长分开，也不等于注意力测量。 |
| Settings → Privacy & data | 查看新增记录数量、粗略定位授权状态、权限设置入口与额外天气缓存清除。 |
| Privacy → Reset all local app data | 确认后由 Android 清除本机记录、收藏、缓存、设置和保存状态，App 关闭；重新打开为初始状态。请只在确实要删除时确认。 |

## NASA 配置

使用 NASA 现行官方 JSON 入口，默认附带公共 DEMO_KEY，可直接尝试，但可能被限流。可选：在本地 `local.properties` 加入 `nasa.api.key=你申请的密钥`，同步再运行。不把该文件或密钥传到 GitHub。客户端密钥不是不可提取的秘密。

## 新增数据与规则

- 旧测验与 ISS 成绩保留；识图成绩单独保存，使用稳定ID防止重复写入，并遵循历史删除版本保护。
- 每日统计和徽章基于已完成活动；连续天数按设备本地日期计算。休息不会扣除已获得徽章。
- 识图“熟悉”只代表至少3次、历史正确率80%的这些练习，不代表真实夜空的掌握认证。
- 观星规划分是透明的教学规则，不是专业预测或安全判断；缺失数据不填0分。
- 新天气缓存按模糊区域保存，有期限，可单独删除。
- 示例轨迹、世界地图轮廓和星座连线都是教学示意，不能作导航或观测星图。

验证状态：2026年11月28日，应用与设备测试包构建成功；89个JVM测试、34个Android 35设备测试全部通过，失败、错误、跳过均为0。已检查19张实际测试截图。NASA现行接口、城市搜索、天气与ISS轨迹的独立在线连通检查均成功。

真实重置检查已通过：先完成一轮真实测验并确认有记录，再点击重置，重新打开App后检查各类存储计数与前台学习时间为空。定位拒绝后城市搜索仍可用，也已由设备流程验证。

验证记录：https://github.com/chenshirui71-create/CP3406-Starlit-Atlas/actions/runs/46108955080

这些检查在全新的独立测试模拟器中完成，不是你的个人设备。连接设备测试会写入练习并撤回被测App的粗略定位授权；完整设备检查脚本还会删除目标App数据，必须使用专用测试模拟器。源码普通升级不需要清除已有数据。
