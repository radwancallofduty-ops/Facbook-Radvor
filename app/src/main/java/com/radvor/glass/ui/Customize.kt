@file:OptIn(ExperimentalMaterial3Api::class)
package com.radvor.glass.ui

import android.content.Intent
import android.webkit.CookieManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Redo
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.radvor.glass.ThemeViewModel
import com.radvor.glass.theme.ALL_TABS
import com.radvor.glass.theme.Builtins
import com.radvor.glass.theme.GlassTheme

private val SETTINGS_PAGES = listOf("Overview", "Glass", "Colors", "Navigation", "Feed", "Typography", "Themes", "Motion", "Privacy", "Backup", "About")

@Composable
fun CustomizeScreen(vm: ThemeViewModel, onBack: () -> Unit) {
    val theme by vm.theme.collectAsState()
    val canUndo by vm.canUndo.collectAsState()
    val canRedo by vm.canRedo.collectAsState()
    var page by remember { mutableStateOf("Overview") }

    Box(Modifier.fillMaxSize()) {
        GlassBackdrop(theme)
        Column(Modifier.fillMaxSize().padding(top = 30.dp, bottom = 8.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color(theme.icon)) }
                Column(Modifier.weight(1f)) {
                    Text("RADVOR GLASS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = Color(theme.text))
                    Text("Personalization Studio", style = MaterialTheme.typography.labelSmall, color = Color(theme.text).copy(alpha = .68f))
                }
                IconButton(onClick = vm::undo, enabled = canUndo) { Icon(Icons.Rounded.Undo, "Undo", tint = Color(theme.icon).copy(alpha = if (canUndo) 1f else .35f)) }
                IconButton(onClick = vm::redo, enabled = canRedo) { Icon(Icons.Rounded.Redo, "Redo", tint = Color(theme.icon).copy(alpha = if (canRedo) 1f else .35f)) }
                IconButton(onClick = vm::reset) { Icon(Icons.Rounded.RestartAlt, "Reset", tint = Color(theme.icon)) }
            }
            LivePreview(theme, Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                SETTINGS_PAGES.forEach { item ->
                    FilterChip(selected = page == item, onClick = { page = item }, label = { Text(item) })
                }
            }
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (page) {
                    "Overview" -> OverviewPage(vm, theme)
                    "Glass" -> GlassPage(vm, theme)
                    "Colors" -> ColorsPage(vm, theme)
                    "Navigation" -> NavigationPage(vm, theme)
                    "Feed" -> FeedPage(vm, theme)
                    "Typography" -> TypographyPage(vm, theme)
                    "Themes" -> ThemesPage(vm, theme)
                    "Motion" -> MotionPage(vm, theme)
                    "Privacy" -> PrivacyPage()
                    "Backup" -> BackupPage(vm)
                    else -> AboutPage()
                }
            }
        }
    }
}

@Composable
private fun LivePreview(theme: GlassTheme, modifier: Modifier = Modifier) {
    GlassCard(theme, modifier.fillMaxWidth(), radius = 22.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val avatarShape = when (theme.profileShape) {
                "Square" -> RoundedCornerShape(4.dp)
                "Rounded" -> RoundedCornerShape(12.dp)
                else -> CircleShape
            }
            Box(Modifier.size(38.dp).clip(avatarShape).background(Color(theme.accent)))
            Column(Modifier.weight(1f)) {
                Text("Radvor Glass", color = Color(theme.text), style = MaterialTheme.typography.titleSmall)
                Text("Live appearance preview", color = Color(theme.text).copy(alpha = .68f), style = MaterialTheme.typography.labelSmall)
            }
            GlassButton(theme, "Preview", {})
        }
        Spacer(Modifier.height(12.dp))
        GlassNavBar(theme.copy(navFloating = false), "home", {}, Modifier.fillMaxWidth().clip(RoundedCornerShape(theme.navRadius.dp)))
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = .68f))
    }
}

