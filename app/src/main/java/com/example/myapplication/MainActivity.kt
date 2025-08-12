package com.example.myapplication

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.*
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import java.io.UnsupportedEncodingException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WebPageView("https://omar58.infinityfreeapp.com", true, this)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebPageView(url: String, isOnline: Boolean, activity: ComponentActivity) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                val settings = settings
                settings.javaScriptEnabled = true
                settings.javaScriptCanOpenWindowsAutomatically = true
                settings.domStorageEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.allowFileAccess = true
                settings.allowContentAccess = true
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()

                // Download listener for any file type (PDF, ZIP, etc.)
                setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                    try {
                        val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
                        val request = DownloadManager.Request(Uri.parse(url))

                        request.setMimeType(mimeType)
                        request.addRequestHeader(
                            "cookie",
                            CookieManager.getInstance().getCookie(url)
                        )
                        request.addRequestHeader("User-Agent", userAgent)
                        request.setDescription("Downloading file...")
                        request.setTitle(fileName)
                        request.allowScanningByMediaScanner()
                        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)

                        // Save to Downloads folder
                        request.setDestinationInExternalPublicDir(
                            Environment.DIRECTORY_DOWNLOADS,
                            fileName
                        )

                        val dm =
                            context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                        dm.enqueue(request)

                        Toast.makeText(context, "Downloading $fileName", Toast.LENGTH_LONG).show()

                    } catch (e: UnsupportedEncodingException) {
                        e.printStackTrace()
                        Toast.makeText(context, "Download failed", Toast.LENGTH_SHORT).show()
                    }
                }

                if (isOnline) {
                    loadUrl(url)
                } else {
                    loadData("<h1>No internet connection</h1>", "text/html", "UTF-8")
                }
            }
        }
    )
}
