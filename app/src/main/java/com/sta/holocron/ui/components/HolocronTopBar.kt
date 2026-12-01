package com.sta.holocron.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolocronTopBar(
    titulo: String,
    onVolver: (() -> Unit)? = null,
) {
    TopAppBar(
        title = {
            Text(
                text = titulo,
                color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
            )
        },
        navigationIcon = {
            if (onVolver != null) {
                TextButton(onClick = onVolver) {
                    Text("← Volver")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
        ),
    )
}
