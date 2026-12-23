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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import com.anindra.messages.ui.theme.AppColorPalette
import com.anindra.messages.ui.theme.AppFonts
import com.anindra.messages.ui.theme.incomingBubble
import com.anindra.messages.ui.theme.outgoingBubble

/**
 * Spacious M3 Expressive design studio dialog for customizing fonts, numerals,
 * wallpapers, gradients, frosted bars, scroll pills, density, preview lines,
 * avatar shape, unread badge style, and launcher icon.
 */
@Composable
fun AppearanceCustomizationDialog(
    settings: SettingsStore,
    currentFont: String,
    onSelectFont: (String) -> Unit,
    onSelectPalette: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var font by remember(currentFont) { mutableStateOf(currentFont) }
    var colorPalette by remember { mutableStateOf(settings.appColorPalette) }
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = cs.surfaceContainerHigh,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 760.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(cs.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = cs.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.appearance_customize_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = appearanceFontLabel(font),
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.primary,
                            fontFamily = AppFonts.familyFor(font)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.common_close))
                    }
                }

                val contentScroll = rememberScrollState()
                val isCompactPreview by remember { derivedStateOf { contentScroll.value > 24 } }
                val previewVerticalPad by animateDpAsState(
                    targetValue = if (isCompactPreview) 8.dp else 14.dp,
                    label = "preview_pad"
                )
                val previewRowGap by animateDpAsState(
                    targetValue = if (isCompactPreview) 6.dp else 10.dp,
                    label = "preview_gap"
                )
                val isDark = cs.background.luminance() < 0.5f

                // Sticky live dual-bubble preview strip pinned above scrolling options
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = cs.surfaceContainerLowest,
                    border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = previewVerticalPad)) {
                        if (wallpaper.hasVisual) {
                            WallpaperLayer(config = wallpaper, modifier = Modifier.matchParentSize())
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(previewRowGap)
                        ) {
                            // Incoming row with avatar + badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (isCompactPreview) 32.dp else 38.dp)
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
                                    Surface(
                                        shape = RoundedCornerShape(
                                            topStart = 6.dp,
                                            topEnd = 18.dp,
                                            bottomEnd = 18.dp,
                                            bottomStart = 18.dp
                                        ),
                                        color = cs.incomingBubble
                                    ) {
                                        Text(
                                            text = stringResource(R.string.appearance_preview_sample),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = cs.onSurface,
                                            fontFamily = AppFonts.familyFor(font),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                PreviewBadge(count = 3, style = badgeStyle)
                            }
                            // Outgoing bubble preview with mode-matched palette swatch + contrast-safe ink
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                val activePalette = AppColorPalette.fromKey(colorPalette)
                                val previewBg = if (isDark) activePalette.darkContainerSwatch else activePalette.lightContainerSwatch
                                val previewPartner = previewBg.gradientPartner()
                                val previewInk = if (gradientBubbles) {
                                    contrastInkForColors(previewBg, previewPartner)
                                } else {
                                    if (isDark) activePalette.darkScheme().onPrimaryContainer
                                    else activePalette.lightScheme().onPrimaryContainer
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 18.dp,
                                                topEnd = 18.dp,
                                                bottomEnd = 6.dp,
                                                bottomStart = 18.dp
                                            )
                                        )
                                        .then(
                                            if (gradientBubbles) {
                                                Modifier.background(
                                                    Brush.linearGradient(
                                                        listOf(previewBg, previewPartner)
                                                    )
                                                )
                                            } else {
                                                Modifier.background(previewBg)
                                            }
                                        )
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = "أهلاً بك · ${formatNumerals("12:30", numeralStyle)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = previewInk,
                                        fontFamily = AppFonts.familyFor(font)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(contentScroll)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    // Card: Color Palette
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cs.surface,
                        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SectionLabel(stringResource(R.string.appearance_palette_title))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AppColorPalette.entries.forEach { p ->
                                    val selected = colorPalette == p.key
                                    PaletteSwatchChip(
                                        palette = p,
                                        selected = selected,
                                        onClick = {
                                            colorPalette = p.key
                                            settings.appColorPalette = p.key
                                            onSelectPalette?.invoke(p.key)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Card 1: Fonts & Numerals
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cs.surface,
                        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SectionLabel(stringResource(R.string.settings_font_title))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AppFonts.options.forEach { key ->
                                    val selected = font == key
                                    val family = AppFonts.familyFor(key)
                                    Surface(
                                        onClick = {
                                            font = key
                                            onSelectFont(key)
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) cs.primaryContainer else cs.surfaceContainerLow,
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier.testTag("appearance_font_$key")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "أبجد · Abc",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFamily = family,
                                                color = if (selected) cs.onPrimaryContainer else cs.onSurface
                                            )
                                            Text(
                                                text = appearanceFontLabel(key),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = family,
                                                color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.3f))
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
                        }
                    }

                    // Card 2: Wallpaper & Effects
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cs.surface,
                        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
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
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                WallpaperPattern.entries.forEach { pattern ->
                                    val isSelected = wallpaper.imagePath.isBlank() && wallpaper.pattern == pattern
                                    WallpaperPatternPreviewCard(
                                        pattern = pattern,
                                        label = wallpaperPatternLabel(pattern),
                                        selected = isSelected,
                                        opacityPercent = wallpaper.patternOpacityPercent,
                                        testTag = "appearance_pattern_${pattern.key}",
                                        onClick = {
                                            if (wallpaper.imagePath.isNotBlank()) {
                                                WallpaperStore.clearImage(context, "global")
                                            }
                                            wallpaper = wallpaper.copy(imagePath = "", pattern = pattern)
                                            settings.globalWallpaper = wallpaper
                                        }
                                    )
                                }
                            }
                            if (wallpaper.imagePath.isBlank() && wallpaper.pattern != WallpaperPattern.NONE) {
                                Text(
                                    text = stringResource(R.string.appearance_wallpaper_opacity, wallpaper.patternOpacityPercent).inAppNumerals(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = cs.onSurfaceVariant
                                )
                                Slider(
                                    value = wallpaper.patternOpacityPercent.toFloat(),
                                    onValueChange = { wallpaper = wallpaper.copy(patternOpacityPercent = it.toInt()) },
                                    onValueChangeFinished = { settings.globalWallpaper = wallpaper },
                                    valueRange = 20f..100f
                                )
                            }
                            if (wallpaper.imagePath.isNotBlank()) {
                                Text(
                                    text = stringResource(R.string.appearance_wallpaper_dim, wallpaper.dimPercent).inAppNumerals(),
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
                                        text = stringResource(R.string.appearance_wallpaper_blur, wallpaper.blurDp).inAppNumerals(),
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
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.3f))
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
                        }
                    }

                    // Card 3: Inbox Layout, Avatars, Badges & Launcher Icon
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cs.surface,
                        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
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
                                            .clip(RoundedCornerShape(14.dp))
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
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(iconPreviewContainer(style))
                                                .border(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) cs.primary else cs.outlineVariant,
                                                    shape = RoundedCornerShape(14.dp)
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
                    }
                    Spacer(Modifier.height(4.dp))
                }

                // Bottom CTA bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("appearance_done_button")
                    ) {
                        Text(stringResource(R.string.common_ok))
                    }
                }
            }
        }
    }
}

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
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
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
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
    WallpaperPattern.AURORA -> stringResource(R.string.appearance_pattern_aurora)
    WallpaperPattern.WAVES -> stringResource(R.string.appearance_pattern_waves)
    WallpaperPattern.SPARKLES -> stringResource(R.string.appearance_pattern_sparkles)
    WallpaperPattern.BLOBS -> stringResource(R.string.appearance_pattern_blobs)
    WallpaperPattern.GEOMETRIC -> stringResource(R.string.appearance_pattern_geometric)
    WallpaperPattern.GRAIN -> stringResource(R.string.appearance_pattern_grain)
}

