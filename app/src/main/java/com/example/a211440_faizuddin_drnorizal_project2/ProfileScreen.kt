package com.example.a211440_faizuddin_drnorizal_project2

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon

@Composable
fun ProfileScreen(
    userData: UserData,
    viewModel: EcoFindViewModel
) {
    var name by remember(userData.userName) {
        mutableStateOf(userData.userName)
    }

    var selectedState by remember(userData.userState) {
        mutableStateOf(userData.userState)
    }

    var saved by remember { mutableStateOf(false) }

    var expanded by remember {
        mutableStateOf(false)
    }

    val malaysianStates = listOf(
        "Johor",
        "Kedah",
        "Kelantan",
        "Melaka",
        "Negeri Sembilan",
        "Pahang",
        "Pulau Pinang",
        "Perak",
        "Perlis",
        "Sabah",
        "Sarawak",
        "Selangor",
        "Terengganu",
        "Kuala Lumpur",
        "Labuan",
        "Putrajaya"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "My Profile",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Name",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it; saved = false },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Enter your name") },
            singleLine = true
        )

        Text(
            text = "Your State",
            style = MaterialTheme.typography.titleMedium
        )

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedTextField(
                value = selectedState.ifEmpty {
                    "Select your state"
                },
                onValueChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expanded = true
                    },
                readOnly = true,
                enabled = false,
                label = { Text("State") },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select state"
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable {
                        expanded = true
                    }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                },
                modifier = Modifier.fillMaxWidth(0.85f)
            ) {
                malaysianStates.forEach { state ->

                    DropdownMenuItem(
                        text = {
                            Text(state)
                        },
                        onClick = {
                            selectedState = state
                            saved = false
                            expanded = false
                        }
                    )
                }
            }
        }


        Text(
            text = "Appearance",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🌙  Dark mode",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge
            )
            Switch(
                checked = userData.darkMode,
                onCheckedChange = { viewModel.setDarkMode(it) }
            )
        }

        Button(
            onClick = {
                viewModel.updateProfile(name, selectedState)
                saved = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Profile")
        }

        if (saved) {
            Text("✅ Profile saved.", color = MaterialTheme.colorScheme.primary)
        }

    }
}