package com.yadha.dharmasya.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yadha.dharmasya.ui.theme.MutedSaffron
import com.yadha.dharmasya.ui.theme.SubtleBorderColor
import com.yadha.dharmasya.ui.theme.WarmGold

@Composable
fun IndianDecorativeDivider(
    modifier: Modifier = Modifier,
    color: Color = SubtleBorderColor,
    accentColor: Color = WarmGold
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = color
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .background(accentColor.copy(alpha = 0.15f), CircleShape)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.height(12.dp)
            )
        }
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = color
        )
    }
}

@Composable
fun SacredSymbolBadge(
    symbol: String = "ॐ",
    modifier: Modifier = Modifier
) {
    Text(
        text = symbol,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Serif,
        color = MutedSaffron,
        modifier = modifier
    )
}