@Composable
private fun OverviewPage(vm: ThemeViewModel, t: GlassTheme) {
    SectionTitle("Your interface, your rules", "Every adjustment updates the preview instantly.")
    GlassCard(t, Modifier.fillMaxWidth()) {
        Text("Active theme", color = Color(t.text).copy(alpha = .72f), style = MaterialTheme.typography.labelMedium)
        Text(t.name, color = Color(t.text), style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassButton(t, "Save current theme", { vm.saveCurrent(t.name.ifBlank { "My Glass Theme" }) })
            OutlinedButton(onClick = vm::reset) { Text("Reset") }
        }
    }
    SectionTitle("Quick controls")
    SliderSetting("Glass transparency", t.alpha, 0f..0.85f) { vm.edit("alpha") { x -> x.copy(alpha = it) } }
    SliderSetting("Corner radius", t.cornerRadius, 0f..48f) { vm.edit("corner") { x -> x.copy(cornerRadius = it) } }
    SliderSetting("Navigation icon size", t.iconSize, 16f..40f) { vm.edit("icons") { x -> x.copy(iconSize = it) } }
    ToggleSetting("Floating navigation", t.navFloating) { vm.edit("floating") { x -> x.copy(navFloating = it) } }
}

@Composable
private fun GlassPage(vm: ThemeViewModel, t: GlassTheme) {
    SectionTitle("Liquid Glass engine", "Tune the material, light and depth of every native RADVOR surface.")
    SliderSetting("Blur intensity", t.blur, 0f..1f) { vm.edit("blur") { x -> x.copy(blur = it) } }
    SliderSetting("Glass opacity", t.alpha, 0f..0.9f) { vm.edit("alpha") { x -> x.copy(alpha = it) } }
    SliderSetting("Material thickness", t.thickness, 0f..1f) { vm.edit("thickness") { x -> x.copy(thickness = it) } }
    SliderSetting("Reflection strength", t.reflection, 0f..1f) { vm.edit("reflection") { x -> x.copy(reflection = it) } }
    SliderSetting("Highlight intensity", t.highlight, 0f..1f) { vm.edit("highlight") { x -> x.copy(highlight = it) } }
    SliderSetting("Border glow", t.borderGlow, 0f..1f) { vm.edit("glow") { x -> x.copy(borderGlow = it) } }
    SliderSetting("Shadow depth", t.shadow, 0f..1f) { vm.edit("shadow") { x -> x.copy(shadow = it) } }
    SliderSetting("Glass brightness", t.brightness, .2f..1.8f) { vm.edit("brightness") { x -> x.copy(brightness = it) } }
    SliderSetting("Glass saturation", t.saturation, 0f..2f) { vm.edit("saturation") { x -> x.copy(saturation = it) } }
    SliderSetting("Background dimming", t.dim, 0f..0.8f) { vm.edit("dim") { x -> x.copy(dim = it) } }
    Text("Note: Android 12+ can blur the app's decorative backdrop. A live Facebook WebView cannot provide true backdrop sampling to the native glass layer.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = .7f))
}

@Composable
private fun ColorsPage(vm: ThemeViewModel, t: GlassTheme) {
    SectionTitle("Color laboratory", "Choose the exact palette for your glass interface.")
    ColorSetting("Primary", t.primary) { vm.edit("color-primary") { x -> x.copy(primary = it) } }
    ColorSetting("Secondary", t.secondary) { vm.edit("color-secondary") { x -> x.copy(secondary = it) } }
    ColorSetting("Accent", t.accent) { vm.edit("color-accent") { x -> x.copy(accent = it) } }
    ColorSetting("Background", t.background) { vm.edit("color-background") { x -> x.copy(background = it) } }
    ColorSetting("Glass tint", t.tint) { vm.edit("color-tint") { x -> x.copy(tint = it) } }
    ColorSetting("Text", t.text) { vm.edit("color-text") { x -> x.copy(text = it) } }
    ColorSetting("Icons", t.icon) { vm.edit("color-icon") { x -> x.copy(icon = it) } }
    ColorSetting("Navigation glass", t.nav) { vm.edit("color-nav") { x -> x.copy(nav = it) } }
}

@Composable
private fun NavigationPage(vm: ThemeViewModel, t: GlassTheme) {
    SectionTitle("Navigation studio", "Choose which destinations appear and how the floating dock behaves.")
    ToggleSetting("Floating dock", t.navFloating) { vm.edit("nav-floating") { x -> x.copy(navFloating = it) } }
    ToggleSetting("Dock at top", t.navTop) { vm.edit("nav-top") { x -> x.copy(navTop = it) } }
    ToggleSetting("Show labels", t.labels) { vm.edit("nav-labels") { x -> x.copy(labels = it) } }
    ToggleSetting("Compact dock", t.compactNavigation) { vm.edit("nav-compact") { x -> x.copy(compactNavigation = it) } }
    SliderSetting("Dock corner radius", t.navRadius, 0f..48f) { vm.edit("nav-radius") { x -> x.copy(navRadius = it) } }
    ChoiceSetting("Icon family", listOf("Rounded", "Outlined", "Filled"), t.iconPack) { vm.edit("nav-icon-pack") { x -> x.copy(iconPack = it) } }
    SectionTitle("Destinations", "Use the arrows to reorder tabs. Settings remains available.")
    ALL_TABS.forEach { id ->
        val active = id in t.tabs
        val index = t.tabs.indexOf(id)
        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(tabIcon(id, t.iconPack), id, tint = Color(t.icon))
            Text(id.replaceFirstChar { it.uppercase() }, Modifier.weight(1f).padding(start = 10.dp), color = Color(t.text))
            IconButton(onClick = {
                vm.edit("reorder-$id") { current ->
                    val list = current.tabs.toMutableList()
                    val at = list.indexOf(id)
                    if (at > 0) { val temp = list[at - 1]; list[at - 1] = list[at]; list[at] = temp }
                    current.copy(tabs = list)
                }
            }, enabled = active && index > 0) { Icon(Icons.Rounded.ArrowUpward, "Move up", tint = Color(t.icon)) }
            IconButton(onClick = {
                vm.edit("reorder-$id") { current ->
                    val list = current.tabs.toMutableList()
                    val at = list.indexOf(id)
                    if (at >= 0 && at < list.lastIndex) { val temp = list[at + 1]; list[at + 1] = list[at]; list[at] = temp }
                    current.copy(tabs = list)
                }
            }, enabled = active && index >= 0 && index < t.tabs.lastIndex) { Icon(Icons.Rounded.ArrowDownward, "Move down", tint = Color(t.icon)) }
            Switch(checked = active, onCheckedChange = { checked ->
                vm.edit("toggle-$id") { current ->
                    val list = if (checked) (current.tabs + id).distinct() else current.tabs - id
                    current.copy(tabs = if ("settings" in list) list else list + "settings")
                }
            }, enabled = id != "settings")
        }
    }
}

