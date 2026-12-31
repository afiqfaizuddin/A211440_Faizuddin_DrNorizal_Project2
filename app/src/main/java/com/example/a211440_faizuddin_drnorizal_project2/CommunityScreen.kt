package com.example.a211440_faizuddin_drnorizal_project2

import android.text.format.DateUtils
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun CommunityScreen(viewModel: EcoFindViewModel) {

    val state by viewModel.communityState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Community Board 🌍",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Recommended centres and issues shared by EcoFind users.")
        }

        when (val current = state) {
            CommunityState.Loading -> item { CircularProgressIndicator() }

            CommunityState.NotConfigured -> item {
                Text("Firebase is not set up. Add google-services.json and rebuild.")
            }

            is CommunityState.Error -> item {
                Text(current.message, color = MaterialTheme.colorScheme.error)
            }

            is CommunityState.Ready -> {
                if (current.posts.isEmpty()) {
                    item { Text("No posts yet. Recommend a centre or share a report to start.") }
                }
                items(current.posts, key = { it.id }) { post ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                if (post.kind == "Issue") "📣 Issue" else "♻️ Recommended centre",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(post.title, style = MaterialTheme.typography.titleMedium)
                            Text(post.detail)
                            Text(
                                listOf(
                                    post.author,
                                    post.state,
                                    DateUtils.getRelativeTimeSpanString(post.createdAt).toString()
                                ).filter { it.isNotEmpty() }.joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
