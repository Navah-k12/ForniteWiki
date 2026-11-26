package com.example.fornitewiki.ui.welcome

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.fornitewiki.ui.components.fortniteClickable
import com.example.fornitewiki.ui.theme.FortniteDarkBg
import com.example.fornitewiki.ui.theme.FortniteGold
import com.example.fornitewiki.ui.theme.FortniteYellow

/**
 * Arte de carga de Fortnite Battle Royale (1920x1080). Es de Epic Games: no se copia al
 * repositorio, se descarga al abrir la app (Coil lo guarda en caché). Si no hay internet o la
 * URL deja de existir, se ve el degradado de respaldo y la pantalla sigue funcionando.
 */
private const val KEY_ART_URL =
    "https://cdn2.unrealengine.com/Fortnite%2Fblog%2Fpatch-v-1-6---fortnite-battle-royale%2F" +
        "Fortnite_BR_Key-Art_w-Logo_ENG-1920x1080-3e2ce1453476b725fa59e7aeb6ecb90e4b75a0df.jpg"

private val PlateLight = Color(0xFF5E7044)
private val PlateDark = Color(0xFF3D4A2F)
private val PlateEdge = Color(0xFF2A3320)

/** Aparece (alpha) y sube unos dp, con retraso para escalonar los elementos. */
@Composable
private fun Modifier.entrance(visible: Boolean, delayMillis: Int, rise: Dp = 24.dp): Modifier {
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 600, delayMillis = delayMillis, easing = FastOutSlowInEasing),
        label = "entrance"
    )
    return this.graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * rise.toPx()
    }
}

/**
 * Pantalla de entrada: arte a pantalla completa, cartel con el nombre arriba a la izquierda
 * y botón para comenzar.
 */
@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val transition = rememberInfiniteTransition(label = "welcome")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Respaldo si el arte no carga
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0E4A78), Color(0xFF14284A), FortniteDarkBg))
            )
    ) {
        // Arte: se recorta para que quede Jonesy al centro (la imagen es horizontal y el teléfono vertical)
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(KEY_ART_URL)
                .crossfade(700)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(horizontalBias = -0.15f, verticalBias = 0f),
            modifier = Modifier.fillMaxSize()
        )

        // Sombras arriba y abajo para que el texto se lea sobre el arte
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.42f)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, FortniteDarkBg.copy(alpha = 0.96f))))
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            LogoPlate(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .entrance(started, delayMillis = 100, rise = 12.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
            ) {
                val buttonShape = RoundedCornerShape(14.dp)
                Box(modifier = Modifier.entrance(started, delayMillis = 800, rise = 40.dp)) {
                    Surface(
                        color = FortniteYellow,
                        shape = buttonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = pulse
                                scaleY = pulse
                            }
                            .shadow(12.dp, buttonShape, ambientColor = FortniteGold, spotColor = FortniteGold)
                            .fortniteClickable(scaleDown = 0.94f, onClick = onStart)
                    ) {
                        // Alto mínimo (no fijo): crece si el usuario aumenta el tamaño de letra
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = "¡COMENZAR!",
                                color = Color.Black,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 2.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Datos de fortnite-api.com · No afiliada a Epic Games",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.entrance(started, delayMillis = 1000, rise = 0.dp)
                )
            }
        }
    }
}

/** Cartel con el nombre de la app, al estilo del cartel verde oliva del arte de Battle Royale. */
@Composable
private fun LogoPlate(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .shadow(10.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(PlateLight, PlateDark)))
            .border(2.dp, PlateEdge, shape)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(
            text = "FORNITE",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = 3.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF16190F))
                .padding(horizontal = 10.dp, vertical = 2.dp)
        )
        Text(
            text = "WIKI",
            style = TextStyle(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFFFC107))),
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = 4.sp,
                shadow = Shadow(Color(0xFF2A2A00), Offset(3f, 5f), 0f)
            )
        )
        Text(
            text = "GUÍA NO OFICIAL",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
    }
}
