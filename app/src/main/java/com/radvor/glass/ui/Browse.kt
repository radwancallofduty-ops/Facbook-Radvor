package com.radvor.glass.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.webkit.CookieManager
import android.webkit.SafeBrowsingResponse
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.radvor.glass.theme.GlassTheme

private val FACEBOOK_URLS = mapOf(
    "home" to "https://m.facebook.com/",
    "reels" to "https://m.facebook.com/reel/",
    "videos" to "https://m.facebook.com/watch/",
    "friends" to "https://m.facebook.com/friends/",
    "notifications" to "https://m.facebook.com/notifications/",
    "messages" to "https://m.facebook.com/messages/",
    "groups" to "https://m.facebook.com/groups/",
    "marketplace" to "https://m.facebook.com/marketplace/",
    "profile" to "https://m.facebook.com/me",
    "search" to "https://m.facebook.com/search/top/"
)
private val TRUSTED_HOSTS = listOf("facebook.com", "fb.com", "fbcdn.net", "messenger.com", "fbsbx.com")

private fun isTrustedHttps(uri: Uri): Boolean {
    val host = uri.host?.lowercase() ?: return false
    return uri.scheme == "https" && TRUSTED_HOSTS.any { host == it || host.endsWith(".$it") }
}

/** Create one WebView for the app lifetime so opening Settings does not discard the current feed. */
fun createFacebookWebView(
    context: Context,
    onProgress: (Int) -> Unit,
    onHistoryChanged: (Boolean) -> Unit
): WebView = WebView(context).apply {
    setBackgroundColor(android.graphics.Color.TRANSPARENT)
    settings.apply {
        javaScriptEnabled = true // Facebook mobile web requires JavaScript.
        domStorageEnabled = true
        databaseEnabled = true
        allowFileAccess = false
        allowContentAccess = false
        javaScriptCanOpenWindowsAutomatically = false
        setSupportMultipleWindows(false)
        mediaPlaybackRequiresUserGesture = true
        cacheMode = WebSettings.LOAD_DEFAULT
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        userAgentString = userAgentString.replace("; wv", "")
    }
    CookieManager.getInstance().setAcceptCookie(true)
    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
    if (Build.VERSION.SDK_INT >= 26) settings.safeBrowsingEnabled = true

    webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val uri = request.url
            if (isTrustedHttps(uri)) return false
            return try {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                true
            } catch (_: Exception) {
                true
            }
        }

        override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
            onProgress(0)
            onHistoryChanged(view.canGoBack())
        }

        override fun onPageFinished(view: WebView, url: String?) {
            onProgress(100)
            onHistoryChanged(view.canGoBack())
        }

        override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
            onHistoryChanged(view.canGoBack())
        }
    }
    webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView, newProgress: Int) = onProgress(newProgress)
    }
    loadUrl(FACEBOOK_URLS.getValue("home"))
}

@Composable
fun BrowseScreen(
    theme: GlassTheme,
    webView: WebView,
    selectedTab: String,
    onSelectTab: (String) -> Unit,
    onOpenSettings: () -> Unit,
    progress: Int,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize().background(Color(theme.background))) {
        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxSize().statusBarsPadding()
                .padding(top = if (theme.navTop) 78.dp else 0.dp, bottom = if (theme.navTop) 0.dp else 82.dp)
        )
        if (theme.dim > 0f) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = theme.dim)))
        if (progress in 0..99) {
            LinearProgressIndicator(
                progress = progress / 100f,
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(top = 2.dp).align(Alignment.TopCenter),
                color = Color(theme.accent),
                trackColor = Color.Transparent
            )
        }
        GlassNavBar(
            theme = theme,
            selected = selectedTab,
            onSelect = { id ->
                if (id == "settings") onOpenSettings()
                else {
                    onSelectTab(id)
                    FACEBOOK_URLS[id]?.let(webView::loadUrl)
                }
            },
            modifier = Modifier.align(if (theme.navTop) Alignment.TopCenter else Alignment.BottomCenter)
                .then(if (theme.navTop) Modifier.statusBarsPadding() else Modifier.navigationBarsPadding())
        )
    }
}
