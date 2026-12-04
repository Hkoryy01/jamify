package com.echoflow.music

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.PlaybackException
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray

class MainActivity: ComponentActivity() {
    private var controller by mutableStateOf<MediaController?>(null)
    private var sharedQuery by mutableStateOf("")
    private fun acceptShare(i:Intent?){if(i?.action==Intent.ACTION_SEND){val text=i.getStringExtra(Intent.EXTRA_TEXT).orEmpty();val url=Regex("https?://[^\\s]+").findAll(text).map{it.value.trimEnd(')',',','.')}.firstOrNull{Providers.youtubeLink(it)!=null||Providers.universalLink(it)!=null};if(url!=null)sharedQuery=url}}
    override fun onNewIntent(intent:Intent){super.onNewIntent(intent);setIntent(intent);acceptShare(intent)}
    private var future:ListenableFuture<MediaController>?=null
    private val prefs by lazy { getSharedPreferences("echo",MODE_PRIVATE) }
    private fun load(key:String)=runCatching{val a=JSONArray(prefs.getString(key,"[]"));(0 until a.length()).map{Track.fromJson(a.getJSONObject(it))}}.getOrDefault(emptyList())
    private fun persist(key:String,tracks:List<Track>){prefs.edit().putString(key,JSONArray(tracks.map{it.json()}).toString()).apply()}
    override fun onStart(){super.onStart();val f=MediaController.Builder(this,SessionToken(this,ComponentName(this,PlaybackService::class.java))).buildAsync();future=f;f.addListener({if(future===f)controller=runCatching{f.get()}.getOrNull()},ContextCompat.getMainExecutor(this))}
    override fun onStop(){future?.let{MediaController.releaseFuture(it)};future=null;controller=null;super.onStop()}
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);acceptShare(intent);setContent{MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFFF5266),onPrimary=Color(0xFF201017),background=Color(0xFF101014),surface=Color(0xFF1A1A20))){Screen()}}}
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable private fun Screen(){
        val scope=rememberCoroutineScope();var query by remember{mutableStateOf("")};var key by remember{mutableStateOf("")};var worker by remember{mutableStateOf("")};var token by remember{mutableStateOf("")};var view by remember{mutableStateOf("Home")};var status by remember{mutableStateOf("Finding music…")};var results by remember{mutableStateOf(emptyList<Track>())};var saved by remember{mutableStateOf(load("saved"))};var history by remember{mutableStateOf(load("history"))};var generation by remember{mutableIntStateOf(0)};var title by remember{mutableStateOf("")};var playing by remember{mutableStateOf(false)};var progress by remember{mutableFloatStateOf(0f)};var duration by remember{mutableLongStateOf(0L)};var sleep by remember{mutableIntStateOf(0)};val c=controller
        var suggestions by remember{mutableStateOf(emptyList<Providers.Suggestion>())};var submitted by remember{mutableStateOf("")};var showSuggestions by remember{mutableStateOf(false)}
        LaunchedEffect(query,showSuggestions){suggestions=emptyList();if(showSuggestions&&query.trim().length>=2){val input=query.trim();val local=(saved+history+results).filter{(it.title+" "+it.artist).contains(input,true)}.map{Providers.Suggestion(it.title+" — "+it.artist,it.title+" "+it.artist)}.distinctBy{it.label}.take(7);suggestions=local;delay(950);try{val rows=Providers.suggestions(input);if(query.trim()==input&&showSuggestions)suggestions=(rows+local).distinctBy{it.label}.take(7)}catch(e:kotlinx.coroutines.CancellationException){throw e}catch(_:Exception){}}}
        fun refresh(q:String){showSuggestions=false;submitted=q;val n=++generation;view="Home";status="Finding music…";scope.launch{val (tracks,errors)=Providers.search(q,key,worker,token);if(n==generation){results=tracks;status=(listOf(if(tracks.isEmpty())"No results. Try a different query." else "${tracks.size} results")+errors).joinToString(" · ")}}}
        fun favorite(t:Track){saved=if(saved.any{it.id==t.id})saved.filter{it.id!=t.id}else listOf(t)+saved;persist("saved",saved)}
        fun item(t:Track)=MediaItem.Builder().setMediaId(t.id).setUri(t.url).setMediaMetadata(MediaMetadata.Builder().setTitle(t.title).setArtist(t.artist).apply{if(t.art.startsWith("https://"))setArtworkUri(Uri.parse(t.art))}.build()).build()
        fun play(t:Track,list:List<Track>){if(t.source=="catalog"){status="Song identified — choose an official source";return};if(t.source!="direct"){history=(listOf(t)+history.filter{it.id!=t.id}).take(100);persist("history",history)};if(Providers.embedded(t)){c?.pause();runCatching{startActivity(Intent(this@MainActivity,VideoActivity::class.java).putExtra("video_url",t.url).putExtra("video_title",t.title))}.onFailure{status="Unable to open the in-app video player"};return};if(c==null){status="Connecting to playback service. Try again.";return};val queue=listOf(t)+list.filter{it.id!=t.id&&!Providers.embedded(it)&&it.source!="direct"&&it.source!="catalog"};c.setMediaItems(queue.map(::item));c.prepare();c.play()}
        LaunchedEffect(Unit){if(sharedQuery.isBlank())refresh("")}
        LaunchedEffect(sharedQuery){if(sharedQuery.isNotBlank()){query=sharedQuery;refresh(sharedQuery);sharedQuery=""}}
        DisposableEffect(c){val listener=object:Player.Listener{override fun onIsPlayingChanged(isPlaying:Boolean){playing=isPlaying};override fun onMediaMetadataChanged(mediaMetadata:MediaMetadata){title=mediaMetadata.title?.toString().orEmpty()};override fun onPlayerError(error:PlaybackException){status="Stream unavailable: ${error.errorCodeName}"}};c?.addListener(listener);playing=c?.isPlaying==true;title=c?.mediaMetadata?.title?.toString().orEmpty();onDispose{c?.removeListener(listener)}}
        LaunchedEffect(c){while(true){duration=(c?.duration?:0L).coerceAtLeast(0L);progress=if(duration>0)(c?.currentPosition?:0L).toFloat()/duration else 0f;delay(500)}}
        LaunchedEffect(sleep){if(sleep>0){delay(sleep*60000L);controller?.pause();sleep=0;status="Sleep timer ended"}}
        Scaffold(bottomBar={
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(12.dp)){
                if(title.isNotBlank()){
                    Text(title,style=MaterialTheme.typography.titleMedium)
                    Slider(value=progress.coerceIn(0f,1f),onValueChange={if(duration>0)c?.seekTo((it*duration).toLong())},enabled=duration>0)
                    Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){
                        TextButton(onClick={c?.seekToPreviousMediaItem()}){Text("Prev")}
                        Button(onClick={if(playing)c?.pause()else c?.play()}){Text(if(playing)"Pause" else "Play")}
                        TextButton(onClick={c?.seekToNextMediaItem()}){Text("Next")}
                    }
                    Row {
                        TextButton(onClick={c?.let{it.shuffleModeEnabled=!it.shuffleModeEnabled;status=if(it.shuffleModeEnabled)"Shuffle on" else "Shuffle off"}}){Text("Shuffle")}
                        TextButton(onClick={c?.let{it.repeatMode=if(it.repeatMode==Player.REPEAT_MODE_ONE)Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ONE;status=if(it.repeatMode==Player.REPEAT_MODE_ONE)"Repeat on" else "Repeat off"}}){Text("Repeat")}
                    }
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){listOf("Home","Search","Library","Settings").forEach{v->TextButton(onClick={if(v=="Home"){query="";refresh("")}else view=v}){Text(v,color=if(view==v)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)}}}
            }
        }){padding->
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)){
                Text("EchoFlow Music",style=MaterialTheme.typography.headlineMedium,color=MaterialTheme.colorScheme.primary)
                Text("Your music, your way.",color=MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(14.dp))
                if(view=="Settings"){
                    OutlinedTextField(key,{key=it},label={Text("Optional YouTube API key")},singleLine=true,visualTransformation=androidx.compose.ui.text.input.PasswordVisualTransformation())
                    OutlinedTextField(worker,{worker=it},label={Text("Private web search HTTPS URL")},singleLine=true)
                    OutlinedTextField(token,{token=it},label={Text("Search access token")},singleLine=true,visualTransformation=androidx.compose.ui.text.input.PasswordVisualTransformation())
                    Text("Web discovery by Brave Search when configured. A private search service is required.")
                    Text("Key lives in this session. YouTube videos play in the visible in-app player. Audio background playback uses Media3.")
                    Row{listOf(0,15,30,60).forEach{m->TextButton(onClick={sleep=m}){Text(if(m==0)"Off" else "$m min")}}}
                    Text("Sleep timer: ${if(sleep==0)"Off" else "$sleep min"} (while screen activity is retained)")
                    Button(onClick={saved=emptyList();history=emptyList();persist("saved",saved);persist("history",history)}){Text("Clear library")}
                }else{
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        OutlinedTextField(query,{query=it;showSuggestions=true},modifier=Modifier.weight(1f),label={Text("Song, artist or music URL")},singleLine=true)
                        Button(onClick={refresh(query.trim())}){Text("Search")}
                    }
                    if(showSuggestions&&suggestions.isNotEmpty()){
                        Text("Music suggestions",style=MaterialTheme.typography.labelMedium)
                        LazyColumn(Modifier.heightIn(max=160.dp)){items(suggestions,key={it.label}){s->TextButton(onClick={query=s.query;refresh(s.query)}){Text(s.label)}}}
                    }
                    if(query.isNotBlank()&&!query.startsWith("http",true))TextButton(onClick={runCatching{startActivity(Intent(Intent.ACTION_VIEW,Providers.googleMusicUrl(query))) }.onFailure{status="No browser available"}}){Text("Find official sources ↗")}
                    Text(status,Modifier.padding(vertical=12.dp))
                    if(submitted.isNotBlank()&&results.none{it.source=="youtube"}&&Providers.youtubeLink(submitted)==null){
                        Text("Original recording not available? Find an official version.",style=MaterialTheme.typography.bodySmall)
                        Row{TextButton(onClick={view="Settings"}){Text("Connect search")};TextButton(onClick={runCatching{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://www.youtube.com/results").buildUpon().appendQueryParameter("search_query",submitted+" official song").build()))}}){Text("Search YouTube ↗")}}
                    }
                    val list=if(view=="Library")(saved+history).distinctBy{it.id}else results
                    LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){
                        items(list,key={it.id}){t->
                            Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){
                                Column(Modifier.padding(12.dp)){
                                    Text(t.title,style=MaterialTheme.typography.titleMedium,maxLines=2,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                    Text("${t.artist} · ${if(t.source=="catalog")"Song match only" else t.source}",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row{
                                        if(t.source=="catalog"){
                                            TextButton(onClick={runCatching{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(t.url)))}}){Text("Apple Music")}
                                            TextButton(onClick={runCatching{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://www.youtube.com/results").buildUpon().appendQueryParameter("search_query",t.title+" "+t.artist+" official song").build()))}}){Text("Find video")}
                                        }else{
                                        Button(onClick={if(t.source=="direct"){android.app.AlertDialog.Builder(this@MainActivity).setMessage("Play only audio you own or have permission to stream.").setPositiveButton("Play"){_,_->play(t,list)}.setNegativeButton("Cancel",null).show()}else play(t,list)}){Text(if(Providers.embedded(t))"Open player" else "Play")}
                                        if(t.source!="direct")TextButton(onClick={favorite(t)}){Text(if(saved.any{it.id==t.id})"♥ Saved" else "♡ Save")}
                                        if(!Providers.embedded(t)&&t.source!="direct")TextButton(onClick={if(c!=null)c.addMediaItem(item(t))else status="Player connecting"}){Text("Queue +")}
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
