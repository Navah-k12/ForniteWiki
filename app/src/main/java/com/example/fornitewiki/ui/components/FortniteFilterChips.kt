package com.example.fornitewiki.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fornitewiki.ui.theme.FortniteCardBg
import com.example.fornitewiki.ui.theme.FortniteCyan

/** Una opción de filtro. [key] es null para "Todos". */
data class FilterOption(
    val key: String?,
    val label: String,
    val color: Color,
    val count: Int,
    val icon: String? = null
)

/**
 * Fila de chips con scroll horizontal.
 *  - [solid] = true: el chip elegido se rellena con su color (filtro principal, por tipo).
 *  - [solid] = false: el chip elegido solo se tiñe y se bordea (filtro secundario, por rareza).
 *  - [compact] = true: chips más bajos para el filtro secundario.
 */
@Composable
fun FortniteFilterChips(
    options: List<FilterOption>,
    selectedKey: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
    solid: Boolean = false,
    compact: Boolean = false
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(horizontal = FortniteLayout.ScreenPadding)
    ) {
        items(options, key = { it.key ?: "__all__" }) { option ->
            val selected = option.key == selectedKey
            val shape = RoundedCornerShape(50)

            val background = when {
                selected && solid -> option.color
                selected -> option.color.copy(alpha = 0.22f)
                else -> FortniteCardBg
            }
            val borderColor = when {
                selected -> option.color
                else -> Color.White.copy(alpha = 0.10f)
            }
            val textColor = when {
                selected && solid -> Color.Black
                selected -> Color.White
                else -> Color.LightGray
            }
            val countColor = when {
                selected && solid -> Color.Black.copy(alpha = 0.6f)
                selected -> option.color
                else -> Color.Gray
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(shape)
                    .background(background)
                    .border(1.dp, borderColor, shape)
                    .fortniteClickable(scaleDown = 0.94f) { onSelect(option.key) }
                    .padding(
                        horizontal = if (compact) 9.dp else 11.dp,
                        vertical = if (compact) 4.dp else 7.dp
                    )
            ) {
                if (option.icon != null) {
                    Text(text = option.icon, fontSize = if (compact) 11.sp else 13.sp)
                    Spacer(modifier = Modifier.width(5.dp))
                } else if (option.key != null) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(option.color)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                }
                Text(
                    text = option.label,
                    color = textColor,
                    fontSize = if (compact) 11.sp else 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = option.count.toString(),
                    color = countColor,
                    fontSize = if (compact) 10.sp else 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

/** Arma las opciones de rareza: "Todos" + una por cada rareza, de la más rara a la más común. */
fun buildRarityOptions(
    keys: List<Pair<String, String>>,
    colorOf: (String) -> Color,
    rankOf: (String) -> Int,
    total: Int
): List<FilterOption> {
    val grouped = keys.groupBy({ it.first }, { it.second })
    val rarities = grouped
        .map { (key, labels) ->
            FilterOption(key = key, label = labels.first(), color = colorOf(key), count = labels.size)
        }
        .sortedWith(compareBy({ rankOf(it.key.orEmpty()) }, { it.label }))
    return listOf(FilterOption(null, "Todas", FortniteCyan, total)) + rarities
}
