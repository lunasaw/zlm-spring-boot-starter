# 主线构建补充验收：RTP、WebRTC 信令、ONVIF

本轮在 Linux 云电脑使用 ZLMediaKit master 构建 `a962dde`，与前两轮使用的官方 PR Linux 制品 `13cbb728` 分开归档。两个独立节点只绑定 loopback，使用一次性节点密钥，源画面由 FFmpeg 生成。

| 项目 | 结果 | 验收边界 |
|---|---|---|
| RTP PS / UDP | 通过：从接收节点的 RTSP 出口解码 12 帧 | 单路合成源 |
| RTP PS / TCP，发送端主动连接 | 通过：解码 12 帧 | 同上 |
| RTP PS / TCP，发送端被动监听 | 通过：接收节点主动连接后解码 12 帧 | 同上 |
| RTP PS / UDP 多路复用 | 通过：一个接收端口，两个 SSRC 各解码 12 帧 | 同机合成源，非公网丢包场景 |
| SRT 推流 | 通过：SRT 推入同一个节点，RTSP 出口解码 12 帧 | 未测试 SRT 加密与跨网传输 |
| WebRTC 房间信令 | 通过：两个节点之间注册、读取 keeper 与服务端 room、注销；通过 Java SDK 复验 | 不代表房间内媒体转发、TLS 或 TURN 已验收 |
| ONVIF Media1 | 通过：虚拟设备响应四个 SOAP 操作，ZLM 返回 RTSP URI；Java SDK 返回同一 URI，实际解码 12 帧 | 未验证 WS-Discovery 真机、Media2 或厂商设备鉴权 |

本轮修正 SDK 对 WebRTC 房间的对象响应、ONVIF 的 `timeout_ms` 及顶层 `url` 响应。旧方法继续返回字符串 key、ID 或 URL；需要节点返回详情时使用新的详情方法。新凭证重载只在服务端使用，不接入未授权的设备发现或任意目标 UI。

剩余未验：ONVIF 真机及多厂商行为、RTP 对讲、WebRTC 房间媒体转发/TLS/TURN、其他选配能力。此前的 [API/Hook 矩阵](../compatibility.md) 为原制品验收，不用本轮结果覆盖原执行记录。

## 复现

- 准备支持 RTP、RTC 信令、ONVIF 的 Linux MediaServer，以及 Python 3、FFmpeg（含 libx264）和 JDK 17。确保是隔离的实验环境。
- `python3 protocols.py /absolute/path/to/MediaServer` 执行实流测试。建议复制 MediaServer 到实验专用目录。依赖共享库的制品按其说明设置运行环境。
- 可选：编译 `ProtocolSdkCheck.java`，用 `ZLM_LAB_CLASSPATH` 指向其 class、Starter class 与运行时依赖，`ZLM_LAB_JAVA` 指向 Java。脚本会额外断言 Java SDK 真实请求。
- `results.jsonl` 为上述实验输出；SDK 回归见 `ZlmProtocolWireTest`。

运行 `python3 optional-protocols.py /absolute/path/to/MediaServer` 复验两个 SSRC 共享接收端口与 SRT 推入，需含 SRT 协议的 FFmpeg 和支持 SRT 的节点制品。见 `optional-results.jsonl`。
