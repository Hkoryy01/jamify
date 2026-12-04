package com.echoflow.music

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class Track(val id:String,val title:String,val artist:String,val source:String,val url:String,val art:String="",val live:Boolean=false,val original:String="",val license:String="",val attribution:String="") {
    fun json()=JSONObject().put("id",id).put("title",title).put("artist",artist).put("source",source).put("url",url).put("art",art).put("live",live).put("original",original).put("license",license).put("attribution",attribution)
    companion object { fun fromJson(j:JSONObject)=Track(j.getString("id"),j.getString("title"),j.getString("artist"),j.getString("source"),j.getString("url"),j.optString("art"),j.optBoolean("live"),j.optString("original"),j.optString("license"),j.optString("attribution")) }
}
object Providers {
    private const val api="https://api.audius.co/v1"
    private fun enc(s:String)=URLEncoder.encode(s,"UTF-8")
    private fun https(s:String)=runCatching { val u=Uri.parse(s); u.scheme=="https" && !u.host.isNullOrBlank() && u.userInfo==null }.getOrDefault(false)
    private fun get(url:String,token:String=""):String { val c=URL(url).openConnection() as HttpURLConnection; c.connectTimeout=12000;c.readTimeout=12000;c.setRequestProperty("User-Agent","EchoFlowMusic/0.1");if(token.isNotBlank()){c.instanceFollowRedirects=false;c.setRequestProperty("Authorization","Bearer $token")};return try { if(c.responseCode !in 200..299)error("HTTP ${c.responseCode}");c.inputStream.bufferedReader().use{it.readText()} } finally {c.disconnect()} }
    private fun array(a:JSONArray, map:(JSONObject)->Track?):List<Track> = (0 until a.length()).mapNotNull { map(a.getJSONObject(it)) }
    fun youtubeLink(q:String):Track? = runCatching { val u=Uri.parse(q);if(u.scheme !in listOf("https","http") || u.host !in listOf("youtube.com","www.youtube.com","m.youtube.com","music.youtube.com","youtu.be"))return null;val id=if(u.host=="youtu.be")u.pathSegments.firstOrNull() else u.getQueryParameter("v")?:u.pathSegments.takeIf{it.firstOrNull() in listOf("shorts","live","embed")}?.getOrNull(1);val list=u.getQueryParameter("list");when {id!=null&&Regex("[A-Za-z0-9_-]{11}").matches(id)->Track("yt:$id","YouTube video","YouTube","youtube","https://www.youtube.com/watch?v=$id");list!=null&&Regex("[A-Za-z0-9_-]{10,100}").matches(list)->Track("ytlist:$list","YouTube playlist","YouTube","youtube","https://www.youtube.com/playlist?list=$list");else->null} }.getOrNull()
    private fun audius(q:String):List<Track>{val d=JSONObject(get("$api/tracks/${if(q.isBlank())"trending" else "search"}?app_name=EchoFlow&limit=30"+if(q.isBlank())"" else "&query=${enc(q)}"));return array(d.getJSONArray("data")){t->val id=t.optString("id");if(id.isBlank()||!t.optBoolean("is_streamable",true)||!t.optBoolean("is_available",true)||t.optJSONObject("access")?.optBoolean("stream",true)==false||t.optJSONObject("stream_conditions")?.let{!it.isNull("usdc_purchase")||!it.isNull("nft_collection")}==true)null else Track("au:$id",t.optString("title"),t.optJSONObject("user")?.optString("name")?:"Audius artist","audius","$api/tracks/${enc(id)}/stream?app_name=EchoFlow",t.optJSONObject("artwork")?.optString("480x480")?:"")}}
    private fun radio(q:String):List<Track>{val a=JSONArray(get("https://de1.api.radio-browser.info/json/stations/search?hidebroken=true&limit=30&order=votes&reverse=true&name=${enc(q)}"));return array(a){t->val u=t.optString("url_resolved");if(!https(u))null else Track("radio:"+t.optString("stationuuid"),t.optString("name"),t.optString("country","Live radio"),"radio",u,t.optString("favicon"),true)}}
    private fun youtubeMetadata(t:Track):Track {
        if(!t.id.startsWith("yt:"))return t
        return runCatching{
            val d=JSONObject(get("https://www.youtube.com/oembed?format=json&url="+enc(t.url)))
            if(d.optString("type")!="video"||d.optString("title").isBlank())t else {
                val art=d.optString("thumbnail_url");val host=Uri.parse(art).host
                t.copy(title=d.optString("title"),artist=d.optString("author_name","YouTube"),art=if(https(art)&&host in listOf("i.ytimg.com","img.youtube.com"))art else "")
            }
        }.getOrDefault(t)
    }
    private fun youtube(q:String,key:String,category:Boolean=true):List<Track>{val d=JSONObject(get("https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&videoEmbeddable=true&videoSyndicated=true&regionCode=IN&maxResults=25&q=${enc(q)}&key=${enc(key)}${if(category)"&videoCategoryId=10" else ""}"));return array(d.getJSONArray("items")){t->val id=t.optJSONObject("id")?.optString("videoId")?:"";val s=t.optJSONObject("snippet");if(!Regex("[A-Za-z0-9_-]{11}").matches(id)||s==null)null else Track("yt:$id",s.optString("title"),s.optString("channelTitle"),"youtube","https://www.youtube.com/watch?v=$id",s.optJSONObject("thumbnails")?.optJSONObject("medium")?.optString("url")?:"")}}
    suspend fun search(q:String,key:String,worker:String="",token:String=""):Pair<List<Track>,List<String>> = withContext(Dispatchers.IO){ youtubeLink(q)?.let{return@withContext listOf(youtubeMetadata(it)) to emptyList()};universalLink(q)?.let{return@withContext listOf(it) to emptyList()};if(q.startsWith("http",true))return@withContext emptyList<Track>() to listOf("Unsupported link. Use YouTube, Spotify, SoundCloud or authorized HTTPS audio.");coroutineScope {val jobs= mutableListOf("Audius" to async {runCatching{audius(q)}},"Radio" to async {runCatching{radio(q)}});if(q.isNotBlank()&&!Regex("\\b(radio|fm|station)\\b",RegexOption.IGNORE_CASE).containsMatchIn(q))jobs.add("Song catalog" to async {runCatching{catalog(q)}});if(q.isNotBlank()&&!Regex("\\b(radio|fm|station)\\b",RegexOption.IGNORE_CASE).containsMatchIn(q))jobs.add("Open music" to async {runCatching{openMusic(q)}});if(q.isNotBlank()&&key.isNotBlank())jobs.add("YouTube" to async {runCatching{youtube(q,key).ifEmpty{youtube(q+" official song",key,false)}}});val tracks= mutableListOf<Track>();val errors= mutableListOf<String>();for((name,job) in jobs){job.await().onSuccess{tracks.addAll(it)}.onFailure{errors.add("$name unavailable")}};if(q.isNotBlank()&&worker.isNotBlank()&&token.isNotBlank()){runCatching{webSearch(q,worker,token)}.onSuccess{tracks.addAll(0,it)}.onFailure{errors.add("Web search unavailable — check URL and token")}};rank(tracks.filter{q.isBlank()||it.source!="radio"||Regex("\\b(radio|fm|station)\\b",RegexOption.IGNORE_CASE).containsMatchIn(q)},q) to errors} }

