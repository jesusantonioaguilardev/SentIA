package com.sentia.app.shared.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/**
 * Barra superior tranquila: mismo tono que el lienzo, título centrado.
 * El efecto vidrio (blur) de DESIGN.md queda fuera hasta validarlo en Android.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SentiaTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
        },
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = colors.background,
            scrolledContainerColor = colors.surfaceContainerLow,
            titleContentColor = colors.onSurface,
            navigationIconContentColor = colors.onSurfaceVariant,
            actionIconContentColor = colors.onSurfaceVariant,
        ),
    )
}
