package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class ToolKind(val title: String, val verbHint: String) {
    SCRUB("Brush", "Scrub away mud & dust"),
    FOAM("Soap", "Cover with foamy bubbles"),
    RINSE("Water", "Rinse off all the soap"),
    DRY("Cloth", "Wipe every water drop dry"),
    PUMP("Pump", "Tap to pump air inside"),
    WRENCH("Wrench", "Tap loose bolts to tighten"),
    POLISH("Polish", "Buff until it sparkles"),
}

data class ToolSkin(
    val id: String,
    val toolKind: ToolKind,
    val label: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val cardBg: Color,
    val requiresAd: Boolean = false,
)

enum class ToyId {
    FOOTBALL,
    TOY_CAR,
    BUNNY_DOLL,
    SMARTPHONE,
    RUBBER_DUCK,
    RETRO_ROBOT,
    ROCKET_SHIP,
    GAMEPAD,
}

data class ToyItem(
    val id: ToyId,
    val name: String,
    val category: String,
    val rewardCoins: Int,
    @param:DrawableRes val bgDrawable: Int,
    val steps: List<ToolKind>,
    val accentColor: Color,
)

object GameCatalog {
    val toys: List<ToyItem> = listOf(
        ToyItem(
            id = ToyId.FOOTBALL,
            name = "Star Ball",
            category = "Sports",
            rewardCoins = 40,
            bgDrawable = R.drawable.img_bg_turf,
            steps = listOf(ToolKind.PUMP, ToolKind.SCRUB, ToolKind.FOAM, ToolKind.RINSE, ToolKind.DRY),
            accentColor = Color(0xFFFFCA28),
        ),
        ToyItem(
            id = ToyId.TOY_CAR,
            name = "Turbo Racer",
            category = "Toys",
            rewardCoins = 50,
            bgDrawable = R.drawable.img_bg_workshop,
            steps = listOf(ToolKind.SCRUB, ToolKind.WRENCH, ToolKind.FOAM, ToolKind.RINSE, ToolKind.DRY, ToolKind.POLISH),
            accentColor = Color(0xFFFF5E5B),
        ),
        ToyItem(
            id = ToyId.BUNNY_DOLL,
            name = "Cloud Bunny",
            category = "Plush",
            rewardCoins = 45,
            bgDrawable = R.drawable.img_bg_playroom,
            steps = listOf(ToolKind.SCRUB, ToolKind.FOAM, ToolKind.RINSE, ToolKind.DRY),
            accentColor = Color(0xFFF48FB1),
        ),
        ToyItem(
            id = ToyId.SMARTPHONE,
            name = "Pocket Phone",
            category = "Gadgets",
            rewardCoins = 55,
            bgDrawable = R.drawable.img_bg_playroom,
            steps = listOf(ToolKind.SCRUB, ToolKind.FOAM, ToolKind.DRY, ToolKind.POLISH),
            accentColor = Color(0xFF4FC3F7),
        ),
        ToyItem(
            id = ToyId.RUBBER_DUCK,
            name = "Splash Duck",
            category = "Bath Toy",
            rewardCoins = 35,
            bgDrawable = R.drawable.img_bg_playroom,
            steps = listOf(ToolKind.SCRUB, ToolKind.FOAM, ToolKind.RINSE, ToolKind.DRY, ToolKind.POLISH),
            accentColor = Color(0xFFFFD54F),
        ),
        ToyItem(
            id = ToyId.RETRO_ROBOT,
            name = "Tin Bot",
            category = "Toys",
            rewardCoins = 60,
            bgDrawable = R.drawable.img_bg_workshop,
            steps = listOf(ToolKind.SCRUB, ToolKind.WRENCH, ToolKind.FOAM, ToolKind.DRY, ToolKind.POLISH),
            accentColor = Color(0xFF4DB6AC),
        ),
        ToyItem(
            id = ToyId.ROCKET_SHIP,
            name = "Sky Rocket",
            category = "Space Toy",
            rewardCoins = 65,
            bgDrawable = R.drawable.img_bg_workshop,
            steps = listOf(ToolKind.SCRUB, ToolKind.WRENCH, ToolKind.RINSE, ToolKind.DRY, ToolKind.POLISH),
            accentColor = Color(0xFF9575CD),
        ),
        ToyItem(
            id = ToyId.GAMEPAD,
            name = "Arcade Pad",
            category = "Gadgets",
            rewardCoins = 55,
            bgDrawable = R.drawable.img_bg_workshop,
            steps = listOf(ToolKind.SCRUB, ToolKind.WRENCH, ToolKind.DRY, ToolKind.POLISH),
            accentColor = Color(0xFF26C6DA),
        ),
    )

