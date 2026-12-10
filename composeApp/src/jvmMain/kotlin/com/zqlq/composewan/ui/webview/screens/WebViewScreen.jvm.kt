package com.zqlq.composewan.ui.webview.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.awt.Desktop
import java.net.URI

/**
 * Desktop 端不内嵌 WebView：展示链接并提供「用系统默认浏览器打开」。
 * 返回逻辑由页面 TopAppBar 承担（[PlatformBackHandler] 在 JVM 上是 no-op）。
 */
@Composable
actual fun PlatformWebView(
    url: String,
    modifier: Modifier,
    onHandle: (WebViewHandle?) -> Unit,
    onCanGoBackChange: (Boolean) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text("桌面端不支持内嵌 WebView", style = MaterialTheme.typography.titleMedium)
        Text(url, style = MaterialTheme.typography.bodySmall)
        Button(onClick = { openInSystemBrowser(url) }) {
            Text("在系统浏览器中打开")
        }
    }
}

private fun openInSystemBrowser(url: String) {
    try {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(URI(url))
        }
    } catch (_: Exception) {
        // 无图形桌面环境时忽略
    }
}
