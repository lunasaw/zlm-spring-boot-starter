"""Optional live-media acceptance; run only in an isolated test environment."""
import contextlib
import json
import pathlib
import subprocess
import tempfile
from concurrent.futures import ThreadPoolExecutor

from protocols import IP, VHOST, Node, decode, eventually, process


def multiplex(a,b):
    name='mux'
    port=b.ok('openRtpServerMultiplex',port=0,stream_id=name,tcp_mode=0,local_ip=IP)['port']
    ssrcs=['1000000131','1000000132']
    base=dict(vhost=VHOST,app='live',stream='source')
    try:
        for ssrc in ssrcs:
            a.ok('startSendRtp',**base,dst_url=IP,dst_port=port,ssrc=ssrc,is_udp=1,ssrc_multi_send=1)
        def streams():
            data=b.ok('getMediaList',schema='rtsp',app='rtp').get('data') or []
            streams={s['stream'] for s in data}
            return sorted(streams) if len(streams)==2 else None
        ids=eventually(streams)
        with ThreadPoolExecutor(max_workers=2) as pool:
            counts=list(pool.map(decode,[f'rtsp://{IP}:{b.rtsp}/rtp/{i}' for i in ids]))
        assert counts==[12,12]
        return {'decoded_frames_per_ssrc':counts,'receiving_udp_ports':1}
    finally:
        for ssrc in ssrcs:
            a.api('stopSendRtp',**base,ssrc=ssrc)
        b.ok('closeRtpServer',stream_id=name)

def srt(a,stack):
    url=f'srt://{IP}:{a.srt}?streamid=#!::r=live/srtlab,m=publish&pkt_size=1316'
    args=['ffmpeg','-nostdin','-v','error','-re','-f','lavfi','-i','testsrc2=size=320x180:rate=15','-c:v','libx264','-threads','1','-g','15','-tune','zerolatency','-f','mpegts',url]
    with process(args,stderr=subprocess.DEVNULL):
        count=decode(f'rtsp://{IP}:{a.rtsp}/live/srtlab')
        assert count==12
        return {'decoded_rtsp_frames':count}

with tempfile.TemporaryDirectory() as td, contextlib.ExitStack() as stack:
    a,b=[Node(pathlib.Path(td)/n,stack,enable_srt=(n=='source')) for n in ('source','sink')]
    # The source node already has SRT enabled by the shared lab fixture.
    stack.enter_context(process(['ffmpeg','-nostdin','-v','error','-re','-f','lavfi','-i','testsrc2=size=320x180:rate=15','-c:v','libx264','-threads','1','-g','15','-tune','zerolatency','-f','flv',f'rtmp://{IP}:{a.rtmp}/live/source'],stderr=subprocess.DEVNULL))
    eventually(lambda:a.ok('getMediaList',app='live',stream='source').get('data'))

    for name,fn in [('rtp_multiplex', lambda: multiplex(a,b)), ('srt_publish',lambda:srt(a,stack))]:
        try:
            print(json.dumps({name:fn()}),flush=True)
        except Exception as e:
            raise RuntimeError(name) from e
