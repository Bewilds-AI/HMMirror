# HMMirror

鸿蒙折叠屏在 Mac 上的投屏与反控工具，非官方优化版 V0.1.5。

**原作者**　taxiao（他晓） · [hnscrcpy v1.0.3](https://github.com/taxiao213/hnscrcpy/tree/v1.0.3)  
**优化者**　Bewilds/伴野人

个人自用 · 非商用 · 开源共享

<img src="src/main/resources/icon.png" width="128" alt="HMMirror 图标">

## 使用

通过 USB 连接已开启调试的手机并允许授权，或选择 Wi-Fi，填入手机无线调试页面显示的地址和端口。点击「开始投屏」。将鼠标移到窗口底部中央即可显示工具栏。画质与日志位于「高级设置」。

本分支保留原始视频尺寸解码，优先使用 VideoToolbox，并优化了窗口缩放、折叠屏参数切换和无线连接提示。仍沿用 ~/.hnscrcpy 下的已有配置。手机电源键可能触发锁屏，暂未实现独立熄屏反控。

## 从源码运行

在 Apple 芯片 Mac 上准备 JDK 17 和 Maven。源码包不包含华为闭源运行组件。请自行从有权使用的来源获取与设备兼容的组件，并按以下路径放置：

- `src/main/resources/hdc/mac-arm64/hdc`
- `src/main/resources/hdc/mac-arm64/libusb_shared.dylib`
- `src/main/resources/lib/hosScrcpy-1.0.20-beta.jar`

运行 `mvn clean package` 构建，再运行 `mvn javafx:run` 启动。调试解码时可设置 JVM 属性 `-DHMMirror.software=true` 强制使用软解码。

## 项目来源与许可

基于上游提交 b3a0e8c。HMMirror 使用独立版本号。原项目开源代码遵循 [Apache-2.0](LICENSE)，各组件沿用各自许可。保留的[上游第三方声明](THIRD-PARTY-NOTICES.md)中列有历史版本，当前运行所需的组件版本见上文。请勿将本机提取的华为组件一同提交。