    private val openLock=kotlinx.coroutines.sync.Mutex()
    private var lastOpen=0L
    private val openCache=linkedMapOf<String,Pair<Long,List<Track>>>()
    private fun openLicense(raw:String):String {
        val u=Uri.parse(raw.replaceFirst(Regex("^http:"),"https:"))
        return if(u.scheme=="https"&&u.host=="creativecommons.org"&&u.userInfo==null&&Regex("/(?:licenses/(?:by|by-sa)/[1-4]\\.[05]/?|publicdomain/(?:zero|mark)/1\\.0/?)").matches(u.path.orEmpty()))"https://creativecommons.org"+u.path else ""
    }
    private suspend fun openMusic(q:String):List<Track>{
        openLock.lock()
        try {
            val key=norm(q);val now=System.currentTimeMillis()
            openCache[key]?.takeIf{now-it.first<300000}?.let{return it.second}
            val wait=(3500-(now-lastOpen)).coerceAtLeast(0L);if(wait>0)kotlinx.coroutines.delay(wait)
            lastOpen=System.currentTimeMillis()
            val data=JSONObject(get("https://api.openverse.org/v1/audio/?q="+enc(q.take(100))+"&category=music&license=by%2Cby-sa%2Ccc0%2Cpdm&page_size=15&mature=false"))
            val rows=array(data.getJSONArray("results")){t->
                val id=t.optString("id");val title=t.optString("title");val stream=t.optString("url");val source=t.optString("foreign_landing_url");val license=openLicense(t.optString("license_url"))
                if(id.isBlank()||title.isBlank()||!https(stream)||!https(source)||license.isBlank()||t.optString("category")!="music"||t.optBoolean("mature"))null
                else Track("ov:$id",title,t.optString("creator","See source credits"),"openverse",stream,original=source,license=license,attribution=t.optString("attribution"))
            }
            if(openCache.size>=30)openCache.remove(openCache.keys.first())
            openCache[key]=System.currentTimeMillis() to rows
            return rows
        }finally{openLock.unlock()}
    }
    private fun webSearch(q:String,base:String,token:String):List<Track>{
        val u=Uri.parse(base);require(u.scheme=="https"&&!u.host.isNullOrBlank()&&u.userInfo==null)
        val url=u.buildUpon().clearQuery().fragment(null).appendPath("search").appendQueryParameter("q",q).build().toString()
        val d=JSONObject(get(url,token)).getJSONArray("tracks")
        return array(d){t->val id=t.optString("video");if(!Regex("[A-Za-z0-9_-]{11}").matches(id)||t.optString("source")!="youtube")null else Track("yt:$id",t.optString("title","YouTube video"),t.optString("artist","YouTube"),"youtube","https://www.youtube.com/watch?v=$id",t.optString("art"))}
    }
    fun universalLink(raw:String):Track?=runCatching{
        val u=Uri.parse(raw);if(u.scheme!="https"||u.host.isNullOrBlank()||u.userInfo!=null)return null
        val parts=u.pathSegments
        if(u.host=="open.spotify.com"){val seg=if(parts.firstOrNull()?.startsWith("intl-")==true)parts.drop(1)else parts;val kind=seg.getOrNull(0);val id=seg.getOrNull(1);if(kind in listOf("track","album","playlist","episode","show","artist")&&id!=null&&Regex("[A-Za-z0-9]{22}").matches(id))return Track("sp:$kind:$id","Spotify $kind","Spotify · provider controls","spotify","https://open.spotify.com/$kind/$id")}
        if(u.host in listOf("soundcloud.com","www.soundcloud.com")&&parts.size in 2..3&&parts.all{Regex("[A-Za-z0-9_-]+").matches(it)})return Track("sc:"+parts.joinToString("/"),parts.last().replace('-',' '),parts.first(),"soundcloud","https://soundcloud.com/"+parts.joinToString("/"))
        val name=parts.lastOrNull().orEmpty();if(Regex("(?i).*\\.(mp3|m4a|aac|ogg|oga|opus|flac|wav|m3u8)").matches(name))return Track("direct:$raw",name,u.host.orEmpty(),"direct",raw)
        null
    }.getOrNull()
    fun embedded(t:Track)=t.source in listOf("youtube","spotify","soundcloud")
    fun embedUrl(t:Track):String?=when(t.source){
        "spotify"->t.url.replace("https://open.spotify.com/","https://open.spotify.com/embed/")
        "soundcloud"->"https://w.soundcloud.com/player/?url="+enc(t.url)+"&auto_play=false"
        else->null
    }
    data class Suggestion(val label:String,val query:String)
    private val suggestionCache=object:LinkedHashMap<String,Pair<Long,List<Track>>>(50,.75f,true){override fun removeEldestEntry(eldest:MutableMap.MutableEntry<String,Pair<Long,List<Track>>>?)=size>50}
    private val suggestionLock=kotlinx.coroutines.sync.Mutex()
    private var lastCatalog=0L
    private fun norm(s:String)=java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFKD).lowercase(java.util.Locale.ROOT).replace(Regex("[\\u0300-\\u036f]"),"").replace(Regex("[^\\p{L}\\p{N}\\p{M}]+")," ").trim()
    private fun distance(a:String,b:String):Int{var row=IntArray(b.length+1){it};for(i in 1..a.length){val next=IntArray(b.length+1);next[0]=i;for(j in 1..b.length)next[j]=minOf(next[j-1]+1,row[j]+1,row[j-1]+if(a[i-1]==b[j-1])0 else 1);row=next};return row[b.length]}
    fun rank(tracks:List<Track>,q:String):List<Track>{val query=norm(q);if(query.isBlank())return tracks;val words=query.split(" ");return tracks.distinctBy{it.id}.sortedByDescending{t->val title=norm(t.title);val artist=norm(t.artist);val all="$title $artist";val tokens=all.split(" ");var score=when{title==query->100;artist==query->75;title.startsWith(query)->60;all.contains(query)->45;else->0};for(w in words){score+=when{tokens.contains(w)->12;all.contains(w)->7;w.length>=4&&tokens.any{kotlin.math.abs(it.length-w.length)<=1&&distance(it,w)<=1}->4;else->0}};if(t.source=="radio"&&!Regex("\\b(radio|fm|station)\\b").containsMatchIn(query))score-=40;if(t.source=="catalog")score+=30;if(t.source=="audius")score+=2;val versions=Regex("\\b(remix|mashup|cover|instrumental|karaoke|live|slowed|reverb|ringtone|unplugged|8d)\\b");if(versions.containsMatchIn(title)&&!versions.containsMatchIn(query))score-=30;score}}
    private suspend fun catalog(q:String):List<Track> = withContext(Dispatchers.IO) {
        val clean=q.trim();if(clean.length !in 2..100||clean.startsWith("http",true))return@withContext emptyList()
        suggestionLock.lock()
        try { val k=norm(clean);val now=System.currentTimeMillis();suggestionCache[k]?.takeIf{now-it.first<300000}?.let{return@withContext it.second};val wait=(3000-(now-lastCatalog)).coerceAtLeast(0L);if(wait>0)kotlinx.coroutines.delay(wait);lastCatalog=System.currentTimeMillis()
            val d=JSONObject(get("https://itunes.apple.com/search?country=IN&media=music&entity=song&limit=12&term=${enc(clean)}")).getJSONArray("results")
            val rows=(0 until d.length()).mapNotNull{i->val t=d.getJSONObject(i);val name=t.optString("trackName");val artist=t.optString("artistName");val id=t.optString("trackId");val link=t.optString("trackViewUrl");val u=Uri.parse(link);if(name.isBlank()||artist.isBlank()||id.isBlank()||!https(link)||u.host !in listOf("music.apple.com","itunes.apple.com"))null else Track("apple:$id",name,artist,"catalog",link)}.distinctBy{it.id}
            suggestionCache[k]=now to rows;rows
        } finally { suggestionLock.unlock() }
    }
    suspend fun suggestions(q:String):List<Suggestion> = catalog(q).map{Suggestion(it.title+" — "+it.artist,it.title+" "+it.artist)}.distinctBy{norm(it.label)}.take(7)
    fun googleMusicUrl(q:String)=Uri.parse("https://www.google.com/search").buildUpon().appendQueryParameter("q",q.trim()+" official song").appendQueryParameter("tbm","vid").appendQueryParameter("hl","en").appendQueryParameter("gl","in").build()

}