@Composable
private fun FeedPage(vm: ThemeViewModel, t: GlassTheme) {
    SectionTitle("Content presentation", "These options affect RADVOR previews and native components. Facebook's own page markup remains controlled by Facebook.")
    SliderSetting("Post corner radius", t.postRadius, 0f..40f) { vm.edit("post-radius") { x -> x.copy(postRadius = it) } }
    SliderSetting("Component spacing", t.spacing, 0f..32f) { vm.edit("spacing") { x -> x.copy(spacing = it) } }
    ChoiceSetting("Card material", listOf("Glass", "Solid", "Outline"), t.cardStyle) { vm.edit("card-style") { x -> x.copy(cardStyle = it) } }
    ChoiceSetting("Button material", listOf("Glass", "Filled", "Outlined"), t.buttonStyle) { vm.edit("button-style") { x -> x.copy(buttonStyle = it) } }
    ChoiceSetting("Story preview shape", listOf("Circles", "Squares", "Cards"), t.storyLayout) { vm.edit("story-layout") { x -> x.copy(storyLayout = it) } }
    ChoiceSetting("Profile avatar shape", listOf("Circle", "Rounded", "Square"), t.profileShape) { vm.edit("profile-shape") { x -> x.copy(profileShape = it) } }
}

@Composable
private fun TypographyPage(vm: ThemeViewModel, t: GlassTheme) {
    SectionTitle("Typography", "Adjust type scale and font family across native screens.")
    ChoiceSetting("Font family", listOf("Sans", "Serif", "Mono", "Cursive"), t.fontFamily) { vm.edit("font-family") { x -> x.copy(fontFamily = it) } }
    SliderSetting("Text scale", t.fontScale, .75f..1.5f) { vm.edit("font-scale") { x -> x.copy(fontScale = it) } }
}

