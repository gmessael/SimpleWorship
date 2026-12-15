package com.simpleworship.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpleworship.app.ui.MainTab
import com.simpleworship.app.R

@Composable
fun FloatingPillBottomNav(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(34.dp)

    // Gradasi isi kaca gelap (smoked glassmorphism)
    val glassFillBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF020105).copy(alpha = 8f),
            Color(0xFF020105).copy(alpha = 5f),
            Color(0xFF020105).copy(alpha = 3f)
        )
    )

    // Rim light / border kaca: terang di atas & tepi, lembut di tengah
    val glassBorderBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.42f),
            Color.White.copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.24f)
        )
    )

    // Warna ikon & teks seperti di gambar 1
    val activeColor = Color(0xFF7C4DFF)
    val inactiveIconColor = Color.White
    val inactiveTextColor = Color.White.copy(alpha = 0.55f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(pillShape)
                .background(glassFillBrush)
                .border(width = 1.dp, brush = glassBorderBrush, shape = pillShape)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val items = listOf(
                Triple(MainTab.LIVE, "Live", R.drawable.ic_nav_live),
                Triple(MainTab.SONGS, "Songs", R.drawable.ic_nav_songs),
                Triple(MainTab.BIBLE, "Bible", R.drawable.ic_nav_bible),
                Triple(MainTab.MEDIA, "Media", R.drawable.ic_nav_media)
            )

            items.forEach { (tab, label, icon) ->
                NavPillItem(
                    iconRes = icon,
                    label = label,
                    selected = selectedTab == tab,
                    activeColor = activeColor,
                    inactiveIconColor = inactiveIconColor,
                    inactiveTextColor = inactiveTextColor,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NavPillItem(
    iconRes: Int,
    label: String,
    selected: Boolean,
    activeColor: Color,
    inactiveIconColor: Color,
    inactiveTextColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor by animateColorAsState(
        targetValue = if (selected) activeColor else inactiveIconColor,
        animationSpec = tween(180),
        label = "nav_icon_color"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) activeColor else inactiveTextColor,
        animationSpec = tween(180),
        label = "nav_text_color"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}