    private val skinsByTool: Map<ToolKind, List<ToolSkin>> = mapOf(
        ToolKind.SCRUB to listOf(
            ToolSkin("scrub_coral", ToolKind.SCRUB, "Coral", Color(0xFFFF7043), Color(0xFFFFD180), Color(0xFFFFE0B2)),
            ToolSkin("scrub_mint", ToolKind.SCRUB, "Mint", Color(0xFF26A69A), Color(0xFFB2DFDB), Color(0xFFB2DFDB)),
            ToolSkin("scrub_royal", ToolKind.SCRUB, "Royal", Color(0xFF5C6BC0), Color(0xFFC5CAE9), Color(0xFFE8EAF6), requiresAd = true),
        ),
        ToolKind.FOAM to listOf(
            ToolSkin("foam_lemon", ToolKind.FOAM, "Lemon", Color(0xFFFFD54F), Color(0xFFFFF8E1), Color(0xFFFFF3C4)),
            ToolSkin("foam_berry", ToolKind.FOAM, "Berry", Color(0xFFEC407A), Color(0xFFFCE4EC), Color(0xFFF8BBD0)),
            ToolSkin("foam_aqua", ToolKind.FOAM, "Aqua", Color(0xFF29B6F6), Color(0xFFE1F5FE), Color(0xFFB3E5FC), requiresAd = true),
        ),
        ToolKind.RINSE to listOf(
            ToolSkin("rinse_sky", ToolKind.RINSE, "Sky", Color(0xFF29B6F6), Color(0xFF0277BD), Color(0xFFB3E5FC)),
            ToolSkin("rinse_teal", ToolKind.RINSE, "Lagoon", Color(0xFF26C6DA), Color(0xFF00838F), Color(0xFFB2EBF2)),
            ToolSkin("rinse_gold", ToolKind.RINSE, "Gold", Color(0xFFFFB300), Color(0xFFE65100), Color(0xFFFFE082), requiresAd = true),
        ),
        ToolKind.DRY to listOf(
            ToolSkin("dry_blue", ToolKind.DRY, "Cobalt", Color(0xFF1E88E5), Color(0xFF0D47A1), Color(0xFF64B5F6)),
            ToolSkin("dry_lime", ToolKind.DRY, "Lime", Color(0xFF8BC34A), Color(0xFF558B2F), Color(0xFFF48FB1)),
            ToolSkin("dry_orange", ToolKind.DRY, "Sunset", Color(0xFFFF7043), Color(0xFFBF360C), Color(0xFFFFCC80)),
        ),
        ToolKind.PUMP to listOf(
            ToolSkin("pump_steel", ToolKind.PUMP, "Steel", Color(0xFF455A64), Color(0xFF263238), Color(0xFFCFD8DC)),
            ToolSkin("pump_crimson", ToolKind.PUMP, "Turbo", Color(0xFFE53935), Color(0xFF8E0000), Color(0xFFFFCDD2)),
            ToolSkin("pump_gold", ToolKind.PUMP, "Pro", Color(0xFFFFB300), Color(0xFF6D4C41), Color(0xFFFFECB3), requiresAd = true),
        ),
        ToolKind.WRENCH to listOf(
            ToolSkin("wrench_chrome", ToolKind.WRENCH, "Chrome", Color(0xFF78909C), Color(0xFF37474F), Color(0xFFCFD8DC)),
            ToolSkin("wrench_ruby", ToolKind.WRENCH, "Ruby", Color(0xFFE53935), Color(0xFF8E0000), Color(0xFFFFCDD2)),
            ToolSkin("wrench_gold", ToolKind.WRENCH, "Master", Color(0xFFFFB300), Color(0xFFE65100), Color(0xFFFFE082), requiresAd = true),
        ),
        ToolKind.POLISH to listOf(
            ToolSkin("polish_pearl", ToolKind.POLISH, "Pearl", Color(0xFFAB47BC), Color(0xFFF3E5F5), Color(0xFFE1BEE7)),
            ToolSkin("polish_jade", ToolKind.POLISH, "Jade", Color(0xFF26A69A), Color(0xFFE0F2F1), Color(0xFFB2DFDB)),
            ToolSkin("polish_star", ToolKind.POLISH, "Star", Color(0xFFFFCA28), Color(0xFFFFF8E1), Color(0xFFFFE082), requiresAd = true),
        ),
    )

    fun skinsFor(tool: ToolKind): List<ToolSkin> = skinsByTool[tool].orEmpty()

    fun defaultSkinFor(tool: ToolKind): ToolSkin = skinsFor(tool).first()
}