@Composable
internal fun WallpaperPatternPreviewCard(
    pattern: WallpaperPattern,
    label: String,
    selected: Boolean,
    opacityPercent: Int = 100,
    testTag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) cs.primaryContainer.copy(alpha = 0.45f) else cs.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .width(82.dp)
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(cs.surfaceContainerLowest),
                contentAlignment = Alignment.Center
            ) {
                if (pattern != WallpaperPattern.NONE) {
                    WallpaperLayer(
                        config = WallpaperConfig(
                            pattern = pattern,
                            patternOpacityPercent = opacityPercent
                        ),
                        modifier = Modifier.matchParentSize()
                    )
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(cs.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = cs.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) cs.primary else cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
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

@Composable
internal fun PaletteSwatchChip(
    palette: AppColorPalette,
    selected: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) cs.primaryContainer else cs.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("appearance_palette_${palette.key}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(palette.lightSwatch, palette.darkSwatch)
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = paletteLabel(palette),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) cs.onPrimaryContainer else cs.onSurface
            )
        }
    }
}

@Composable
internal fun paletteLabel(palette: AppColorPalette): String = when (palette) {
    AppColorPalette.DEFAULT -> stringResource(R.string.palette_blue)
    AppColorPalette.EMERALD -> stringResource(R.string.palette_emerald)
    AppColorPalette.VIOLET -> stringResource(R.string.palette_violet)
    AppColorPalette.CORAL -> stringResource(R.string.palette_coral)
    AppColorPalette.ROSE -> stringResource(R.string.palette_rose)
    AppColorPalette.TEAL -> stringResource(R.string.palette_teal)
    AppColorPalette.AMBER -> stringResource(R.string.palette_amber)
}

