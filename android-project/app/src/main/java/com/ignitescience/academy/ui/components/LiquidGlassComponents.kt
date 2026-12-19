package com.ignitescience.academy.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ignitescience.academy.ui.theme.CrimsonDanger
import com.ignitescience.academy.ui.theme.EmsDimens
import com.ignitescience.academy.ui.theme.LocalBrandPalette
import com.ignitescience.academy.ui.theme.LocalEmsColors
import com.ignitescience.academy.ui.theme.LocalIsDarkTheme

@Composable
fun LiquidBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val brand = LocalBrandPalette.current

    val baseBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF03050A),
                Color(0xFF060A16),
                Color(0xFF040711)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xFFF4F7FC),
                Color(0xFFEEF3FF),
                Color(0xFFF7FAFF)
            )
        )
    }

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(64.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBrush)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .offset(x = (-70).dp, y = (-50).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFF6366F1).copy(alpha = if (isDark) 0.28f else 0.20f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(310.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 90.dp, y = 130.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFF06B6D4).copy(alpha = if (isDark) 0.20f else 0.16f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = (-40).dp, y = 70.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFF9333EA).copy(alpha = if (isDark) 0.22f else 0.14f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        content()
    }
}

@Composable
fun LiquidGlassScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    drawBackground: Boolean = false,
    content: @Composable (PaddingValues) -> Unit
) {
    val scaffoldBlock: @Composable () -> Unit = {
        Scaffold(
            modifier = modifier,
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = topBar,
            bottomBar = bottomBar,
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            content = content
        )
    }

    if (drawBackground) {
        LiquidBackground(modifier = modifier) {
            scaffoldBlock()
        }
    } else {
        scaffoldBlock()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(EmsDimens.CardRadius),
    accentTint: Color? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val brand = LocalBrandPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "glass_card_scale"
    )

    val fillBrush = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xFF0F172A).copy(alpha = 0.72f),
                Color(0xFF0A0F1E).copy(alpha = 0.84f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.88f),
                Color(0xFFF2F6FF).copy(alpha = 0.78f)
            )
        )
    }

    val specularBorder = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = if (isDark) 0.20f else 0.96f),
            (accentTint ?: Color(0xFF6366F1)).copy(alpha = if (isDark) 0.26f else 0.16f)
        )
    )

    val clickableMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        Modifier
    }

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(
            modifier = modifier
                .scale(scale)
                .shadow(
                    elevation = if (isDark) 12.dp else 7.dp,
                    shape = shape,
                    ambientColor = (accentTint ?: brand.primary).copy(alpha = if (isDark) 0.28f else 0.14f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.08f)
                )
                .clip(shape)
                .background(fillBrush)
                .then(
                    if (accentTint != null) {
                        Modifier.background(accentTint.copy(alpha = if (isDark) 0.09f else 0.045f))
                    } else {
                        Modifier
                    }
                )
                .border(1.dp, specularBorder, shape)
                .animateContentSize(animationSpec = tween(220))
                .then(clickableMod)
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Standardized 44.dp touch-target Liquid Glass icon button with centered 20.dp icon.
 */
@Composable
fun LiquidGlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    containerTint: Color? = null,
    size: Dp = EmsDimens.TouchTargetMin,
    iconSize: Dp = EmsDimens.IconSize
) {
    val isDark = LocalIsDarkTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "icon_btn_scale"
    )
    val bgColor = containerTint?.copy(alpha = if (isDark) 0.18f else 0.10f)
        ?: if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF0F172A).copy(alpha = 0.05f)
    val borderColor = containerTint?.copy(alpha = if (isDark) 0.32f else 0.24f)
        ?: if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.78f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun liquidGlassTextFieldColors(): TextFieldColors {
    val isDark = LocalIsDarkTheme.current
    val emsColors = LocalEmsColors.current
    val container = if (isDark) Color(0xFF16223C).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.88f)
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = container,
        unfocusedContainerColor = container,
        disabledContainerColor = container.copy(alpha = 0.55f),
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = emsColors.glassBorder,
        disabledBorderColor = emsColors.divider,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedTrailingIconColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun LiquidGlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(EmsDimens.ControlRadius),
        colors = liquidGlassTextFieldColors(),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun LiquidGlassSectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (icon != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun LiquidGlassEmptyState(
    icon: ImageVector,
    message: String,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(EmsDimens.CardRadius),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LiquidGlassTopBar(
    title: String,
    subtitle: String? = null,
    isDarkMode: Boolean,
    isExportingPdf: Boolean = false,
    onMenuClick: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val brand = LocalBrandPalette.current
    val barBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF0B1224).copy(alpha = 0.90f),
                Color(0xFF131D36).copy(alpha = 0.80f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.92f),
                Color(0xFFF6F9FF).copy(alpha = 0.84f)
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(barBrush)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LiquidGlassIconButton(
                icon = Icons.Rounded.Menu,
                contentDescription = "Menu",
                onClick = onMenuClick
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = brand.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            LiquidGlassIconButton(
                icon = Icons.Rounded.Translate,
                contentDescription = "Language",
                onClick = onToggleLanguage
            )
            LiquidGlassIconButton(
                icon = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = "Theme",
                onClick = onToggleTheme
            )
        }
        if (isExportingPdf) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = brand.primary
            )
        } else {
            HorizontalDivider(
                thickness = 1.dp,
                color = if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFE2E8F0)
            )
        }
    }
}

