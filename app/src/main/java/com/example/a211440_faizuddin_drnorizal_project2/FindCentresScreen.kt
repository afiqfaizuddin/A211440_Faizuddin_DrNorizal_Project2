package com.example.a211440_faizuddin_drnorizal_project2

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun FindCentresScreen(viewModel: EcoFindViewModel, onOpenCentre: (RecyclingCentre) -> Unit) {

    val context = LocalContext.current
    val state by viewModel.centresState.collectAsState()

    var radiusKm by rememberSaveable { mutableStateOf(10) }
    var material by rememberSaveable { mutableStateOf("") } // "" = show everything

    val search = rememberLocationAction(onDenied = viewModel::locationDenied) {
        viewModel.findCentres(radiusKm)
    }

    LaunchedEffect(Unit) {
        if (state == CentresState.Idle && hasLocationPermission(context)) search()
    }

    val busy = state == CentresState.Locating || state == CentresState.Searching

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Find Centres \uD83D\uDCCD",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Real recycling places near you, using your GPS.")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 25).forEach { km ->
                    FilterChip(
                        selected = radiusKm == km,
                        enabled = !busy,
                        onClick = { radiusKm = km },
                        label = { Text("$km km") }
                    )
                }
            }

            Button(onClick = search, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text("Search near me")
            }
        }

        when (val current = state) {
            CentresState.Idle -> item { Text("Tap the button to start.") }

            CentresState.Locating -> item {
                CircularProgressIndicator()
                Text("Getting your GPS position...")
            }

            CentresState.Searching -> item {
                CircularProgressIndicator()
                Text("Searching OpenStreetMap...")
            }

            is CentresState.Error -> item {
                Text(current.message, color = MaterialTheme.colorScheme.error)
            }

            is CentresState.Ready -> {
                val shown = current.centres.filter { material.isEmpty() || material in it.materials }

                item {
                    Text("What do you want to recycle?")
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = material.isEmpty(),
                            onClick = { material = "" },
                            label = { Text("All") }
                        )
                        recycleCategories.forEach { category ->
                            FilterChip(
                                selected = material == category.name,
                                onClick = { material = category.name },
                                label = { Text("${category.emoji} ${category.name}") }
                            )
                        }
                    }
                    Text("${shown.size} found within ${current.radiusKm} km")
                    if (shown.isEmpty()) {
                        Text("Try a bigger distance or choose All, then search again.")
                    }
                }

                items(shown, key = { it.id }) { centre ->
                    CentreCard(centre) { onOpenCentre(centre) }
                }

                item {
                    Text(
                        "Map data \u00A9 OpenStreetMap contributors",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun CentreCard(centre: RecyclingCentre, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(centre.name, style = MaterialTheme.typography.titleMedium)
            Text("${formatDistance(centre.distanceMeters)} \u00B7 ${centre.type}")
            Text(centre.materials.ifEmpty { "Accepted materials not listed" })
        }
    }
}
