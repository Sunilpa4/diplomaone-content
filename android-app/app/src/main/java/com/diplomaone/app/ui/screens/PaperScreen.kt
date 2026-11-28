package com.diplomaone.app.ui.screens

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.diplomaone.app.ads.AdManager
import com.diplomaone.app.data.PaperSession
import com.diplomaone.app.data.Repository
import com.diplomaone.app.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperScreen(
    session: PaperSession,
    subjectName: String,
    onBack: () -> Unit,
    onNeedRewardedAd: (onEarned: () -> Unit) -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var html by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var unlocked by remember { mutableStateOf(AdManager.isPaperUnlocked(ctx)) }
    var showRewardPrompt by remember { mutableStateOf(false) }

    // Check access on entry
    LaunchedEffect(session.code, session.session) {
        if (unlocked || session.isFree) {
            loadPaper(session, onHtml = { html = it }, onError = { error = it })
        } else {
            showRewardPrompt = true
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Bg)) {
        TopAppBar(
            title = { Text("$subjectName — ${session.label}", color = Color.White, fontSize = 16.sp) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            actions = {
                TextButton(onClick = {
                    val wv = (ctx as? android.app.Activity)?.findViewById<WebView>(0x12345)
                    wv?.let { createWebPrintJob(ctx, it) }
                }) {
                    Text("Print / PDF", color = Color.White, fontSize = 12.sp)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary)
        )

        if (error != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Failed to load paper", color = Color(0xFFC62828))
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = {
                        error = null
                        scope.launch { loadPaper(session, onHtml = { html = it }, onError = { error = it }) }
                    }) { Text("Retry") }
                }
            }
        } else if (showRewardPrompt) {
            // Ad gate
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🔓", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Watch a short ad", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("to unlock this paper for 5 hours", fontSize = 14.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        onNeedRewardedAd {
                            unlocked = true
                            showRewardPrompt = false
                            scope.launch { loadPaper(session, onHtml = { html = it }, onError = { error = it }) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Watch Ad & Read", fontSize = 16.sp) }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Go Back") }
            }
        } else if (html == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
            }
        } else {
            // Render paper HTML in a WebView
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        id = 0x12345
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        webViewClient = WebViewClient()
                        setBackgroundColor(0xFFFFFFFF)
                        // Wrap in full HTML document with MathJax and Gujarati font
                        val docHtml = """
                        <!DOCTYPE html><html><head><meta charset="utf-8">
                        <meta name="viewport" content="width=device-width,initial-scale=1">
                        <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Noto+Sans+Gujarati:wght@400;600;700&display=swap">
                        <style>
                        body{font-family:'Noto Sans Gujarati',system-ui,sans-serif;margin:0;padding:16px;color:#1e1e1e;line-height:1.6;}
                        img{max-width:100%;height:auto;}
                        details.card{border:1px solid #ddd;border-radius:8px;padding:12px;margin:10px 0;}
                        details.card summary{cursor:pointer;font-weight:600;}
                        details.card .answer{margin-top:8px;}
                        .note{background:#f7f9fb;border-left:3px solid #145c8b;padding:8px 12px;margin:8px 0;font-size:13px;color:#555;}
                        </style>
                        <script>window.MathJax={tex:{inlineMath:[['$','$']]},svg:{fontCache:'global'}};</script>
                        <script async src="https://cdn.jsdelivr.net/npm/mathjax@3/es5/tex-svg.js"></script>
                        </head><body>${html}</body></html>
                        """
                        loadDataWithBaseURL(
                            Repository.paperUrl(session.code, session.session).substringBeforeLast("/") + "/",
                            docHtml, "text/html", "utf-8", null
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private suspend fun loadPaper(
    session: PaperSession,
    onHtml: (String) -> Unit,
    onError: (String) -> Unit
) {
    val url = Repository.paperUrl(session.code, session.session)
    Repository.fetchPaperHtml(url).fold(
        onSuccess = { onHtml(it) },
        onFailure = { onError(it.message ?: "Unknown error") }
    )
}

private fun createWebPrintJob(context: Context, webView: WebView) {
    val pm = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
    val jobName = "DiplomaOne Paper ${SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())}"
    val adapter = webView.createPrintDocumentAdapter(jobName)
    pm.print(jobName, adapter, PrintAttributes.Builder().build())
}
