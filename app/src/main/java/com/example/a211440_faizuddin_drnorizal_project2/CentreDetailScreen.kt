package com.example.a211440_faizuddin_drnorizal_project2

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri

@Composable
fun CentreDetailScreen(viewModel: EcoFindViewModel) {

    val context = LocalContext.current
    val selected by viewModel.selectedCentre.collectAsState()
    val savedCentres by viewModel.savedCentres.collectAsState()
    val shareMessage by viewModel.shareMessage.collectAsState()
    var message by remember { mutableStateOf("") }

    DisposableEffect(Unit) { onDispose { viewModel.clearShareMessage() } }

    val centre = selected
    if (centre == null) {
        Text("Go back and choose a centre.", modifier = Modifier.padding(20.dp))
        return
    }
    val isSaved = savedCentres.any { it.id == centre.id }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = centre.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(centre.type)
                Text("Distance when found: ${formatDistance(centre.distanceMeters)}")
                Text("Accepts: ${centre.materials.ifEmpty { "not listed" }}")
                Text("Opening hours: ${centre.openingHours.ifEmpty { "not listed" }}")
                Text("GPS: ${"%.5f, %.5f".format(centre.latitude, centre.longitude)}")
            }
        }

        Button(
            onClick = {
                val place = "${centre.latitude},${centre.longitude}"
                val uri = "geo:$place?q=$place".toUri()
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (e: ActivityNotFoundException) {
                    message = "No map app is installed."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Open in Maps") }

        OutlinedButton(
            onClick = {
                if (isSaved) viewModel.removeCentre(centre) else viewModel.saveCentre(centre)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (isSaved) "Remove from My Centres" else "Save to My Centres") }

        OutlinedButton(
            onClick = {
                viewModel.logVisit(centre)
                message = "Visit recorded!"
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("I visited this centre") }

        OutlinedButton(
            onClick = { viewModel.shareCentre(centre) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Recommend to community") }

        if (message.isNotEmpty()) Text(message, color = MaterialTheme.colorScheme.primary)
        if (shareMessage.isNotEmpty()) Text(shareMessage, color = MaterialTheme.colorScheme.primary)
    }
}
