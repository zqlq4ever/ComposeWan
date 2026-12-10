package com.zqlq.compose.utils.toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Toast 默认展示时长（与 Toast.LENGTH_SHORT 近似） */
private const val TOAST_DURATION_MILLIS = 2000L

/**
 * Toast 宿主：观察 [ToastManager.currentMessage] 并在底部居中渲染。
 * 一般不直接使用，改用 [ToastProvider] 一步到位。
 */
@Composable
fun ToastHost() {
    val message = ToastManager.currentMessage

    // id 作为 key：连续弹相同文案也会重新计时
    LaunchedEffect(message?.id) {
        if (message != null) {
            delay(TOAST_DURATION_MILLIS)
            ToastManager.dismiss(message.id)
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(
            visible = message != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
        ) {
            Surface(
                modifier = Modifier.navigationBarsPadding().padding(bottom = 96.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            ) {
                Text(
                    text = message?.text.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        }
    }
}

/**
 * 在根 Composable 挂载 Toast 能力：叠加一层 [ToastHost]。
 * 用法：`ToastProvider { MainNavigation() }`
 */
@Composable
fun ToastProvider(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        content()
        ToastHost()
    }
}
