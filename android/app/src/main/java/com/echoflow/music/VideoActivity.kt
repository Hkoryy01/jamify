package com.echoflow.music

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class VideoActivity : Activity() {
    private var web: WebView? = null
    private var embed: String? = null
    private val origin get() = "https://$packageName"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val raw = intent.getStringExtra("video_url").orEmpty()
        val track = Providers.youtubeLink(raw) ?: Providers.universalLink(raw)
        if (track == null || !Providers.embedded(track)) { finish(); return }
        val id = track.id.substringAfter(':')
        embed = Providers.embedUrl(track) ?: if (track.id.startsWith("ytlist:"))
            "https://www.youtube.com/embed/videoseries?list=$id&playsinline=1"
        else "https://www.youtube.com/embed/$id?playsinline=1"
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(11,9,17))
            setPadding(16,16,16,16)
        }
        fun label(value: String) = TextView(this).apply { text = value; setTextColor(Color.WHITE); textSize = 16f; setPadding(8,12,8,12) }
        root.addView(Button(this).apply { text = "Back to EchoFlow"; setOnClickListener { finish() } })
        root.addView(label(intent.getStringExtra("video_title") ?: "YouTube video"))
        root.addView(label("Official provider player · Foreground only"))
        val player = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mediaPlaybackRequiresUserGesture = true
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = request.isForMainFrame
            }
        }
        web = player
        root.addView(player, LinearLayout.LayoutParams(-1,0,1f))
        root.addView(label("If this item cannot be embedded, choose another result or open the original source."))
        root.addView(Button(this).apply { text = "Open original source (optional)"; setOnClickListener { runCatching { startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(track.url))) } } })
        setContentView(root)
    }
    override fun onResume() {
        super.onResume()
        val url = embed ?: return
        val html = """<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="referrer" content="strict-origin-when-cross-origin"><style>html,body{margin:0;background:#000;height:100%}iframe{width:100%;height:100%;min-width:200px;min-height:200px;border:0}</style></head><body><iframe title="Official provider player" src="${url.replace("&", "&amp;")}" allow="encrypted-media; picture-in-picture" referrerpolicy="strict-origin-when-cross-origin"></iframe></body></html>"""
        web?.onResume()
        web?.loadDataWithBaseURL(origin,html,"text/html","UTF-8",null)
    }
    override fun onPause() {
        web?.stopLoading()
        web?.loadUrl("about:blank")
        web?.onPause()
        super.onPause()
    }
    override fun onDestroy() {
        web?.let { (it.parent as? android.view.ViewGroup)?.removeView(it); it.destroy() }
        web = null
        super.onDestroy()
    }
}
