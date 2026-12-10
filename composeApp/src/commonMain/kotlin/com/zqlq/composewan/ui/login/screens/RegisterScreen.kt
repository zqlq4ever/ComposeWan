package com.zqlq.composewan.ui.login.screens

import com.zqlq.compose.components.PlatformBackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zqlq.compose.utils.toast.ToastManager
import com.zqlq.compose.utils.rememberSyncedTextFieldState
import com.zqlq.composewan.ui.login.viewmodel.RegisterViewModel
import com.zqlq.composewan.ui.login.viewmodel.contract.RegisterEvent
import com.zqlq.composewan.ui.login.viewmodel.contract.RegisterIntent
import org.koin.compose.viewmodel.koinViewModel
import com.zqlq.composewan.resources.action_back
import com.zqlq.composewan.resources.hide_password
import com.zqlq.composewan.resources.please_confirm_password
import com.zqlq.composewan.resources.please_input_account
import com.zqlq.composewan.resources.please_input_password
import com.zqlq.composewan.resources.register_title
import com.zqlq.composewan.resources.show_password
import com.zqlq.composewan.resources.Res

/**
 * 注册页面
 *
 * @param onBack 返回回调
 * @param onRegisterSuccess 注册成功回调
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegisterSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: RegisterViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // 密码可见性状态
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    // 密码输入框状态
    val passwordState =
        rememberSyncedTextFieldState(state.password) {
            viewModel.handleIntent(RegisterIntent.UpdatePassword(it))
        }
    val confirmPasswordState =
        rememberSyncedTextFieldState(state.confirmPassword) {
            viewModel.handleIntent(RegisterIntent.UpdateConfirmPassword(it))
        }

    // 系统返回键处理
    PlatformBackHandler {
        onBack()
    }

    // 处理副作用
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is RegisterEvent.RegisterSuccess -> {
                    onRegisterSuccess()
                }

                is RegisterEvent.ShowMessageRes -> {
                    ToastManager.show(event.resId)
                }

                is RegisterEvent.ShowMessage -> {
                    if (event.message.isNotBlank()) {
                        ToastManager.show(event.message)
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.register_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(),
            )
        },
    ) {
        // 整体纯白背景
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(it),
        ) {
            // 头部下方间距
            Spacer(modifier = Modifier.height(40.dp))

            // 表单内容
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 用户名输入框
                TextField(
                    value = state.username,
                    onValueChange = { viewModel.handleIntent(RegisterIntent.UpdateUsername(it)) },
                    placeholder = { Text(stringResource(Res.string.please_input_account)) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true,
                    colors =
                        TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            unfocusedIndicatorColor = Color.LightGray,
                            focusedLabelColor = Color.Transparent,
                            unfocusedLabelColor = Color.Transparent,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    shape = RoundedCornerShape(0.dp),
                    supportingText = { },
                    leadingIcon = null,
                    trailingIcon = null,
                )

                // 密码输入框
                SecureTextField(
                    state = passwordState,
                    placeholder = { Text(stringResource(Res.string.please_input_password)) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                    textObfuscationMode =
                        if (passwordVisible) {
                            TextObfuscationMode.Visible
                        } else {
                            TextObfuscationMode.Hidden
                        },
                    colors =
                        TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            unfocusedIndicatorColor = Color.LightGray,
                            focusedLabelColor = Color.Transparent,
                            unfocusedLabelColor = Color.Transparent,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    shape = RoundedCornerShape(0.dp),
                    supportingText = { },
                    leadingIcon = null,
                    trailingIcon = {
                        // 密码显示/隐藏按钮
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.size(24.dp),
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (passwordVisible) {
                                    stringResource(Res.string.hide_password)
                                } else {
                                    stringResource(Res.string.show_password)
                                },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                )

                // 密码确认输入框
                SecureTextField(
                    state = confirmPasswordState,
                    placeholder = { Text(stringResource(Res.string.please_confirm_password)) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 32.dp),
                    textObfuscationMode =
                        if (confirmPasswordVisible) {
                            TextObfuscationMode.Visible
                        } else {
                            TextObfuscationMode.Hidden
                        },
                    colors =
                        TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            unfocusedIndicatorColor = Color.LightGray,
                            focusedLabelColor = Color.Transparent,
                            unfocusedLabelColor = Color.Transparent,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    shape = RoundedCornerShape(0.dp),
                    supportingText = { },
                    leadingIcon = null,
                    trailingIcon = {
                        // 密码显示/隐藏按钮
                        IconButton(
                            onClick = { confirmPasswordVisible = !confirmPasswordVisible },
                            modifier = Modifier.size(24.dp),
                        ) {
                            Icon(
                                imageVector = if (confirmPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (confirmPasswordVisible) {
                                    stringResource(Res.string.hide_password)
                                } else {
                                    stringResource(Res.string.show_password)
                                },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                )

                // 注册按钮
                Button(
                    onClick = { viewModel.handleIntent(RegisterIntent.RegisterClick) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading,
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(stringResource(Res.string.register_title))
                    }
                }

                // 错误信息
                state.errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 24.dp),
                    )
                }
            }
        }
    }
}
