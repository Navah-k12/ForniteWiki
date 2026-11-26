package com.example.fornitewiki.ui.cosmetics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fornitewiki.data.model.CosmeticItem
import com.example.fornitewiki.ui.components.FilterOption
import com.example.fornitewiki.ui.components.FortniteEmptyState
import com.example.fornitewiki.ui.components.FortniteErrorCard
import com.example.fornitewiki.ui.components.FortniteFilterChips
import com.example.fornitewiki.ui.components.FortniteHUDHeader
import com.example.fornitewiki.ui.components.FortniteLayout
import com.example.fornitewiki.ui.components.FortniteSearchField
import com.example.fornitewiki.ui.components.FortniteSkeletonGrid
import com.example.fornitewiki.ui.components.buildRarityOptions
import com.example.fornitewiki.ui.theme.FortniteCyan
import com.example.fornitewiki.ui.theme.FortniteDarkBg
import com.example.fornitewiki.ui.theme.getRarityColor
import com.example.fornitewiki.ui.theme.getRarityRank

@Composable
fun CosmeticsScreen(
    items: List<CosmeticItem>,
    isLoading: Boolean,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onItemClick: (CosmeticItem) -> Unit = {}
) {
    var query by rememberSaveable { mutableStateOf("") }
    var typeFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var rarityFilter by rememberSaveable { mutableStateOf<String?>(null) }
    val trimmed = query.trim()

    // 1) Filtro por tipo (skins, picos, mochilas...): se calcula una vez por lista
    val typeOptions = remember(items) {
        val groups = items.groupBy { typeKey(it) }
        val types = groups
            .map { (key, list) ->
                FilterOption(key, typeLabel(key), FortniteCyan, list.size, icon = typeIcon(key))
            }
            .sortedBy { typeRank(it.key.orEmpty()) }
        listOf(FilterOption(null, "Todos", FortniteCyan, items.size)) + types
    }
    val activeType = typeFilter?.takeIf { key -> typeOptions.any { it.key == key } }
    val ofType = remember(items, activeType) {
        if (activeType == null) items else items.filter { typeKey(it) == activeType }
    }

    // 2) Filtro por rareza: solo con las rarezas que existen dentro del tipo elegido
    val rarityOptions = remember(ofType) {
        buildRarityOptions(
            keys = ofType.map {
                val key = rarityKey(it)
                key to rarityLabel(key, it.rarity?.displayValue)
            },
            colorOf = { getRarityColor(it) },
            rankOf = { getRarityRank(it) },
            total = ofType.size
        )
    }
    val activeRarity = rarityFilter?.takeIf { key -> rarityOptions.any { it.key == key } }

    // 3) Búsqueda por nombre
    val filtered = remember(ofType, activeRarity, trimmed) {
        ofType.filter { item ->
            (activeRarity == null || rarityKey(item) == activeRarity) &&
                (trimmed.isEmpty() || (item.name ?: "").contains(trimmed, ignoreCase = true))
        }
    }

    // Al cambiar un filtro, la lista vuelve arriba
    val gridState = rememberLazyGridState()
    LaunchedEffect(activeType, activeRarity, trimmed) { gridState.scrollToItem(0) }

    val filtering = activeType != null || activeRarity != null || trimmed.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FortniteDarkBg)
    ) {
        FortniteHUDHeader(
            title = "Taquilla",
            subtitle = "Skins, picos, mochilas y más",
            rightBadge = if (items.isNotEmpty()) {
                if (filtering) "${filtered.size} de ${items.size}" else "${items.size} ítems"
            } else null
        )

        // Los filtros solo aparecen cuando ya hay cosméticos
        if (items.isNotEmpty()) {
            FortniteSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Buscar por nombre...",
                modifier = Modifier.padding(horizontal = FortniteLayout.ScreenPadding)
            )
            Spacer(modifier = Modifier.height(8.dp))
            FortniteFilterChips(
                options = typeOptions,
                selectedKey = activeType,
                onSelect = { typeFilter = it },
                solid = true
            )
            Spacer(modifier = Modifier.height(6.dp))
            FortniteFilterChips(
                options = rarityOptions,
                selectedKey = activeRarity,
                onSelect = { rarityFilter = it },
                compact = true
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = FortniteLayout.ScreenPadding)
        ) {
            when {
                isLoading -> FortniteSkeletonGrid()
                errorMessage != null -> Box(Modifier.fillMaxSize()) {
                    FortniteErrorCard(
                        title = "No se pudo abrir la taquilla",
                        message = errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                items.isEmpty() -> FortniteEmptyState(
                    icon = "👕",
                    title = "Taquilla vacía",
                    message = "No hay cosméticos disponibles."
                )
                filtered.isEmpty() -> FortniteEmptyState(
                    icon = "🔍",
                    title = "Sin resultados",
                    message = "No hay cosméticos con ese filtro. Cambia el tipo, la rareza o la búsqueda."
                )
                else -> LazyVerticalGrid(
                    state = gridState,
                    columns = FortniteLayout.CardGrid,
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(FortniteLayout.GridGap),
                    verticalArrangement = Arrangement.spacedBy(FortniteLayout.GridGap),
                    contentPadding = PaddingValues(top = 2.dp, bottom = 12.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        CosmeticItemCard(
                            item = item,
                            onClick = { onItemClick(item) }
                        )
                    }
                }
            }
        }
    }
}
