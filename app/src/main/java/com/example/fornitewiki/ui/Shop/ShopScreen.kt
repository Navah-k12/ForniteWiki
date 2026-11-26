package com.example.fornitewiki.ui.shop

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fornitewiki.data.model.ShopEntry
import com.example.fornitewiki.ui.cosmetics.rarityLabel
import com.example.fornitewiki.ui.components.FortniteDetailTopBar
import com.example.fornitewiki.ui.components.FortniteEmptyState
import com.example.fornitewiki.ui.components.FortniteErrorCard
import com.example.fornitewiki.ui.components.FortniteFilterChips
import com.example.fornitewiki.ui.components.FortniteHUDHeader
import com.example.fornitewiki.ui.components.FortniteLayout
import com.example.fornitewiki.ui.components.FortniteRarityBadge
import com.example.fornitewiki.ui.components.FortniteSkeletonGrid
import com.example.fornitewiki.ui.components.buildRarityOptions
import com.example.fornitewiki.ui.components.fortniteClickable
import com.example.fornitewiki.ui.theme.FortniteCardBg
import com.example.fornitewiki.ui.theme.FortniteCyan
import com.example.fornitewiki.ui.theme.FortniteDarkBg
import com.example.fornitewiki.ui.theme.FortniteYellow
import com.example.fornitewiki.ui.theme.getRarityBrush
import com.example.fornitewiki.ui.theme.getRarityColor
import com.example.fornitewiki.ui.theme.getRarityRank

