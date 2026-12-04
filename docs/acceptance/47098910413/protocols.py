"""Protocol simulations against the SHA-verified upstream build."""
import contextlib
from http.server import BaseHTTPRequestHandler,ThreadingHTTPServer
import json
from pathlib import Path
import re
import subprocess
import tempfile
import threading
from xml.sax.saxutils import escape

from continuity import LAB, Server, fixture, port, result

def rtp(root,stack):
    send=Server(root,stack,'rtp-send')
    recv=Server(root,stack,'rtp-receive')
    media=send.web/'source.mp4'
    fixture(media)
    vhost='__defaultVhost__'
    origin={'vhost':vhost,'app':'vod','stream':'source'}
    send.api('loadMP4File',{**origin,'file_path':str(media),'file_repeat':1})
    ssrc=1910203040
    stream='ps-room'
    args={'app':'rtp','vhost':vhost,'stream_id':stream}
    listener=recv.api('openRtpServer',{**args,'port':0,'local_ip':'127.0.0.1','ssrc':ssrc})['port']
    listed=recv.api('listRtpServer').get('data') or []
    assert any(x.get('stream_id')==stream for x in listed)
    send.api('startSendRtp',{**origin,'ssrc':ssrc,'dst_url':'127.0.0.1','dst_port':listener,'is_udp':1})
    source={'vhost':vhost,'app':'rtp','stream':stream}
    recv.wait(lambda:recv.api('getMediaList',source).get('data'))
    packet_count=len(subprocess.check_output(['ffprobe','-v','error','-rtsp_transport','tcp',
        '-read_intervals','%+#10','-select_streams','v:0','-show_packets','-show_entries','packet=size',
        '-of','csv=p=0',recv.rtsp_url('rtp',stream)],timeout=12).splitlines())
    assert packet_count>=10,packet_count
    rtp_info=recv.api('getRtpInfo',args)
    assert rtp_info.get('exist'),rtp_info
    send.api('stopSendRtp',{**origin,'ssrc':ssrc})
    recv.api('closeRtpServer',args)
    assert not any(x.get('stream_id')==stream for x in recv.api('listRtpServer').get('data') or [])
    return {'stream':'MPEG-PS / RTP UDP','packets_at_rtsp_sink':packet_count,'lifecycle':['open','list','send','getRtpInfo','stop','close']}

def rooms(root,stack):
    adapters={line.split(':',1)[0].strip() for line in Path('/proc/net/dev').read_text().splitlines() if ':' in line}
    if adapters!={'lo'}:
        return {'skipped':'signaling listener is only exercised in a loopback-only namespace'}
    source=Server(root,stack,'room-server',signaling=True)
    client=Server(root,stack,'room-client')
    room='acceptance-room'
    key=client.api('addWebrtcRoomKeeper',{'server_host':'127.0.0.1','server_port':source.signaling_port,
        'room_id':room,'ssl':0})['data']['room_key']
    assert any(x.get('room_key')==key for x in client.api('listWebrtcRoomKeepers').get('data') or [])
    source.wait(lambda:any(x.get('room_id')==room for x in source.api('listWebrtcRooms').get('data') or []),5)
    client.api('delWebrtcRoomKeeper',{'room_key':key})
    source.wait(lambda:not any(x.get('room_id')==room for x in source.api('listWebrtcRooms').get('data') or []),5)
    return {'transport':'local WebSocket signaling','operations':['register','list keepers','list rooms','delete'],'removed':True}

def onvif(root,stack):
    node=Server(root,stack,'onvif')
    fixture_rtsp=node.rtsp_url('vod','onvif')
    calls=[]
    class Camera(BaseHTTPRequestHandler):
        def log_message(self,*args): pass
        def do_POST(self):
            body=self.rfile.read(int(self.headers.get('Content-Length','0'))).decode()
            endpoint=f'http://127.0.0.1:{self.server.server_port}/onvif/media_service'
            if 'GetDeviceInformation' in body:
                calls.append('GetDeviceInformation')
                payload='<tds:GetDeviceInformationResponse><tds:Manufacturer>Fixture</tds:Manufacturer><tds:Model>Loopback</tds:Model><tds:FirmwareVersion>1</tds:FirmwareVersion><tds:SerialNumber>1</tds:SerialNumber><tds:HardwareId>1</tds:HardwareId></tds:GetDeviceInformationResponse>'
            elif re.search(r'[<:]GetCapabilities\b',body):
                calls.append('GetCapabilities')
                payload=f'<tds:GetCapabilitiesResponse><tds:Capabilities><tt:Media><tt:XAddr>{endpoint}</tt:XAddr></tt:Media></tds:Capabilities></tds:GetCapabilitiesResponse>'
            elif re.search(r'[<:]GetServices\b',body):
                calls.append('GetServices')
                payload=f'<tds:GetServicesResponse><tds:Service><tds:Namespace>http://www.onvif.org/ver10/media/wsdl</tds:Namespace><tds:XAddr>{endpoint}</tds:XAddr></tds:Service></tds:GetServicesResponse>'
            elif re.search(r'[<:]GetProfiles\b',body):
                calls.append('GetProfiles')
                payload='<trt:GetProfilesResponse><trt:Profiles token="fixture"><tt:Name>Fixture</tt:Name></trt:Profiles></trt:GetProfilesResponse>'
            elif re.search(r'[<:]GetStreamUri\b',body):
                calls.append('GetStreamUri')
                payload=f'<trt:GetStreamUriResponse><trt:MediaUri><tt:Uri>{escape(fixture_rtsp)}</tt:Uri></trt:MediaUri></trt:GetStreamUriResponse>'
            else:
                self.send_error(400)
                return
            response=(f'<s:Envelope xmlns:s="http://www.w3.org/2003/05/soap-envelope" '
                f'xmlns:tds="http://www.onvif.org/ver10/device/wsdl" xmlns:trt="http://www.onvif.org/ver10/media/wsdl" '
                f'xmlns:tt="http://www.onvif.org/ver10/schema"><s:Body>{payload}</s:Body></s:Envelope>').encode()
            self.send_response(200)
            self.send_header('Content-Type','application/soap+xml')
            self.send_header('Content-Length',str(len(response)))
            self.end_headers()
            self.wfile.write(response)
    camera=ThreadingHTTPServer(('127.0.0.1',0),Camera)
    threading.Thread(target=camera.serve_forever,daemon=True).start()
    stack.callback(camera.shutdown)
    uri=node.api('getStreamUrl',{'onvif_url':f'http://127.0.0.1:{camera.server_port}/onvif/device_service'},check=False)
    verified=uri.get('url')==fixture_rtsp
    discovery=node.api('searchOnvifDevice',{'subnet_prefix':'127.0.0','timeout_ms':350},check=False)
    return {'soap_simulation':{'operations':calls,'code':uri['code'],'uri_matched':verified,'error':uri.get('msg') if not verified else None},
            'discovery_no_device':{'code':discovery['code'],'count':len(discovery.get('data') or [])}}

if __name__=='__main__':
    with tempfile.TemporaryDirectory(dir=LAB) as temp,contextlib.ExitStack() as stack:
        results={}
        for name,run in [('rtp',rtp),('webrtc_rooms',rooms),('onvif',onvif)]:
            try:
                results[name]=run(Path(temp),stack)
            except Exception as e:
                results[name]={'type':type(e).__name__,'error':str(e) if isinstance(e,(AssertionError,TimeoutError)) else 'See console'}
                if not isinstance(e,(AssertionError,TimeoutError)):
                    import traceback
                    traceback.print_exc()
            result('protocol-simulations',results)
