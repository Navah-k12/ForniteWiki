package com.example.fornitewiki.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.fornitewiki.ui.components.FortniteErrorCard
import com.example.fornitewiki.ui.components.FortniteHUDHeader
import com.example.fornitewiki.ui.components.FortniteLayout
import com.example.fornitewiki.ui.components.FortniteSkeletonList
import com.example.fornitewiki.ui.theme.FortniteCardBg
import com.example.fornitewiki.ui.theme.FortniteDarkBg

@Composable
fun HomeScreen(viewModel: NewsViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FortniteDarkBg)
    ) {
        FortniteHUDHeader(
            title = "Noticias",
            subtitle = "Parches, eventos y temporadas"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = FortniteLayout.ScreenPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val state = uiState) {
                is NewsUiState.Loading -> FortniteSkeletonList()
                is NewsUiState.Error -> Box(Modifier.fillMaxSize()) {
                    FortniteErrorCard(
                        title = "No se pudieron cargar las noticias",
                        message = state.message,
                        onRetry = { viewModel.fetchNews() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is NewsUiState.Success -> {
                    LazyColumn(
                        // En tabletas las tarjetas no se estiran: ancho máximo y centradas
                        modifier = Modifier
                            .widthIn(max = FortniteLayout.ContentMaxWidth)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(top = 2.dp, bottom = 12.dp)
                    ) {
                        items(state.news) { item ->
                            val shape = RoundedCornerShape(14.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(FortniteCardBg)
                                    .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
                            ) {
                                AsyncImage(
                                    model = item.image,
                                    contentDescription = item.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f),
                                    contentScale = ContentScale.Crop
                                )
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = item.title,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    item.body?.let { bodyText ->
                                        if (bodyText.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = bodyText,
                                                color = Color.LightGray,
                                                fontSize = 12.sp,
                                                lineHeight = 17.sp,
                                                maxLines = 4,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
