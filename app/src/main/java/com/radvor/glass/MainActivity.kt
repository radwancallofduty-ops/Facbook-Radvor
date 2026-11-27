package com.radvor.glass

import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.lifecycle.viewmodel.compose.viewModel
import com.radvor.glass.ui.BrowseScreen
import com.radvor.glass.ui.CustomizeScreen
import com.radvor.glass.ui.RadvorTheme
import com.radvor.glass.ui.createFacebookWebView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: ThemeViewModel = viewModel()
            val theme by vm.theme.collectAsState()
            var settingsOpen by remember { mutableStateOf(false) }
            var selectedTab by remember { mutableStateOf("home") }
            var progress by remember { mutableIntStateOf(100) }
            var canGoBack by remember { mutableStateOf(false) }
            val webView = remember {
                createFacebookWebView(
                    context = this,
                    onProgress = { progress = it },
                    onHistoryChanged = { canGoBack = it }
                )
            }

            androidx.compose.runtime.DisposableEffect(webView) {
                onDispose {
                    webView.stopLoading()
                    webView.webChromeClient = null
                    webView.webViewClient = null
                    webView.destroy()
                }
            }

            BackHandler(enabled = settingsOpen || canGoBack) {
                if (settingsOpen) settingsOpen = false else if (webView.canGoBack()) webView.goBack()
            }

            RadvorTheme(theme) {
                Box(Modifier.fillMaxSize()) {
                    // Keep the browser composed underneath Settings to preserve its page and scroll position.
                    BrowseScreen(
                        theme = theme,
                        webView = webView,
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it },
                        onOpenSettings = { settingsOpen = true },
                        progress = progress,
                        modifier = Modifier.fillMaxSize().alpha(if (settingsOpen) 0f else 1f)
                    )
                    if (settingsOpen) {
                        CustomizeScreen(vm = vm, onBack = { settingsOpen = false })
                    }
                }
            }
        }
    }
}

