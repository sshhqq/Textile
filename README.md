# Textile

纺织术语小词典 —— 一款为纺织专业学生做的安卓 App，离线可用。

## 功能

- **搜索**：中文、英文、拼音都能查；本地没有的词会自动联网去 Wikipedia 查，搜到的词条会保存下来，下次断网也能看
- **分类浏览**：纤维 / 面料 / 工艺 / 检测，共 500 个术语词条
- **词条详情**：配图、详细解释、主要特点、常见用途、易混淆对比、英文例句
- **每日一词**：打开 App 每天认识一个新术语
- **收藏**：常查的词存起来，本地保存
- **英文朗读**：点喇叭听英文名和例句发音（系统 TTS）

## 数据

词条数据在 `app/src/main/assets/terms.json`，配图在 `app/src/main/assets/images/`，
全部打包在 App 内，不需要联网。词条内容为原创整理，面向纺织专业初学者。

校验数据完整性：

```bash
python3 tools/validate_terms.py
```

## 构建

用 GitHub Actions 自动打包：推送到 main 分支后自动运行单元测试并构建 APK，
发布到仓库的 Releases 页面，下载即可安装。首次启用需要手动添加 workflow 文件，
步骤见 [WORKFLOW-SETUP.md](WORKFLOW-SETUP.md)。

也可以用 Android Studio 打开本项目本地构建（需要 JDK 17）。

## 技术

Kotlin + Jetpack Compose，单 Activity，最低支持 Android 8.0（API 26）。

## 图片来源

词条配图均为真实照片，来自 Wikimedia Commons（CC0 / CC BY / CC BY-SA / 公有领域），经裁剪缩放后使用。逐张来源、作者与许可证见 [ATTRIBUTIONS.md](ATTRIBUTIONS.md)。
