package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleJsonRepository
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantCreamGold
import com.example.ui.theme.RevelationGold
import com.example.ui.theme.SlateSanctuary
import com.example.ui.theme.WarmStoneText

@Composable
fun GlobalFontSizeBar(
    fontSizeSp: Int,
    onDecreaseFontSize: () -> Unit,
    onIncreaseFontSize: () -> Unit,
    modifier: Modifier = Modifier,
    minFontSizeSp: Int = BibleJsonRepository.MIN_BIBLE_FONT_SIZE_SP,
    maxFontSizeSp: Int = BibleJsonRepository.MAX_BIBLE_FONT_SIZE_SP
) {
    val canDecrease = fontSizeSp > minFontSizeSp
    val canIncrease = fontSizeSp < maxFontSizeSp

    Surface(
        color = SlateSanctuary,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("global_font_size_bar")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(start = 16.dp, end = 8.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatSize,
                            contentDescription = null,
                            tint = RevelationGold.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.biblia_font_global_label, fontSizeSp),
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmStoneText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("global_font_size_label")
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        GlobalFontStepButton(
                            label = stringResource(R.string.biblia_font_decrease_label),
                            contentDesc = stringResource(R.string.biblia_font_decrease_cd),
                            enabled = canDecrease,
                            onClick = onDecreaseFontSize,
                            testTag = "global_font_decrease_button"
                        )
                        GlobalFontStepButton(
                            label = stringResource(R.string.biblia_font_increase_label),
                            contentDesc = stringResource(R.string.biblia_font_increase_cd),
                            enabled = canIncrease,
                            onClick = onIncreaseFontSize,
                            testTag = "global_font_increase_button"
                        )
                    }
                }
            }
            HorizontalDivider(color = RevelationGold.copy(alpha = 0.22f))
        }
    }
}

@Composable
private fun GlobalFontStepButton(
    label: String,
    contentDesc: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .semantics { contentDescription = contentDesc }
            .testTag(testTag)
    ) {
        Surface(
            color = ObsidianNight.copy(alpha = if (enabled) 0.78f else 0.36f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(
                width = 1.dp,
                color = RevelationGold.copy(alpha = if (enabled) 0.65f else 0.22f)
            ),
            modifier = Modifier.defaultMinSize(minWidth = 36.dp, minHeight = 28.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = RadiantCreamGold.copy(alpha = if (enabled) 1f else 0.36f),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
