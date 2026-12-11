package com.zqlq.composewan.ui.feed.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zqlq.compose.components.PlatformBackHandler
import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.action_back
import com.zqlq.composewan.resources.feed_hub_title
import com.zqlq.composewan.ui.feed.model.FeedSource
import com.zqlq.composewan.ui.feed.model.titleRes
import org.jetbrains.compose.resources.stringResource

/** P0 内容入口页：列出所有已接入通用文章流的板块。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedHubScreen(
    onBack: () -> Unit,
    onOpenFeed: (FeedSource) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entries =
        listOf(
            FeedSource.PROJECT,
            FeedSource.LATEST_PROJECT,
            FeedSource.WENDA,
            FeedSource.WX,
            FeedSource.COURSE,
            FeedSource.SQUARE,
            FeedSource.TOP,
            FeedSource.POPULAR_WENDA,
        )

    PlatformBackHandler(onBack = onBack)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.feed_hub_title)) },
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
    ) { padding ->
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(entries) { source ->
                Card(
                    onClick = { onOpenFeed(source) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(source.titleRes),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = ">",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