@Composable
private fun MotionPage(vm: ThemeViewModel, t: GlassTheme) {
    SectionTitle("Motion & feel", "Control how quickly interface transitions respond.")
    SliderSetting("Animation speed", t.animSpeed, .25f..2f) { vm.edit("animation-speed") { x -> x.copy(animSpeed = it) } }
    Text("Lower values create slower, more deliberate transitions. Higher values make the interface feel snappier.", style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun ThemesPage(vm: ThemeViewModel, t: GlassTheme) {
    val saved by vm.saved.collectAsState()
    var themeName by remember { mutableStateOf("") }
    SectionTitle("Theme library", "Start with a preset or save your own custom glass recipe.")
    Builtins.all.forEach { preset -> ThemeListItem(t, preset, { vm.apply(preset) }, null, null) }
    SectionTitle("My themes")
    if (saved.isEmpty()) Text("No saved themes yet. Customize the interface and save your first theme below.", style = MaterialTheme.typography.bodySmall)
    saved.forEach { item -> ThemeListItem(t, item, { vm.apply(item) }, { vm.duplicate(item) }, { vm.delete(item) }) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(value = themeName, onValueChange = { themeName = it.take(48) }, modifier = Modifier.weight(1f), label = { Text("Theme name") }, singleLine = true)
        Button(onClick = { if (themeName.isNotBlank()) { vm.saveCurrent(themeName); themeName = "" } }, enabled = themeName.isNotBlank()) { Text("Save") }
    }
}

@Composable
private fun ThemeListItem(current: GlassTheme, item: GlassTheme, onApply: () -> Unit, onDuplicate: (() -> Unit)?, onDelete: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().glass(item, 18.dp).clickable(onClick = onApply).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(item.primary, item.accent, item.background).forEach { color ->
            Box(Modifier.padding(end = 4.dp).size(17.dp).clip(CircleShape).background(Color(color)).border(1.dp, Color.White.copy(alpha = .4f), CircleShape))
        }
        Column(Modifier.weight(1f).padding(start = 6.dp)) {
            Text(item.name, color = Color(item.text), style = MaterialTheme.typography.bodyMedium)
            Text(if (item.id == current.id) "Currently selected" else if (item.builtIn) "Built-in preset" else "Saved theme", color = Color(item.text).copy(alpha = .65f), style = MaterialTheme.typography.labelSmall)
        }
        onDuplicate?.let { IconButton(onClick = it) { Icon(Icons.Rounded.ContentCopy, "Duplicate", tint = Color(item.icon)) } }
        onDelete?.let { IconButton(onClick = it) { Icon(Icons.Rounded.Delete, "Delete", tint = Color(item.icon)) } }
    }
}

@Composable
private fun PrivacyPage() {
    val context = LocalContext.current
    SectionTitle("Privacy & session", "RADVOR GLASS does not ask for your Facebook password.")
    GlassCard(GlassTheme(), Modifier.fillMaxWidth()) {
        Text("• Facebook sign-in takes place on Facebook's website inside the browser view.\n• Theme settings are stored locally on this device.\n• No analytics SDK or advertising SDK is included.\n• External links are opened in your browser.\n• Clearing cookies signs you out of Facebook in this app.", style = MaterialTheme.typography.bodyMedium)
    }
    OutlinedButton(onClick = {
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
    }) { Text("Clear Facebook session / sign out") }
}

@Composable
private fun BackupPage(vm: ThemeViewModel) {
    val context = LocalContext.current
    var json by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    SectionTitle("Backup & restore", "Export a theme as JSON or import a theme shared with you.")
    Button(onClick = {
        val send = Intent(Intent.ACTION_SEND).apply { type = "application/json"; putExtra(Intent.EXTRA_TEXT, vm.export()) }
        context.startActivity(Intent.createChooser(send, "Share RADVOR theme"))
    }) { Text("Export current theme") }
    OutlinedTextField(value = json, onValueChange = { json = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Paste theme JSON") }, minLines = 4)
    Button(onClick = { status = if (vm.import(json)) "Theme imported successfully." else "Invalid theme JSON." }) { Text("Import theme") }
    if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun AboutPage() {
    SectionTitle("About RADVOR GLASS")
    GlassCard(GlassTheme(), Modifier.fillMaxWidth()) {
        Text("RADVOR GLASS", style = MaterialTheme.typography.headlineSmall)
        Text("Version 2.0.0", style = MaterialTheme.typography.bodyMedium)
        Text("Programmed by Radwan Khedim", style = MaterialTheme.typography.bodyMedium)
        Text("A customizable Liquid Glass interface for Facebook mobile web.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SliderSetting(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground)
            Text("%.2f".format(value), color = MaterialTheme.colorScheme.onBackground.copy(alpha = .68f), style = MaterialTheme.typography.labelMedium)
        }
        Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun ToggleSetting(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ChoiceSetting(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onBackground)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            options.forEach { option -> FilterChip(selected = selected == option, onClick = { onSelect(option) }, label = { Text(option) }) }
        }
    }
}

@Composable
private fun ColorSetting(label: String, value: Long, onPick: (Long) -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { showDialog = true }.padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground)
        Text("#%06X".format(value and 0xFFFFFF), color = MaterialTheme.colorScheme.onBackground.copy(alpha = .7f), style = MaterialTheme.typography.labelMedium)
        Box(Modifier.padding(start = 10.dp).size(28.dp).clip(CircleShape).background(Color(value)).border(1.dp, Color.White.copy(alpha = .55f), CircleShape))
    }
    if (showDialog) ColorPickerDialog(value, { showDialog = false }, { onPick(it); showDialog = false })
}

@Composable
private fun ColorPickerDialog(initial: Long, onDismiss: () -> Unit, onApply: (Long) -> Unit) {
    var red by remember(initial) { mutableFloatStateOf(((initial shr 16) and 0xFF).toFloat()) }
    var green by remember(initial) { mutableFloatStateOf(((initial shr 8) and 0xFF).toFloat()) }
    var blue by remember(initial) { mutableFloatStateOf((initial and 0xFF).toFloat()) }
    var hex by remember(initial) { mutableStateOf("%06X".format(initial and 0xFFFFFF)) }
    val argb = 0xFF000000L or (red.toLong() shl 16) or (green.toLong() shl 8) or blue.toLong()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom color") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(12.dp)).background(Color(argb)))
                Text("Red · ${red.toInt()}"); Slider(value = red, onValueChange = { red = it; hex = "%02X%02X%02X".format(it.toInt(), green.toInt(), blue.toInt()) }, valueRange = 0f..255f)
                Text("Green · ${green.toInt()}"); Slider(value = green, onValueChange = { green = it; hex = "%02X%02X%02X".format(red.toInt(), it.toInt(), blue.toInt()) }, valueRange = 0f..255f)
                Text("Blue · ${blue.toInt()}"); Slider(value = blue, onValueChange = { blue = it; hex = "%02X%02X%02X".format(red.toInt(), green.toInt(), it.toInt()) }, valueRange = 0f..255f)
                OutlinedTextField(
                    value = hex,
                    onValueChange = { input ->
                        val clean = input.uppercase().filter { it in "0123456789ABCDEF" }.take(6)
                        hex = clean
                        if (clean.length == 6) {
                            val parsed = clean.toLong(16)
                            red = ((parsed shr 16) and 0xFF).toFloat()
                            green = ((parsed shr 8) and 0xFF).toFloat()
                            blue = (parsed and 0xFF).toFloat()
                        }
                    },
                    label = { Text("HEX") }, prefix = { Text("#") }, singleLine = true
                )
            }
        },
        confirmButton = { TextButton(onClick = { onApply(argb) }, enabled = hex.length == 6) { Text("Apply") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
