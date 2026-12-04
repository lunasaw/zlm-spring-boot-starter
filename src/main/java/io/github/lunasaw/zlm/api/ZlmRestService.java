package io.github.lunasaw.zlm.api;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.luna.common.check.Assert;
import com.luna.common.file.FileTools;
import com.luna.common.net.HttpUtils;
import io.github.lunasaw.zlm.config.ZlmNode;
import io.github.lunasaw.zlm.constant.ApiConstants;
import io.github.lunasaw.zlm.entity.*;
import io.github.lunasaw.zlm.entity.req.MediaReq;
import io.github.lunasaw.zlm.entity.req.RecordReq;
import io.github.lunasaw.zlm.entity.req.RecordTaskReq;
import io.github.lunasaw.zlm.entity.req.SnapshotReq;
import io.github.lunasaw.zlm.entity.req.StackReq;
import io.github.lunasaw.zlm.entity.rtp.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.springframework.util.DigestUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * @author luna
 * @version 1.0
 * @date 2023/12/2
 * @description: zlm rest api
 */
public class ZlmRestService {

    /**
     * 通用API调用处理方法
     *
     * @param host         服务器地址
     * @param secret       密钥
     * @param apiPath      API路径
     * @param params       请求参数
     * @param typeRef      返回类型引用
     * @param <T>          返回类型
     * @return API响应结果
     */
    private static <T> T executeApiCall(String host, String secret, String apiPath, Map<String, String> params, TypeReference<T> typeRef) {
        String response = doApi(host, secret, apiPath, params);
        return JSON.parseObject(response, typeRef);
    }

    /**
     * 通用API调用处理方法 - 支持请求对象
     *
     * @param host         服务器地址
     * @param secret       密钥
     * @param apiPath      API路径
     * @param requestObj   请求对象（需要有toMap方法）
     * @param typeRef      返回类型引用
     * @param mapExtractor 提取Map的函数
     * @param <T>          返回类型
     * @param <R>          请求对象类型
     * @return API响应结果
     */
    private static <T, R> T executeApiCall(String host, String secret, String apiPath, R requestObj, TypeReference<T> typeRef, Function<R, Map<String, String>> mapExtractor) {
        Map<String, String> params = mapExtractor.apply(requestObj);
        return executeApiCall(host, secret, apiPath, params, typeRef);
    }

    /**
     * 简化的单参数API调用
     *
     * @param host      服务器地址
     * @param secret    密钥
     * @param apiPath   API路径
     * @param paramKey  参数key
     * @param paramValue 参数值
     * @param typeRef   返回类型引用
     * @param <T>       返回类型
     * @return API响应结果
     */
    private static <T> T executeApiCallWithSingleParam(String host, String secret, String apiPath, String paramKey, String paramValue, TypeReference<T> typeRef) {
        Map<String, String> params = new HashMap<>();
        params.put(paramKey, paramValue);
        return executeApiCall(host, secret, apiPath, params, typeRef);
    }

    /**
     * 获取版本信息
     */
    public static ServerResponse<Version> getVersion(String host, String secret) {
        return executeApiCall(host, secret, ApiConstants.GET_VERSION, new HashMap<>(), new TypeReference<ServerResponse<Version>>() {});
    }

    public static ServerResponse<List<String>> getApiList(String host, String secret) {
        return getApiList(host, secret, new HashMap<>());
    }

