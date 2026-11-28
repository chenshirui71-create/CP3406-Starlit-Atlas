# 第六阶段：隐私与数据管理

1. Android Studio：Git → Pull → origin/main，点击 Sync Now，完成后 Run。
2. 先到 Progress 确认旧成绩仍在。学习数据库升级到 v3，保留原测验和 ISS 记录。
3. Settings → Privacy & data，查看当前记录数量。展开 What is sent online?，查看各功能实际发送的字段说明。这不是逐次网络日志。
4. App 不申请定位权限，天气使用预设城市区域。Review Android app settings 打开系统的本 App 设置页。
5. 点 Delete learning history，先点 Cancel：成绩应保留。
6. 只有你愿意删除当前练习成绩时，才确认 Delete history。这会清除所有测验答案与 ISS 挑战成绩、结束旧的未完成题目，并返回 Home；保留题库、偏好设置和天气缓存。也可以先用新建的测试模拟器检查此步。
7. 确认删除后，Progress 应为空。重新开始一个测验或挑战后，新的成绩应能正常保存。
8. Clear weather cache 只清理天气缓存，不清理学习记录；下次主动获取天气后可能再次产生缓存。

本次新增知识：Room 事务与级联删除、数据库迁移、Flow 计数、确认对话框、删除后返回栈管理，以及用历史版本号阻止旧草稿重新保存。

测试状态：2026年11月27日，应用与设备测试包构建成功；70 个 JVM 单元测试、23 个 Android 35 设备测试全部通过，失败、错误、跳过均为 0。
验证记录：https://github.com/chenshirui71-create/CP3406-Starlit-Atlas/actions/runs/45949928085
自动化删除测试使用独立测试数据库，不会删除你设备中的数据。

当前仍为功能版。最后一阶段将集中制作复古星图、插画、按钮交互、背景氛围和真实音乐/音效。现有音频选项只保存偏好，还未播放声音。
