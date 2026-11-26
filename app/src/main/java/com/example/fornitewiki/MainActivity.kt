package com.example.fornitewiki

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fornitewiki.data.network.RetrofitClient
import com.example.fornitewiki.domain.repository.CosmeticsRepositoryImpl
import com.example.fornitewiki.domain.repository.MapRepositoryImpl
import com.example.fornitewiki.domain.repository.ShopRepositoryImpl
import com.example.fornitewiki.domain.usecase.GetCosmeticsUseCase
import com.example.fornitewiki.domain.usecase.GetMapUseCase
import com.example.fornitewiki.ui.FortniteApp
import com.example.fornitewiki.ui.cosmetics.CosmeticsViewModel
import com.example.fornitewiki.ui.map.MapViewModel
import com.example.fornitewiki.ui.shop.ShopViewModel
import com.example.fornitewiki.ui.theme.ForniteWikiTheme

class MainActivity : ComponentActivity() {

    // Con viewModels() los datos sobreviven a un giro de pantalla (antes se descargaban otra vez).
    private val cosmeticsViewModel: CosmeticsViewModel by viewModels {
        viewModelFactory {
            initializer {
                CosmeticsViewModel(
                    GetCosmeticsUseCase(CosmeticsRepositoryImpl(RetrofitClient.apiService))
                )
            }
        }
    }

    private val mapViewModel: MapViewModel by viewModels {
        viewModelFactory {
            initializer {
                MapViewModel(GetMapUseCase(MapRepositoryImpl(RetrofitClient.apiService)))
            }
        }
    }

    private val shopViewModel: ShopViewModel by viewModels {
        viewModelFactory {
            initializer {
                ShopViewModel(ShopRepositoryImpl(RetrofitClient.apiService))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Barras del sistema transparentes con iconos claros (el fondo de la app es oscuro)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            ForniteWikiTheme {
                FortniteApp(
                    cosmeticsViewModel = cosmeticsViewModel,
                    mapViewModel = mapViewModel,
                    shopViewModel = shopViewModel
                )
            }
        }
    }
}
