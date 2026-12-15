package com.simpleworship.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simpleworship.app.R
import com.simpleworship.app.ui.theme.AccentPurple
import com.simpleworship.app.ui.theme.BorderSubtle
import com.simpleworship.app.ui.theme.ConnectedGreen
import com.simpleworship.app.ui.theme.LiveRed
import com.simpleworship.app.ui.theme.TextSecondary
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.simpleworship.app.ui.theme.TextPrimary

@Composable
fun SimpleWorshipTopBar(
    isConnected: Boolean,
    deviceName: String,
    isServerRunning: Boolean,
    onQrClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent) // Biarkan AmbientBackgroundBrush dari MainActivity tembus
            .statusBarsPadding()
            .displayCutoutPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    )
    {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: White monochrome SW1 logo + SIMPLEWORSHIP
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {




                Image(
                    painter = painterResource(id = R.drawable.sw1_logo), // Pastikan sudah memakai file SW1_2.png
                    contentDescription = "SW1 Logo",
                    contentScale = ContentScale.Fit,
                    // colorFilter dihapus agar gradasi ungu-biru aslinya muncul
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                fontWeight = FontWeight.Normal,
                                color = TextPrimary,
                                letterSpacing = 1.0.sp
                            )
                        ) {
                            append("SIMPLE")
                        }
                        withStyle(
                            style = SpanStyle(
                                fontWeight = FontWeight.Bold, // Regular
                                color = TextPrimary.copy(alpha = 0.85f), // Sedikit lebih lembut agar kontras dengan Bold
                                letterSpacing = 1.0.sp
                            )
                        ) {
                            append("WORSHIP")
                        }
                    },
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right: Aligned 2-line status + QR Code button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.widthIn(max = 150.dp)
                ) {
                    // Row 1: Dot + Connected/Disconnected
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.width(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isConnected) ConnectedGreen else LiveRed)
                            )
                        }
                        Text(
                            text = if (isConnected) "Connected" else "Disconnected",
                            color = if (isConnected) ConnectedGreen else LiveRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    // Row 2: Monitor icon + device name (left edge strictly aligned with dot above)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.width(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tv,
                                contentDescription = "External Display",
                                tint = TextSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = deviceName,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isServerRunning) AccentPurple.copy(alpha = 0.25f)
                            else Color(0xFF1E1733)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isServerRunning) AccentPurple else BorderSubtle,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable(onClick = onQrClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = "Local Web Server & QR Stage View",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
