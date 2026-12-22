package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantCreamGold
import com.example.ui.theme.RevelationGold
import com.example.ui.theme.StoneAltar

@Composable
fun HeroArtworkBanner(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = StoneAltar,
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        RevelationGold.copy(alpha = 0.75f),
                        RevelationGold.copy(alpha = 0.25f),
                        RevelationGold.copy(alpha = 0.75f)
                    )
                )
            ),
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                RevelationGold.copy(alpha = 0.16f),
                                ObsidianNight.copy(alpha = 0.96f)
                            )
                        )
                    )
            ) {
                Text(
                    text = stringResource(R.string.brand_title).uppercase(),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 44.sp,
                        lineHeight = 50.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 6.sp,
                        shadow = Shadow(
                            color = RevelationGold.copy(alpha = 0.6f),
                            offset = Offset(0f, 0f),
                            blurRadius = 24f
                        )
                    ),
                    color = RadiantCreamGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = 12.dp, start = 16.dp, end = 16.dp)
                        .testTag("brand_title_banner")
                )
                Image(
                    painter = painterResource(id = R.drawable.hero_revelacion),
                    contentDescription = stringResource(R.string.hero_image_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = RadiantCreamGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Text(
                    text = "La Palabra viva y eficaz · ${stringResource(R.string.hero_verse_ref)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp, top = 2.dp)
                )
            }
        }
    }
}
