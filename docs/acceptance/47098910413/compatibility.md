# ZLMediaKit Linux run 47098910413 验收

官方制品由 PR #4882 的合并提交 `13cbb728` 构建，Actions API 的 PR head 为 `c8df39532a3e0410097f7f9093986a216627f1ab`。运行实例 /version 返回 `13cbb72`，对应合并 checkout `13cbb728defbd4581543aff39aa63c543193b46d`。
归档 SHA-256 为 `c767f74bf57b1e84eec96e6ff688a96813cd894aa51c0be634a788ce96b311ae`。
工作流使用 CentOS 7 容器编译并上传 Linux 二进制。此次 run 无镜像发布。
核查时 master 为 `a962ddef`。8.0 维护分支为 `588d9de2`。GitHub Releases 列表为空，远端 tags 为空，无法指定 GitHub 正式稳定制品。8.0 表中数据来自维护分支源码。
构建快照与 master 的 WebApi 和 WebHook 源码相同。PR 差异位于 MP4Recorder。

SDK 列表示当前 Starter 补丁中的路径常量覆盖。调用实测仅标记在验收列。下表的上游路径同时由节点详情页按运行时结果展示。

| API | 构建源码 | 运行注册 | master 源码 | 8.0 源码 | SDK 路径 | 产品或运维边界 | 验收 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| /index/ | 有 | 有 | 有 | 有 | — | 上游入口 | 已注册，未运行该操作 |
| /index/api/addFFmpegSource | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/addProbe | 有 | 有 | 有 | — | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/addStreamProxy | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 拉流代理创建 |
| /index/api/addStreamPusherProxy | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 已注册，未运行该操作 |
| /index/api/addWebrtcRoomKeeper | 有 | 有 | 有 | — | 有 | 协议管理或设备发现，按角色授权 | 回环 WebSocket 房间注册 |
| /index/api/broadcastMessage | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/closeRtpServer | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 回环 RTP 接收端关闭 |
| /index/api/close_stream | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/close_streams | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/connectRtpServer | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 已注册，未运行该操作 |
| /index/api/delFFmpegSource | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/delStreamProxy | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 拉流代理删除 |
| /index/api/delStreamPusherProxy | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 已注册，未运行该操作 |
| /index/api/delWebrtcRoomKeeper | 有 | 有 | 有 | — | 有 | 协议管理或设备发现，按角色授权 | 回环 WebSocket 房间注销 |
| /index/api/deleteRecordDirectory | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/deleteSnapDirectory | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/delete_webrtc | 有 | 有 | 有 | 有 | 有 | 协议入口，受发布/播放授权及会话控制 | 关闭 WHEP 会话 |
| /index/api/downloadBin | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/downloadFile | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/getAllSession | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/getApiList | 有 | 有 | 有 | 有 | 有 | 经授权的节点或流查询 | 节点详情页 |
| /index/api/getMP4RecordFile | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/getMediaInfo | 有 | 有 | 有 | 有 | 有 | 经授权的节点或流查询 | 已注册，未运行该操作 |
| /index/api/getMediaList | 有 | 有 | 有 | 有 | 有 | 经授权的节点或流查询 | 直播流发现 |
| /index/api/getMediaPlayerList | 有 | 有 | 有 | 有 | 有 | 经授权的节点或流查询 | 已注册，未运行该操作 |
| /index/api/getMp4RecordSummary | — | — | — | — | 有 | 兼容路径，本构建及源码未注册 | 未运行 |
| /index/api/getProxyInfo | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 已注册，未运行该操作 |
| /index/api/getProxyPusherInfo | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 已注册，未运行该操作 |
| /index/api/getRtpInfo | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 回环 RTP 接收端在线状态 |
| /index/api/getServerConfig | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/getSnap | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 生成 JPEG |
| /index/api/getStatistic | 有 | 有 | 有 | 有 | 有 | 经授权的节点或流查询 | 已注册，未运行该操作 |
| /index/api/getStorageSpace | — | — | — | — | 有 | 兼容路径，本构建及源码未注册 | 未运行 |
| /index/api/getStreamUrl | 有 | 有 | 有 | — | 有 | 协议管理或设备发现，按角色授权 | ONVIF SOAP 协议模拟取得 RTSP URI |
| /index/api/getThreadsLoad | 有 | 有 | 有 | 有 | 有 | 经授权的节点或流查询 | 已注册，未运行该操作 |
| /index/api/getWebrtcProxyPlayerInfo | 有 | 有 | 有 | — | 有 | 协议管理或设备发现，按角色授权 | 已注册，未运行该操作 |
| /index/api/getWorkThreadsLoad | 有 | 有 | 有 | 有 | 有 | 经授权的节点或流查询 | 已注册，未运行该操作 |
| /index/api/isMediaOnline | 有 | 有 | 有 | 有 | 有 | 经授权的节点或流查询 | 已注册，未运行该操作 |
| /index/api/isRecording | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 已注册，未运行该操作 |
| /index/api/kick_session | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/kick_sessions | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/listFFmpegSource | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/listRtpSender | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 已注册，未运行该操作 |
| /index/api/listRtpServer | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 回环 RTP 接收端登记与清理 |
| /index/api/listStreamProxy | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 已注册，未运行该操作 |
| /index/api/listStreamPusherProxy | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 已注册，未运行该操作 |
| /index/api/listWebrtcRoomKeepers | 有 | 有 | 有 | — | 有 | 协议管理或设备发现，按角色授权 | 回环注册状态 |
| /index/api/listWebrtcRooms | 有 | 有 | 有 | — | 有 | 协议管理或设备发现，按角色授权 | 回环房间列表 |
| /index/api/loadMP4File | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 单文件 RTSP 点播 |
| /index/api/login | 有 | 有 | 有 | — | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/logout | 有 | 有 | 有 | — | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/openRtpServer | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 回环 MPEG-PS/RTP UDP 实测 |
| /index/api/openRtpServerMultiplex | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 已注册，未运行该操作 |
| /index/api/pauseRtpCheck | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 已注册，未运行该操作 |
| /index/api/pauseStream | 有 | 有 | 有 | — | 有 | 经授权的业务操作 | RTSP 代理解码帧实测 |
| /index/api/restartServer | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/resumeRtpCheck | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 已注册，未运行该操作 |
| /index/api/searchOnvifDevice | 有 | 有 | 有 | — | 有 | 协议管理或设备发现，按角色授权 | 无实体设备时正常返回空结果 |
| /index/api/seekRecordStamp | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 单文件 seek |
| /index/api/seekStream | 有 | 有 | 有 | — | 有 | 经授权的业务操作 | RTSP 代理解码帧实测 |
| /index/api/setRecordSpeed | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 单文件倍速回执 |
| /index/api/setServerConfig | 有 | 有 | 有 | 有 | 有 | 内部或管理员操作，按对象授权 | 已注册，未运行该操作 |
| /index/api/setStreamSpeed | 有 | 有 | 有 | — | 有 | 经授权的业务操作 | RTSP 代理解码帧实测 |
| /index/api/stack/reset | 有 | — | 有 | 有 | 有 | 选配构建未注册 | 未运行 |
| /index/api/stack/start | 有 | — | 有 | 有 | 有 | 选配构建未注册 | 未运行 |
| /index/api/stack/stop | 有 | — | 有 | 有 | 有 | 选配构建未注册 | 未运行 |
| /index/api/startMultiMp4Publish | — | — | — | — | 有 | 兼容路径，本构建及源码未注册 | 未运行 |
| /index/api/startRecord | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | MP4 分段录制 |
| /index/api/startRecordTask | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 已注册，未运行该操作 |
| /index/api/startSendRtp | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 回环 MPEG-PS/RTP UDP 实际传输 |
| /index/api/startSendRtpPassive | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 已注册，未运行该操作 |
| /index/api/startSendRtpTalk | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 已注册，未运行该操作 |
| /index/api/stopMultiMp4Publish | — | — | — | — | 有 | 兼容路径，本构建及源码未注册 | 未运行 |
| /index/api/stopRecord | 有 | 有 | 有 | 有 | 有 | 经授权的业务操作 | 停止录制 |
| /index/api/stopSendRtp | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 回环 RTP 发送端停止 |
| /index/api/updateRtpServerSSRC | 有 | 有 | 有 | 有 | 有 | 协议管理或设备发现，按角色授权 | 已注册，未运行该操作 |
| /index/api/version | 有 | 有 | 有 | 有 | 有 | 经授权的节点或流查询 | 节点版本 |
| /index/api/webrtc | 有 | 有 | 有 | 有 | 有 | 协议入口，受发布/播放授权及会话控制 | 已注册，未运行该操作 |
| /index/api/whep | 有 | 有 | 有 | 有 | 有 | 协议入口，受发布/播放授权及会话控制 | Chromium 解码 |
| /index/api/whip | 有 | 有 | 有 | 有 | 有 | 协议入口，受发布/播放授权及会话控制 | 浏览器合成推流，RTSP 出口和会话关闭 |

