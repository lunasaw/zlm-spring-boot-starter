package io.github.lunasaw.zlm;

import com.luna.common.net.HttpUtils;
import io.github.lunasaw.zlm.api.ZlmRestService;
import io.github.lunasaw.zlm.constant.ApiConstants;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mockStatic;

public class ZlmProtocolWireTest {
    private static final String HOST = "http://127.0.0.1:1";
    private static final String SECRET = "test-only";
    private static final String DEVICE = "http://127.0.0.1:2/onvif/device_service";

    @Test
    public void parsesRoomObjectsAndDoesNotMutateCallerInput() {
        try (var http = mockStatic(HttpUtils.class)) {
            http.when(() -> HttpUtils.doPostHander(eq(HOST), eq(ApiConstants.ADD_WEBRTC_ROOM_KEEPER),
                    anyMap(), argThat(parameters -> "0".equals(parameters.get("ssl"))), anyString()))
                    .thenReturn("""
                            {"code":0,"data":{"room_key":"room-key"}}
                            """);
            http.when(() -> HttpUtils.doPostHander(eq(HOST), eq(ApiConstants.LIST_WEBRTC_ROOM_KEEPERS),
                    anyMap(), anyMap(), anyString())).thenReturn("""
                            {"code":0,"data":[{"room_key":"room-key","status":1}]}
                            """);
            http.when(() -> HttpUtils.doPostHander(eq(HOST), eq(ApiConstants.LIST_WEBRTC_ROOMS),
                    anyMap(), anyMap(), anyString())).thenReturn("""
                            {"code":0,"data":[{"room_id":"lab","peer_id":"one"}]}
                            """);
            var input = Map.of("server_host","127.0.0.1","server_port","8000","room_id","lab");
            assertEquals("room-key", ZlmRestService.addWebrtcRoomKeeper(HOST, SECRET, input).getData());
            assertEquals(List.of("room-key"), ZlmRestService.listWebrtcRoomKeepers(HOST, SECRET).getData());
            assertEquals(1, ZlmRestService.listWebrtcRoomKeeperDetails(HOST, SECRET).getData().get(0).getIntValue("status"));
            assertEquals(List.of("lab"), ZlmRestService.listWebrtcRooms(HOST, SECRET).getData());
            assertEquals("one", ZlmRestService.listWebrtcRoomDetails(HOST, SECRET).getData().get(0).getString("peer_id"));
        }
    }

    @Test
    public void distinguishesEmptyRoomListFromUpstreamFailure() {
        try (var http = mockStatic(HttpUtils.class)) {
            http.when(() -> HttpUtils.doPostHander(eq(HOST), eq(ApiConstants.LIST_WEBRTC_ROOMS),
                    anyMap(), anyMap(), anyString())).thenReturn("""
                            {"code":0}
                            """, """
                            {"code":-1,"msg":"unavailable"}
                            """);
            assertEquals(List.of(), ZlmRestService.listWebrtcRoomDetails(HOST, SECRET).getData());
            var failure = ZlmRestService.listWebrtcRoomDetails(HOST, SECRET);
            assertEquals(Integer.valueOf(-1), failure.getCode());
            assertEquals("unavailable", failure.getMsg());
            assertNull(failure.getData());
        }
    }

    @Test
    public void parsesDiscoveryObjectsAndTopLevelStreamUrl() {
        try (var http = mockStatic(HttpUtils.class)) {
            http.when(() -> HttpUtils.doPostHander(eq(HOST), eq(ApiConstants.SEARCH_ONVIF_DEVICE),
                    anyMap(), argThat(parameters -> "3000".equals(parameters.get("timeout_ms"))
                            && "127.0.0".equals(parameters.get("subnet_prefix"))), anyString()))
                    .thenReturn("""
                            {"code":0,"data":[{"onvif_url":"http://127.0.0.1:2/onvif/device_service","Model":"Sim"}]}
                            """);
            http.when(() -> HttpUtils.doPostHander(eq(HOST), eq(ApiConstants.GET_ONVIF_STREAM_URL),
                    anyMap(), argThat(parameters -> DEVICE.equals(parameters.get("onvif_url"))), anyString()))
                    .thenReturn("""
                            {"code":0,"url":"rtsp://127.0.0.1:3/live/sim"}
                            """);
            assertEquals(List.of(DEVICE), ZlmRestService.searchOnvifDevice(HOST, SECRET, "127.0.0").getData());
            assertEquals("Sim", ZlmRestService.discoverOnvifDevices(HOST, SECRET, "127.0.0", 3000).getData()
                    .get(0).getString("Model"));
            assertEquals("rtsp://127.0.0.1:3/live/sim", ZlmRestService.getOnvifStreamUrl(HOST, SECRET, DEVICE).getData());
        }
    }

    @Test
    public void onvifCredentialsAreNotInQueryAndErrorsRetainTheirCode() {
        try (var http = mockStatic(HttpUtils.class)) {
            http.when(() -> HttpUtils.doPostHander(eq(HOST), eq(ApiConstants.GET_ONVIF_STREAM_URL),
                    argThat(headers -> "application/json".equals(headers.get("Content-Type"))),
                    eq(Map.of("secret",SECRET)), argThat(body -> body.contains("\"passwd\":\"fixture\""))))
                    .thenReturn("""
                            {"code":-1,"http_code":401,"msg":"device denied request"}
                            """);
            var denied = ZlmRestService.getOnvifStreamUrl(HOST, SECRET, DEVICE, "lab", "fixture");
            assertEquals(Integer.valueOf(-1), denied.getCode());
            assertEquals("device denied request", denied.getMsg());
            assertNull(denied.getData());
        }
    }

    @Test
    public void preservesStructuredProxyTransportInfoForOldAndNewCallers() {
        try (var http = mockStatic(HttpUtils.class)) {
            http.when(() -> HttpUtils.doPostHander(eq(HOST), eq(ApiConstants.GET_WEBRTC_PROXY_PLAYER_INFO),
                    anyMap(), anyMap(), anyString())).thenReturn("""
                            {"code":0,"data":{"stream_key":"k","state":"connected"}}
                            """);
            assertTrue(ZlmRestService.getWebrtcProxyPlayerInfo(HOST, SECRET, "k").getData().contains("connected"));
            assertEquals("k", ZlmRestService.getWebrtcProxyPlayerDetails(HOST, SECRET, "k").getData().getString("stream_key"));
        }
    }
}
