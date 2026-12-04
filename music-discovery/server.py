"""Private, optional song metadata service; no media extraction or account cookies."""
import os, json, re, time, hmac, threading
from collections import OrderedDict
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlsplit, parse_qs

VIDEO = re.compile(r"^[A-Za-z0-9_-]{11}$")
def normalize_rows(rows):
    result, seen = [], set()
    for row in rows:
        vid = row.get("videoId")
        if (not isinstance(vid, str) or not VIDEO.fullmatch(vid) or vid in seen
            or row.get("resultType") != "song" or row.get("isAvailable") is False
            or not isinstance(row.get("title"), str) or not row["title"].strip()):
            continue
        seen.add(vid)
        artists = ", ".join(a["name"] for a in (row.get("artists") or [])
                            if isinstance(a, dict) and isinstance(a.get("name"), str))
        album = row.get("album") or {}
        duration = row.get("duration_seconds") or 0
        result.append({"id":"yt:"+vid,"video":vid,"source":"youtube","discovery":"ytmusicapi",
                       "title":row["title"][:300],"artist":(artists or "YouTube Music")[:300],
                       "album":str(album.get("name") or "")[:300] if isinstance(album,dict) else "",
                       "duration":duration if isinstance(duration,int) and 0<=duration<=86400 else 0,
                       "original":"https://music.youtube.com/watch?v="+vid,
                       "method":"embed","availability":"Official player availability unverified"})
    return result[:20]

class RateLimited(Exception): pass
class Discovery:
    def __init__(self, search, clock=time.monotonic):
        self.search, self.clock = search, clock
        self.lock, self.last, self.cache = threading.Lock(), -1e9, OrderedDict()
    def query(self, q):
        if not self.lock.acquire(blocking=False): raise RateLimited()
        try:
            now = self.clock()
            key = q.casefold()
            hit = self.cache.get(key)
            if hit and now-hit[0]<300: return hit[1]
            if now-self.last<3: raise RateLimited()
            self.last = now
            rows = normalize_rows(self.search(q))
            self.cache[key] = (now,rows)
            self.cache.move_to_end(key)
            while len(self.cache)>50: self.cache.popitem(last=False)
            return rows
        finally: self.lock.release()

def handler_factory(discovery, token, origin):
    class Handler(BaseHTTPRequestHandler):
        def log_message(self,*args): pass
        def output(self,code,data=None):
            self.send_response(code)
            self.send_header("Cache-Control","no-store")
            self.send_header("Content-Type","application/json; charset=utf-8")
            self.send_header("Vary","Origin")
            if self.headers.get("Origin")==origin:
                self.send_header("Access-Control-Allow-Origin",origin)
            self.send_header("Access-Control-Allow-Headers","Authorization")
            self.send_header("Access-Control-Allow-Methods","GET, OPTIONS")
            self.end_headers()
            if data is not None: self.wfile.write(json.dumps(data,ensure_ascii=False).encode())
        def do_OPTIONS(self):
            self.output(204 if self.headers.get("Origin")==origin else 403)
        def do_GET(self):
            if self.headers.get("Origin") not in (None,origin): return self.output(403,{"error":"Origin denied"})
            if not hmac.compare_digest(self.headers.get("Authorization","").encode(),("Bearer "+token).encode()):
                return self.output(401,{"error":"Unauthorized"})
            u=urlsplit(self.path)
            if u.path!="/search": return self.output(404,{"error":"Not found"})
            q=parse_qs(u.query).get("q",[""])[0].strip()
            if not 2<=len(q)<=120 or "://" in q: return self.output(400,{"error":"Invalid query"})
            try: self.output(200,{"tracks":discovery.query(q),"errors":[]})
            except RateLimited: self.output(429,{"error":"Retry later"})
            except Exception: self.output(502,{"error":"Music metadata provider unavailable"})
    return Handler

if __name__=="__main__":
    if os.getenv("ALLOW_UNOFFICIAL_METADATA")!="yes":
        raise SystemExit("Enable only where use of the unofficial metadata service is permitted.")
    token=os.environ.get("MUSIC_DISCOVERY_TOKEN","")
    if len(token)<32: raise SystemExit("Set a private random token (at least 32 characters).")
    from ytmusicapi import YTMusic
    client=YTMusic(language="en",location="IN")
    discovery=Discovery(lambda q:client.search(q,filter="songs",limit=20))
    ThreadingHTTPServer(("127.0.0.1",8765),handler_factory(discovery,token,
        os.getenv("ALLOWED_ORIGIN","https://hkoryy01.github.io"))).serve_forever()
