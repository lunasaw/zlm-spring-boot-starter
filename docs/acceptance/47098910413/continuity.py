"""Run data-plane proxy controls and midnight archive against the official binary."""
import configparser
import contextlib
from datetime import datetime, timedelta, timezone
import json
import os
from pathlib import Path
import secrets
import socket
import subprocess
import tempfile
import threading
import time
from urllib.parse import urlencode
from urllib.request import Request, urlopen

LAB = Path(__file__).resolve().parent
OUT = LAB.parent/'evidence'
DEVICE = '34020000001320000801'
CHANNEL = '34020000001310000801'
STREAM = {'vhost':'__defaultVhost__','app':'rtp','stream':f'gb_live_{DEVICE}_{CHANNEL}'}

def result(name, value):
    (OUT/f'{name}.json').write_text(json.dumps(value, indent=2)+'\n')
    print(name, value, flush=True)

def port():
    with socket.socket() as sock:
        sock.bind(('127.0.0.1',0))
        return sock.getsockname()[1]

def stop(proc):
    if proc.poll() is None:
        proc.terminate()
        try:
            proc.wait(3)
        except subprocess.TimeoutExpired:
            proc.kill()
            proc.wait()

def clock():
    utc = datetime.now(timezone.utc)
    boundary = utc.replace(second=0,microsecond=0)+timedelta(minutes=1+(utc.second>=49))
    offset = 1440-boundary.hour*60-boundary.minute
    if offset>720:
        offset-=1440
    h,m=divmod(abs(offset),60)
    return boundary, offset, f'ZLT{"-" if offset>=0 else "+"}{h:02}:{m:02}'

class Server:
    def __init__(self, root, stack, suffix, tz='UTC', rtc=False, binary=None, signaling=False):
        self.http,self.rtsp,self.rtmp=[port() for _ in range(3)]
        self.root=root/suffix
        self.root.mkdir()
        self.web=self.root/'www'
        self.web.mkdir()
        self.key=secrets.token_hex(24)
        cfg=configparser.ConfigParser(interpolation=None)
        cfg.optionxform=str
        cfg.read(LAB/'linux/Release/config.ini')
        for section in cfg.values():
            for field in ('port','sslport','tcpPort','icePort','iceTcpPort','signalingPort','signalingSslPort'):
                if field in section:
                    section[field]='0'
        for section, options in {
            'general':{'listen_ip':'127.0.0.1'},'http':{'port':self.http,'rootPath':self.web},
            'rtsp':{'port':self.rtsp},'rtmp':{'port':self.rtmp},
            'api':{'secret':self.key,'apiDebug':0},'protocol':{'mp4_save_path':self.web},
            'hook':{'enable':0},
        }.items():
            cfg[section].update({k:str(v) for k,v in options.items()})
        if rtc:
            cfg['rtc'].update({'port':str(port()),'externIP':'127.0.0.1'})
        self.signaling_port=port() if signaling else None
        if signaling:
            cfg['rtc']['signalingPort']=str(self.signaling_port)
        ini=self.root/'config.ini' 
        with ini.open('w') as out:
            cfg.write(out,space_around_delimiters=False)
        log=stack.enter_context((self.root/'server.log').open('w'))
        proc=subprocess.Popen([binary or LAB/'linux/Release/MediaServer','-c',ini,'-t','2','--log-dir',self.root/'logs'],
                             cwd=self.root,env={**os.environ,'TZ':tz},stdout=log,stderr=log)
        stack.callback(stop,proc)
        self.wait(lambda:self.api('version'))
    @staticmethod
    def wait(get,timeout=15):
        end=time.monotonic()+timeout
        while time.monotonic()<end:
            try:
                if value:=get():
                    return value
            except OSError:
                pass
            time.sleep(.15)
        raise TimeoutError('No matching server result')
    def api(self,name,fields=None,body=False,check=True):
        fields=fields or {}
        query=urlencode({'secret':self.key,**({} if body else fields)})
        request=Request(f'http://127.0.0.1:{self.http}/index/api/{name}?{query}',
                        data=json.dumps(fields).encode() if body else None,
                        headers={'Content-Type':'application/json'} if body else {})
        with urlopen(request,timeout=10) as response:
            data=json.load(response)
        if check and data['code']!=0:
            raise AssertionError((name,data))
        return data
    def rtsp_url(self,app,stream):
        return f'rtsp://127.0.0.1:{self.rtsp}/{app}/{stream}'

def ffmpeg(*args,**kwargs):
    return subprocess.run(['ffmpeg','-hide_banner','-nostdin','-v','error',*map(str,args)],check=True,**kwargs)

def fixture(file):
    # Each one-second interval has a brighter background and a visible elapsed-time label.
    ffmpeg('-f','lavfi','-i','nullsrc=size=320x180:rate=10,geq=lum=20+6*floor(T):cb=128:cr=128',
           '-t',33,'-vf',r"drawtext=text='SOURCE %{pts\:hms}':x=15:y=15:fontsize=24:fontcolor=white",
           '-c:v','libx264','-profile:v','baseline','-preset','ultrafast','-threads',1,'-g',10,'-sc_threshold',0,
           '-movflags','faststart',file)

