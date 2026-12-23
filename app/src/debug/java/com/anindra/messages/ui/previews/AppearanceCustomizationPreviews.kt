package com.anindra.messages.ui.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.anindra.messages.data.SettingsStore
import com.anindra.messages.data.UnreadBadgeStyle
import com.anindra.messages.data.WallpaperConfig
import com.anindra.messages.data.WallpaperPattern
import com.anindra.messages.ui.AppearanceCustomizationDialog
import com.anindra.messages.ui.AppearanceToggleRow
import com.anindra.messages.ui.PaletteSwatchChip
import com.anindra.messages.ui.PreviewBadge
import com.anindra.messages.ui.SectionLabel
import com.anindra.messages.ui.WallpaperLayer
import com.anindra.messages.ui.theme.AppColorPalette
import com.anindra.messages.ui.theme.MessagesTheme

@PreviewLightDark
@Preview(name = "Appearance customization dialog", showBackground = true, widthDp = 380)
@Composable
private fun AppearanceCustomizationDialogPreview() {
    val context = LocalContext.current
    MessagesTheme {
        AppearanceCustomizationDialog(
            settings = SettingsStore(context),
            currentFont = SettingsStore.FONT_SYSTEM,
            onSelectFont = {},
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Wallpaper pattern layer", showBackground = true, widthDp = 320)
@Composable
private fun WallpaperLayerPreview() {
    MessagesTheme {
        WallpaperLayer(
            config = WallpaperConfig(pattern = WallpaperPattern.DIAMONDS),
            modifier = Modifier.fillMaxWidth().height(160.dp)
        )
    }
}

@PreviewLightDark
@Preview(name = "Appearance helper controls", showBackground = true, widthDp = 320)
@Composable
private fun AppearanceHelpersPreview() {
    MessagesTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionLabel(text = "Appearance")
            AppearanceToggleRow(
                title = "Gradient bubbles",
                checked = true,
                testTag = "preview_toggle",
                onCheckedChange = {}
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                UnreadBadgeStyle.entries.forEach { style ->
                    PreviewBadge(count = 3, style = style)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppColorPalette.entries.take(3).forEach { palette ->
                    PaletteSwatchChip(
                        palette = palette,
                        selected = palette == AppColorPalette.DEFAULT,
                        onClick = {}
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Preview(name = "Failed message retry row", showBackground = true, widthDp = 360)
@Composable
private fun FailedMessageRowPreview() {
    MessagesTheme {
        com.anindra.messages.ui.FailedMessageRow(
            messageId = 1L,
            overrideReason = com.anindra.messages.sms.SendFailureReason.NO_SERVICE,
            onRetry = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Wallpaper pattern preview card", showBackground = true)
@Composable
private fun WallpaperPatternPreviewCardPreview() {
    MessagesTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
            com.anindra.messages.ui.WallpaperPatternPreviewCard(
                pattern = WallpaperPattern.AURORA,
                label = "Aurora",
                selected = true,
                testTag = "preview_aurora",
                onClick = {}
            )
            com.anindra.messages.ui.WallpaperPatternPreviewCard(
                pattern = WallpaperPattern.WAVES,
                label = "Waves",
                selected = false,
                testTag = "preview_waves",
                onClick = {}
            )
        }
    }
}