## Hook 清单

| Hook | 构建源码 | master 源码 | 8.0 源码 | Starter 接收 | 回环触发次数 |
| --- | --- | --- | --- | --- | --- |
| on_flow_report | 有 | 有 | 有 | 有 | 7 |
| on_http_access | 有 | 有 | 有 | 有 | 待测 |
| on_play | 有 | 有 | 有 | 有 | 7 |
| on_publish | 有 | 有 | 有 | 有 | 1 |
| on_record_mp4 | 有 | 有 | 有 | — | 4 |
| on_record_ts | 有 | 有 | 有 | 有 | 35 |
| on_rtp_server_timeout | 有 | 有 | 有 | 有 | 待测 |
| on_rtsp_auth | 有 | 有 | 有 | 有 | 待测 |
| on_rtsp_realm | 有 | 有 | 有 | 有 | 待测 |
| on_send_rtp_stopped | 有 | 有 | 有 | 有 | 待测 |
| on_server_exited | 有 | 有 | 有 | 有 | 1 |
| on_server_keepalive | 有 | 有 | 有 | 有 | 32 |
| on_server_started | 有 | 有 | 有 | 有 | 1 |
| on_shell_login | 有 | 有 | 有 | 有 | 待测 |
| on_stream_changed | 有 | 有 | 有 | 有 | 30 |
| on_stream_none_reader | 有 | 有 | 有 | 有 | 待测 |
| on_stream_not_found | 有 | 有 | 有 | 有 | 待测 |

