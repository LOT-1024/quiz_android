package com.example.quiztest.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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

@Composable
fun HeaderBar(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textPrimary = if (isDarkTheme) Color(0xFFFFFFFF) else Color(0xFF0F172A)
    val textSecondary = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF8E95A5)
    val controlBorder = if (isDarkTheme) Color(0xFF2E333D) else Color(0xFFE2E8F0)
    val controlBackground = if (isDarkTheme) Color(0xFF1B1E26) else Color(0xFFFFFFFF)
    val crimsonRed = Color(0xFFC51E2B)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Logo: "SPLIT" + red square + "TRIVIA BOARD"
        Text(
            text = "SPLIT",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textPrimary,
            letterSpacing = (-0.5).sp
        )

        Spacer(modifier = Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(crimsonRed)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "TRIVIA BOARD",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = textSecondary,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        // Theme toggle button
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .border(1.dp, controlBorder, CircleShape)
                .background(controlBackground)
                .clickable(onClick = onToggleTheme)
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isDarkTheme) "🌙" else "☀️",
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isDarkTheme) "Dark" else "Light",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = textPrimary
            )
        }
    }
}
