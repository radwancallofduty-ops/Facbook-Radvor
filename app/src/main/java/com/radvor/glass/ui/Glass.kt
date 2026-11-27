package com.radvor.glass.ui

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import com.radvor.glass.theme.GlassTheme

fun GlassTheme.glassColor(base: Long = tint): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(base.toInt(), hsv)
    hsv[1] = (hsv[1] * saturation).coerceIn(0f, 1f)
    hsv[2] = (hsv[2] * brightness).coerceIn(0f, 1f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

fun <T> GlassTheme.motion() = tween<T>((280f / animSpeed.coerceAtLeast(.25f)).toInt())

/** A reusable glass material made from layered tint, specular light, reflection, rim and shadow. */
fun Modifier.glass(theme: GlassTheme, radius: Dp = theme.cornerRadius.dp, tint: Long = theme.tint): Modifier {
    val shape = RoundedCornerShape(radius)
    val material = theme.glassColor(tint)
    return shadow((theme.shadow * 26f).dp, shape, clip = false)
        .clip(shape)
        .background(Brush.verticalGradient(listOf(
            material.copy(alpha = (theme.alpha + .12f * theme.thickness).coerceIn(0f, .92f)),
            material.copy(alpha = (theme.alpha * .72f).coerceIn(0f, .86f))
        )))
        .drawBehind {
            drawRect(Brush.verticalGradient(
                listOf(Color.White.copy(alpha = .30f * theme.highlight), Color.Transparent),
                startY = 0f, endY = size.height * .62f
            ))
            drawRect(Brush.linearGradient(
                listOf(Color.Transparent, Color.White.copy(alpha = .18f * theme.reflection), Color.Transparent),
                start = Offset(0f, 0f), end = Offset(size.width, size.height)
            ))
        }
        .border(1.dp, Brush.linearGradient(listOf(
            Color.White.copy(alpha = .14f + .56f * theme.borderGlow),
            Color.White.copy(alpha = .035f),
            Color(theme.accent).copy(alpha = .38f * theme.borderGlow)
        )), shape)
}

/** Decorative light field behind native controls. WebView content itself is not blurred or modified. */
@Composable
fun GlassBackdrop(theme: GlassTheme) {
    Box(Modifier.fillMaxSize().background(Color(theme.background))) {
        val blurModifier = if (Build.VERSION.SDK_INT >= 31) Modifier.blur((theme.blur * 54f).dp) else Modifier
        Box(Modifier.fillMaxSize().then(blurModifier)) {
            Box(Modifier.padding(start = 22.dp, top = 76.dp).size(260.dp).background(Color(theme.primary).copy(alpha = .48f), CircleShape))
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).size(210.dp).background(Color(theme.accent).copy(alpha = .38f), CircleShape))
            Box(Modifier.align(Alignment.BottomStart).padding(start = 36.dp, bottom = 80.dp).size(240.dp).background(Color(theme.secondary).copy(alpha = .36f), CircleShape))
        }
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = theme.dim)))
    }
}

@Composable
fun GlassCard(
    theme: GlassTheme,
    modifier: Modifier = Modifier,
    radius: Dp = theme.postRadius.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val surface = when (theme.cardStyle) {
        "Solid" -> modifier.clip(RoundedCornerShape(radius)).background(Color(theme.background).copy(alpha = .94f))
        "Outline" -> modifier.clip(RoundedCornerShape(radius)).border(1.3.dp, Color(theme.accent).copy(alpha = .72f), RoundedCornerShape(radius))
        else -> modifier.glass(theme, radius)
    }
    Column(surface.padding(theme.spacing.dp), content = content)
}

@Composable
fun GlassButton(theme: GlassTheme, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(theme.cornerRadius.dp)
    when (theme.buttonStyle) {
        "Filled" -> Button(onClick = onClick, modifier = modifier, shape = shape,
            colors = ButtonDefaults.buttonColors(containerColor = Color(theme.primary))) { Text(label) }
        "Outlined" -> OutlinedButton(onClick = onClick, modifier = modifier, shape = shape) { Text(label, color = Color(theme.accent)) }
        else -> Box(modifier.glass(theme, theme.cornerRadius.dp, theme.primary)
            .clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(label, color = Color(theme.text))
        }
    }
}

