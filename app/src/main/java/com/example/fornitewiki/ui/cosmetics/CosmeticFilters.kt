package com.example.fornitewiki.ui.cosmetics

import com.example.fornitewiki.data.model.CosmeticItem

/**
 * Datos de los filtros de la Taquilla. Los valores salen de la API real (type.value / rarity.value).
 */

/** Clave del tipo. Los portamascotas se agrupan con las mascotas. */
fun typeKey(item: CosmeticItem): String {
    val value: String? = item.type?.value
    return when (value) {
        null, "" -> "other"
        "petcarrier" -> "pet"
        else -> value
    }
}

fun typeLabel(key: String): String = when (key) {
    "outfit" -> "Skins"
    "backpack" -> "Mochilas"
    "pickaxe" -> "Picos"
    "glider" -> "Planeadores"
    "emote" -> "Gestos"
    "wrap" -> "Envolturas"
    "contrail" -> "Estelas"
    "emoji" -> "Emoticonos"
    "loadingscreen" -> "Pantallas de carga"
    "spray" -> "Grafitis"
    "music" -> "Música"
    "shoe" -> "Calzado"
    "banner" -> "Estandartes"
    "pet" -> "Mascotas"
    "sidekick" -> "Compañeros"
    "aura" -> "Auras"
    "toy" -> "Juguetes"
    else -> "Otros"
}

fun typeIcon(key: String): String = when (key) {
    "outfit" -> "🧍"
    "backpack" -> "🎒"
    "pickaxe" -> "⛏️"
    "glider" -> "🪂"
    "emote" -> "💃"
    "wrap" -> "🎨"
    "contrail" -> "✨"
    "emoji" -> "😀"
    "loadingscreen" -> "🖼️"
    "spray" -> "🖌️"
    "music" -> "🎵"
    "shoe" -> "👟"
    "banner" -> "🚩"
    "pet" -> "🐾"
    "sidekick" -> "🤝"
    "aura" -> "🌀"
    "toy" -> "🧸"
    else -> "📦"
}

/** Orden de los chips de tipo: primero los más usados. */
fun typeRank(key: String): Int = when (key) {
    "outfit" -> 0
    "backpack" -> 1
    "pickaxe" -> 2
    "glider" -> 3
    "emote" -> 4
    "wrap" -> 5
    "contrail" -> 6
    "shoe" -> 7
    "pet" -> 8
    "sidekick" -> 9
    "other" -> 99
    else -> 50
}

fun rarityKey(item: CosmeticItem): String {
    val value: String? = item.rarity?.value
    return if (value.isNullOrEmpty()) "unknown" else value
}

/** Nombre de la rareza en español. Si no se conoce, se usa el texto de la API. */
fun rarityLabel(key: String, apiText: String?): String = when (key) {
    "common" -> "Común"
    "uncommon" -> "Poco común"
    "rare" -> "Raro"
    "epic" -> "Épico"
    "legendary" -> "Legendario"
    "mythic" -> "Mítico"
    "marvel" -> "Marvel"
    "dc" -> "DC"
    "icon" -> "Ídolos"
    "starwars" -> "Star Wars"
    "gaminglegends" -> "Leyendas gamer"
    "lava" -> "Lava"
    "frozen" -> "Hielo"
    "slurp" -> "Slurp"
    "dark" -> "Oscura"
    "shadow" -> "Sombra"
    else -> apiText?.takeIf { it.isNotBlank() } ?: "Otra"
}
