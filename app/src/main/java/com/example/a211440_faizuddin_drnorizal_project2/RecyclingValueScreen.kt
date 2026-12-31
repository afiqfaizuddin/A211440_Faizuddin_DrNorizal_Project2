package com.example.a211440_faizuddin_drnorizal_project2

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun RecyclingValueScreen(viewModel: EcoFindViewModel) {

    val recycleLogs by viewModel.recycleLogs.collectAsState()

    val inputs = remember { mutableStateMapOf<String, String>() }
    var saved by remember { mutableStateOf(false) }

    val counts = recycleCategories.associate { it.name to (inputs[it.name]?.toIntOrNull() ?: 0) }
    val totalItems = counts.values.sum()
    val earnings = viewModel.calculateEarnings(counts)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Recycling Value 🧮",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Enter how many items you recycled and see how much you earned.",
            style = MaterialTheme.typography.bodyMedium
        )

        recycleCategories.forEach { category ->
            OutlinedTextField(
                value = inputs[category.name] ?: "",
                onValueChange = { text ->
                    inputs[category.name] = text.filter { it.isDigit() }.take(5)
                    saved = false
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("${category.emoji} ${category.name}") },
                supportingText = { Text("RM ${"%.2f".format(category.ratePerItem)} per item") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total items: $totalItems", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "You earn: RM ${"%.2f".format(earnings)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Button(
            onClick = {
                viewModel.logRecycling(counts)
                inputs.clear()
                saved = true
            },
            enabled = totalItems > 0,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save to My Record")
        }

        if (saved) {
            Text(
                "✅ Saved! Check your totals on Home and Profile.",
                color = MaterialTheme.colorScheme.primary
            )
        }

        OutlinedButton(
            onClick = { inputs.clear(); saved = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clear")
        }

        if (recycleLogs.isNotEmpty()) {
            Text("Recent Recycling", style = MaterialTheme.typography.titleMedium)
            recycleLogs.forEach { log ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.summary, style = MaterialTheme.typography.bodyMedium)
                            Text("${log.items} items", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            "+RM ${"%.2f".format(log.earned)}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
