# 自动打包设置（只需做一次）

GitHub 不允许通过 API 创建 workflow 文件，所以需要你手动在网页上添加一次，
之后每次推送代码都会自动打包 APK 并发布到 Releases。

## 步骤

1. 在 GitHub 新建仓库 `Textile`（公开），把本项目代码推送上去。
2. 打开仓库页面，点 **Actions** 标签页（如果提示启用，点启用）。
3. 点 **New workflow** → **set up a workflow yourself**。
4. 文件名改成 `build-apk.yml`（路径应为 `.github/workflows/build-apk.yml`）。
5. 把下面代码块里的全部内容粘贴进去，点 **Commit changes** 提交。
6. 提交后会自动开始打包（Actions 页可看进度），成功后在仓库 **Releases**
   页面下载 `Textile-v1.0.0.apk` 安装即可。

## workflow 内容

```yaml
name: Build APK

# 每次推送到 main 自动打包，也可以手动触发。
# 打包成功后 APK 会发布到 Releases，直接点链接就能下载安装。
on:
  push:
    branches: [main]
  workflow_dispatch:

permissions:
  contents: write

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'

      # 仓库里没有 gradle-wrapper.jar，直接用指定版本的 Gradle。
      - name: Set up Gradle
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.11.1'

      - name: Run unit tests
        run: gradle testDebugUnitTest --stacktrace

      - name: Build release APK
        run: gradle assembleRelease --stacktrace

      - name: Prepare APK file
        id: apk
        run: |
          VERSION=$(grep -oP 'versionName = "\K[^"]+' app/build.gradle.kts)
          cp app/build/outputs/apk/release/app-release.apk "Textile-v${VERSION}.apk"
          echo "version=${VERSION}" >> "$GITHUB_OUTPUT"
          echo "file=Textile-v${VERSION}.apk" >> "$GITHUB_OUTPUT"

      - name: Publish to Releases
        env:
          GH_TOKEN: ${{ github.token }}
        run: |
          gh release create "build-${{ github.run_number }}" \
            "${{ steps.apk.outputs.file }}" \
            --title "Textile v${{ steps.apk.outputs.version }} (build ${{ github.run_number }})" \
            --notes "自动打包的 APK，下载后直接安装即可（覆盖安装，数据保留）。"
```