@Composable
fun ShopScreen(viewModel: ShopViewModel) {
    val state = viewModel.uiState
    var selectedEntry by remember { mutableStateOf<ShopEntry?>(null) }

    // Atrás cierra el detalle del objeto
    BackHandler(enabled = selectedEntry != null) { selectedEntry = null }

    var rarityFilter by rememberSaveable { mutableStateOf<String?>(null) }
    val rarityOptions = remember(state.shopEntries) {
        buildRarityOptions(
            keys = state.shopEntries.map { getEntryRarityKey(it) to getEntryRarityLabel(it) },
            colorOf = { getRarityColor(it) },
            rankOf = { getRarityRank(it) },
            total = state.shopEntries.size
        )
    }
    val activeRarity = rarityFilter?.takeIf { key -> rarityOptions.any { it.key == key } }
    val filteredEntries = remember(state.shopEntries, activeRarity) {
        if (activeRarity == null) state.shopEntries
        else state.shopEntries.filter { getEntryRarityKey(it) == activeRarity }
    }
    val gridState = rememberLazyGridState()
    LaunchedEffect(activeRarity) { gridState.scrollToItem(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FortniteDarkBg)
    ) {
        val entry = selectedEntry
        if (entry != null) {
            ShopDetailContent(entry = entry, onBack = { selectedEntry = null })
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                FortniteHUDHeader(
                    title = "Tienda",
                    subtitle = "Rotación diaria de objetos",
                    rightBadge = "🪙 V-Bucks",
                    badgeColor = FortniteYellow
                )

                if (state.shopEntries.isNotEmpty()) {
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
                        state.isLoading -> FortniteSkeletonGrid()
                        state.errorMessage != null -> Box(Modifier.fillMaxSize()) {
                            FortniteErrorCard(
                                title = "No se pudo abrir la tienda",
                                message = state.errorMessage,
                                onRetry = { viewModel.fetchShopData() },
                                accent = FortniteYellow,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        state.shopEntries.isEmpty() -> FortniteEmptyState(
                            icon = "🪙",
                            title = "Tienda cerrada",
                            message = "No hay objetos disponibles en este momento."
                        )
                        filteredEntries.isEmpty() -> FortniteEmptyState(
                            icon = "🔍",
                            title = "Sin resultados",
                            message = "No hay objetos con esa rareza. Elige otra."
                        )
                        else -> LazyVerticalGrid(
                            state = gridState,
                            columns = FortniteLayout.CardGrid,
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(FortniteLayout.GridGap),
                            verticalArrangement = Arrangement.spacedBy(FortniteLayout.GridGap),
                            contentPadding = PaddingValues(top = 2.dp, bottom = 12.dp)
                        ) {
                            items(filteredEntries) { shopEntry ->
                                ShopEntryCard(
                                    entry = shopEntry,
                                    onClick = { selectedEntry = shopEntry }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Tarjeta compacta de la tienda: imagen, nombre, precio y barra con el color de la rareza. */
@Composable
fun ShopEntryCard(entry: ShopEntry, onClick: () -> Unit) {
    val itemName = getEntryName(entry)
    val imageUrl = getEntryImage(entry)
    val rarityColor = getRarityColor(getEntryRarityKey(entry))
    val price = entry.finalPrice ?: entry.regularPrice ?: 0
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(FortniteLayout.CardAspect)
            .clip(shape)
            .background(getRarityBrush(rarityColor))
            .border(1.dp, rarityColor.copy(alpha = 0.55f), shape)
            .fortniteClickable(scaleDown = 0.95f, onClick = onClick)
    ) {
        if (imageUrl.isNotBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = itemName,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 42.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 42.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🎯", fontSize = 28.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .background(FortniteDarkBg.copy(alpha = 0.85f))
                .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 7.dp)
        ) {
            Text(
                text = itemName,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "🪙 $price",
                color = FortniteYellow,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .align(Alignment.BottomCenter)
                .background(rarityColor)
        )
    }
}

@Composable
fun ShopDetailContent(entry: ShopEntry, onBack: () -> Unit) {
    val itemName = getEntryName(entry)
    val imageUrl = getEntryImage(entry)
    val rarityText = getEntryRarityLabel(entry)
    val rarityColor = getRarityColor(getEntryRarityKey(entry))
    val description = entry.brItems?.firstOrNull()?.description
        ?: entry.items?.firstOrNull()?.description
        ?: entry.bundle?.info
        ?: "Disponible en la tienda de objetos de la isla."
    val price = entry.finalPrice ?: entry.regularPrice ?: 0

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = FortniteLayout.DetailMaxWidth)
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FortniteDetailTopBar(title = "Tienda", onBack = onBack)

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(getRarityBrush(rarityColor))
                    .border(1.5.dp, rarityColor.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = itemName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                } else {
                    Text(text = "🎯", fontSize = 56.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = itemName,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                FortniteRarityBadge(rarityText = rarityText, rarityColor = rarityColor)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🪙 $price V-Bucks",
                    color = FortniteYellow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(FortniteYellow.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(FortniteCardBg)
                    .padding(14.dp)
            ) {
                Text(
                    text = "DETALLES",
                    color = FortniteCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// Funciones de ayuda para leer los datos de una entrada de la tienda
private fun getEntryName(entry: ShopEntry): String {
    return entry.bundle?.name
        ?: entry.brItems?.firstOrNull()?.name
        ?: entry.items?.firstOrNull()?.name
        ?: entry.tracks?.firstOrNull()?.title
        ?: entry.devName
        ?: "Objeto de tienda"
}

private fun getEntryImage(entry: ShopEntry): String {
    return entry.bundle?.image
        ?: entry.newDisplayAsset?.renderImages?.firstOrNull()?.image
        ?: entry.brItems?.firstOrNull()?.images?.featured
        ?: entry.brItems?.firstOrNull()?.images?.icon
        ?: entry.items?.firstOrNull()?.images?.featured
        ?: entry.items?.firstOrNull()?.images?.icon
        ?: entry.tracks?.firstOrNull()?.albumArt
        ?: ""
}

/** Clave de rareza (la misma que usa la Taquilla). Si el objeto no tiene, se toma "common". */
private fun getEntryRarityKey(entry: ShopEntry): String {
    val item = entry.brItems?.firstOrNull() ?: entry.items?.firstOrNull()
    val value: String? = item?.rarity?.value
    return if (value.isNullOrEmpty()) "common" else value
}

private fun getEntryRarityLabel(entry: ShopEntry): String {
    val item = entry.brItems?.firstOrNull() ?: entry.items?.firstOrNull()
    return rarityLabel(getEntryRarityKey(entry), item?.rarity?.displayValue)
}
