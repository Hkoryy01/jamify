// OpenSubsonic client. Credentials are deliberately memory-only.
export function serverBase(raw){const u=new URL(raw.trim());if(u.protocol!=='https:'||u.username||u.password||u.search||u.hash)throw Error('Use your own HTTPS server URL, without credentials or query parameters.');return u.href.replace(/\/+$/,'')}
const endpoints=new Set(['ping','search3','getAlbumList2','getAlbum','getPlaylists','getPlaylist','getStarred2','star','unstar','stream','getCoverArt']);
export function apiURL(base,endpoint){if(!endpoints.has(endpoint))throw Error('Unsupported endpoint');return new URL(serverBase(base)+'/rest/'+endpoint)}
export class PrivateMusic {
 constructor(base,key,fetcher=fetch){this.base=serverBase(base);if(!/^nds_[A-Za-z0-9]{22}$/.test(key))throw Error('Enter a Navidrome player API key.');this.key=key;this.fetcher=fetcher}
 params(extra={}){const p=new URLSearchParams({v:'1.16.1',c:'EchoFlow',f:'json',apiKey:this.key});for(const [k,v] of Object.entries(extra)){if(['v','c','f','apiKey','u','p','t','s'].includes(k))throw Error('Reserved parameter');p.set(k,String(v))}return p}
 async call(endpoint,extra={}){const r=await this.fetcher(apiURL(this.base,endpoint),{method:'POST',body:this.params(extra),cache:'no-store',credentials:'omit',redirect:'error',referrerPolicy:'no-referrer',signal:AbortSignal.timeout(15000)});if(!r.ok)throw Error('Server HTTP '+r.status);const d=(await r.json())['subsonic-response'];if(d?.status!=='ok')throw Error('Server rejected request ('+(Number(d?.error?.code)||0)+')');return d}
 async ping(){const d=await this.call('ping');if(d.type&&d.type!=='navidrome')throw Error('This server did not identify as Navidrome.');return d}
 async search(query){const d=await this.call('search3',{query:query.trim(),songCount:50,albumCount:0,artistCount:0});return songs(d.searchResult3?.song)}
 async albums(){const d=await this.call('getAlbumList2',{type:'recent',size:30});return (d.albumList2?.album||[]).filter(x=>x.id&&x.name)}
 async album(id){return songs((await this.call('getAlbum',{id})).album?.song)}
 async playlists(){return (await this.call('getPlaylists')).playlists?.playlist||[]}
 async playlist(id){return songs((await this.call('getPlaylist',{id})).playlist?.entry)}
 async favorites(){return songs((await this.call('getStarred2')).starred2?.song)}
 async star(id,on){await this.call(on?'star':'unstar',{id})}
 media(endpoint,id,extra={}){if(!['stream','getCoverArt'].includes(endpoint)||!id)throw Error('Invalid media request');const u=apiURL(this.base,endpoint);u.search=this.params({id,...extra}).toString();return u.href}
}
export function songs(rows){return (Array.isArray(rows)?rows:[]).filter(t=>t.id&&t.title&&t.isDir!==true&&t.isVideo!==true).map(t=>({id:String(t.id),title:String(t.title),artist:String(t.artist||'Unknown artist'),album:String(t.album||''),duration:Number(t.duration)||0,coverArt:String(t.coverArt||''),starred:Boolean(t.starred)}))}
