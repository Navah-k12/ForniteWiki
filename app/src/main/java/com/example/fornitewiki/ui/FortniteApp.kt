package com.example.fornitewiki.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fornitewiki.data.model.CosmeticItem
import com.example.fornitewiki.ui.cosmetics.CosmeticDetailScreen
import com.example.fornitewiki.ui.cosmetics.CosmeticsScreen
import com.example.fornitewiki.ui.cosmetics.CosmeticsViewModel
import com.example.fornitewiki.ui.home.HomeScreen
import com.example.fornitewiki.ui.map.MapScreen
import com.example.fornitewiki.ui.map.MapViewModel
import com.example.fornitewiki.ui.navigation.Screen
import com.example.fornitewiki.ui.shop.ShopScreen
import com.example.fornitewiki.ui.shop.ShopViewModel
import com.example.fornitewiki.ui.theme.FortniteCyan
import com.example.fornitewiki.ui.theme.FortniteDarkBg
import com.example.fornitewiki.ui.theme.FortniteSurface
import com.example.fornitewiki.ui.theme.FortniteYellow
import com.example.fornitewiki.ui.welcome.WelcomeScreen

private data class Tab(val screen: Screen, val icon: String, val label: String, val accent: Color)

private val tabs = listOf(
    Tab(Screen.Cosmetics, "👕", "Taquilla", FortniteCyan),
    Tab(Screen.Map, "🗺️", "Mapa", FortniteCyan),
    Tab(Screen.Home, "📰", "Noticias", FortniteCyan),
    Tab(Screen.Shop, "🪙", "Tienda", FortniteYellow)
)

@Composable
fun FortniteApp(
    cosmeticsViewModel: CosmeticsViewModel,
    mapViewModel: MapViewModel,
    shopViewModel: ShopViewModel
) {
    // rememberSaveable: al girar la pantalla no se vuelve a mostrar el inicio
    var showWelcome by rememberSaveable { mutableStateOf(true) }

    Crossfade(
        targetState = showWelcome,
        animationSpec = tween(450),
        label = "welcomeCrossfade"
    ) { welcome ->
        if (welcome) {
            WelcomeScreen(onStart = { showWelcome = false })
        } else {
            MainContent(cosmeticsViewModel, mapViewModel, shopViewModel)
        }
    }
}

@Composable
private fun MainContent(
    cosmeticsViewModel: CosmeticsViewModel,
    mapViewModel: MapViewModel,
    shopViewModel: ShopViewModel
) {
    var currentRoute by rememberSaveable { mutableStateOf(Screen.Cosmetics.route) }
    val currentScreen = tabs.first { it.screen.route == currentRoute }.screen
    var selectedCosmetic by remember { mutableStateOf<CosmeticItem?>(null) }

    // Atrás cierra el detalle del cosmético
    BackHandler(enabled = selectedCosmetic != null) { selectedCosmetic = null }
    // Atrás desde otra pestaña vuelve a la Taquilla
    BackHandler(enabled = selectedCosmetic == null && currentScreen != Screen.Cosmetics) {
        currentRoute = Screen.Cosmetics.route
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = FortniteDarkBg,
        bottomBar = {
            if (selectedCosmetic == null) {
                FortniteBottomBar(
                    selected = currentScreen,
                    onSelect = { currentRoute = it.route }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val detail = selectedCosmetic
            if (detail != null) {
                CosmeticDetailScreen(item = detail, onBackClick = { selectedCosmetic = null })
            } else {
                Crossfade(
                    targetState = currentScreen,
                    animationSpec = tween(220),
                    label = "tabCrossfade"
                ) { screen ->
                    when (screen) {
                        is Screen.Cosmetics -> CosmeticsScreen(
                            items = cosmeticsViewModel.uiState.items,
                            isLoading = cosmeticsViewModel.uiState.isLoading,
                            errorMessage = cosmeticsViewModel.uiState.error,
                            onRetry = { cosmeticsViewModel.fetchCosmetics() },
                            onItemClick = { selectedCosmetic = it }
                        )
                        is Screen.Map -> MapScreen(viewModel = mapViewModel)
                        is Screen.Home -> HomeScreen()
                        is Screen.Shop -> ShopScreen(viewModel = shopViewModel)
                    }
                }
            }
        }
    }
}

/**
 * Barra inferior plana y delgada (unos 56 dp) pegada al borde, con una línea fina arriba.
 * La pestaña activa se marca con una raya del color de acento.
 */
@Composable
private fun FortniteBottomBar(selected: Screen, onSelect: (Screen) -> Unit) {
    Surface(color = FortniteSurface, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.08f))
            )
            // Box: en tabletas la barra queda centrada y con ancho máximo
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Row(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
                    tabs.forEach { tab ->
                        val isSelected = selected == tab.screen
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .selectable(
                                    selected = isSelected,
                                    onClick = { onSelect(tab.screen) },
                                    role = Role.Tab
                                )
                                .padding(bottom = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(if (isSelected) tab.accent else Color.Transparent)
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = tab.icon,
                                fontSize = 19.sp,
                                modifier = Modifier.alpha(if (isSelected) 1f else 0.5f)
                            )
                            Text(
                                text = tab.label,
                                color = if (isSelected) tab.accent else Color.Gray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
