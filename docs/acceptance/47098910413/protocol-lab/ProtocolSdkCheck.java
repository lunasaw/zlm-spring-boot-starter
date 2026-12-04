import java.util.Map;
import io.github.lunasaw.zlm.api.ZlmRestService;

public class ProtocolSdkCheck {
    private static void require(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError(label);
        }
    }
    public static void main(String[] args) {
        String node = args[1];
        String secret = System.getenv("ZLM_LAB_SECRET");
        if (args[0].equals("room")) {
            var add = ZlmRestService.addWebrtcRoomKeeper(node, secret,
                    Map.of("server_host","127.0.0.1","server_port",args[3],"room_id","sdk-lab"));
            require(Integer.valueOf(0).equals(add.getCode()) && add.getData() != null, "room key");
            try {
                var keepers = ZlmRestService.listWebrtcRoomKeeperDetails(node, secret).getData();
                require(keepers.stream().anyMatch(x -> add.getData().equals(x.getString("room_key"))), "keeper details");
                require(ZlmRestService.listWebrtcRooms(args[2], secret).getData().contains("sdk-lab"), "room ids");
                require(ZlmRestService.listWebrtcRoomDetails(args[2], secret).getData().stream()
                        .anyMatch(x -> "sdk-lab".equals(x.getString("room_id"))), "room details");
            } finally {
                require(Integer.valueOf(0).equals(
                        ZlmRestService.delWebrtcRoomKeeper(node, secret, add.getData()).getCode()), "room delete");
            }
        } else if (args[0].equals("onvif")) {
            var stream = ZlmRestService.getOnvifStreamUrl(node, secret, args[2]);
            require(Integer.valueOf(0).equals(stream.getCode()) && args[3].equals(stream.getData()), "ONVIF URI");
        } else {
            throw new IllegalArgumentException("unknown protocol");
        }
    }
}
