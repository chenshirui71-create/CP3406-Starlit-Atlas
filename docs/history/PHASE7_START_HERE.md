# 第七阶段：插画、视觉与真实音效

1. Git → Pull → Sync Now → Run。无需卸载，不清空原有成绩。
2. Home 应显示星尘与小人剪影的插画、四芒星主按钮、紧凑入口。
3. Learn（页面标题 Discover）→ Practice：先选 Constellations / Planets，再开始本主题；一次展示一个任务介绍。
4. Field guide → 点击一个条目：展开示意图、知识解释和来源。图解不是精确星图或按比例的天体照片。
5. 答题选项会播放不同的短音，并保留文字解释；关闭声音仍可完整完成任务。
6. Settings → Ambient music 打开，等待 Preparing local ambience… 变为 Space ambience playing；默认关闭，音乐由本机资源播放。
7. Sound effects 打开后点 Test sound。音量滑块在松手后保存并应用；还需检查模拟器媒体音量和电脑音量。
8. 切到模拟器 Home 或其他 App，音乐应暂停；正常返回可恢复。若另一音频 App 永久取得焦点，需要关再开 Ambient music。
9. 切换页面或旋转手机不应叠加音乐。Calm mode 开启后星尘、导航过渡和按钮缩放停止，声音开关独立控制。
10. Progress 的环形图只表示实际练习正确率，不代表整体掌握度；ISS 标记同时使用不同颜色和形状。

自动化结果：2026年11月27日，应用和设备测试包构建成功；78 个 JVM 单元测试、25 个 Android 35 设备测试全部通过，失败、错误、跳过均为 0。实际播放器开始、暂停、恢复、静音和释放检查通过；首页与展开图鉴的实际截图已检查。测试不能代替你听音质，也未代替你电脑上的长期性能、大字体和平板检查。
验证记录：https://github.com/chenshirui71-create/CP3406-Starlit-Atlas/actions/runs/45956869236

如果再次出现无响应，记录页面与动作并获取新日志；此前日志显示模拟器系统负载很高，冷启动后已由你确认恢复。此次背景降低了动态绘制频率，但没有把此前 ANR 武断归因于某一段代码。

本次新增知识：Compose Canvas 与绘制缓存、图像资源、状态提升、按需展开、MediaPlayer/SoundPool、音频焦点、Activity 生命周期及资源释放。
