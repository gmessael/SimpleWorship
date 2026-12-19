package com.simpleworship.app.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpleworship.app.data.local.MediaItemEntity
import com.simpleworship.app.data.model.MediaCategory
import com.simpleworship.app.ui.theme.DmSansFontFamily
import com.simpleworship.app.ui.theme.JetBrainsMonoFontFamily
import com.simpleworship.app.ui.theme.OliveLimeOnPrimary
import com.simpleworship.app.ui.theme.OliveLimePrimary
import com.simpleworship.app.ui.theme.OliveOutlineVariant
import com.simpleworship.app.ui.theme.OliveSurfaceContainer
import com.simpleworship.app.ui.theme.OliveSurfaceHigh
import com.simpleworship.app.ui.theme.OliveTextPrimary
import com.simpleworship.app.ui.theme.OliveTextSecondary
import com.simpleworship.app.ui.theme.PlusJakartaFontFamily
import java.util.Locale

fun MediaItemEntity.isVideoMedia(): Boolean {
    val t = type.trim().uppercase(Locale.US)
    return t == "VIDEO" || t.startsWith("VIDEO/")
}

fun MediaItemEntity.isImageMedia(): Boolean {
    val t = type.trim().uppercase(Locale.US)
    return t == "IMAGE" || t.startsWith("IMAGE/")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackgroundPickerBottomSheet(
    mediaItems: List<MediaItemEntity>,
    activeBackgroundId: Long,
    onSelect: (MediaItemEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val imageItems = remember(mediaItems) { mediaItems.filter { it.isImageMedia() } }
    val videoItems = remember(mediaItems) { mediaItems.filter { it.isVideoMedia() } }

    val initialTab = remember(mediaItems, activeBackgroundId) {
        val activeItem = mediaItems.firstOrNull { it.id == activeBackgroundId }
        if (activeItem?.isVideoMedia() == true) MediaCategory.VIDEO else MediaCategory.IMAGE
    }
    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }
    val displayedItems = if (selectedTab == MediaCategory.IMAGE) imageItems else videoItems

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = OliveSurfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Pilih Background Aktif",
                color = OliveTextPrimary,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(OliveSurfaceHigh)
                    .border(1.dp, OliveOutlineVariant, CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BackgroundPickerTabButton(
                    label = "Gambar (${imageItems.size})",
                    isSelected = selectedTab == MediaCategory.IMAGE,
                    onClick = { selectedTab = MediaCategory.IMAGE },
                    modifier = Modifier.weight(1f)
                )
                BackgroundPickerTabButton(
                    label = "Video (${videoItems.size})",
                    isSelected = selectedTab == MediaCategory.VIDEO,
                    onClick = { selectedTab = MediaCategory.VIDEO },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (displayedItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedTab == MediaCategory.IMAGE) {
                            "Belum ada background gambar. Tambahkan di tab Media."
                        } else {
                            "Belum ada background video. Tambahkan di tab Media."
                        },
                        color = OliveTextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(260.dp)
                ) {
                    items(
                        items = displayedItems,
                        key = { "${selectedTab.name}_${it.id}" }
                    ) { item ->
                        val isActive = item.id == activeBackgroundId
                        Box(
                            modifier = Modifier
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) OliveLimePrimary else OliveOutlineVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelect(item) }
                        ) {
                            MediaBackgroundLayer(
                                uri = item.uri,
                                mediaType = if (selectedTab == MediaCategory.VIDEO) {
                                    MediaCategory.VIDEO
                                } else {
                                    MediaCategory.IMAGE
                                },
                                enableVideoPlayback = false,
                                modifier = Modifier.fillMaxSize()
                            )

                            if (selectedTab == MediaCategory.VIDEO) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.7f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "VIDEO",
                                        color = OliveLimePrimary,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = item.name,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    maxLines = 1,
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

@Composable
private fun BackgroundPickerTabButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(CircleShape)
            .background(if (isSelected) OliveLimePrimary else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) OliveLimeOnPrimary else OliveTextSecondary,
            fontFamily = DmSansFontFamily,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}