## 结论与验收边界

- RTSP、HTTP-FLV、WHEP、JPEG 与录像均使用 FFmpeg 合成画面。浏览器 WHEP 截图为解码后的真实帧。
- MP4 文件逐个点播可读取视频包。回调时间戳以整秒表示，单次首边界为 −0.85 秒，随后为 +0.05 秒。其后的专门验收已覆盖跨午夜归档、自动切换以及跨段正反向跳转。
- 代理控制 ACK 代表请求已分派。额外使用真实 RTSP 点播源验证了媒体暂停、恢复、seek 和倍速。
- ONVIF 没有授权实体设备。拼接 API 未注册。RTP 国标设备、组播、QUIC/SRT 和信令房间的会话语义待单独验收。
- 产品中的管理员操作需要独立权限和明确对象范围。节点详情按已配置节点查询注册能力。代理控制暂保留于 SDK，产品代理资源需要明确哪些源支持点播操作。
- 录像 TS Hook 已由官方制品实际发送，Starter Spring Hook 路由未逐项端到端运行。
- Maven Central 已核实的 Starter 最新制品为 1.0.11。Voglander 节点能力使用 1.0.11 已发布接口。
- `results.json` 保存最新验收结果，`sdk.json` 保存独立 Java SDK 真实请求结果。

## Voglander 产品能力

| 能力 | 后端入口或归属 | 前端入口 | 验收状态 |
| --- | --- | --- | --- |
| 节点能力 | /api/v1/media-node-capabilities/{serverId} | 媒体节点 → 节点详情 | 见 results.json |
| RTSP / HTTP-FLV / WHEP 直播 | 媒体预览、直播服务 | 媒体列表、设备直播 | 独立 ZLM 真实流验证通过，本轮产品播放入口待测 |
| 回放与录像 | 回放、云端录像服务 | 回放、云端录像 | 单文件点播与产品跨段自动播放、正反向跳转跨边界通过 |
| 拉流、推流代理 | 拉流与推流代理资源 | 拉流与推流代理列表 | 拉流代理生命周期通过，页面动作和推流代理待测 |
| 拉流暂停、跳转与倍速 | Starter SDK | 待接入确认支持点播控制的代理 | SDK 请求、失败返回及 RTSP 源的实际控制通过 |
| 截图 | 节点 API | 节点流详情的快照体验待测 | ZLM 返回 JPEG |
| RTP、会话清退、文件下载与删除、Shell、配置操作 | 节点和协议管理边界 | 按角色和业务对象设计，保留内部权限边界 | 待测 |
| WebRTC 房间、拼接、ONVIF、SRT、其他选配协议 | 取决于节点构建与环境 | 按具体能力与可用性提供操作 | 待测 |

## 审阅记录

- Starter #22 已保留 merge commit 进入 dev，1.0.12 发布草稿为 #23。
- Voglander 后端阶段 PR 为 #95，前端阶段 PR 为 #25。

