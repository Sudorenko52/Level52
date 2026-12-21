package com.example.shared.components.badges

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MonarchCoin

@Composable
fun CoinBadge(
    amount: Int,
    modifier: Modifier = Modifier,
    isLarge: Boolean = false
) {
    val coinSize = if (isLarge) 18.dp else 14.dp
    val textPadding = if (isLarge) 4.dp else 3.dp

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        MonarchCoin(
            size = coinSize,
            glow = true
        )
        Text(
            text = " $amount",
            color = Color.White,
            fontSize = if (isLarge) 13.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = textPadding)
        )
    }
}

