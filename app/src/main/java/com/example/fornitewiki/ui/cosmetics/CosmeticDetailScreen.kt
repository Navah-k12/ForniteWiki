package com.example.fornitewiki.ui.cosmetics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fornitewiki.data.model.CosmeticItem
import com.example.fornitewiki.ui.components.FortniteDetailTopBar
import com.example.fornitewiki.ui.components.FortniteLayout
import com.example.fornitewiki.ui.components.FortniteRarityBadge
import com.example.fornitewiki.ui.theme.FortniteCardBg
import com.example.fornitewiki.ui.theme.FortniteCyan
import com.example.fornitewiki.ui.theme.FortniteDarkBg
import com.example.fornitewiki.ui.theme.getRarityBrush
import com.example.fornitewiki.ui.theme.getRarityColor

@Composable
fun CosmeticDetailScreen(
    item: CosmeticItem,
    onBackClick: () -> Unit
) {
    val rarityColor = getRarityColor(item.rarity?.value)
    val rarityText = rarityLabel(rarityKey(item), item.rarity?.displayValue)
    val typeText = typeLabel(typeKey(item))

    // Datos opcionales: la API a veces no los trae
    val setText: String? = item.set?.text
    val introText: String? = item.introduction?.text
    val seriesText: String? = item.series?.values
    val infoRows = listOf(
        "Rareza" to rarityText,
        "Tipo" to typeText,
        "Colección" to setText,
        "Serie" to seriesText,
        "Introducción" to introText
    ).filter { !it.second.isNullOrBlank() }

    // Box externo: en tabletas el contenido queda centrado y con ancho máximo
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FortniteDarkBg),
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
            FortniteDetailTopBar(title = typeText, onBack = onBackClick)

            Spacer(modifier = Modifier.height(12.dp))

            // Imagen: casi cuadrada, el alto sigue al ancho
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(getRarityBrush(rarityColor))
                    .border(1.5.dp, rarityColor.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
            ) {
                AsyncImage(
                    model = item.images?.icon ?: item.images?.smallIcon,
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = item.name ?: "Cosmético desconocido",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            FortniteRarityBadge(rarityText = rarityText, rarityColor = rarityColor)

            Spacer(modifier = Modifier.height(14.dp))

            // Descripción
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(FortniteCardBg)
                    .padding(14.dp)
            ) {
                Text(
                    text = "DESCRIPCIÓN",
                    color = FortniteCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                val description: String? = item.description
                Text(
                    text = if (description.isNullOrBlank()) "Sin descripción disponible." else description,
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Ficha de datos
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(FortniteCardBg)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                infoRows.forEach { (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = label, color = Color.Gray, fontSize = 12.sp)
                        Text(
                            text = value.orEmpty(),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
