import configparser, contextlib, json, os, pathlib, secrets, socket, subprocess, sys, tempfile, time
import urllib.request, urllib.parse
from concurrent.futures import ThreadPoolExecutor

BIN=pathlib.Path(sys.argv[1]).resolve()
IP='127.0.0.1'
VHOST='__defaultVhost__'
SECRET=secrets.token_hex(20)

def port():
    with socket.socket() as s:
        s.bind((IP,0))
        return s.getsockname()[1]

def eventually(fn, seconds=8):
    until=time.monotonic()+seconds
    while True:
        try:
            val=fn()
            if val: return val
        except (OSError, ValueError):
            pass
        if time.monotonic()>until: raise AssertionError('deadline expired')
        time.sleep(.2)

@contextlib.contextmanager
def process(args, **kw):
    p=subprocess.Popen(args, **kw)
    try: yield p
    finally:
        if p.poll() is None:
            p.terminate()
            try: p.wait(4)
            except subprocess.TimeoutExpired: p.kill(); p.wait()

class Node:
    def __init__(self, path, stack, enable_srt=False):
        path.mkdir()
        self.http,self.rtsp,self.rtmp,self.signal,self.rtc,self.srt=[port() for _ in range(6)]
        cfg=configparser.ConfigParser(interpolation=None)
        cfg.optionxform=str
        cfg.read_dict({
            'api':{'secret':SECRET},'general':{'listen_ip':IP,'mediaServerId':path.name},
            'http':{'port':self.http,'sslport':0},'rtsp':{'port':self.rtsp,'sslport':0},
            'rtmp':{'port':self.rtmp,'sslport':0},'rtc':{'signalingPort':self.signal,'signalingSslPort':0,'port':self.rtc,'tcpPort':self.rtc},
            'rtp_proxy':{'port':0},'shell':{'port':0},'hook':{'enable':0},'srt':{'port':self.srt if enable_srt else 0}})
        with (path/'config.ini').open('w') as f: cfg.write(f)
        log=stack.enter_context((path/'node.log').open('w'))
        stack.enter_context(process([str(BIN),'-c',str(path/'config.ini'),'-t','2','--affinity=0','--log-dir',str(path/'logs')],cwd=path,stdout=log,stderr=subprocess.STDOUT))
        self.version=eventually(lambda:self.ok('version')['data']['commitHash'])
    def api(self, name, **kw):
        p=urllib.parse.urlencode(dict(secret=SECRET,**kw))
        with urllib.request.urlopen(f'http://{IP}:{self.http}/index/api/{name}?{p}',timeout=10) as r: return json.load(r)
    def ok(self,name,**kw):
        r=self.api(name,**kw)
        assert r['code']==0,(name,r)
        return r

def sdk(kind,node,*args):
    classpath=os.environ.get('ZLM_LAB_CLASSPATH')
    if not classpath: return False
    environment=dict(os.environ,ZLM_LAB_SECRET=SECRET)
    subprocess.run([os.environ.get('ZLM_LAB_JAVA','java'),'-cp',classpath,'ProtocolSdkCheck',
                    kind,f'http://{IP}:{node.http}',*map(str,args)],check=True,timeout=15,capture_output=True,env=environment)
    return True

def room(a,b):
    params=dict(server_host=IP,server_port=b.signal,room_id='acceptance',ssl=0)
    key=a.ok('addWebrtcRoomKeeper',**params)['data']['room_key']
    assert key
    try:
        keepers=eventually(lambda:a.ok('listWebrtcRoomKeepers').get('data'))
        rooms=eventually(lambda:b.ok('listWebrtcRooms').get('data'))
        assert any(x['room_key']==key for x in keepers)
        assert any(x['room_id']=='acceptance' for x in rooms)
    finally:
        a.ok('delWebrtcRoomKeeper',room_key=key)
    eventually(lambda:not a.ok('listWebrtcRoomKeepers').get('data') and not b.ok('listWebrtcRooms').get('data'))
    java=sdk('room',a,f'http://{IP}:{b.http}',b.signal)
    return {'java_sdk':java,'registered_and_removed':True,'keeper_objects':len(keepers),'server_room_objects':len(rooms)}

def decode(url):
    return subprocess.run(['ffmpeg','-v','error','-rtsp_transport','tcp','-i',url,'-map','0:v:0','-frames:v','12','-f','framecrc','-'],capture_output=True,text=True,check=True,timeout=12).stdout.count('\n0,')

