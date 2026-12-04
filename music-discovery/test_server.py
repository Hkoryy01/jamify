import unittest, threading, urllib.request, urllib.error, json
from http.server import ThreadingHTTPServer
from server import normalize_rows,Discovery,RateLimited,handler_factory
class Tests(unittest.TestCase):
    def test_metadata_only(self):
        row={"videoId":"abcdefghijk","resultType":"song","title":"Song","artists":[{"name":"Artist"}],"album":{"name":"Album"},"duration_seconds":120,"streamingData":{"url":"secret"}}
        rows=normalize_rows([row,row,{**row,"videoId":"bad"},{**row,"videoId":"12345678901","isAvailable":False},{**row,"videoId":"abcdefghij2","resultType":"video"}])
        self.assertEqual(len(rows),1);self.assertEqual(rows[0]["artist"],"Artist")
        self.assertEqual(rows[0]["duration"],120);self.assertNotIn("streamingData",rows[0])
    def test_cache_and_limit(self):
        calls=[]
        d=Discovery(lambda q:calls.append(q) or [],clock=lambda:100)
        d.query("Song");d.query("song")
        self.assertEqual(calls,["Song"])
        with self.assertRaises(RateLimited): d.query("Other")
    def test_http_auth_and_contract(self):
        token="x"*32
        d=Discovery(lambda q:[{"videoId":"abcdefghijk","resultType":"song","title":q}])
        s=ThreadingHTTPServer(("127.0.0.1",0),handler_factory(d,token,"https://hkoryy01.github.io"))
        t=threading.Thread(target=s.serve_forever,daemon=True);t.start()
        base="http://127.0.0.1:"+str(s.server_port)
        try:
            with self.assertRaises(urllib.error.HTTPError) as e: urllib.request.urlopen(base+"/search?q=Song")
            self.assertEqual(e.exception.code,401)
            req=urllib.request.Request(base+"/search?q=Song",headers={"Authorization":"Bearer "+token,"Origin":"https://hkoryy01.github.io"})
            with urllib.request.urlopen(req) as r:
                self.assertEqual(r.headers["Access-Control-Allow-Origin"],"https://hkoryy01.github.io")
                self.assertEqual(json.load(r)["tracks"][0]["title"],"Song")
        finally: s.shutdown();s.server_close();t.join()
if __name__=="__main__":unittest.main()
