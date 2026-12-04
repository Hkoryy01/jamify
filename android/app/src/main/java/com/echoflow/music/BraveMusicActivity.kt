package com.echoflow.music
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import org.json.JSONArray

data class BrowserSong(val title:String,val query:String,val url:String)
class BraveMusicActivity:ComponentActivity(){
    private var shared by mutableStateOf("")
    private val prefs by lazy{getSharedPreferences("echo_browser",MODE_PRIVATE)}
    private fun target(q:String)=Uri.parse("https://music.youtube.com/search").buildUpon().appendQueryParameter("q",q.trim().take(120)).build().toString()
    private fun direct(raw:String):String? {
        val u=Uri.parse(raw.trim())
        if(u.scheme!="https"||u.userInfo!=null||u.port!=-1)return null
        return Providers.youtubeLink(raw)?.url
    }
    private fun capture(i:Intent?){if(i?.action==Intent.ACTION_SEND){val raw=i.getStringExtra(Intent.EXTRA_TEXT).orEmpty();shared=Regex("https://[^\\s]+").findAll(raw).map{it.value.trimEnd(')',',','.')}.firstOrNull{direct(it)!=null}.orEmpty()}}
    override fun onNewIntent(intent:Intent){super.onNewIntent(intent);setIntent(intent);capture(intent)}
    private fun open(t:BrowserSong):String=try{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(t.url)).addCategory(Intent.CATEGORY_BROWSABLE).setPackage("com.brave.browser"));"Opened original website in Brave."}catch(_:ActivityNotFoundException){"Brave is not installed. Install Brave in Settings."}catch(_:SecurityException){"Brave could not be opened."}
    private fun load():List<String> = runCatching{val a=JSONArray(prefs.getString("saved","[]"));(0 until a.length()).map{a.getString(it)}}.getOrDefault(emptyList())
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);capture(intent);setContent{MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFFA5874),onPrimary=Color(0xFF241018),background=Color(0xFF141318),surface=Color(0xFF201E26))){Screen()}}}
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable private fun Screen(){
        val scope=rememberCoroutineScope()
        var view by remember{mutableStateOf("Home")};var q by remember{mutableStateOf("")};var status by remember{mutableStateOf("")}
        var rows by remember{mutableStateOf(listOf("Hindi romantic songs","Punjabi hits","English pop","Lo-fi music").map{BrowserSong(it,it,target(it))})}
        var primary by remember{mutableStateOf<BrowserSong?>(null)};var generation by remember{mutableIntStateOf(0)}
        var saved by remember{mutableStateOf(load())};var service by remember{mutableStateOf("")};var token by remember{mutableStateOf("")}
        fun search(raw:String){
            val input=raw.trim();if(input.isBlank())return
            val n=++generation;view="Home";q=input;rows=emptyList();primary=null
            direct(input)?.let{primary=BrowserSong("Original song link",input,it);status="Link recognized.";return}
            if(input.startsWith("http",true)||input.contains("://")){status="Paste a supported HTTPS YouTube link.";return}
            primary=BrowserSong(input,input,target(input));status="Finding songs…"
            scope.launch{
                val found=withContext(Dispatchers.IO){
                    val remote=if(service.isNotBlank()&&token.isNotBlank())runCatching{Providers.webSearch(input,service,token).mapNotNull{t->direct(t.url)?.let{BrowserSong(t.title+" — "+t.artist,t.title+" "+t.artist,it)}}}.getOrDefault(emptyList())else emptyList()
                    val catalog=runCatching{Providers.suggestions(input).map{s->BrowserSong(s.label,s.query,target(s.query))}}.getOrDefault(emptyList())
                    (remote+catalog).distinctBy{it.url}
                }
                if(n==generation){rows=found;status=if(found.isEmpty())"No metadata matches. Use the music search link." else found.size.toString()+" song matches"}
            }
        }
        LaunchedEffect(shared){if(shared.isNotBlank()){search(shared);shared=""}}
        fun toggle(t:BrowserSong){saved=if(t.query in saved)saved.filter{it!=t.query}else(listOf(t.query)+saved).take(200);prefs.edit().putString("saved",JSONArray(saved).toString()).apply()}
        Scaffold(modifier=Modifier.fillMaxSize().systemBarsPadding(),bottomBar={NavigationBar{listOf("Home","Library","Settings").forEach{v->NavigationBarItem(selected=view==v,onClick={view=v;status=""},icon={Text(when(v){"Home"->"⌂";"Library"->"♡";else->"⚙"})},label={Text(v)})}}}){padding->
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(vertical=18.dp)){
                item{Text("EchoFlow Music",style=MaterialTheme.typography.headlineMedium,color=MaterialTheme.colorScheme.primary);Text("Browser edition",style=MaterialTheme.typography.bodySmall)}
                if(view=="Home"){
                    item{Text("Find your next song",style=MaterialTheme.typography.titleLarge);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(q,{q=it.take(500)},modifier=Modifier.weight(1f),singleLine=true,placeholder={Text("Song, artist or link")});Button(onClick={search(q)}){Text("Search")}}}
                    primary?.let{t->item{Card(Modifier.fillMaxWidth()){Column(Modifier.padding(14.dp)){Text(t.title);Button(onClick={status=open(t)},modifier=Modifier.fillMaxWidth()){Text("Open in Brave ↗")};TextButton(onClick={runCatching{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(t.url)))}.onFailure{status="No browser available"}}){Text("Open in another browser")}}}}}
                    item{Text("Music discovery",style=MaterialTheme.typography.titleMedium)}
                }
                if(view=="Settings"){
                    item{Text("Brave manages playback and media controls. Availability depends on the provider, browser and device.");Button(onClick={runCatching{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://brave.com/download/")))}}){Text("Get Brave")}}
                    item{Text("Optional metadata service");OutlinedTextField(service,{service=it},label={Text("HTTPS service URL")},singleLine=true);OutlinedTextField(token,{token=it},label={Text("Access token")},singleLine=true,visualTransformation=PasswordVisualTransformation());Text("Session-only settings. No server needed for search links.")}
                    item{OutlinedButton(onClick={startActivity(Intent(this@BraveMusicActivity,MainActivity::class.java))}){Text("Classic music player")}}
                }
                if(status.isNotBlank())item{Text(status,style=MaterialTheme.typography.bodySmall)}
                val list=when(view){"Home"->rows;"Library"->saved.map{BrowserSong(it,it,direct(it)?:target(it))};else->emptyList()}
                items(list,key={it.url}){t->Card(Modifier.fillMaxWidth()){Row(Modifier.padding(10.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){Column(Modifier.weight(1f)){Text(t.title,style=MaterialTheme.typography.titleSmall);Text("Original music website",style=MaterialTheme.typography.bodySmall)};TextButton(onClick={status=open(t)}){Text("Open ↗")};TextButton(onClick={toggle(t)}){Text(if(t.query in saved)"♥" else "♡")}}}}
            }
        }
    }
}
