package com.example.a211440_faizuddin_drnorizal_project2

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight

@Composable
fun RecyclingGuideScreen() {

    var itemInput by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Recycling Guide ♻️",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Find out how to properly recycle your items.",
            style = MaterialTheme.typography.bodyMedium
        )

        TextField(
            value = itemInput,
            onValueChange = { itemInput = it },
            label = { Text("Enter an item") },
            placeholder = { Text("e.g. plastic bottle") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                result = when (itemInput.trim().lowercase()) {

                    "plastic", "plastic bottle" ->
                        "Recyclable! Rinse and dry it first."

                    "paper", "newspaper", "cardboard" ->
                        "Recyclable! Keep it clean and dry."

                    "aluminium can", "aluminum can", "metal can" ->
                        "Recyclable! Empty the can first."

                    "glass", "glass bottle" ->
                        "Often recyclable. Check local centre rules."

                    "" ->
                        "Please enter an item first."

                    else ->
                        "No guide found for this item."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Check Item")
        }
        if (result.isNotEmpty()){
            if (result == "No guide found for this item." || result == "Please enter an item first."){
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = result,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = result,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }


        OutlinedButton(
            onClick = {
                itemInput = ""
                result = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clear")
        }
    }
}
