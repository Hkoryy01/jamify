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

data class Track(val id:String,val title:String,val artist:String,val source:String,val url:String,val art:String="",val live:Boolean=false) {
    fun json()=JSONObject().put("id",id).put("title",title).put("artist",artist).put("source",source).put("url",url).put("art",art).put("live",live)
    companion object { fun fromJson(j:JSONObject)=Track(j.getString("id"),j.getString("title"),j.getString("artist"),j.getString("source"),j.getString("url"),j.optString("art"),j.optBoolean("live")) }
}
object Providers {
    private const val api="https://api.audius.co/v1"
    private fun enc(s:String)=URLEncoder.encode(s,"UTF-8")
    private fun https(s:String)=runCatching { val u=Uri.parse(s); u.scheme=="https" && !u.host.isNullOrBlank() && u.userInfo==null }.getOrDefault(false)
    private fun get(url:String):String { val c=URL(url).openConnection() as HttpURLConnection; c.connectTimeout=12000;c.readTimeout=12000;c.setRequestProperty("User-Agent","EchoFlowMusic/0.1");return try { if(c.responseCode !in 200..299)error("HTTP ${c.responseCode}");c.inputStream.bufferedReader().use{it.readText()} } finally {c.disconnect()} }
    private fun array(a:JSONArray, map:(JSONObject)->Track?):List<Track> = (0 until a.length()).mapNotNull { map(a.getJSONObject(it)) }
    fun youtubeLink(q:String):Track? = runCatching { val u=Uri.parse(q);if(u.scheme !in listOf("https","http") || u.host !in listOf("youtube.com","www.youtube.com","m.youtube.com","music.youtube.com","youtu.be"))return null;val id=if(u.host=="youtu.be")u.pathSegments.firstOrNull() else u.getQueryParameter("v")?:u.pathSegments.takeIf{it.firstOrNull() in listOf("shorts","live","embed")}?.getOrNull(1);val list=u.getQueryParameter("list");when {id!=null&&Regex("[A-Za-z0-9_-]{11}").matches(id)->Track("yt:$id","YouTube video","YouTube","youtube","https://www.youtube.com/watch?v=$id");list!=null&&Regex("[A-Za-z0-9_-]{10,100}").matches(list)->Track("ytlist:$list","YouTube playlist","YouTube","youtube","https://www.youtube.com/playlist?list=$list");else->null} }.getOrNull()
    private fun audius(q:String):List<Track>{val d=JSONObject(get("$api/tracks/${if(q.isBlank())"trending" else "search"}?app_name=EchoFlow&limit=30"+if(q.isBlank())"" else "&query=${enc(q)}"));return array(d.getJSONArray("data")){t->val id=t.optString("id");if(id.isBlank()||!t.optBoolean("is_streamable",true)||!t.optBoolean("is_available",true)||t.optJSONObject("access")?.optBoolean("stream",true)==false||t.optJSONObject("stream_conditions")?.let{!it.isNull("usdc_purchase")||!it.isNull("nft_collection")}==true)null else Track("au:$id",t.optString("title"),t.optJSONObject("user")?.optString("name")?:"Audius artist","audius","$api/tracks/${enc(id)}/stream?app_name=EchoFlow",t.optJSONObject("artwork")?.optString("480x480")?:"")}}
    private fun radio(q:String):List<Track>{val a=JSONArray(get("https://de1.api.radio-browser.info/json/stations/search?hidebroken=true&limit=30&order=votes&reverse=true&name=${enc(q)}"));return array(a){t->val u=t.optString("url_resolved");if(!https(u))null else Track("radio:"+t.optString("stationuuid"),t.optString("name"),t.optString("country","Live radio"),"radio",u,t.optString("favicon"),true)}}
    private fun youtube(q:String,key:String):List<Track>{val d=JSONObject(get("https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&videoEmbeddable=true&videoCategoryId=10&maxResults=20&q=${enc(q)}&key=${enc(key)}"));return array(d.getJSONArray("items")){t->val id=t.optJSONObject("id")?.optString("videoId")?:"";val s=t.optJSONObject("snippet");if(!Regex("[A-Za-z0-9_-]{11}").matches(id)||s==null)null else Track("yt:$id",s.optString("title"),s.optString("channelTitle"),"youtube","https://www.youtube.com/watch?v=$id",s.optJSONObject("thumbnails")?.optJSONObject("medium")?.optString("url")?:"")}}
    suspend fun search(q:String,key:String):Pair<List<Track>,List<String>> = withContext(Dispatchers.IO){ youtubeLink(q)?.let{return@withContext listOf(it) to emptyList()};coroutineScope {val jobs= mutableListOf("Audius" to async {runCatching{audius(q)}},"Radio" to async {runCatching{radio(q)}});if(q.isNotBlank()&&key.isNotBlank())jobs.add("YouTube" to async {runCatching{youtube(q,key)}});val tracks= mutableListOf<Track>();val errors= mutableListOf<String>();for((name,job) in jobs){job.await().onSuccess{tracks.addAll(it)}.onFailure{errors.add("$name unavailable")}};tracks to errors} }
}
