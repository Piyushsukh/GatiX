
package com.gatix.presentation.home.components

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.gatix.data.local.StationData
import com.gatix.domain.model.RailwayStation

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StationAutocompleteField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onStationSelected: (RailwayStation) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }
    var isEditable by remember { mutableStateOf(true) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val suggestions = remember(value) {
        if (value.isBlank()) {
            emptyList()
        } else {
            StationData.stations.filter { station ->
                station.name.contains(value, ignoreCase = true) ||
                        station.code.contains(value, ignoreCase = true) ||
                        station.city.contains(value, ignoreCase = true)
            }.take(5)
        }
    }

    val keyboardVisible = WindowInsets.isImeVisible

    LaunchedEffect(keyboardVisible) {
        if (!keyboardVisible) {
            expanded = false
        }
    }

    val showSuggestions =
        expanded &&
                isFocused &&
                isEditable &&
                suggestions.isNotEmpty()

    ExposedDropdownMenuBox(
        expanded = showSuggestions,
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { newValue ->
                onValueChange(newValue)
                expanded = true
            },
            readOnly = !isEditable,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(
                    type = ExposedDropdownMenuAnchorType.PrimaryEditable
                )
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused

                    if (focusState.isFocused) {
                        isEditable = true
                    }
                },
            label = { Text(label) },
            placeholder = {
                Text("Search station name or code")
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = showSuggestions
                )
            }
        )

        ExposedDropdownMenu(
            expanded = showSuggestions,
            onDismissRequest = {
                expanded = false
            }
        ) {
            suggestions.forEach { station ->
                DropdownMenuItem(
                    text = {
                        ListItem(
                            headlineContent = {
                                Text(station.name)
                            },
                            supportingContent = {
                                Text("${station.code} • ${station.city}")
                            }
                        )
                    },
                    onClick = {
                        onStationSelected(station)
                        isEditable = false
                        expanded = false

                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                )
            }
        }
    }
}