    /**
     * 获取流媒体服务器列表
     */
    public static ServerResponse<List<String>> getApiList(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.GET_API_LIST, params, new TypeReference<ServerResponse<List<String>>>() {});
    }

    /**
     * 获取网络线程负载
     */
    public static ServerResponse<List<ThreadLoad>> getThreadsLoad(String host, String secret) {
        return executeApiCall(host, secret, ApiConstants.GET_THREADS_LOAD, new HashMap<>(), new TypeReference<ServerResponse<List<ThreadLoad>>>() {});
    }

    /**
     * 获取主要对象个数
     */
    public static ServerResponse<ImportantObjectNum> getStatistic(String host, String secret) {
        return executeApiCall(host, secret, ApiConstants.GET_STATISTIC, new HashMap<>(), new TypeReference<ServerResponse<ImportantObjectNum>>() {});
    }

    /**
     * 获取后台线程负载
     */
    public static ServerResponse<List<ThreadLoad>> getWorkThreadsLoad(String host, String secret) {
        return executeApiCall(host, secret, ApiConstants.GET_WORK_THREADS_LOAD, new HashMap<>(), new TypeReference<>() {
        });
    }

    /**
     * 获取服务器配置
     */
    public static ServerResponse<List<ServerNodeConfig>> getServerConfig(String host, String secret) {
        return executeApiCall(host, secret, ApiConstants.GET_SERVER_CONFIG, new HashMap<>(), new TypeReference<>() {
        });
    }

    /**
     * 设置服务器配置
     */
    public static ServerResponse<String> setServerConfig(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.SET_SERVER_CONFIG, params, new TypeReference<>() {
        });
    }

    /**
     * 重启服务器
     * 重启服务器,只有Daemon方式才能重启，否则是直接关闭！
     */
    public static ServerResponse<Object> restartServer(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.RESTART_SERVER, params, new TypeReference<ServerResponse<Object>>() {});
    }

    public static ServerResponse<List<MediaData>> getMediaList(String host, String secret, MediaReq mediaReq) {
        return executeApiCall(host, secret, ApiConstants.GET_MEDIA_LIST, mediaReq, new TypeReference<ServerResponse<List<MediaData>>>() {}, MediaReq::toMap);
    }

    /**
     * 获取流列表
     */
    public static ServerResponse<List<MediaData>> getMediaList(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.GET_MEDIA_LIST, params, new TypeReference<ServerResponse<List<MediaData>>>() {});
    }

    public static ServerResponse<String> closeStream(String host, String secret, MediaReq mediaReq) {
        return executeApiCall(host, secret, ApiConstants.CLOSE_STREAM, mediaReq, new TypeReference<ServerResponse<String>>() {}, MediaReq::toMap);
    }

    /**
     * 关断单个流
     */
    public static ServerResponse<String> closeStream(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.CLOSE_STREAM, params, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 批量关断流
     */
    public static ServerResponse closeStreams(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.CLOSE_STREAMS, params, new TypeReference<ServerResponse>() {});
    }

    /**
     * 获取所有TcpSession列表(获取所有tcp客户端相关信息)
     *
     * @param host
     * @param secret
     * @param localPort 筛选本机端口，例如筛选rtsp链接：554
     * @param peerIp    筛选客户端ip
     * @return
     */
    public static ServerResponse<List<TcpLink>> getAllSession(String host, String secret, String localPort, String peerIp) {
        Map<String, String> params = new HashMap<>();
        params.put("local_port", localPort);
        params.put("peer_ip", peerIp);
        return getAllSession(host, secret, params);
    }

    /**
     * 获取Session列表
     */
    public static ServerResponse<List<TcpLink>> getAllSession(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.GET_ALL_SESSION, params, new TypeReference<ServerResponse<List<TcpLink>>>() {});
    }

    /**
     * 断开tcp连接
     */
    public static ServerResponse<String> kickSession(String host, String secret, String sessionId) {
        return executeApiCallWithSingleParam(host, secret, ApiConstants.KICK_SESSION, "id", sessionId, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 批量断开tcp连接
     */
    public static ServerResponse<String> kickSessions(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.KICK_SESSIONS, params, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 添加代理拉流
     *
     * @param host
     * @param secret
     * @param streamProxyItem
     * @return
     */
    public static ServerResponse<StreamKey> addStreamProxy(String host, String secret, StreamProxyItem streamProxyItem) {
        return executeApiCall(host, secret, ApiConstants.ADD_STREAM_PROXY, streamProxyItem, new TypeReference<ServerResponse<StreamKey>>() {}, StreamProxyItem::toMap);
    }

    /**
     * 添加rtsp/rtmp/hls拉流代理
     */
    public static ServerResponse<StreamKey> addStreamProxy(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.ADD_STREAM_PROXY, params, new TypeReference<ServerResponse<StreamKey>>() {});
    }

    /**
     * 关闭拉流代理
     */
    public static ServerResponse<StreamKey.StringDelFlag> delStreamProxy(String host, String secret, String key) {
        return executeApiCallWithSingleParam(host, secret, ApiConstants.DEL_STREAM_PROXY, "key", key, new TypeReference<ServerResponse<StreamKey.StringDelFlag>>() {});
    }

    public static ServerResponse<StreamKey> addStreamPusherProxy(String host, String secret, StreamPusherItem streamPusherItem) {
        return executeApiCall(host, secret, ApiConstants.ADD_STREAM_PUSHER_PROXY, streamPusherItem, new TypeReference<ServerResponse<StreamKey>>() {}, StreamPusherItem::toMap);
    }

    /**
     * 添加rtsp/rtmp推流
     */
    public static ServerResponse<StreamKey> addStreamPusherProxy(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.ADD_STREAM_PUSHER_PROXY, params, new TypeReference<ServerResponse<StreamKey>>() {});
    }

    /**
     * 关闭推流
     */
    public static ServerResponse<StreamKey.StringDelFlag> delStreamPusherProxy(String host, String secret, String key) {
        return executeApiCallWithSingleParam(host, secret, ApiConstants.DEL_STREAM_PUSHER_PROXY, "key", key, new TypeReference<ServerResponse<StreamKey.StringDelFlag>>() {});
    }

    public static ServerResponse<StreamKey> addFFmpegSource(String host, String secret, StreamFfmpegItem streamFfmpegItem) {
        return executeApiCall(host, secret, ApiConstants.ADD_FFMPEG_SOURCE, streamFfmpegItem, new TypeReference<ServerResponse<StreamKey>>() {}, StreamFfmpegItem::toMap);
    }

    /**
     * 添加FFmpeg拉流代理
     */
    public static ServerResponse<StreamKey> addFFmpegSource(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.ADD_FFMPEG_SOURCE, params, new TypeReference<ServerResponse<StreamKey>>() {});
    }

    /**
     * 关闭FFmpeg拉流代理
     */
    public static ServerResponse<StreamKey.StringDelFlag> delFFmpegSource(String host, String secret, String key) {
        return executeApiCallWithSingleParam(host, secret, ApiConstants.DEL_FFMPEG_SOURCE, "key", key, new TypeReference<ServerResponse<StreamKey.StringDelFlag>>() {});
    }

    public static MediaOnlineStatus isMediaOnline(String host, String secret, MediaReq mediaReq) {
        return executeApiCall(host, secret, ApiConstants.IS_MEDIA_ONLINE, mediaReq, new TypeReference<MediaOnlineStatus>() {}, MediaReq::toMap);
    }

    /**
     * 流是否在线
     */
    public static MediaOnlineStatus isMediaOnline(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.IS_MEDIA_ONLINE, params, new TypeReference<MediaOnlineStatus>() {});
    }

    public static ServerResponse<MediaPlayer> getMediaPlayerList(String host, String secret, MediaReq mediaReq) {
        return executeApiCall(host, secret, ApiConstants.GET_MEDIA_PLAYER_LIST, mediaReq, new TypeReference<ServerResponse<MediaPlayer>>() {}, MediaReq::toMap);
    }

    /**
     * 获取媒体流播放器列表
     */
    public static ServerResponse<MediaPlayer> getMediaPlayerList(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.GET_MEDIA_PLAYER_LIST, params, new TypeReference<ServerResponse<MediaPlayer>>() {});
    }

    /**
     * 广播webrtc datachannel消息
     */
    public static ServerResponse<String> broadcastMessage(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.BROADCAST_MESSAGE, params, new TypeReference<ServerResponse>() {});
    }

    public static ServerResponse<MediaInfo> getMediaInfo(String host, String secret, MediaReq mediaReq) {
        MediaInfo mediaInfo = executeApiCall(host, secret, ApiConstants.GET_MEDIA_INFO, mediaReq, new TypeReference<MediaInfo>() {
        }, MediaReq::toMap);
        return ServerResponse.success(mediaInfo);
    }

    /**
     * 获取播放地址
     */
    public static ServerResponse<PlayUrl> getPlaybackUrls(String host, String secret, MediaReq mediaReq) {
        PlayUrl playUrl = generatePlayUrls(host, secret, mediaReq);
        return ServerResponse.success(playUrl);
    }

    /**
     * 根据参数生成各协议播放地址
     */
    private static PlayUrl generatePlayUrls(String host, String secret, MediaReq mediaReq) {
        PlayUrl urls = new PlayUrl();
        String vhost = mediaReq.getVhost();
        String app = mediaReq.getApp();
        String stream = mediaReq.getStream();


        // 获取主机地址
        String baseHost = host.replace("http://", "").replace("https://", "");
        if (baseHost.contains(":")) {
            baseHost = baseHost.substring(0, baseHost.indexOf(":"));
        }

        // 获取服务器配置
        ServerResponse<List<ServerNodeConfig>> configResponse = getServerConfig(host, secret);
        Map<String, String> configMap = new HashMap<>();
        if (configResponse != null && configResponse.getData() != null && !configResponse.getData().isEmpty()) {
            ServerNodeConfig config = configResponse.getData().get(0);
            configMap.put("rtsp.port", config.getRtspPort());
            configMap.put("rtmp.port", config.getRtmpPort());
            configMap.put("http.port", config.getHttpPort());
            configMap.put("rtc.port", config.getRtcPort());
            configMap.put("srt.port", config.getSrtPort());
        }

        // 使用配置中的端口，如果没有配置则使用默认端口
        String rtspPort = configMap.getOrDefault("rtsp.port", "554");
        String rtmpPort = configMap.getOrDefault("rtmp.port", "1935");
        String httpPort = configMap.getOrDefault("http.port", "80");

        // 生成不同协议的播放地址
        urls.setRtsp(String.format("rtsp://%s:%s/%s/%s", baseHost, rtspPort, app, stream));
        urls.setRtmp(String.format("rtmp://%s:%s/%s/%s", baseHost, rtmpPort, app, stream));
        urls.setHttpFlv(String.format("http://%s:%s/%s/%s.live.flv", baseHost, httpPort, app, stream));
        urls.setWsFlv(String.format("ws://%s:%s/%s/%s.live.flv", baseHost, httpPort, app, stream));
        urls.setHls(String.format("http://%s:%s/%s/%s/hls.m3u8", baseHost, httpPort, app, stream));
        urls.setHttpTs(String.format("http://%s:%s/%s/%s.live.ts", baseHost, httpPort, app, stream));
        urls.setWsTs(String.format("ws://%s:%s/%s/%s.live.ts", baseHost, httpPort, app, stream));
        urls.setHttpFmp4(String.format("http://%s:%s/%s/%s.live.mp4", baseHost, httpPort, app, stream));
        urls.setWsFmp4(String.format("ws://%s:%s/%s/%s.live.mp4", baseHost, httpPort, app, stream));

        return urls;
    }


    public static ServerResponse<Mp4RecordFile> getMp4RecordFile(String host, String secret, RecordReq recordReq) {
        return executeApiCall(host, secret, ApiConstants.GET_MP4_RECORD_FILE, recordReq, new TypeReference<ServerResponse<Mp4RecordFile>>() {}, RecordReq::toMap);
    }

    /**
     * 获取流信息
     */
    public static ServerResponse<Mp4RecordFile> getMp4RecordFile(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.GET_MP4_RECORD_FILE, params, new TypeReference<ServerResponse<Mp4RecordFile>>() {});
    }

    /**
     * 删除录像文件夹
     */
    public static DeleteRecordDirectory deleteRecordDirectory(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.DELETE_RECORD_DIRECTORY, params, new TypeReference<DeleteRecordDirectory>() {});
    }

    public static ServerResponse<String> startRecord(String host, String secret, RecordReq recordReq) {
        return executeApiCall(host, secret, ApiConstants.START_RECORD, recordReq, new TypeReference<ServerResponse<String>>() {}, RecordReq::getSaveMp4Map);
    }

    /**
     * 开始录制
     */
    public static ServerResponse<String> startRecord(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.START_RECORD, params, new TypeReference<ServerResponse<String>>() {});
    }

    public static ServerResponse<String> setRecordSpeed(String host, String secret, RecordReq recordReq) {
        return executeApiCall(host, secret, ApiConstants.SET_RECORD_SPEED, recordReq, new TypeReference<ServerResponse<String>>() {}, RecordReq::getRecordSpeedMap);
    }

    /**
     * 设置录像速度
     */
    public static ServerResponse<String> setRecordSpeed(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.SET_RECORD_SPEED, params, new TypeReference<ServerResponse<String>>() {});
    }

    public static ServerResponse<String> seekRecordStamp(String host, String secret, RecordReq recordReq) {
        return executeApiCall(host, secret, ApiConstants.SEEK_RECORD_STAMP, recordReq, new TypeReference<ServerResponse<String>>() {}, RecordReq::getSeekRecordStampMap);
    }

    /**
     * 设置录像流播放位置
     */
    public static ServerResponse<String> seekRecordStamp(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.SEEK_RECORD_STAMP, params, new TypeReference<ServerResponse<String>>() {});
    }

    public static ServerResponse<String> stopRecord(String host, String secret, RecordReq recordReq) {
        return executeApiCall(host, secret, ApiConstants.STOP_RECORD, recordReq, new TypeReference<ServerResponse<String>>() {}, RecordReq::getStopRecordMap);
    }

    /**
     * 停止录制
     */
    public static ServerResponse<String> stopRecord(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.STOP_RECORD, params, new TypeReference<ServerResponse<String>>() {});
    }

    public static ServerResponse<String> isRecording(String host, String secret, RecordReq recordReq) {
        return executeApiCall(host, secret, ApiConstants.IS_RECORDING, recordReq, new TypeReference<ServerResponse<String>>() {}, RecordReq::getIsRecordingMap);
    }

    /**
     * 是否正在录制
     */
    public static ServerResponse<String> isRecording(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.IS_RECORDING, params, new TypeReference<ServerResponse<String>>() {});
    }

    public static String getSnap(String host, String secret, SnapshotReq snapshotReq) {
        return getSnap(host, secret, snapshotReq.toMap(), snapshotReq.getSavePath());
    }

    /**
     * 获取截图
     */
    public static String getSnap(String host, String secret, Map<String, String> params, String file) {
        Path path = Paths.get(file);
        boolean exists = Files.exists(path);
        if (!exists) {
            try {
                Files.createFile(path);
            } catch (IOException e) {
                return null;
            }
        }
        return doApiImg(host, secret, ApiConstants.GET_SNAP, params, path.toFile());
    }

    /**
     * 查询文件概览
     */
    public static ServerResponse<String> getMp4RecordSummary(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.GET_MP4_RECORD_SUMMARY, params, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 获取rtp推流信息
     *
     * @param streamId RTP的ssrc，16进制字符串或者是流的id(openRtpServer接口指定)
     */
    public static RtpInfoResult getRtpInfo(String host, String secret, String streamId) {
        return executeApiCallWithSingleParam(host, secret, ApiConstants.GET_RTP_INFO, "stream_id", streamId, new TypeReference<RtpInfoResult>() {});
    }

    public static OpenRtpServerResult openRtpServer(String host, String secret, OpenRtpServerReq req) {
        return executeApiCall(host, secret, ApiConstants.OPEN_RTP_SERVER, req, new TypeReference<OpenRtpServerResult>() {}, OpenRtpServerReq::toMap);
    }

    /**
     * 创建RTP服务器
     */
    public static OpenRtpServerResult openRtpServer(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.OPEN_RTP_SERVER, params, new TypeReference<OpenRtpServerResult>() {});
    }

    public static OpenRtpServerResult openRtpServerMultiplex(String host, String secret, OpenRtpServerReq req) {
        return executeApiCall(host, secret, ApiConstants.OPEN_RTP_SERVER_MULTIPLEX, req, new TypeReference<OpenRtpServerResult>() {}, OpenRtpServerReq::toMap);
    }

    /**
     * 创建多路复用RTP服务器
     */
    public static OpenRtpServerResult openRtpServerMultiplex(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.OPEN_RTP_SERVER_MULTIPLEX, params, new TypeReference<OpenRtpServerResult>() {});
    }

    public static OpenRtpServerResult connectRtpServer(String host, String secret, ConnectRtpServerReq req) {
        return executeApiCall(host, secret, ApiConstants.CONNECT_RTP_SERVER, req, new TypeReference<OpenRtpServerResult>() {}, ConnectRtpServerReq::toMap);
    }

    /**
     * 连接RTP服务器
     */
    public static OpenRtpServerResult connectRtpServer(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.CONNECT_RTP_SERVER, params, new TypeReference<OpenRtpServerResult>() {});
    }

    /**
     * 关闭RTP服务器
     */
    public static CloseRtpServerResult closeRtpServer(String host, String secret, String streamId) {
        return executeApiCallWithSingleParam(host, secret, ApiConstants.CLOSE_RTP_SERVER, "stream_id", streamId, new TypeReference<CloseRtpServerResult>() {});
    }

    /**
     * 更新RTP服务器过滤SSRC
     */
    public static ServerResponse<String> updateRtpServerSSRC(String host, String secret, String streamId, String ssrc) {
        Map<String, String> params = new HashMap<>();
        params.put("stream_id", streamId);
        params.put("ssrc", ssrc);
        return executeApiCall(host, secret, ApiConstants.UPDATE_RTP_SERVER_SSRC, params, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 暂停RTP超时检查
     */
    public static ServerResponse<String> pauseRtpCheck(String host, String secret, String streamId) {
        return executeApiCallWithSingleParam(host, secret, ApiConstants.PAUSE_RTP_CHECK, "stream_id", streamId, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 恢复RTP超时检查
     */
    public static ServerResponse<String> resumeRtpCheck(String host, String secret, String streamId) {
        return executeApiCallWithSingleParam(host, secret, ApiConstants.RESUME_RTP_CHECK, "stream_id", streamId, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 获取RTP服务器列表
     */
    public static ServerResponse<List<RtpServer>> listRtpServer(String host, String secret) {
        return executeApiCall(host, secret, ApiConstants.LIST_RTP_SERVER, new HashMap<>(), new TypeReference<ServerResponse<List<RtpServer>>>() {});
    }

    public static StartSendRtpResult startSendRtp(String host, String secret, StartSendRtpReq req) {
        return executeApiCall(host, secret, ApiConstants.START_SEND_RTP, req, new TypeReference<StartSendRtpResult>() {}, StartSendRtpReq::toMap);
    }

    /**
     * 开始发送rtp
     */
    public static StartSendRtpResult startSendRtp(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.START_SEND_RTP, params, new TypeReference<StartSendRtpResult>() {});
    }

    public static StartSendRtpResult startSendRtpPassive(String host, String secret, StartSendRtpReq req) {
        return executeApiCall(host, secret, ApiConstants.START_SEND_RTP_PASSIVE, req, new TypeReference<StartSendRtpResult>() {}, StartSendRtpReq::getPassiveMap);
    }

    /**
     * 开始tcp passive被动发送rtp
     */
    public static StartSendRtpResult startSendRtpPassive(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.START_SEND_RTP_PASSIVE, params, new TypeReference<StartSendRtpResult>() {});
    }

    public static ServerResponse<String> stopSendRtp(String host, String secret, CloseSendRtpReq req) {
        return executeApiCall(host, secret, ApiConstants.STOP_SEND_RTP, req, new TypeReference<ServerResponse<String>>() {}, CloseSendRtpReq::getMap);
    }

    /**
     * 停止 发送rtp
     */
    public static ServerResponse<String> stopSendRtp(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.STOP_SEND_RTP, params, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 获取拉流代理信息
     */
    public static ServerResponse<String> getProxyInfo(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.GET_PROXY_INFO, params, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 获取推流代理信息
     */
    public static ServerResponse<String> getProxyPusherInfo(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.GET_PROXY_PUSHER_INFO, params, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 多文件推流
     */
    public static ServerResponse<String> startMultiMp4Publish(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.START_MULTI_MP4_PUBLISH, params, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 获取存储信息
     */
    public static ServerResponse<String> getStorageSpace(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.GET_STORAGE_SPACE, params, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 关闭多文件推流
     */
    public static ServerResponse<String> stopMultiMp4Publish(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.STOP_MULTI_MP4_PUBLISH, params, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 点播mp4文件
     */
    public static ServerResponse<String> loadMP4File(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.LOAD_MP4_FILE, params, new TypeReference<ServerResponse<String>>() {});
    }

    // ==================== 批次 A：列表查询补全 ====================

    /**
     * 获取拉流代理列表
     */
    public static ServerResponse<List<StreamProxyItem>> listStreamProxy(String host, String secret) {
        return executeApiCall(host, secret, ApiConstants.LIST_STREAM_PROXY, new HashMap<>(),
                new TypeReference<ServerResponse<List<StreamProxyItem>>>() {});
    }

    /**
     * 获取推流代理列表
     */
    public static ServerResponse<List<StreamPusherItem>> listStreamPusherProxy(String host, String secret) {
        return executeApiCall(host, secret, ApiConstants.LIST_STREAM_PUSHER_PROXY, new HashMap<>(),
                new TypeReference<ServerResponse<List<StreamPusherItem>>>() {});
    }

    /**
     * 获取FFmpeg拉流代理列表
     */
    public static ServerResponse<List<StreamFfmpegItem>> listFFmpegSource(String host, String secret) {
        return executeApiCall(host, secret, ApiConstants.LIST_FFMPEG_SOURCE, new HashMap<>(),
                new TypeReference<ServerResponse<List<StreamFfmpegItem>>>() {});
    }

    /**
     * 获取rtp发送列表（指定流的所有 rtp 发送 ssrc）
     */
    public static ServerResponse<List<String>> listRtpSender(String host, String secret, MediaReq mediaReq) {
        return executeApiCall(host, secret, ApiConstants.LIST_RTP_SENDER, mediaReq,
                new TypeReference<ServerResponse<List<String>>>() {}, MediaReq::toMap);
    }

    // ==================== 批次 B：录制 / 截图补全 ====================

    /**
     * 添加录制任务（支持回溯录制 back_ms 与后续录制 forward_ms）
     */
    public static ServerResponse<String> startRecordTask(String host, String secret, RecordTaskReq recordTaskReq) {
        return executeApiCall(host, secret, ApiConstants.START_RECORD_TASK, recordTaskReq,
                new TypeReference<ServerResponse<String>>() {}, RecordTaskReq::toMap);
    }

    /**
     * 删除截图文件夹
     */
    public static ServerResponse<String> deleteSnapDirectory(String host, String secret, MediaReq mediaReq) {
        return executeApiCall(host, secret, ApiConstants.DELETE_SNAP_DIRECTORY, mediaReq,
                new TypeReference<ServerResponse<String>>() {}, MediaReq::toMap);
    }

    /**
     * 删除截图文件夹
     */
    public static ServerResponse<String> deleteSnapDirectory(String host, String secret, Map<String, String> params) {
        return executeApiCall(host, secret, ApiConstants.DELETE_SNAP_DIRECTORY, params, new TypeReference<ServerResponse<String>>() {});
    }

    // ==================== 批次 J：探针 ====================

    /**
     * 添加探针（探测指定流的编码信息，probeMs 为探针时长，单位毫秒）
     */
    public static ServerResponse<String> addProbe(String host, String secret, MediaReq mediaReq, int probeMs) {
        Map<String, String> params = mediaReq.toMap();
        params.put("probe_ms", String.valueOf(probeMs));
        return executeApiCall(host, secret, ApiConstants.ADD_PROBE, params, new TypeReference<ServerResponse<String>>() {});
    }

    // ==================== 批次 C：RTP 双向对讲 ====================

    /**
     * RTP 双向对讲推流（startSendRtpTalk）。
     */
    public static StartSendRtpResult startSendRtpTalk(String host, String secret, StartSendRtpTalkReq req) {
        return executeApiCall(host, secret, ApiConstants.START_SEND_RTP_TALK, req,
                new TypeReference<StartSendRtpResult>() {}, StartSendRtpTalkReq::getTalkMap);
    }

    // ==================== 批次 H：文件下载 ====================

    /**
     * 下载文件（按 file_path 下载到本地 target，复用字节流落盘逻辑）。
     *
     * @param filePath ZLM 服务器上的文件绝对路径
     * @param saveName 浏览器下载文件名（可选，可为 null）
     * @param target   本地落盘目标文件
     * @return 落盘后的绝对路径，失败返回 null
     */
    public static String downloadFile(String host, String secret, String filePath, String saveName, File target) {
        Map<String, String> params = new HashMap<>();
        params.put("file_path", filePath);
        if (saveName != null) {
            params.put("save_name", saveName);
        }
        return doApiImg(host, secret, ApiConstants.DOWNLOAD_FILE, params, target);
    }

    /**
     * 下载二进制（如配置文件 downloadBin），落盘到本地 target。
     */
    public static String downloadBin(String host, String secret, File target) {
        return doApiImg(host, secret, ApiConstants.DOWNLOAD_BIN, new HashMap<>(), target);
    }

    // ==================== 批次 D：多屏拼接（POST + JSON body）====================

    /**
     * 多屏拼接 - 开始（POST JSON body）。
     */
    public static ServerResponse<String> stackStart(String host, String secret, StackReq req) {
        String response = doApiJson(host, secret, ApiConstants.STACK_START, JSON.toJSONString(req));
        return JSON.parseObject(response, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 多屏拼接 - 重置（POST JSON body）。
     */
    public static ServerResponse<String> stackReset(String host, String secret, StackReq req) {
        String response = doApiJson(host, secret, ApiConstants.STACK_RESET, JSON.toJSONString(req));
        return JSON.parseObject(response, new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 多屏拼接 - 停止（GET，单参 id）。
     */
    public static ServerResponse<String> stackStop(String host, String secret, String id) {
        return executeApiCallWithSingleParam(host, secret, ApiConstants.STACK_STOP, "id", id, new TypeReference<ServerResponse<String>>() {});
    }

    // ==================== 批次 E：WebRTC 房间管理 ====================

    /**
     * Register a signaling room keeper and return its room key.
     * Older callers that did not specify SSL retain plain signaling.
     */
    public static ServerResponse<String> addWebrtcRoomKeeper(String host, String secret, Map<String, String> params) {
        Map<String, String> request = new HashMap<>(params);
        request.putIfAbsent("ssl", "0");
        return convertData(readStructuredResponse(host, secret, ApiConstants.ADD_WEBRTC_ROOM_KEEPER, request),
                value -> value instanceof JSONObject json ? json.getString("room_key") : asJsonString(value));
    }

    /** WebRTC 从信令服务器注销（room_key）。 */
    public static ServerResponse<String> delWebrtcRoomKeeper(String host, String secret, String roomKey) {
        return executeApiCallWithSingleParam(host, secret, ApiConstants.DEL_WEBRTC_ROOM_KEEPER, "room_key", roomKey,
                new TypeReference<ServerResponse<String>>() {});
    }

    /** Compatibility view: returns the room keys. Use listWebrtcRoomKeeperDetails for connection metadata. */
    public static ServerResponse<List<String>> listWebrtcRoomKeepers(String host, String secret) {
        return convertData(readStructuredResponse(host, secret, ApiConstants.LIST_WEBRTC_ROOM_KEEPERS, Map.of()),
                value -> readIdentifiers(value, "room_key"));
    }

    /** Compatibility view: returns the room IDs. Use listWebrtcRoomDetails for session metadata. */
    public static ServerResponse<List<String>> listWebrtcRooms(String host, String secret) {
        return convertData(readStructuredResponse(host, secret, ApiConstants.LIST_WEBRTC_ROOMS, Map.of()),
                value -> readIdentifiers(value, "room_id"));
    }

    public static ServerResponse<List<JSONObject>> listWebrtcRoomKeeperDetails(String host, String secret) {
        return readObjectList(host, secret, ApiConstants.LIST_WEBRTC_ROOM_KEEPERS, Map.of());
    }

    public static ServerResponse<List<JSONObject>> listWebrtcRoomDetails(String host, String secret) {
        return readObjectList(host, secret, ApiConstants.LIST_WEBRTC_ROOMS, Map.of());
    }

    /** Get WebRTC transport details as a JSON string (the existing SDK return type). */
    public static ServerResponse<String> getWebrtcProxyPlayerInfo(String host, String secret, String key) {
        return convertData(readStructuredResponse(host, secret, ApiConstants.GET_WEBRTC_PROXY_PLAYER_INFO, Map.of("key", key)),
                ZlmRestService::asJsonString);
    }

    public static ServerResponse<JSONObject> getWebrtcProxyPlayerDetails(String host, String secret, String key) {
        return executeApiCall(host, secret, ApiConstants.GET_WEBRTC_PROXY_PLAYER_INFO, new HashMap<>(Map.of("key", key)),
                new TypeReference<ServerResponse<JSONObject>>() {});
    }

    private static JSONObject readStructuredResponse(String host, String secret, String api, Map<String, String> params) {
        return JSON.parseObject(doApi(host, secret, api, new HashMap<>(params)));
    }

    private static <T> ServerResponse<T> convertData(JSONObject upstream, Function<Object, T> converter) {
        if (upstream == null) {
            return null;
        }
        ServerResponse<T> result = new ServerResponse<>();
        result.setCode(upstream.getInteger("code"));
        if (upstream.containsKey("msg")) {
            result.setMsg(upstream.getString("msg"));
        }
        if (upstream.containsKey("result")) {
            result.setResult(upstream.getString("result"));
        }
        Object value = upstream.get("data");
        if (value != null) {
            result.setData(converter.apply(value));
        }
        return result;
    }

    private static String asJsonString(Object value) {
        return value instanceof String string ? string : JSON.toJSONString(value);
    }

    private static List<String> readIdentifiers(Object value, String key) {
        return ((List<?>) value).stream()
                .map(item -> item instanceof JSONObject json ? json.getString(key) : asJsonString(item)).toList();
    }

    private static ServerResponse<List<JSONObject>> readObjectList(String host, String secret, String api, Map<String, String> params) {
        ServerResponse<List<JSONObject>> response = executeApiCall(host, secret, api, new HashMap<>(params),
                new TypeReference<ServerResponse<List<JSONObject>>>() {});
        if (response != null && Integer.valueOf(0).equals(response.getCode()) && response.getData() == null) {
            response.setData(List.of());
        }
        return response;
    }

    // ==================== 批次 F：WebRTC 交互（SDP 文本 body）====================

    /**
     * WebRTC 交互（body 为 SDP offer，返回 SDP answer 文本）。query 含 type/app/stream。
     */
    public static String webrtc(String host, String secret, Map<String, String> query, String sdpOffer) {
        return doApiText(host, secret, ApiConstants.WEBRTC, query, sdpOffer);
    }

    /**
     * WebRTC WHIP 标准推流（body 为 SDP offer，返回 SDP answer 文本）。
     */
    public static String whip(String host, String secret, Map<String, String> query, String sdpOffer) {
        return doApiText(host, secret, ApiConstants.WHIP, query, sdpOffer);
    }

    /**
     * WebRTC WHEP 标准播放（body 为 SDP offer，返回 SDP answer 文本）。
     */
    public static String whep(String host, String secret, Map<String, String> query, String sdpOffer) {
        return doApiText(host, secret, ApiConstants.WHEP, query, sdpOffer);
    }

    /**
     * 删除 WebRTC 连接（DELETE 方法，id/token 来自 whip/whep 返回的 Location 头）。
     */
    public static ServerResponse<String> deleteWebrtc(String host, String id, String token) {
        Map<String, String> params = new HashMap<>();
        params.put("id", id);
        params.put("token", token);
        String response = HttpUtils.doDeleteHandler(host, ApiConstants.DELETE_WEBRTC, new HashMap<>(), params, StringUtils.EMPTY);
        return JSON.parseObject(response, new TypeReference<ServerResponse<String>>() {});
    }

    // ==================== 批次 G：ONVIF ====================

    /**
     * 搜索 ONVIF 设备（subnet_prefix）。
     */
    public static ServerResponse<List<String>> searchOnvifDevice(String host, String secret, String subnetPrefix) {
        return convertData(readStructuredResponse(host, secret, ApiConstants.SEARCH_ONVIF_DEVICE,
                onvifSearchParams(subnetPrefix, 3000)), value -> readIdentifiers(value, "onvif_url"));
    }

    /** Discover ONVIF devices on the media node's authorized LAN. */
    public static ServerResponse<List<JSONObject>> discoverOnvifDevices(String host, String secret, String subnetPrefix, int timeoutMs) {
        return readObjectList(host, secret, ApiConstants.SEARCH_ONVIF_DEVICE, onvifSearchParams(subnetPrefix, timeoutMs));
    }

    private static Map<String, String> onvifSearchParams(String subnetPrefix, int timeoutMs) {
        if (timeoutMs < 1 || timeoutMs > 10000) {
            throw new IllegalArgumentException("timeoutMs must be between 1 and 10000");
        }
        Map<String, String> params = new HashMap<>();
        params.put("timeout_ms", Integer.toString(timeoutMs));
        if (StringUtils.isNotBlank(subnetPrefix)) {
            params.put("subnet_prefix", subnetPrefix);
        }
        return params;
    }

    /** 获取 ONVIF 设备流地址（onvif_url）。 */
    public static ServerResponse<String> getOnvifStreamUrl(String host, String secret, String onvifUrl) {
        return getOnvifStreamUrl(host, secret, onvifUrl, null, null);
    }

    /** Resolve the RTSP URI for a trusted ONVIF device; credentials are sent in the JSON body. */
    public static ServerResponse<String> getOnvifStreamUrl(String host, String secret, String onvifUrl, String username, String password) {
        JSONObject upstream;
        if (StringUtils.isNotBlank(username)) {
            String body = JSON.toJSONString(Map.of("onvif_url", onvifUrl, "user_name", username, "passwd", StringUtils.defaultString(password)));
            upstream = JSON.parseObject(doApiJson(host, secret, ApiConstants.GET_ONVIF_STREAM_URL, body));
        } else {
            upstream = readStructuredResponse(host, secret, ApiConstants.GET_ONVIF_STREAM_URL, Map.of("onvif_url", onvifUrl));
        }
        ServerResponse<String> response = convertData(upstream, ZlmRestService::asJsonString);
        if (response != null && Integer.valueOf(0).equals(response.getCode()) && upstream.containsKey("url")) {
            response.setData(upstream.getString("url"));
        }
        return response;
    }

    // ==================== 批次 I：鉴权 ====================

    /**
     * 登录鉴权：digest = MD5("zlmediakit:" + secret + ":" + cookie)。
     */
    public static ServerResponse<String> login(String host, String secret, String cookie) {
        String digest = DigestUtils.md5DigestAsHex(("zlmediakit:" + secret + ":" + cookie).getBytes());
        return executeApiCallWithSingleParam(host, secret, ApiConstants.LOGIN, "digest", digest,
                new TypeReference<ServerResponse<String>>() {});
    }

    /**
     * 注销鉴权。
     */
    public static ServerResponse<String> logout(String host, String secret) {
        return executeApiCall(host, secret, ApiConstants.LOGOUT, new HashMap<>(), new TypeReference<ServerResponse<String>>() {});
    }

    /** Pause or resume an existing pull proxy. */
    public static ServerResponse<Void> pauseStream(String host, String secret, String vhost, String app, String stream, boolean pause) {
        return controlProxy(host, secret, ApiConstants.PAUSE_STREAM, vhost, app, stream, "pause", pause);
    }

    /**
     * Seek an existing pull proxy using the source protocol's position unit.
     * ZLM's RTSP player interprets this value as whole seconds. A successful result
     * acknowledges dispatch. The source must support seeking for playback to move.
     */
    public static ServerResponse<Void> seekStream(String host, String secret, String vhost, String app, String stream, long position) {
        if (position < 0 || position > 0xffffffffL) {
            throw new IllegalArgumentException("position must be an unsigned 32-bit offset");
        }
        return controlProxy(host, secret, ApiConstants.SEEK_STREAM, vhost, app, stream, "position", position);
    }

    /** Change a pull proxy's playback speed. The source must support speed changes. */
    public static ServerResponse<Void> setStreamSpeed(String host, String secret, String vhost, String app, String stream, float speed) {
        if (!Float.isFinite(speed) || speed <= 0) {
            throw new IllegalArgumentException("speed must be finite and positive");
        }
        return controlProxy(host, secret, ApiConstants.SET_STREAM_SPEED, vhost, app, stream, "speed", speed);
    }

    private static ServerResponse<Void> controlProxy(String host, String secret, String path, String vhost,
            String app, String stream, String parameter, Object value) {
        String body = JSON.toJSONString(Map.of("vhost", vhost, "app", app, "stream", stream, parameter, value));
        return JSON.parseObject(doApiJson(host, secret, path, body), new TypeReference<ServerResponse<Void>>() {});
    }

    public static String doApi(String host, String secret, String path, Map<String, String> params) {
        Assert.notNull(host, "host is null");
        Assert.notNull(path, "api is null");
        Assert.notNull(secret, "secret is null");

        params = Optional.ofNullable(params).orElse(new HashMap<>());
        params.put("secret", secret);
        return HttpUtils.doPostHander(host, path, new HashMap<>(), params, StringUtils.EMPTY);
    }

    public static String doApiImg(String host, String secret, String path, Map<String, String> params, File file) {
        Assert.notNull(host, "host is null");
        Assert.notNull(path, "api is null");
        Assert.notNull(secret, "secret is null");

        params = Optional.ofNullable(params).orElse(new HashMap<>());
        params.put("secret", secret);
        ClassicHttpResponse classicHttpResponse = HttpUtils.doPost(host, path, new HashMap<>(), params, StringUtils.EMPTY);
        if (classicHttpResponse == null) {
            return null;
        }
        byte[] bytes = HttpUtils.checkResponseStreamAndGetResult(classicHttpResponse);
        if (bytes == null) {
            return null;
        }
        FileTools.write(bytes, file.getAbsolutePath());
        return file.getAbsolutePath();
    }

    /**
     * POST + JSON body 调用（用于 stack/start、stack/reset 等 body 提交接口）。
     * secret 作为 query 参数，jsonBody 作为请求体；不破坏现有 {@link #doApi} 的 query 提交模型。
     */
    public static String doApiJson(String host, String secret, String path, String jsonBody) {
        Assert.notNull(host, "host is null");
        Assert.notNull(path, "api is null");
        Assert.notNull(secret, "secret is null");

        Map<String, String> params = new HashMap<>();
        params.put("secret", secret);
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        return HttpUtils.doPostHander(host, path, headers, params, Optional.ofNullable(jsonBody).orElse(StringUtils.EMPTY));
    }

    /**
     * POST + 文本 body 调用（用于 webrtc/whip/whep 的 SDP 文本提交，返回也是 SDP 文本）。
     * query 为查询参数（type/app/stream 等），textBody 为 SDP offer 文本。
     */
    public static String doApiText(String host, String secret, String path, Map<String, String> query, String textBody) {
        Assert.notNull(host, "host is null");
        Assert.notNull(path, "api is null");
        Assert.notNull(secret, "secret is null");

        Map<String, String> params = Optional.ofNullable(query).map(HashMap::new).orElseGet(HashMap::new);
        params.put("secret", secret);
        return HttpUtils.doPostHander(host, path, new HashMap<>(), params, Optional.ofNullable(textBody).orElse(StringUtils.EMPTY));
    }
}
