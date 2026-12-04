// Search discovery only: no media extraction or arbitrary URL proxy.
const YOUTUBE='https://www.googleapis.com/youtube/v3/search';
const BRAVE='https://api.search.brave.com/res/v1/web/search';
export function videoId(raw){try{const u=new URL(raw);if(u.protocol!=='https:'||u.username||u.password)return null;if(!['www.youtube.com','youtube.com','m.youtube.com','music.youtube.com','youtu.be'].includes(u.hostname))return null;const id=u.hostname==='youtu.be'?u.pathname.split('/')[1]:u.pathname==='/watch'?u.searchParams.get('v'):null;return /^[A-Za-z0-9_-]{11}$/.test(id||'')?id:null}catch{return null}}
export function webVideos(rows){const seen=new Set();return (rows||[]).flatMap(r=>{const id=videoId(r.url);if(!id||seen.has(id))return [];seen.add(id);return [{id:'yt:'+id,video:id,title:String(r.title||'YouTube video').replace(/\s*-\s*YouTube$/i,''),artist:'YouTube · Web search',source:'youtube',discovery:'brave'}]})}
async function official(q,key,category=true){const p=new URLSearchParams({part:'snippet',type:'video',videoEmbeddable:'true',videoSyndicated:'true',regionCode:'IN',maxResults:'25',q,key});if(category)p.set('videoCategoryId','10');const r=await fetch(YOUTUBE+'?'+p,{signal:AbortSignal.timeout(10000)});if(!r.ok)throw Error('YouTube search unavailable');const d=await r.json();return (d.items||[]).flatMap(t=>{const id=t.id?.videoId;if(!/^[A-Za-z0-9_-]{11}$/.test(id||''))return [];return [{id:'yt:'+id,video:id,title:t.snippet?.title||'YouTube video',artist:t.snippet?.channelTitle||'YouTube',art:t.snippet?.thumbnails?.medium?.url||'',source:'youtube',discovery:'youtube'}]})}
async function brave(q,key){const p=new URLSearchParams({q:q+' song site:youtube.com/watch',count:'20',country:'IN',search_lang:'en',safesearch:'moderate',text_decorations:'false',result_filter:'web'});const r=await fetch(BRAVE+'?'+p,{headers:{Accept:'application/json','X-Subscription-Token':key},signal:AbortSignal.timeout(10000)});if(!r.ok)throw Error('Brave Search unavailable');return webVideos((await r.json()).web?.results)}
export default {async fetch(request,env){
 const origin=request.headers.get('Origin');const allowed=env.ALLOWED_ORIGIN||'https://hkoryy01.github.io';
 const h={'Content-Type':'application/json; charset=utf-8','Cache-Control':'no-store','Vary':'Origin','Access-Control-Allow-Methods':'GET, OPTIONS','Access-Control-Allow-Headers':'Authorization'};
 if(origin===allowed)h['Access-Control-Allow-Origin']=allowed;
 const out=(d,status=200)=>new Response(JSON.stringify(d),{status,headers:h});
 if(origin&&origin!==allowed)return out({error:'Origin not allowed'},403);
 if(request.method==='OPTIONS')return new Response(null,{status:204,headers:h});
 const u=new URL(request.url);
 if(!['/search','/metadata'].includes(u.pathname)||request.method!=='GET')return out({error:'Not found'},404);
 if(!env.SEARCH_ACCESS_TOKEN)return out({error:'Search service not configured'},503);
 if(request.headers.get('Authorization')!=='Bearer '+env.SEARCH_ACCESS_TOKEN)return out({error:'Invalid access token'},401);
 if(u.pathname==='/metadata'){const id=u.searchParams.get('id')||'';if(!/^[A-Za-z0-9_-]{11}$/.test(id))return out({error:'Invalid video ID'},400);try{const p=new URLSearchParams({url:'https://www.youtube.com/watch?v='+id,format:'json'});const r=await fetch('https://www.youtube.com/oembed?'+p,{signal:AbortSignal.timeout(10000),redirect:'error'});if(!r.ok)return out({error:'Metadata unavailable'},502);const data=await r.json();return out({type:data.type,title:data.title,author_name:data.author_name,thumbnail_url:data.thumbnail_url})}catch{return out({error:'Metadata unavailable'},502)}}
 const q=(u.searchParams.get('q')||'').trim();if(q.length<2||q.length>120||/https?:\/\//i.test(q))return out({error:'Invalid query'},400);
 if(!env.YOUTUBE_API_KEY&&!env.BRAVE_API_KEY)return out({error:'No provider configured'},503);
 let tracks=[],errors=[];
 if(env.YOUTUBE_API_KEY){try{tracks=await official(q,env.YOUTUBE_API_KEY);if(!tracks.length)tracks=await official(q+' official song',env.YOUTUBE_API_KEY,false)}catch{errors.push('YouTube search unavailable')}}
 if(env.BRAVE_API_KEY){try{const more=await brave(q,env.BRAVE_API_KEY);tracks=[...new Map([...tracks,...more.filter(x=>!tracks.some(t=>t.id===x.id))].map(x=>[x.id,x])).values()]}catch{errors.push('Brave Search unavailable')}}
 if(!tracks.length&&errors.length)return out({tracks,errors},502);
 return out({tracks,errors});
}};