data class LiquidNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun LiquidGlassBottomBar(
    items: List<LiquidNavItem>,
    currentRoute: String,
    onSelect: (String) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val brand = LocalBrandPalette.current
    val dockShape = RoundedCornerShape(24.dp)
    val pillShape = RoundedCornerShape(16.dp)

    val containerBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF0A0E1A).copy(alpha = 0.92f),
                Color(0xFF060913).copy(alpha = 0.96f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.92f),
                Color(0xFFF2F6FF).copy(alpha = 0.88f)
            )
        )
    }
    val inactiveColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val activePillBrush = if (isDark) {
        Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF0891B2)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF0891B2)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isDark) 16.dp else 12.dp,
                    shape = dockShape,
                    ambientColor = brand.primary.copy(alpha = if (isDark) 0.32f else 0.18f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.50f else 0.14f)
                )
                .clip(dockShape)
                .background(containerBrush)
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = if (isDark) 0.22f else 0.98f),
                            brand.primary.copy(alpha = if (isDark) 0.34f else 0.24f),
                            Color.White.copy(alpha = if (isDark) 0.22f else 0.98f)
                        )
                    ),
                    shape = dockShape
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.route
                val tintColor by animateColorAsState(
                    targetValue = if (selected) Color.White else inactiveColor,
                    animationSpec = tween(180),
                    label = "nav_tint"
                )
                val itemScale by animateFloatAsState(
                    targetValue = if (selected) 1f else 0.96f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "nav_scale"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .scale(itemScale)
                        .defaultMinSize(minHeight = 54.dp)
                        .clip(pillShape)
                        .then(
                            if (selected) {
                                Modifier
                                    .background(activePillBrush)
                                    .border(1.dp, Color.White.copy(alpha = 0.42f), pillShape)
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onSelect(item.route) }
                        .padding(vertical = 6.dp, horizontal = 3.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = tintColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        letterSpacing = (-0.2).sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = tintColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun LiquidGlassTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val brand = LocalBrandPalette.current
    val containerBrush = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xFF19243C).copy(alpha = 0.78f),
                Color(0xFF0E1629).copy(alpha = 0.88f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.92f),
                Color(0xFFF1F5FD).copy(alpha = 0.84f)
            )
        )
    }
    val activePillBrush = if (isDark) {
        Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF0891B2)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF0891B2)))
    }
    val inactiveColor = if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155)
    val outerShape = RoundedCornerShape(16.dp)
    val pillShape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(outerShape)
            .background(containerBrush)
            .border(
                width = 1.dp,
                color = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.96f),
                shape = outerShape
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, title ->
            val selected = selectedIndex == index
            val textColor by animateColorAsState(
                targetValue = if (selected) Color.White else inactiveColor,
                animationSpec = tween(180),
                label = "tab_text_color"
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(pillShape)
                    .then(
                        if (selected) {
                            Modifier
                                .background(activePillBrush)
                                .border(1.dp, Color.White.copy(alpha = 0.42f), pillShape)
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onSelect(index) }
                    .padding(horizontal = 6.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = textColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun LiquidGlassFab(
    onClick: () -> Unit,
    label: String? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.Add,
    contentDescription: String = label ?: "Add"
) {
    val isDark = LocalIsDarkTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "fab_scale"
    )

    val gradientColors = if (isDark) {
        listOf(Color(0xFF2563EB), Color(0xFF4F46E5))
    } else {
        listOf(Color(0xFF1D4ED8), Color(0xFF4338CA))
    }
    val shape = RoundedCornerShape(18.dp)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = Color(0xFF2563EB),
                spotColor = Color(0xFF1D4ED8)
            )
            .clip(shape)
            .background(Brush.linearGradient(gradientColors))
            .border(1.5.dp, Color.White.copy(alpha = 0.45f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(
                horizontal = if (label.isNullOrBlank()) 16.dp else 18.dp,
                vertical = 14.dp
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
        if (!label.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LiquidGlassAddIconButton(
    onClick: () -> Unit,
    contentDescription: String = "Add",
    size: Dp = EmsDimens.TouchTargetMin,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val gradientColors = if (isDark) {
        listOf(Color(0xFF2563EB), Color(0xFF4F46E5))
    } else {
        listOf(Color(0xFF1D4ED8), Color(0xFF2563EB))
    }
    val shape = RoundedCornerShape(12.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .shadow(6.dp, shape, ambientColor = Color(0xFF2563EB), spotColor = Color(0xFF1D4ED8))
            .clip(shape)
            .background(Brush.linearGradient(gradientColors))
            .border(1.25.dp, Color.White.copy(alpha = 0.45f), shape)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isDestructive: Boolean = false,
    gradientColors: List<Color>? = null
) {
    val isDark = LocalIsDarkTheme.current
    val brand = LocalBrandPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "btn_scale"
    )

    val colors = gradientColors ?: when {
        isDestructive -> listOf(Color(0xFFEF4444), Color(0xFFDC2626))
        isDark -> listOf(Color(0xFF4F46E5), Color(0xFF2563EB))
        else -> listOf(Color(0xFF4F46E5), Color(0xFF2563EB))
    }
    val shape = RoundedCornerShape(EmsDimens.ControlRadius)
    val effectiveAlpha = if (enabled) 1f else 0.5f

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = EmsDimens.ButtonMinHeight)
            .clip(shape)
            .background(
                Brush.linearGradient(colors.map { it.copy(alpha = effectiveAlpha) })
            )
            .border(1.dp, Color.White.copy(alpha = if (isDark) 0.34f else 0.48f), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(EmsDimens.ActionIconSize)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = Color.White,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LiquidGlassOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    accentColor: Color? = null,
    minHeight: Dp = EmsDimens.ButtonMinHeight
) {
    val isDark = LocalIsDarkTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "outlined_btn_scale"
    )

    val shape = RoundedCornerShape(EmsDimens.ControlRadius)
    val effectiveAlpha = if (enabled) 1f else 0.5f
    val contentColor = (accentColor ?: if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)).copy(alpha = effectiveAlpha)
    val bgBrush = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xFF1E293B).copy(alpha = 0.76f),
                Color(0xFF0F172A).copy(alpha = 0.86f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.94f),
                Color(0xFFF1F5FD).copy(alpha = 0.84f)
            )
        )
    }
    val borderColor = accentColor?.copy(alpha = if (isDark) 0.58f else 0.65f)
        ?: if (isDark) Color.White.copy(alpha = 0.22f) else Color(0xFF94A3B8).copy(alpha = 0.55f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = minHeight)
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, borderColor, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            color = contentColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LiquidGlassChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    selectedAccent: Color? = null
) {
    val isDark = LocalIsDarkTheme.current
    val brand = LocalBrandPalette.current
    val shape = RoundedCornerShape(EmsDimens.ChipRadius)
    val accent = selectedAccent ?: if (isDark) Color(0xFF2563EB) else brand.primary
    val bgBrush = if (selected) {
        Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.86f)))
    } else if (isDark) {
        Brush.linearGradient(listOf(Color(0xFF1E293B).copy(alpha = 0.78f), Color(0xFF0F172A).copy(alpha = 0.88f)))
    } else {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.92f), Color(0xFFF1F5FD).copy(alpha = 0.82f)))
    }

    val borderBrush = if (selected) {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.58f), Color.White.copy(alpha = 0.26f)))
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (isDark) 0.24f else 0.96f),
                Color(0xFF94A3B8).copy(alpha = if (isDark) 0.16f else 0.34f)
            )
        )
    }
    val textColor = if (selected) Color.White else if (isDark) Color(0xFFE2E8F0) else Color(0xFF0F172A)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 38.dp)
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, borderBrush, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LiquidGlassDialog(
    onDismissRequest: () -> Unit,
    title: String,
    subtitle: String? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissText: String = "Cancel",
    isDestructive: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(EmsDimens.CardRadiusLarge)
    val bgColor = if (isDark) Color(0xFF0E172C).copy(alpha = 0.98f) else Color(0xFFF9FBFF).copy(alpha = 0.99f)

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .heightIn(max = 720.dp)
                .imePadding(),
            shape = shape,
            color = bgColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(
                1.2.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (isDark) 0.28f else 0.96f),
                        (if (isDestructive) CrimsonDanger else MaterialTheme.colorScheme.primary).copy(alpha = 0.36f)
                    )
                )
            ),
            tonalElevation = 10.dp
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 14.dp, top = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    LiquidGlassIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close",
                        onClick = onDismissRequest,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 40.dp
                    )
                }
                HorizontalDivider(
                    color = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE2E8F0)
                )
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = content
                )
                if (onConfirm != null && confirmText != null) {
                    HorizontalDivider(
                        color = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE2E8F0)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassOutlinedButton(
                            text = dismissText,
                            onClick = onDismissRequest,
                            minHeight = 46.dp
                        )
                        LiquidGlassButton(
                            text = confirmText,
                            onClick = onConfirm,
                            isDestructive = isDestructive
                        )
                    }
                }
            }
            }
        }
    }
}