@Composable
fun GlassNavBar(theme: GlassTheme, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val outerPadding = if (theme.navFloating) Modifier.padding(horizontal = 14.dp, vertical = 10.dp) else Modifier
    val radius = if (theme.navFloating) theme.navRadius.dp else 0.dp
    Row(
        modifier = modifier.then(outerPadding).glass(theme, radius, theme.nav)
            .horizontalScroll(rememberScrollState()).padding(horizontal = 5.dp, vertical = if (theme.compactNavigation) 3.dp else 6.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        theme.tabs.forEach { id ->
            val active = id == selected
            val iconTint by animateColorAsState(if (active) Color(theme.accent) else Color(theme.icon), theme.motion(), label = "nav-icon")
            val pill by animateColorAsState(if (active) Color(theme.accent).copy(alpha = .20f) else Color.Transparent, theme.motion(), label = "nav-pill")
            Column(
                modifier = Modifier.width(if (theme.labels && !theme.compactNavigation) 68.dp else 52.dp)
                    .clip(RoundedCornerShape((theme.navRadius - 7f).coerceAtLeast(8f).dp))
                    .background(pill).clickable { onSelect(id) }
                    .padding(vertical = if (theme.compactNavigation) 6.dp else 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(tabIcon(id, theme.iconPack), contentDescription = id, tint = iconTint, modifier = Modifier.size(theme.iconSize.dp))
                if (theme.labels && !theme.compactNavigation) {
                    Text(id.replaceFirstChar { it.uppercase() }, color = iconTint, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun RadvorTheme(theme: GlassTheme, content: @Composable () -> Unit) {
    val font = when (theme.fontFamily) {
        "Serif" -> FontFamily.Serif
        "Mono" -> FontFamily.Monospace
        "Cursive" -> FontFamily.Cursive
        else -> FontFamily.SansSerif
    }
    val base = MaterialTheme.typography
    val typography = base.copy(
        bodyLarge = base.bodyLarge.copy(fontFamily = font), bodyMedium = base.bodyMedium.copy(fontFamily = font),
        titleLarge = base.titleLarge.copy(fontFamily = font), titleMedium = base.titleMedium.copy(fontFamily = font),
        labelLarge = base.labelLarge.copy(fontFamily = font), labelMedium = base.labelMedium.copy(fontFamily = font),
        labelSmall = base.labelSmall.copy(fontFamily = font), headlineSmall = base.headlineSmall.copy(fontFamily = font)
    )
    val background = Color(theme.background)
    val isDark = background.red * .30f + background.green * .59f + background.blue * .11f < .52f
    val scheme = if (isDark) androidx.compose.material3.darkColorScheme(
        primary = Color(theme.primary), secondary = Color(theme.secondary), tertiary = Color(theme.accent),
        background = background, surface = background, onBackground = Color(theme.text), onSurface = Color(theme.text)
    ) else androidx.compose.material3.lightColorScheme(
        primary = Color(theme.primary), secondary = Color(theme.secondary), tertiary = Color(theme.accent),
        background = background, surface = background, onBackground = Color(theme.text), onSurface = Color(theme.text)
    )
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * theme.fontScale)) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}

fun tabIcon(id: String, pack: String): ImageVector = when (pack) {
    "Outlined" -> when (id) {
        "home" -> Icons.Outlined.Home; "reels" -> Icons.Outlined.Movie; "videos" -> Icons.Outlined.PlayCircle
        "friends" -> Icons.Outlined.People; "notifications" -> Icons.Outlined.Notifications; "messages" -> Icons.Outlined.Chat
        "groups" -> Icons.Outlined.Groups; "marketplace" -> Icons.Outlined.Storefront; "profile" -> Icons.Outlined.Person
        "search" -> Icons.Outlined.Search; else -> Icons.Outlined.Settings
    }
    "Filled" -> when (id) {
        "home" -> Icons.Filled.Home; "reels" -> Icons.Filled.Movie; "videos" -> Icons.Filled.PlayCircle
        "friends" -> Icons.Filled.People; "notifications" -> Icons.Filled.Notifications; "messages" -> Icons.Filled.Chat
        "groups" -> Icons.Filled.Groups; "marketplace" -> Icons.Filled.Storefront; "profile" -> Icons.Filled.Person
        "search" -> Icons.Filled.Search; else -> Icons.Filled.Settings
    }
    else -> when (id) {
        "home" -> Icons.Rounded.Home; "reels" -> Icons.Rounded.Movie; "videos" -> Icons.Rounded.PlayCircle
        "friends" -> Icons.Rounded.People; "notifications" -> Icons.Rounded.Notifications; "messages" -> Icons.Rounded.Chat
        "groups" -> Icons.Rounded.Groups; "marketplace" -> Icons.Rounded.Storefront; "profile" -> Icons.Rounded.Person
        "search" -> Icons.Rounded.Search; else -> Icons.Rounded.Settings
    }
}
