# Phase 2 本机操作

1. 先在原项目保存当前已跑通的代码。若尚未提交，做一次真实提交：
   `chore: record working Starlit Atlas skeleton`
2. 将本 ZIP 解压到一个新目录，保留原目录作为备份。Android Studio > Open，打开包含
   settings.gradle.kts 的 StarlitAtlas 目录。沿用你已经成功的 JDK/SDK 设置。
   新目录里的 local.properties 由 Android Studio 生成；不要提交此文件。
3. 等待 Sync，运行 app。此包包含新源码，尚未在编辑环境编译，先解决任何真实构建错误。
4. Learn > Field guide：应看到两个主题的知识条目。Learn > Practice：选择一个主题进入4题测验。
5. 选答案后应显示解释且不能改答；Finish 后应进入已保存结果页。
6. Progress：应新增1轮、4题。重开应用后数据应保留。返回学习不应新增一轮。
7. 测验中旋转屏幕，题目顺序与已选答案应保留。中途返回不应增加完成轮数。
8. Settings 切换 Easy/Medium/Hard，再开始新测验，应采用新难度。
9. 运行 JVM 单元测试：Windows 用 gradlew.bat testDebugUnitTest；macOS/Linux 用 ./gradlew testDebugUnitTest。
10. 连接模拟器后运行 connectedDebugAndroidTest；构建用 assembleDebug。记录实际输出。

## Git 提交

这次是一个一起交付的功能批次。验证后可真实提交：
`feat: add offline learning with Room-backed quiz results and progress`
不要把已完成的一批修改倒补成虚构开发过程。后续按实际完成的功能逐次提交。
之后可依次开发：API 错误与缓存、ISS 位置、预测实验、天空预报、隐私控制、声音、响应式和无障碍检查。

新增代码主要在 data/local、domain、ui/learn、ui/quiz、ui/stats 和 di/LearningModule.kt。
暂未实现联网获取、音频播放、星图识别图形、徽章、连续学习、全部数据删除等最终功能。