def rtp(a,b, mode):
    name='rx'+mode
    listen=b.ok('openRtpServer',port=0,stream_id=name,tcp_mode={'udp':0,'tcp_active_sender':1,'tcp_passive_sender':2}[mode],local_ip=IP)['port']
    base=dict(vhost=VHOST,app='live',stream='source',ssrc={'udp':'1000000123','tcp_active_sender':'1000000124','tcp_passive_sender':'1000000125'}[mode],is_udp=int(mode=='udp'))
    try:
        if mode=='tcp_passive_sender':
            sender=a.ok('startSendRtpPassive',**base)['local_port']
            b.ok('connectRtpServer',stream_id=name,dst_url=IP,dst_port=sender)
        else:
            a.ok('startSendRtp',dst_url=IP,dst_port=listen,**base)
        count=decode(f'rtsp://{IP}:{b.rtsp}/rtp/{name}')
        assert count==12,count
        return count
    finally:
        a.api('stopSendRtp',**{k:v for k,v in base.items() if k!='is_udp'})
        b.ok('closeRtpServer',stream_id=name)

def onvif(a):
    from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
    from threading import Thread
    calls=[]
    expected=f'rtsp://{IP}:{a.rtsp}/live/source'
    class Handler(BaseHTTPRequestHandler):
        def log_message(self, *_): pass
        def do_POST(self):
            body=self.rfile.read(int(self.headers['Content-Length']))
            port=self.server.server_port
            if b'GetDeviceInformation' in body:
                name='GetDeviceInformation'
                payload='<Manufacturer>Lab</Manufacturer><Model>Synthetic</Model><FirmwareVersion>1</FirmwareVersion><SerialNumber>local</SerialNumber><HardwareId>virtual</HardwareId>'
            elif b'GetServices' in body:
                name='GetServices'
                payload=f'<Service><Namespace>http://www.onvif.org/ver10/media/wsdl</Namespace><XAddr>http://{IP}:{port}/media</XAddr></Service>'
            elif b'GetProfiles' in body:
                name='GetProfiles'
                payload='<Profiles token="main"><Name>Main</Name><VideoEncoderConfiguration><Encoding>H264</Encoding><Resolution><Width>320</Width><Height>180</Height></Resolution></VideoEncoderConfiguration></Profiles>'
            elif b'GetStreamUri' in body and b'main' in body:
                name='GetStreamUri'
                payload=f'<MediaUri><Uri>{expected}</Uri></MediaUri>'
            else:
                self.send_error(400)
                return
            calls.append(name)
            out=f'<s:Envelope xmlns:s="http://www.w3.org/2003/05/soap-envelope"><s:Body><{name}Response>{payload}</{name}Response></s:Body></s:Envelope>'.encode()
            self.send_response(200)
            self.send_header('Content-Type','application/soap+xml')
            self.send_header('Content-Length',str(len(out)))
            self.end_headers()
            self.wfile.write(out)
    with ThreadingHTTPServer((IP,0),Handler) as server:
        thread=Thread(target=server.serve_forever)
        thread.start()
        try:
            device=f'http://{IP}:{server.server_port}/onvif/device_service'
            result=a.ok('getStreamUrl',onvif_url=device)
            assert result.get('url')==expected and calls==['GetDeviceInformation','GetServices','GetProfiles','GetStreamUri'],(result,calls)
            assert decode(result['url'])==12
            java=sdk('onvif',a,device,expected)
            return {'java_sdk':java,'soap_sequence':calls[:4],'rtsp_decoded_frames':12}
        finally:
            server.shutdown()
            thread.join()

if __name__ == '__main__':
    with tempfile.TemporaryDirectory() as td, contextlib.ExitStack() as stack:
        a,b=[Node(pathlib.Path(td)/n,stack) for n in ('source','sink')]
        stack.enter_context(process(['ffmpeg','-nostdin','-v','error','-re','-f','lavfi','-i','testsrc2=size=320x180:rate=15','-c:v','libx264','-threads','1','-g','15','-tune','zerolatency','-f','flv',f'rtmp://{IP}:{a.rtmp}/live/source'],stderr=subprocess.DEVNULL))
        eventually(lambda:a.ok('getMediaList',app='live',stream='source').get('data'))
        print(json.dumps({'commit':a.version,'rooms':room(a,b)},ensure_ascii=False),flush=True)
        print(json.dumps({'onvif_simulator':onvif(a)}),flush=True)
        for mode in ('udp','tcp_active_sender','tcp_passive_sender'):
            print(json.dumps({'rtp':mode,'decoded_frames':rtp(a,b,mode)}),flush=True)
