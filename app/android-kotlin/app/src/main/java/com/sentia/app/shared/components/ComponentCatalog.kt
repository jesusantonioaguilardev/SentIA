package com.sentia.app.shared.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.sentia.app.shared.layout.ConstrainedContent
import com.sentia.app.shared.layout.ListDetailLayout
import com.sentia.app.shared.layout.ProvideWindowSize
import com.sentia.app.shared.layout.ResponsiveGrid
import com.sentia.app.shared.layout.currentWindowSize

/**
 * Catálogo de componentes compartidos para revisarlos de un vistazo en las
 * previews de Android Studio: claro y oscuro, y en varios tamaños de ventana.
 * Los textos son de muestra (`catalog_*`) y no se usan en pantallas reales.
 */
@Composable
internal fun ComponentCatalog() {
    Scaffold(topBar = { SentiaTopBar(title = stringResource(R.string.catalog_title)) }) { padding ->
        ConstrainedContent(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier.padding(vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                LayoutSection()
                Section(R.string.catalog_section_buttons) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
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
                }
                Section(R.string.catalog_section_fields) {
                    SentiaTextField(
                        value = "",
                        onValueChange = {},
                        placeholder = stringResource(R.string.catalog_field_placeholder),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SentiaTextField(
                        value = stringResource(R.string.catalog_field_value),
                        onValueChange = {},
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SentiaTextField(
                        value = stringResource(R.string.catalog_field_value),
                        onValueChange = {},
                        errorText = stringResource(R.string.catalog_field_error),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Section(R.string.catalog_section_cards) {
                    val tones = SentiaCardTone.entries
                    ResponsiveGrid(itemCount = tones.size) { index ->
                        SentiaCard(tone = tones[index], modifier = Modifier.fillMaxWidth()) {
                            Text(
                                stringResource(R.string.catalog_card_title),
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Text(
                                stringResource(R.string.catalog_card_body),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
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
                    // FlowRow: con texto grande los chips bajan de línea en vez de cortarse.
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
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
}

/** Muestra la clase de ventana resuelta y el patrón lista + detalle. */
@Composable
private fun LayoutSection() {
    val window = currentWindowSize
    Section(R.string.catalog_section_layout) {
        Text(
            text = stringResource(R.string.catalog_window_class, window.width.name, window.height.name),
            style = MaterialTheme.typography.bodyMedium,
        )
        ListDetailLayout(
            showDetail = false,
            list = {
                SentiaCard(modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.catalog_list_pane), style = MaterialTheme.typography.bodyMedium)
                }
            },
            detail = {
                SentiaCard(tone = SentiaCardTone.CALM, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.catalog_detail_pane), style = MaterialTheme.typography.bodyMedium)
                }
            },
        )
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

@Composable
private fun CatalogPreview(themeMode: ThemeMode = ThemeMode.LIGHT) {
    SentiaTheme(themeMode = themeMode) { ProvideWindowSize { ComponentCatalog() } }
}

@Preview(name = "Claro", heightDp = CATALOG_HEIGHT_DP)
@Composable
private fun CatalogLightPreview() = CatalogPreview()

@Preview(name = "Oscuro (por validar, ADR-0008)", heightDp = CATALOG_HEIGHT_DP)
@Composable
private fun CatalogDarkPreview() = CatalogPreview(ThemeMode.DARK)

// Tamaños de docs/04 §Responsive más plegable y texto grande. Los dp son del
// tamaño de ventana simulado, no valores de layout.
@Preview(name = "Teléfono 360×640", widthDp = 360, heightDp = 640)
@Preview(name = "Teléfono 412×915", widthDp = 412, heightDp = 915)
@Preview(name = "Teléfono horizontal 915×412", widthDp = 915, heightDp = 412)
@Preview(name = "Plegable cerrado 344×882", widthDp = 344, heightDp = 882)
@Preview(name = "Plegable abierto 673×841", widthDp = 673, heightDp = 841)
@Preview(name = "Tablet 7\" 600×1024", widthDp = 600, heightDp = 1024)
@Preview(name = "Tablet 800×1280", widthDp = 800, heightDp = 1280)
@Preview(name = "Tablet horizontal 1280×800", widthDp = 1280, heightDp = 800)
@Preview(name = "Texto grande ×2 en 360×640", widthDp = 360, heightDp = 640, fontScale = 2f)
@Composable
private fun CatalogSizesPreview() = CatalogPreview()

private const val CATALOG_HEIGHT_DP = 1500
