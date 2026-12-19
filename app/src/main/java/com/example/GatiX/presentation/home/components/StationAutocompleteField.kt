package com.gatix.presentation.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import com.gatix.domain.model.RailwayStation

/**
 * Reusable station autocomplete field.
 * Typing query and selected station are kept strictly separate so station codes
 * and parentheses are only displayed after a valid station is selected.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StationAutocompleteField(
    label: String,
    query: String,
    selectedStation: RailwayStation?,
    suggestions: List<RailwayStation>,
    onQueryChange: (String) -> Unit,
    onStationSelected: (RailwayStation) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val keyboardVisible = WindowInsets.isImeVisible

    LaunchedEffect(keyboardVisible) {
        if (!keyboardVisible) {
            expanded = false
        }
    }

    LaunchedEffect(isFocused) {
        if (!isFocused) {
            expanded = false
        }
    }

    val displayText = if (isFocused) {
        query
    } else {
        selectedStation?.displayName ?: query
    }

    val showSuggestions =
        expanded &&
            isFocused &&
            selectedStation == null &&
            suggestions.isNotEmpty()

    ExposedDropdownMenuBox(
        expanded = showSuggestions,
        onExpandedChange = { shouldExpand ->
            expanded = shouldExpand && isFocused
        },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = displayText,
            onValueChange = { newValue ->
                onQueryChange(newValue)
                expanded = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(type = ExposedDropdownMenuAnchorType.PrimaryEditable)
                .onFocusChanged { focusState ->
                    val becameFocused = focusState.isFocused && !isFocused
                    isFocused = focusState.isFocused
                    if (becameFocused && selectedStation == null && query.isNotBlank()) {
                        expanded = true
                    }
                    if (!focusState.isFocused) {
                        expanded = false
                    }
                },
            label = { Text(label) },
            placeholder = { Text("Search station name, code, or city") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Train,
                    contentDescription = null,
                    tint = if (selectedStation != null) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            },
            trailingIcon = {
                if (query.isNotEmpty() || selectedStation != null) {
                    IconButton(
                        onClick = {
                            onClear()
                            expanded = false
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear station"
                        )
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        ExposedDropdownMenu(
            expanded = showSuggestions,
            onDismissRequest = { expanded = false }
        ) {
            suggestions.forEach { station ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = station.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${station.code} • ${station.city}${if (station.state.isNotBlank()) ", ${station.state}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = {
                        onStationSelected(station)
                        expanded = false
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                )
            }
        }
    }
}
