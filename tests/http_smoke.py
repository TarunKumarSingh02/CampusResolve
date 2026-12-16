"""Run from the project root after compiling, using Python 3 (optional)."""
import json, subprocess, tempfile, time, urllib.request, urllib.parse, urllib.error, socket
from pathlib import Path
with socket.socket() as s:
    s.bind(('127.0.0.1',0)); port=s.getsockname()[1]
base=f'http://127.0.0.1:{port}'
with tempfile.TemporaryDirectory() as tmp:
    data=str(Path(tmp)/'tickets.tsv')
    def start():
        p=subprocess.Popen(['java','--add-modules','jdk.httpserver','-cp','out','campus.Main',str(port),data],stdout=subprocess.DEVNULL)
        for _ in range(50):
            try:
                urllib.request.urlopen(base+'/api/stats',timeout=1).close(); return p
            except OSError: time.sleep(.1)
        p.terminate(); p.wait(); raise RuntimeError('Server failed to start')
    def req(path,fields=None,expected=200):
        try:
            r=urllib.request.urlopen(base+path, data=urllib.parse.urlencode(fields).encode() if fields is not None else None,timeout=3)
        except urllib.error.HTTPError as e: r=e
        with r:
            assert r.status==expected,(path,r.status,expected)
            return json.load(r)
    p=start()
    try:
        for path in ['/','/style.css','/app.js']:
            with urllib.request.urlopen(base+path) as r: assert r.status==200 and r.read()
        print('PASS: static web assets served')
        assert req('/api/stats')['total']==0
        fields=dict(student='Demo',category='IT & Network',title='Lab Wi-Fi',description='Network down',severity=4,impact=5)
        t=req('/api/tickets',fields,201); assert t['score']==83 and t['priority']=='CRITICAL'; tid=t['id']
        print('PASS: create and priority calculation over HTTP')
        req('/api/tickets',dict(fields,severity=8),400)
        req('/api/tickets/999',expected=404)
        req(f'/api/tickets/{tid}',dict(status='RESOLVED',note='bad transition'),400)
        print('PASS: API error handling')
        req(f'/api/tickets/{tid}',dict(status='IN_PROGRESS'))
        req(f'/api/tickets/{tid}',dict(status='RESOLVED',note='Router replaced'))
        assert req('/api/stats')['resolved']==1
        assert len(req('/api/tickets'))==1
        print('PASS: resolution workflow and dashboard statistics')
    finally: p.terminate(); p.wait()
    p=start()
    try:
        assert req(f'/api/tickets/{tid}')['status']=='RESOLVED'
        print('PASS: data survives server restart')
    finally: p.terminate(); p.wait()
