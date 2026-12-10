package com.zqlq.composewan.ui.webview.screens

import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
actual fun PlatformWebView(
    url: String,
    modifier: Modifier,
    onHandle: (WebViewHandle?) -> Unit,
    onCanGoBackChange: (Boolean) -> Unit,
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context)
                .apply {
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        loadsImagesAutomatically = true
                        mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                    }
                    webViewClient =
                        object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?,
                            ): Boolean = false

                            override fun onPageFinished(
                                view: WebView?,
                                url: String?,
                            ) {
                                super.onPageFinished(view, url)
                                onCanGoBackChange(view?.canGoBack() == true)
                            }
                        }
                    loadUrl(url)
                }.also { webView ->
                    onHandle(
                        object : WebViewHandle {
                            override fun canGoBack(): Boolean = webView.canGoBack()

                            override fun goBack() {
                                webView.goBack()
                            }

                            override fun destroy() {
                                webView.destroy()
                            }
                        },
                    )
                }
        },
        update = { webView ->
            if (webView.url != url && !webView.canGoBack()) {
                webView.loadUrl(url)
            }
            onCanGoBackChange(webView.canGoBack())
        },
    )
}