归档结果记录了 9 项通过。Voglander 完整生产构建和前端类型检查通过。真实登录读取 73 条注册路径，页面筛选 pauseStream，匿名请求接到 HTTP 401。

| 仓库 | dev 阶段 | dev → 默认分支 |
| --- | --- | --- |
| Starter | #22 · 6ef98aea | #23 发布草稿 |
| Voglander 后端 | #95 · 59ad5225 | #94 已开放，自动包含该 merge commit |
| Voglander 前端 | #25 · f0acd13d | #26 发布草稿 |

## 复现

从官方 run 下载 artifact 15715688778，校验本文记录的 SHA-256。解压 linux/Release/MediaServer 和 linux/Release/config.ini 到 lab/，使 MediaServer 可执行。在已安装 FFmpeg、ffprobe、Python Playwright 和 Chromium 的回环环境设置 CHROMIUM_EXECUTABLE，执行 python3 lab/accept.py。可选 ZLM_TEST_JAVA 和 ZLM_TEST_CLASSPATH 指向 Java 17 以上、已编译 Starter 及其运行时依赖，以额外执行 StarterCheck.java。可选 ZLM_TEST_PRODUCT=1 使用 product.py 中指定的已构建 Voglander 后端和前端目录。所有验收使用程序生成的临时凭据。

## 第二轮实测

- 代理源与拉流目标均运行同一份 SHA-256 校验通过的官方 Linux 二进制。合成视频的画面标记 4 秒跳到 20 秒，暂停收到 0 帧，恢复收到 13 帧，2 倍速的两秒窗口收到 39 帧。RTSP 拉流代理的 seek 按秒解释。SDK 的通用位置参数保留无符号整数，具体单位随源协议。
- 仅通过 ZLM 进程的 POSIX TZ 让本地日期在短窗口内越过午夜，宿主时钟保持正常。实测生成 5 个可由 ffprobe 读取的 MP4，分别归档于前后两个自然日。
- WebHook、磁盘路径、节点密钥和上游控制参数按服务侧角色及对象边界约束。源码中存在但未注册的拼接 API、SDK 保留的其他构建兼容路径，以及已注册但本轮未执行的 API 均按表中对应状态记录。

- Voglander 的实际通道页通过认证并查询两个归档日期的 5 个片段。最新同步后，午夜前片段结束后 45 ms 观察到下一文件的解码帧，精确边界跳转从下一文件 0 秒开始，反向跨段跳转进入上一文件约 1 秒。有效票据的 Range 请求返回 206，无效票据返回 404。
- 跨午夜由归档进程本地时区决定，浏览器截图显示其独立时区 UTC，实际归档日期记录在 midnight-archive.json。单次切段耗时是观测值，未设为跨环境性能保证。
- 构建未注册的能力、没有授权实体设备的路径，以及未实际执行的源级或管理操作均见逐项矩阵。默认分支上的制品发布独立于验收。

- WHIP 合成画面推流返回 HTTP 201，浏览器编码 30 帧并发送 91 包，RTSP 出口探到 10 个视频包，关闭会话返回 HTTP 200。详情见 whip.json。

## 第三轮：官方 PR 制品协议模拟

- 两个官方节点完成 MPEG-PS over RTP UDP 的开收流端口、查登记、发送、接收查询、停止和关闭。接收端 RTSP 出口实测读到 10 个视频包。
- WebRTC 房间使用两个官方节点的独立 WebSocket 信令，完成注册、两侧列表和注销。房间媒体协商、跨网 NAT 和外网互通仍待测。WHIP 和 WHEP 的独立媒体数据面在上一轮通过。
- ONVIF 模拟摄像头返回 GetDeviceInformation、GetServices、GetProfiles、GetStreamUri，官方节点解析出预期 RTSP URI。WS-Discovery 验证了无设备时返回空结果。实体发现、认证兼容与硬件推流仍待验证。
- 样本均为回环合成视频。RTP 测试不能代替实体国标设备的 SIP 信令、对讲和组播验收。
原始结果见 [protocol-simulations.json](protocol-simulations.json)，回环复现入口为 [protocols.py](protocols.py)。

## 第四轮：主线协议补测

[补充报告与可复现实验](protocol-lab/README.md)记录了 ZLMediaKit 主线构建 a962dde 的 RTP UDP/TCP、RTP 多路复用、SRT 推流、WebRTC 房间信令与 ONVIF 模拟设备结果，并解释与本页官方 PR 制品的边界。
