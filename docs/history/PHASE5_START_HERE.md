# 第五阶段：ISS 位置预测挑战

视觉、插画、按钮反馈和音效仍留到最后统一制作，当前不代表最终展示样式。

1. Git → Pull → origin/main，点击 Sync Now，完成后 Run。
2. 先到 Progress，确认原有测验成绩仍在。这次数据库从v1升级到v2，只新增预测表，不清空原表。
3. Learn → ISS Lab → Try the prediction challenge → Start online challenge。
4. 等待数据：灰点为较早样本，蓝点为起点。目标是蓝点之后10分钟的位置，并非从你点击开始计时。
5. 点击网格放置预测点，也可以通过 Enter coordinates instead 输入经纬度。
6. 点击 Check and save，出现绿色的服务商预报位置、误差和练习分。无需等待10分钟。
7. 提交后不能更改本轮答案；New round 会获取新一轮。失败时可以重试。
8. Progress → ISS challenges 应显示挑战次数、最好练习分和平均预报误差；重新打开App后应保留。
9. 旋转屏幕应保留本轮；连续点击提交不应增加重复记录。
10. 原有测验、天气和ISS快照仍应工作。

误差是地表子点的球面近似距离，不是空间站飞行距离。绿色位置为预报，不是未来实测真值。
本次新增重点：触摸坐标转换、球面距离、稳定任务ID、Room升级、共享限流、状态恢复。

测试：gradlew.bat testDebugUnitTest；设备：gradlew.bat connectedDebugAndroidTest。
已验证：2026年11月26日，64个JVM单元测试和15个Android 35设备测试全部通过，无失败、错误或跳过。
其中包括保留旧成绩的Room升级、重复保存、缓存操作和手动坐标提交。实际联网与完整视觉/触摸体验仍需检查。
