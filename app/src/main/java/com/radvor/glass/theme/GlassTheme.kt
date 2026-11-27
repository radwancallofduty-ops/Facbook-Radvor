package com.radvor.glass.theme

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

val ALL_TABS = listOf("home", "reels", "videos", "friends", "notifications", "messages", "groups", "marketplace", "profile", "search", "settings")

/** All user-facing visual preferences live in one serializable model. */
data class GlassTheme(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Classic Liquid Glass",
    val builtIn: Boolean = false,
    val blur: Float = .62f,
    val alpha: Float = .28f,
    val thickness: Float = .55f,
    val reflection: Float = .58f,
    val brightness: Float = 1f,
    val saturation: Float = 1f,
    val shadow: Float = .42f,
    val borderGlow: Float = .48f,
    val highlight: Float = .58f,
    val dim: Float = .04f,
    val tint: Long = 0xFFE8F1FF,
    val primary: Long = 0xFF4C8DFF,
    val secondary: Long = 0xFF7AA7FF,
    val accent: Long = 0xFF65D9FF,
    val background: Long = 0xFF081426,
    val text: Long = 0xFFF2F6FF,
    val icon: Long = 0xFFE0EAFF,
    val nav: Long = 0xFFEAF2FF,
    val navFloating: Boolean = true,
    val navTop: Boolean = false,
    val navRadius: Float = 30f,
    val labels: Boolean = true,
    val iconPack: String = "Rounded",
    val tabs: List<String> = listOf("home", "reels", "videos", "friends", "notifications", "messages", "settings"),
    val cornerRadius: Float = 24f,
    val iconSize: Float = 24f,
    val spacing: Float = 12f,
    val fontScale: Float = 1f,
    val fontFamily: String = "Sans",
    val animSpeed: Float = 1f,
    val postRadius: Float = 18f,
    val cardStyle: String = "Glass",
    val buttonStyle: String = "Glass",
    val storyLayout: String = "Circles",
    val profileShape: String = "Circle",
    val compactNavigation: Boolean = false
) {
    fun toJson(): String = JSONObject().apply {
        put("id", id); put("name", name); put("builtIn", builtIn)
        put("blur", blur); put("alpha", alpha); put("thickness", thickness); put("reflection", reflection)
        put("brightness", brightness); put("saturation", saturation); put("shadow", shadow)
        put("borderGlow", borderGlow); put("highlight", highlight); put("dim", dim)
        put("tint", tint); put("primary", primary); put("secondary", secondary); put("accent", accent)
        put("background", background); put("text", text); put("icon", icon); put("nav", nav)
        put("navFloating", navFloating); put("navTop", navTop); put("navRadius", navRadius)
        put("labels", labels); put("iconPack", iconPack); put("tabs", JSONArray(tabs))
        put("cornerRadius", cornerRadius); put("iconSize", iconSize); put("spacing", spacing)
        put("fontScale", fontScale); put("fontFamily", fontFamily); put("animSpeed", animSpeed)
        put("postRadius", postRadius); put("cardStyle", cardStyle); put("buttonStyle", buttonStyle)
        put("storyLayout", storyLayout); put("profileShape", profileShape); put("compactNavigation", compactNavigation)
    }.toString()

    companion object {
        fun fromJson(raw: String): GlassTheme? = runCatching {
            val j = JSONObject(raw); val d = GlassTheme()
            fun f(k: String, v: Float, range: ClosedFloatingPointRange<Float> = 0f..2f) = j.optDouble(k, v.toDouble()).toFloat().coerceIn(range)
            fun c(k: String, v: Long) = j.optLong(k, v).coerceIn(0L, 0xFFFFFFFFL)
            val parsedTabs = j.optJSONArray("tabs")?.let { a ->
                (0 until a.length()).mapNotNull { a.optString(it).takeIf { id -> id in ALL_TABS } }.distinct()
            }.orEmpty()
            val safeTabs = (parsedTabs.ifEmpty { d.tabs }).let { if ("settings" in it) it else it + "settings" }
            GlassTheme(
                id = j.optString("id", d.id), name = j.optString("name", d.name).take(48), builtIn = false,
                blur = f("blur", d.blur), alpha = f("alpha", d.alpha), thickness = f("thickness", d.thickness),
                reflection = f("reflection", d.reflection), brightness = f("brightness", d.brightness, .2f..2f),
                saturation = f("saturation", d.saturation), shadow = f("shadow", d.shadow),
                borderGlow = f("borderGlow", d.borderGlow), highlight = f("highlight", d.highlight), dim = f("dim", d.dim, 0f..0.8f),
                tint = c("tint", d.tint), primary = c("primary", d.primary), secondary = c("secondary", d.secondary),
                accent = c("accent", d.accent), background = c("background", d.background), text = c("text", d.text),
                icon = c("icon", d.icon), nav = c("nav", d.nav),
                navFloating = j.optBoolean("navFloating", d.navFloating), navTop = j.optBoolean("navTop", d.navTop),
                navRadius = f("navRadius", d.navRadius, 0f..48f), labels = j.optBoolean("labels", d.labels),
                iconPack = j.optString("iconPack", d.iconPack).takeIf { it in listOf("Rounded", "Outlined", "Filled") } ?: d.iconPack,
                tabs = safeTabs, cornerRadius = f("cornerRadius", d.cornerRadius, 0f..48f),
                iconSize = f("iconSize", d.iconSize, 16f..40f), spacing = f("spacing", d.spacing, 0f..32f),
                fontScale = f("fontScale", d.fontScale, .75f..1.5f),
                fontFamily = j.optString("fontFamily", d.fontFamily).takeIf { it in listOf("Sans", "Serif", "Mono", "Cursive") } ?: d.fontFamily,
                animSpeed = f("animSpeed", d.animSpeed, .25f..2f), postRadius = f("postRadius", d.postRadius, 0f..40f),
                cardStyle = j.optString("cardStyle", d.cardStyle).takeIf { it in listOf("Glass", "Solid", "Outline") } ?: d.cardStyle,
                buttonStyle = j.optString("buttonStyle", d.buttonStyle).takeIf { it in listOf("Glass", "Filled", "Outlined") } ?: d.buttonStyle,
                storyLayout = j.optString("storyLayout", d.storyLayout).takeIf { it in listOf("Circles", "Squares", "Cards") } ?: d.storyLayout,
                profileShape = j.optString("profileShape", d.profileShape).takeIf { it in listOf("Circle", "Rounded", "Square") } ?: d.profileShape,
                compactNavigation = j.optBoolean("compactNavigation", d.compactNavigation)
            )
        }.getOrNull()
    }
}

