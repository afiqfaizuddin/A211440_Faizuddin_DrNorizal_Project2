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
fun MyCentresScreen(viewModel: EcoFindViewModel, onOpenCentre: (RecyclingCentre) -> Unit) {

    val savedCentres by viewModel.savedCentres.collectAsState()
    val visits by viewModel.visits.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "My Centres \u2B50",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Saved on this phone, so it works offline.")
        }

        if (savedCentres.isEmpty()) {
            item { Text("No saved centres yet. Open one from Find Centres and save it.") }
        }
        items(savedCentres, key = { it.id }) { centre ->
            CentreCard(centre) { onOpenCentre(centre) }
        }

        if (visits.isNotEmpty()) {
            item { Text("Visit history", style = MaterialTheme.typography.titleLarge) }
        }
        items(visits, key = { "visit-${it.id}" }) { visit ->
            Column {
                Text(visit.centreName, style = MaterialTheme.typography.titleMedium)
                Text(
                    DateUtils.getRelativeTimeSpanString(visit.time).toString(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
