package com.zqlq.compose.utils

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow

/**
 * 把外部持有的 String 文本与 state-based 的 [TextFieldState] 双向同步。
 *
 * 用于替代已废弃的 `TextField(value: String, onValueChange: ...)` 系列重载：
 * 文本仍由外部状态（如 ViewModel 的 UiState）作为唯一数据源，UI 侧则使用
 * [TextFieldState] 以获得 `InputTransformation` / `OutputTransformation` 等新能力。
 *
 * @param value 外部状态中的当前文本
 * @param onValueChange 用户编辑文本时的回调
 */
@Composable
fun rememberSyncedTextFieldState(
    value: String,
    onValueChange: (String) -> Unit,
): TextFieldState {
    val textFieldState = rememberTextFieldState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    // 记录 UI 最近一次回写出去的文本，用于区分「外部主动改动」与「用户输入的回声」
    var lastReported by remember { mutableStateOf(value) }

    // UI -> 外部：用户输入实时回写
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { text ->
            lastReported = text
            latestOnValueChange(text)
        }
    }

    // 外部 -> UI：仅在外部值既不是用户刚输入的内容、也不是当前文本时才回填
    // （例如 ViewModel 主动清空输入框或回填初始关键词）
    LaunchedEffect(value) {
        if (value != lastReported && value != textFieldState.text.toString()) {
            lastReported = value
            textFieldState.setTextAndPlaceCursorAtEnd(value)
        }
    }

    return textFieldState
}
