package com.zqlq.composewan.ui.webview.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.zqlq.compose.components.PlatformBackHandler
import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.action_back
import com.zqlq.composewan.resources.webview_title
import org.jetbrains.compose.resources.stringResource

/** 平台 WebView 的控制句柄，供返回键与销毁回调使用。 */
interface WebViewHandle {
    fun canGoBack(): Boolean

    fun goBack()

    fun destroy()
}

/**
 * 平台 WebView 渲染：Android 用 AndroidView(WebView)；
 * JVM/Desktop 降级为「在系统默认浏览器中打开链接」，页面内保留提示与返回操作。
 */
@Composable
expect fun PlatformWebView(
    url: String,
    modifier: Modifier = Modifier,
    onHandle: (WebViewHandle?) -> Unit = {},
    onCanGoBackChange: (Boolean) -> Unit = {},
)

/**
 * WebView 页面
 * 用于显示网页内容
 *
 * @param url 要加载的网页 URL
 * @param onBack 返回回调
 * @param modifier 修饰符
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewScreen(
    url: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var canGoBack by remember { mutableStateOf(false) }
    var handle by remember { mutableStateOf<WebViewHandle?>(null) }

    PlatformBackHandler(enabled = true) {
        if (canGoBack && handle != null) {
            handle?.goBack()
        } else {
            onBack()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.webview_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (canGoBack && handle != null) {
                                handle?.goBack()
                            } else {
                                onBack()
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(),
            )
        },
    ) { paddingValues ->
        PlatformWebView(
            url = url,
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            onHandle = { handle = it },
            onCanGoBackChange = { canGoBack = it },
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            handle?.destroy()
            handle = null
        }
    }
}
