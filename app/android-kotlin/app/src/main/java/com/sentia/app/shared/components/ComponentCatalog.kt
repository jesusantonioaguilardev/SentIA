package com.sentia.app.shared.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sentia.app.R
import com.sentia.app.app.theme.SentiaTheme
import com.sentia.app.app.theme.Spacing
import com.sentia.app.app.theme.ThemeMode

/**
 * Catálogo de componentes compartidos para revisarlos de un vistazo en las
 * previews de Android Studio, en claro y en oscuro. Los textos son de
 * muestra (`catalog_*`) y no se usan en pantallas reales.
 */
@Composable
internal fun ComponentCatalog() {
    Scaffold(topBar = { SentiaTopBar(title = stringResource(R.string.catalog_title)) }) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(horizontal = Spacing.margin, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Section(R.string.catalog_section_buttons) {
                SentiaButton(stringResource(R.string.catalog_button_primary), onClick = {})
                SentiaButton(
                    stringResource(R.string.catalog_button_secondary),
                    onClick = {},
                    variant = SentiaButtonVariant.SECONDARY,
                )
                SentiaButton(
                    stringResource(R.string.catalog_button_ghost),
                    onClick = {},
                    variant = SentiaButtonVariant.GHOST,
                )
            }
            Section(R.string.catalog_section_fields) {
                SentiaTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = stringResource(R.string.catalog_field_placeholder),
                )
                SentiaTextField(
                    value = stringResource(R.string.catalog_field_value),
                    onValueChange = {},
                    singleLine = false,
                )
                SentiaTextField(
                    value = stringResource(R.string.catalog_field_value),
                    onValueChange = {},
                    errorText = stringResource(R.string.catalog_field_error),
                )
            }
            Section(R.string.catalog_section_cards) {
                SentiaCard {
                    Text(stringResource(R.string.catalog_card_title), style = MaterialTheme.typography.headlineSmall)
                    Text(stringResource(R.string.catalog_card_body), style = MaterialTheme.typography.bodyMedium)
                }
                SentiaCard(tone = SentiaCardTone.CALM) {
                    Text(stringResource(R.string.catalog_card_body), style = MaterialTheme.typography.bodyMedium)
                }
                SentiaCard(tone = SentiaCardTone.REFLECTIVE) {
                    Text(stringResource(R.string.catalog_card_body), style = MaterialTheme.typography.bodyMedium)
                }
            }
            Section(R.string.catalog_section_chat) {
                MessageBubble(
                    text = stringResource(R.string.catalog_bubble_user),
                    fromUser = true,
                    authorLabel = stringResource(R.string.chat_author_user),
                )
                MessageBubble(
                    text = stringResource(R.string.catalog_bubble_assistant),
                    fromUser = false,
                    authorLabel = stringResource(R.string.chat_author_assistant),
                )
                AiNotice(stringResource(R.string.catalog_ai_notice))
            }
            Section(R.string.catalog_section_chips) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    SentiaChip(stringResource(R.string.catalog_chip_calm), selected = true, onClick = {})
                    SentiaChip(
                        stringResource(R.string.catalog_chip_mindful),
                        selected = true,
                        onClick = {},
                        tone = SentiaChipTone.MINDFUL,
                    )
                    SentiaChip(stringResource(R.string.catalog_chip_unselected), selected = false, onClick = {})
                }
            }
            Section(R.string.catalog_section_progress) {
                SentiaProgressBar(progress = { CATALOG_PROGRESS })
                SentiaLoading()
            }
        }
    }
}

@Composable
private fun Section(title: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}

private const val CATALOG_PROGRESS = 0.375f

@Preview(name = "Claro", heightDp = CATALOG_HEIGHT_DP)
@Composable
private fun CatalogLightPreview() {
    SentiaTheme(themeMode = ThemeMode.LIGHT) { ComponentCatalog() }
}

@Preview(name = "Oscuro (por validar, ADR-0008)", heightDp = CATALOG_HEIGHT_DP)
@Composable
private fun CatalogDarkPreview() {
    SentiaTheme(themeMode = ThemeMode.DARK) { ComponentCatalog() }
}

private const val CATALOG_HEIGHT_DP = 1500