class SampleStream:
    def __init__(self,url,stack):
        self.frames=[]
        proc=subprocess.Popen(['ffmpeg','-nostdin','-v','error','-rtsp_transport','tcp','-analyzeduration','0',
                               '-probesize','4096','-i',url,'-an','-vf','crop=32:32:240:120,scale=1:1,format=gray',
                               '-vsync','0','-threads','1','-f','rawvideo','pipe:1'],stdout=subprocess.PIPE,stderr=subprocess.DEVNULL)
        stack.callback(stop,proc)
        def collect():
            while frame:=proc.stdout.read(1):
                # ffmpeg expands studio range to full range during yuv -> grayscale conversion.
                marker=round((frame[0]*219/255+16-20)/6)
                self.frames.append((time.monotonic(),marker))
        threading.Thread(target=collect,daemon=True).start()
    @property
    def latest(self):
        return self.frames[-1][1] if self.frames else None
    def window(self,duration):
        now=time.monotonic()
        time.sleep(duration)
        frames=[(round(t-now,3),m) for t,m in self.frames if t>=now]
        return {'frames':len(frames),'min_marker':min((m for _,m in frames),default=None),
                'max_marker':max((m for _,m in frames),default=None)}

def proxy_test(root,stack):
    source=Server(root,stack,'source')
    target=Server(root,stack,'proxy')
    movie=source.web/'clock.mp4'
    fixture(movie)
    upstream={'vhost':'__defaultVhost__','app':'vod','stream':'clock'}
    source.api('loadMP4File',{**upstream,'file_path':str(movie),'file_repeat':1,'auto_close':0})
    proxy={'vhost':'__defaultVhost__','app':'proxy','stream':'clock'}
    target.api('addStreamProxy',{**proxy,'url':source.rtsp_url('vod','clock'),'rtp_type':0,'retry_count':0})
    drain=SampleStream(target.rtsp_url('proxy','clock'),stack)
    target.wait(lambda:len(drain.frames)>12,12)
    normal=drain.window(1.8)
    target.api('pauseStream',{**proxy,'pause':True},body=True)
    time.sleep(.65)
    paused=drain.window(1.2)
    target.api('pauseStream',{**proxy,'pause':False},body=True)
    resumed=drain.window(1.7)
    before=drain.latest
    target.api('seekStream',{**proxy,'position':20},body=True)
    target.wait(lambda:drain.latest is not None and drain.latest>=20,5)
    landed=drain.latest
    target.api('setStreamSpeed',{**proxy,'speed':2},body=True)
    time.sleep(.2)
    fast=drain.window(2)
    facts=dict(normal=normal,paused=paused,resumed=resumed,before_seek=before,seek_landed=landed,double_speed=fast)
    facts['checks']={'pause':paused['frames']<=1,'resume':resumed['frames']>=10,
        'seek_seconds_rtsp':before<19 and 20<=landed<=22,
        'double_speed':fast['frames']>=normal['frames']*1.65 and fast['max_marker']-fast['min_marker']>=3}
    result('proxy-data-plane',facts)
    return all(facts['checks'].values())

def midnight_test(root,stack):
    boundary,offset,tz=clock()
    node=Server(root,stack,'midnight',tz)
    elapsed=(boundary-datetime.now(timezone.utc)).total_seconds()
    if elapsed<=6:
        raise AssertionError('Midnight fixture launched too late')
    time.sleep(max(0,elapsed-12))
    proc=subprocess.Popen(['ffmpeg','-nostdin','-v','error','-re','-f','lavfi','-i',
        'testsrc2=s=320x180:r=10','-vf',r"drawtext=text='T %{pts\:hms}':x=12:y=12:fontsize=24:fontcolor=white",
        '-t','25','-c:v','libx264','-profile:v','baseline','-threads','1','-preset','ultrafast','-tune','zerolatency',
        '-g','10','-sc_threshold','0','-an','-f','flv',f'rtmp://127.0.0.1:{node.rtmp}/rtp/{STREAM["stream"]}'])
    stack.callback(stop,proc)
    node.wait(lambda:node.api('getMediaList',STREAM).get('data'))
    node.api('startRecord',{**STREAM,'type':1,'max_second':4})
    time.sleep(max(0,(boundary-datetime.now(timezone.utc)).total_seconds()+9))
    node.api('stopRecord',{**STREAM,'type':1})
    files=node.wait(lambda: sorted(node.web.rglob('*.mp4')) if len(list(node.web.rglob('*.mp4')))>=4 else None)
    days={f.parent.name for f in files}
    entries=[]
    for clip in files:
        details=json.loads(subprocess.check_output(['ffprobe','-v','error','-show_entries','format=duration','-of','json',clip]))
        entries.append({'file':clip.relative_to(node.web).as_posix(),'duration':float(details['format']['duration']),'bytes':clip.stat().st_size})
    facts={'utc_boundary':boundary.isoformat(),'timezone_offset_minutes':offset,'days':sorted(days),'files':entries,
           'expected_days':[(boundary+timedelta(minutes=offset,seconds=i)).date().isoformat() for i in (-1,1)]}
    facts['passed']=set(facts['expected_days'])==days
    result('midnight-archive',facts)
    os.environ['LAB_ARCHIVE_WEB']=str(node.web)
    os.environ['LAB_ARCHIVE_OFFSET']=str(offset)
    os.environ['LAB_ARCHIVE_BOUNDARY']=str(round(boundary.timestamp()*1000))
    if os.environ.get('LAB_PRODUCT'):
        from product import product
        root_dir=LAB.parent
        data=product(root,root_dir,node.http,node.key,stack,stop,port,node.wait,OUT)
        result('cloud-product',data)
    return facts['passed']

if __name__=='__main__':
    OUT.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(dir=LAB) as temp,contextlib.ExitStack() as stack:
        root=Path(temp)
        modes=os.environ.get('LAB_MODES','proxy,midnight').split(',')
        passed=True
        for name, test in [('proxy',proxy_test),('midnight',midnight_test)]:
            if name not in modes:
                continue
            try:
                passed=test(root,stack) and passed
            except Exception as error:
                result(name+'-failure',{'passed':False,'type':type(error).__name__,'message':str(error) if isinstance(error,(AssertionError,TimeoutError)) else 'See process output'})
                passed=False
    raise SystemExit(0 if passed else 1)
