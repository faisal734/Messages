package com.anindra.messages.ui

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anindra.messages.AppIconManager
import com.anindra.messages.R
import com.anindra.messages.data.AppIconStyle
import com.anindra.messages.data.AvatarShapeStyle
import com.anindra.messages.data.ListDensity
import com.anindra.messages.data.SettingsStore
import com.anindra.messages.data.UnreadBadgeStyle
import com.anindra.messages.data.WallpaperConfig
import com.anindra.messages.data.WallpaperPattern
import com.anindra.messages.data.WallpaperStore
import com.anindra.messages.ui.theme.AppFonts
import com.anindra.messages.ui.theme.outgoingBubble

/**
 * Full global design customization dialog wiring all 9 design features:
 * Arabic/custom fonts, global chat wallpaper (Photo Picker + patterns + dim/blur),
 * gradient bubbles, frosted bars, floating scroll date pill, list density,
 * preview lines, avatar shape, unread badge style, and selectable launcher icon.
 */
@Composable
fun AppearanceCustomizationDialog(
    settings: SettingsStore,
    currentFont: String,
    onSelectFont: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var font by remember(currentFont) { mutableStateOf(currentFont) }
    var avatarShape by remember { mutableStateOf(settings.avatarShape) }
    var listDensity by remember { mutableStateOf(settings.listDensity) }
    var previewLines by remember { mutableStateOf(settings.previewLines) }
    var badgeStyle by remember { mutableStateOf(settings.unreadBadgeStyle) }
    var gradientBubbles by remember { mutableStateOf(settings.gradientBubblesEnabled) }
    var frostedBars by remember { mutableStateOf(settings.frostedBarsEnabled) }
    var floatingDatePill by remember { mutableStateOf(settings.floatingDatePillEnabled) }
    var iconStyle by remember { mutableStateOf(settings.appIconStyle) }
    var numeralStyle by remember { mutableStateOf(settings.numeralStyle) }
    var wallpaper by remember { mutableStateOf(settings.globalWallpaper) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = WallpaperStore.saveImage(context, uri, "global")
            if (saved != null) {
                wallpaper = wallpaper.copy(imagePath = saved)
                settings.globalWallpaper = wallpaper
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = cs.primary)
                Text(stringResource(R.string.appearance_customize_title))
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live preview strip showing wallpaper, gradient bubble, avatar shape, and badge style.
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = cs.surfaceContainerLow,
                    border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().height(110.dp)
                ) {
                    Box {
                        if (wallpaper.hasVisual) {
                            WallpaperLayer(config = wallpaper, modifier = Modifier.matchParentSize())
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.Center)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(cs.primaryContainer, avatarShape.toComposeShape()),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "أ",
                                        color = cs.onPrimaryContainer,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = AppFonts.familyFor(font)
                                    )
                                }
                                val previewBg = cs.outgoingBubble
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .then(
                                            if (gradientBubbles) {
                                                Modifier.background(
                                                    Brush.linearGradient(
                                                        listOf(previewBg, previewBg.gradientPartner())
                                                    )
                                                )
                                            } else {
                                                Modifier.background(previewBg)
                                            }
                                        )
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.appearance_preview_sample),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = cs.onPrimaryContainer,
                                        fontFamily = AppFonts.familyFor(font)
                                    )
                                }
                            }
                            PreviewBadge(count = 3, style = badgeStyle)
                        }
                    }
                }

                // 1. Font Picker (including Arabic Google Fonts)
                SectionLabel(stringResource(R.string.settings_font_title))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppFonts.options.forEach { key ->
                        FilterChip(
                            selected = font == key,
                            onClick = {
                                font = key
                                onSelectFont(key)
                            },
                            label = {
                                Text(
                                    text = appearanceFontLabel(key),
                                    fontFamily = AppFonts.familyFor(key)
                                )
                            },
                            modifier = Modifier.testTag("appearance_font_$key")
                        )
                    }
                }

                // 1b. Numeral display style (English default / Arabic)
                SectionLabel(stringResource(R.string.numeral_style_title))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = numeralStyle == SettingsStore.NUMERAL_ENGLISH,
                        onClick = {
                            numeralStyle = SettingsStore.NUMERAL_ENGLISH
                            settings.numeralStyle = SettingsStore.NUMERAL_ENGLISH
                        },
                        label = { Text(stringResource(R.string.numeral_style_english)) },
                        modifier = Modifier.testTag("appearance_numeral_english")
                    )
                    FilterChip(
                        selected = numeralStyle == SettingsStore.NUMERAL_ARABIC,
                        onClick = {
                            numeralStyle = SettingsStore.NUMERAL_ARABIC
                            settings.numeralStyle = SettingsStore.NUMERAL_ARABIC
                        },
                        label = { Text(stringResource(R.string.numeral_style_arabic)) },
                        modifier = Modifier.testTag("appearance_numeral_arabic")
                    )
                }
                Text(
                    text = formatNumerals("12:30 · 2026/12/21", numeralStyle),
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant
                )

                // 2. Global Chat Wallpaper (Photo Picker + geometric patterns + dim + blur)
                SectionLabel(stringResource(R.string.appearance_wallpaper_title))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("appearance_wallpaper_pick")
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.appearance_wallpaper_pick))
                    }
                    if (wallpaper.imagePath.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                WallpaperStore.clearImage(context, "global")
                                wallpaper = wallpaper.copy(imagePath = "")
                                settings.globalWallpaper = wallpaper
                            },
                            modifier = Modifier.testTag("appearance_wallpaper_clear")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.appearance_wallpaper_clear))
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WallpaperPattern.entries.forEach { pattern ->
                        FilterChip(
                            selected = wallpaper.imagePath.isBlank() && wallpaper.pattern == pattern,
                            onClick = {
                                if (wallpaper.imagePath.isNotBlank()) {
                                    WallpaperStore.clearImage(context, "global")
                                }
                                wallpaper = wallpaper.copy(imagePath = "", pattern = pattern)
                                settings.globalWallpaper = wallpaper
                            },
                            label = { Text(wallpaperPatternLabel(pattern)) },
                            modifier = Modifier.testTag("appearance_pattern_${pattern.key}")
                        )
                    }
                }
                if (wallpaper.imagePath.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.appearance_wallpaper_dim, wallpaper.dimPercent),
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant
                    )
                    Slider(
                        value = wallpaper.dimPercent.toFloat(),
                        onValueChange = { wallpaper = wallpaper.copy(dimPercent = it.toInt()) },
                        onValueChangeFinished = { settings.globalWallpaper = wallpaper },
                        valueRange = 0f..80f
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Text(
                            text = stringResource(R.string.appearance_wallpaper_blur, wallpaper.blurDp),
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.onSurfaceVariant
                        )
                        Slider(
                            value = wallpaper.blurDp.toFloat(),
                            onValueChange = { wallpaper = wallpaper.copy(blurDp = it.toInt()) },
                            onValueChangeFinished = { settings.globalWallpaper = wallpaper },
                            valueRange = 0f..24f
                        )
                    }
                }

                // 3. Visual toggles: Gradient bubbles, Frosted bars, Floating scroll date pill
                AppearanceToggleRow(
                    title = stringResource(R.string.appearance_gradient_bubbles),
                    checked = gradientBubbles,
                    testTag = "appearance_toggle_gradient",
                    onCheckedChange = {
                        gradientBubbles = it
                        settings.gradientBubblesEnabled = it
                    }
                )
                AppearanceToggleRow(
                    title = stringResource(R.string.appearance_frosted_bars),
                    checked = frostedBars,
                    testTag = "appearance_toggle_frosted",
                    onCheckedChange = {
                        frostedBars = it
                        settings.frostedBarsEnabled = it
                    }
                )
                AppearanceToggleRow(
                    title = stringResource(R.string.appearance_floating_date),
                    checked = floatingDatePill,
                    testTag = "appearance_toggle_date_pill",
                    onCheckedChange = {
                        floatingDatePill = it
                        settings.floatingDatePillEnabled = it
                    }
                )

                // 4. List Density & Preview Lines
                SectionLabel(stringResource(R.string.appearance_density_title))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ListDensity.entries.forEach { d ->
                        FilterChip(
                            selected = listDensity == d,
                            onClick = {
                                listDensity = d
                                settings.listDensity = d
                            },
                            label = { Text(listDensityLabel(d)) },
                            modifier = Modifier.testTag("appearance_density_${d.key}")
                        )
                    }
                }
                SectionLabel(stringResource(R.string.appearance_preview_lines_title))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2).forEach { count ->
                        FilterChip(
                            selected = previewLines == count,
                            onClick = {
                                previewLines = count
                                settings.previewLines = count
                            },
                            label = { Text(stringResource(R.string.appearance_preview_lines_count, count)) },
                            modifier = Modifier.testTag("appearance_lines_$count")
                        )
                    }
                }

                // 5. Avatar Shape
                SectionLabel(stringResource(R.string.appearance_avatar_shape_title))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvatarShapeStyle.entries.forEach { shape ->
                        FilterChip(
                            selected = avatarShape == shape,
                            onClick = {
                                avatarShape = shape
                                settings.avatarShape = shape
                            },
                            label = { Text(avatarShapeLabel(shape)) },
                            modifier = Modifier.testTag("appearance_avatar_${shape.key}")
                        )
                    }
                }

                // 6. Unread Badge Style
                SectionLabel(stringResource(R.string.appearance_badge_style_title))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UnreadBadgeStyle.entries.forEach { style ->
                        FilterChip(
                            selected = badgeStyle == style,
                            onClick = {
                                badgeStyle = style
                                settings.unreadBadgeStyle = style
                            },
                            label = { Text(badgeStyleLabel(style)) },
                            modifier = Modifier.testTag("appearance_badge_${style.key}")
                        )
                    }
                }

                // 7. Selectable App Icon (activity-alias)
                SectionLabel(stringResource(R.string.appearance_app_icon_title))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppIconStyle.entries.forEach { style ->
                        val selected = iconStyle == style
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    iconStyle = style
                                    settings.appIconStyle = style
                                    AppIconManager.apply(context, style)
                                }
                                .padding(6.dp)
                                .testTag("appearance_icon_${style.key}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(iconPreviewContainer(style))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) cs.primary else cs.outlineVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = iconPreviewInk(style),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = appIconLabel(style),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) cs.primary else cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("appearance_done_button")
            ) {
                Text(stringResource(R.string.common_ok))
            }
        }
    )
}

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
internal fun AppearanceToggleRow(
    title: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
internal fun PreviewBadge(count: Int, style: UnreadBadgeStyle) {
    val cs = MaterialTheme.colorScheme
    when (style) {
        UnreadBadgeStyle.DOT -> Box(Modifier.size(10.dp).background(cs.primary, CircleShape))
        UnreadBadgeStyle.OUTLINED -> Box(
            modifier = Modifier
                .border(1.5.dp, cs.primary, CircleShape)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = cs.primary)
        }
        UnreadBadgeStyle.PILL -> Box(
            modifier = Modifier
                .background(cs.primary, RoundedCornerShape(999.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = cs.onPrimary)
        }
        UnreadBadgeStyle.CIRCLE -> Box(
            modifier = Modifier
                .size(20.dp)
                .background(cs.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = cs.onPrimary)
        }
    }
}

@Composable
private fun appearanceFontLabel(key: String): String = when (key) {
    SettingsStore.FONT_DM_SANS -> stringResource(R.string.font_dm_sans)
    SettingsStore.FONT_INTER -> stringResource(R.string.font_inter)
    SettingsStore.FONT_FIGTREE -> stringResource(R.string.font_figtree)
    SettingsStore.FONT_POPPINS -> stringResource(R.string.font_poppins)
    SettingsStore.FONT_CAIRO -> stringResource(R.string.font_cairo)
    SettingsStore.FONT_IBM_PLEX_ARABIC -> stringResource(R.string.font_ibm_plex_arabic)
    SettingsStore.FONT_TAJAWAL -> stringResource(R.string.font_tajawal)
    else -> stringResource(R.string.font_system)
}

@Composable
internal fun wallpaperPatternLabel(pattern: WallpaperPattern): String = when (pattern) {
    WallpaperPattern.NONE -> stringResource(R.string.appearance_pattern_none)
    WallpaperPattern.DOTS -> stringResource(R.string.appearance_pattern_dots)
    WallpaperPattern.GRID -> stringResource(R.string.appearance_pattern_grid)
    WallpaperPattern.DIAGONAL -> stringResource(R.string.appearance_pattern_diagonal)
    WallpaperPattern.DIAMONDS -> stringResource(R.string.appearance_pattern_diamonds)
}

@Composable
private fun listDensityLabel(density: ListDensity): String = when (density) {
    ListDensity.COMPACT -> stringResource(R.string.appearance_density_compact)
    ListDensity.DEFAULT -> stringResource(R.string.appearance_density_default)
    ListDensity.COZY -> stringResource(R.string.appearance_density_cozy)
}

@Composable
private fun avatarShapeLabel(shape: AvatarShapeStyle): String = when (shape) {
    AvatarShapeStyle.CIRCLE -> stringResource(R.string.appearance_avatar_circle)
    AvatarShapeStyle.SQUIRCLE -> stringResource(R.string.appearance_avatar_squircle)
    AvatarShapeStyle.ROUNDED -> stringResource(R.string.appearance_avatar_rounded)
    AvatarShapeStyle.HEXAGON -> stringResource(R.string.appearance_avatar_hexagon)
}

@Composable
private fun badgeStyleLabel(style: UnreadBadgeStyle): String = when (style) {
    UnreadBadgeStyle.PILL -> stringResource(R.string.appearance_badge_pill)
    UnreadBadgeStyle.CIRCLE -> stringResource(R.string.appearance_badge_circle)
    UnreadBadgeStyle.DOT -> stringResource(R.string.appearance_badge_dot)
    UnreadBadgeStyle.OUTLINED -> stringResource(R.string.appearance_badge_outlined)
}

@Composable
private fun appIconLabel(style: AppIconStyle): String = when (style) {
    AppIconStyle.DEFAULT -> stringResource(R.string.appearance_icon_default)
    AppIconStyle.AMOLED -> stringResource(R.string.appearance_icon_amoled)
    AppIconStyle.PASTEL -> stringResource(R.string.appearance_icon_pastel)
    AppIconStyle.MONO -> stringResource(R.string.appearance_icon_mono)
}

@Composable
private fun iconPreviewContainer(style: AppIconStyle) = when (style) {
    AppIconStyle.DEFAULT -> MaterialTheme.colorScheme.primary
    AppIconStyle.AMOLED -> MaterialTheme.colorScheme.scrim
    AppIconStyle.PASTEL -> MaterialTheme.colorScheme.primaryContainer
    AppIconStyle.MONO -> MaterialTheme.colorScheme.surfaceContainerHighest
}

@Composable
private fun iconPreviewInk(style: AppIconStyle) = when (style) {
    AppIconStyle.DEFAULT -> MaterialTheme.colorScheme.onPrimary
    AppIconStyle.AMOLED -> MaterialTheme.colorScheme.primary
    AppIconStyle.PASTEL -> MaterialTheme.colorScheme.onPrimaryContainer
    AppIconStyle.MONO -> MaterialTheme.colorScheme.onSurface
}
