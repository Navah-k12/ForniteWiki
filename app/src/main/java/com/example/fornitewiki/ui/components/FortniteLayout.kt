package com.example.fornitewiki.ui.components

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.ui.unit.dp

/**
 * Medidas compartidas. Reglas del diseño compacto:
 *  - Las tarjetas usan proporción (aspectRatio), nunca alto fijo en dp.
 *  - Las columnas salen del ancho disponible: 3 en un teléfono de 411 dp, 2 en uno de 320 dp.
 *  - Márgenes de 12 dp y separación de 8 dp entre tarjetas.
 */
object FortniteLayout {
    val CardGrid = GridCells.Adaptive(minSize = 100.dp)

    /** Ancho / alto de las tarjetas de cosmético y de tienda. */
    const val CardAspect = 0.8f

    val ScreenPadding = 12.dp
    val GridGap = 8.dp

    /** Ancho máximo del contenido en listas y detalles (tabletas). */
    val ContentMaxWidth = 640.dp
    val DetailMaxWidth = 480.dp
}
