package com.tahsin.thehorizon

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * First UI milestone for ORIN AI.
 *
 * The real chat composer and send action will be enabled only after the
 * authenticated backend endpoint and per-user conversation storage exist.
 */
@Composable
internal fun OrinScreen() {
    val palette = LocalHorizonPalette.current
    val panelShape = RoundedCornerShape(24.dp)

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.Transparent,
            shape = panelShape
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            listOf(palette.panelTop, palette.panelMid, palette.panelBottom)
                        ),
                        panelShape
                    )
                    .border(1.dp, palette.border, panelShape)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .background(
                            Brush.linearGradient(listOf(palette.highlight, palette.accent, palette.accentDeep)),
                            CircleShape
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✦", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "ORIN AI",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "Your personal AI space inside The Horizon",
                    color = palette.muted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "A new kind of conversation starts here.",
                    color = palette.highlight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    "Ask questions, explore ideas, or get help using Horizon. Your AI conversations will be kept separate from your regular messages.",
                    color = palette.muted,
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(palette.panelTop, palette.panelBottom)),
                    RoundedCornerShape(20.dp)
                )
                .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "WHAT ORIN WILL HELP WITH",
                color = palette.highlight,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            OrinFeatureRow("✧", "Ask anything", "Get explanations, ideas, and useful answers.")
            OrinFeatureRow("⌘", "Horizon assistant", "Get help understanding and using app features.")
            OrinFeatureRow("◷", "Private conversation history", "Your ORIN chats will stay separate from friend messages.")
            OrinFeatureRow("◇", "Personal memory", "Memory will be scoped to the signed-in Horizon account.")
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = palette.panelBottom.copy(alpha = 0.78f),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, palette.accent.copy(alpha = 0.42f))
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .background(Color(0xFFFFC56E), CircleShape)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        "AI connection is not enabled yet",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "This is the first interface milestone. ORIN will start answering after its secure backend and private chat storage are connected.",
                    color = palette.muted,
                    fontSize = 11.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
private fun OrinFeatureRow(symbol: String, title: String, description: String) {
    val palette = LocalHorizonPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(palette.accent.copy(alpha = 0.20f), RoundedCornerShape(12.dp))
                .border(1.dp, palette.accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(symbol, color = palette.highlight, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.size(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}
