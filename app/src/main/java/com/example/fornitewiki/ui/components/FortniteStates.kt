package com.example.fornitewiki.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fornitewiki.ui.theme.FortniteCardBg
import com.example.fornitewiki.ui.theme.FortniteCyan
import com.example.fornitewiki.ui.theme.FortniteNeonPink

/** Convierte el texto técnico de una excepción en un mensaje que el jugador entiende. */
fun String?.toFriendlyError(): String {
    val raw = this?.lowercase().orEmpty()
    return when {
        "resolve host" in raw || "unknownhost" in raw || "network" in raw || "connect" in raw ->
            "No hay conexión con la isla. Revisa tu internet e inténtalo otra vez."
        "timeout" in raw || "timed out" in raw ->
            "El servidor tardó demasiado en responder. Inténtalo otra vez."
        else -> "Algo salió mal al cargar los datos. Inténtalo otra vez."
    }
}

/** Pincel animado "brillo" para los esqueletos de carga. */
@Composable
fun shimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerX"
    )
    return Brush.linearGradient(
        colors = listOf(
            FortniteCardBg,
            Color.White.copy(alpha = 0.10f),
            FortniteCardBg
        ),
        start = androidx.compose.ui.geometry.Offset(x, 0f),
        end = androidx.compose.ui.geometry.Offset(x + 400f, 300f)
    )
}

/** Cuadrícula de tarjetas "fantasma" mientras llegan los datos. */
@Composable
fun FortniteSkeletonGrid(
    modifier: Modifier = Modifier,
    count: Int = 18
) {
    val brush = shimmerBrush()
    LazyVerticalGrid(
        columns = FortniteLayout.CardGrid,
        modifier = modifier.fillMaxSize(),
        userScrollEnabled = false,
        horizontalArrangement = Arrangement.spacedBy(FortniteLayout.GridGap),
        verticalArrangement = Arrangement.spacedBy(FortniteLayout.GridGap),
        contentPadding = PaddingValues(top = 2.dp, bottom = 12.dp)
    ) {
        items(List(count) { it }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(FortniteLayout.CardAspect)
                    .clip(RoundedCornerShape(12.dp))
                    .background(brush)
                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            )
        }
    }
}

/** Lista de tarjetas "fantasma" para las noticias. */
@Composable
fun FortniteSkeletonList(
    modifier: Modifier = Modifier,
    count: Int = 3
) {
    val brush = shimmerBrush()
    LazyColumn(
        modifier = modifier
            .widthIn(max = FortniteLayout.ContentMaxWidth)
            .fillMaxSize(),
        userScrollEnabled = false,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp)
    ) {
        items(List(count) { it }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.4f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(brush)
                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(20.dp))
            )
        }
    }
}

/** Tarjeta de error con botón de reintento. */
@Composable
fun FortniteErrorCard(
    title: String,
    message: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = FortniteCyan
) {
    Surface(
        color = FortniteCardBg,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .border(1.dp, FortniteNeonPink.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(text = "📡", fontSize = 34.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title.uppercase(),
                color = FortniteNeonPink,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                letterSpacing = 0.8.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message.toFriendlyError(),
                color = Color.LightGray,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                color = accent,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fortniteClickable(onClick = onRetry)
            ) {
                Text(
                    text = "↻ REINTENTAR",
                    color = Color.Black,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }
    }
}

/** Estado vacío (sin datos o sin resultados de búsqueda). */
@Composable
fun FortniteEmptyState(
    icon: String,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = icon, fontSize = 44.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title.uppercase(),
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 15.sp,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message,
            color = Color.Gray,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}