object Builtins {
    private fun theme(id: String, name: String, change: GlassTheme.() -> GlassTheme) =
        GlassTheme(id = "builtin-$id", name = name, builtIn = true).change()

    val all = listOf(
        theme("classic", "Classic Liquid Glass") { this },
        theme("dark", "Dark Liquid Glass") { copy(background = 0xFF050912, tint = 0xFF9FB4D9, alpha = .22f, primary = 0xFF6C8CFF, accent = 0xFF55E0FF) },
        theme("crystal", "Crystal White") { copy(background = 0xFFEAF1FB, tint = 0xFFFFFFFF, alpha = .58f, text = 0xFF10203A, icon = 0xFF24406B, nav = 0xFFFFFFFF, primary = 0xFF2F6BFF, accent = 0xFF00A3E0, shadow = .22f) },
        theme("midnight", "Midnight Black") { copy(background = 0xFF000000, tint = 0xFF33343A, alpha = .42f, primary = 0xFFBBBBBB, secondary = 0xFF888888, accent = 0xFFFFFFFF, text = 0xFFEDEDED, icon = 0xFFCCCCCC) },
        theme("ocean", "Ocean Blue") { copy(background = 0xFF04283F, tint = 0xFF4FC3F7, alpha = .28f, primary = 0xFF0288D1, secondary = 0xFF4DD0E1, accent = 0xFF00E5FF) },
        theme("purple", "Purple Glass") { copy(background = 0xFF1A0B2E, tint = 0xFFB388FF, alpha = .28f, primary = 0xFF7C4DFF, secondary = 0xFFB388FF, accent = 0xFFE040FB) },
        theme("minimal", "Minimal Glass") { copy(background = 0xFF12151B, blur = .22f, alpha = .17f, reflection = .12f, highlight = .16f, borderGlow = .18f, shadow = .12f, labels = false, cornerRadius = 16f) },
        theme("red", "Radvor Red Glass") { copy(background = 0xFF1C0509, tint = 0xFFFF6B6B, alpha = .28f, primary = 0xFFE53935, secondary = 0xFFFF8A80, accent = 0xFFFF5252) },
        theme("aurora", "Aurora Glass") { copy(background = 0xFF071A22, tint = 0xFF80CBC4, primary = 0xFF26A69A, secondary = 0xFF80CBC4, accent = 0xFFB2FF59, alpha = .26f) },
        theme("sunset", "Sunset Glass") { copy(background = 0xFF24101A, tint = 0xFFFFAB91, primary = 0xFFFF7043, secondary = 0xFFFFB74D, accent = 0xFFFF80AB, alpha = .27f) }
    )
    val classic get() = all.first()
}
