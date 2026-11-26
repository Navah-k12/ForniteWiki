package com.example.fornitewiki.ui.cosmetics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fornitewiki.data.model.CosmeticItem
import com.example.fornitewiki.ui.components.FortniteLayout
import com.example.fornitewiki.ui.components.fortniteClickable
import com.example.fornitewiki.ui.theme.FortniteDarkBg
import com.example.fornitewiki.ui.theme.getRarityBrush
import com.example.fornitewiki.ui.theme.getRarityColor
import androidx.compose.ui.graphics.Color

/**
 * Tarjeta plana y compacta: imagen sobre fondo del color de la rareza,
 * nombre en una franja inferior y una barra fina con el color de la rareza.
 */
@Composable
fun CosmeticItemCard(
    item: CosmeticItem,
    onClick: () -> Unit
) {
    val rarityColor = getRarityColor(item.rarity?.value)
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
        AsyncImage(
            model = item.images?.icon ?: item.images?.smallIcon,
            contentDescription = item.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 28.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .background(FortniteDarkBg.copy(alpha = 0.85f))
                .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 7.dp)
        ) {
            Text(
                text = item.name ?: "Cosmético",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
