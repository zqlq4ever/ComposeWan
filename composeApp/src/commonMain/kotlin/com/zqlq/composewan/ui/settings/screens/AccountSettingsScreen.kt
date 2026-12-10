package com.zqlq.composewan.ui.settings.screens

import com.zqlq.compose.components.PlatformBackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zqlq.compose.utils.toast.ToastManager
import com.zqlq.compose.components.ConfirmPop
import com.zqlq.composewan.ui.settings.viewmodel.SettingsViewModel
import com.zqlq.composewan.ui.settings.viewmodel.contract.SettingsEvent
import com.zqlq.composewan.ui.settings.viewmodel.contract.SettingsIntent
import org.koin.compose.viewmodel.koinViewModel
import com.zqlq.composewan.resources.not_logged_in
import com.zqlq.composewan.resources.settings_account_current
import com.zqlq.composewan.resources.settings_account_title
import com.zqlq.composewan.resources.settings_back
import com.zqlq.composewan.resources.settings_cancel
import com.zqlq.composewan.resources.settings_go_login
import com.zqlq.composewan.resources.settings_logout
import com.zqlq.composewan.resources.settings_logout_confirm_message
import com.zqlq.composewan.resources.settings_logout_confirm_title
import com.zqlq.composewan.resources.Res

/** 账号管理子页。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSettingsScreen(
    onBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogoutConfirm by remember { mutableStateOf(false) }

    PlatformBackHandler { onBack() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                SettingsEvent.NavigateToLogin -> {
                    onNavigateToLogin()
                }

                SettingsEvent.LogoutSuccess -> {
                    // 登录态已清空，页面跳转由 NavigateToLogin 事件负责
                }

                is SettingsEvent.ShowMessageRes -> {
                    ToastManager.show(event.resId)
                }

                is SettingsEvent.ShowMessage -> {
                    if (event.message.isNotBlank()) {
                        ToastManager.show(event.message)
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(Res.string.settings_account_title)) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.settings_back),
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(),
                )
            },
        ) { padding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                SettingsSection {
                    if (state.isLoggedIn) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(Res.string.settings_account_current),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = state.username,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                            if (state.isLoggingOut) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                TextButton(onClick = { showLogoutConfirm = true }) {
                                    Text(stringResource(Res.string.settings_logout))
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.handleIntent(SettingsIntent.LoginClick) }
                                    .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(Res.string.not_logged_in),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = stringResource(Res.string.settings_go_login),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        if (showLogoutConfirm) {
            ConfirmPop(
                title = stringResource(Res.string.settings_logout_confirm_title),
                message = stringResource(Res.string.settings_logout_confirm_message),
                confirmText = stringResource(Res.string.settings_logout),
                cancelText = stringResource(Res.string.settings_cancel),
                onConfirm = {
                    showLogoutConfirm = false
                    viewModel.handleIntent(SettingsIntent.LogoutClick)
                },
                onCancel = { showLogoutConfirm = false },
                onDismiss = { showLogoutConfirm = false },
            )
        }
    }
}
