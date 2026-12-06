package com.yesmin.ai.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun StatusChip(online: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (online) Color(0x3346D17A) else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = if (online) "● Online" else "● Offline – API key set karein",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}
