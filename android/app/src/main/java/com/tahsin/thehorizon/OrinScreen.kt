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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
internal fun OrinScreen() {
    val palette = LocalHorizonPalette.current
    val context = LocalContext.current
    val api = remember { HorizonApi(context) }
    val scope = rememberCoroutineScope()
    val panelShape = RoundedCornerShape(24.dp)

    var conversationId by remember { mutableStateOf<String?>(null) }
    var conversations by remember { mutableStateOf<List<OrinConversation>>(emptyList()) }
    var messages by remember { mutableStateOf<List<OrinChatMessage>>(emptyList()) }
    var draft by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Your private ORIN space is ready.") }

    LaunchedEffect(Unit) {
        try {
            conversations = api.getOrinConversations()
            val latest = conversations.firstOrNull()
            if (latest != null) {
                conversationId = latest.id
                messages = api.getOrinMessages(latest.id)
            }
        } catch (_: Exception) {
            status = "Sign in to open your private ORIN conversations."
        }
    }

    Column(
        modifier = Modifier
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
                        .size(82.dp)
                        .background(palette.highlight.copy(alpha = 0.10f), CircleShape)
                        .border(1.dp, palette.highlight.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .background(
                                Brush.linearGradient(listOf(palette.highlight, palette.accent, palette.accentDeep)),
                                CircleShape
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("O", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "✦",
                            modifier = Modifier.align(Alignment.TopEnd).padding(7.dp),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("ORIN AI", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                Spacer(Modifier.height(6.dp))
                Text("DEMO MODE · AI PROVIDER NOT CONNECTED", color = palette.highlight, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(5.dp))
                Text(
                    "Your personal AI space inside The Horizon",
                    color = palette.muted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Intelligence Beyond the Horizon",
                    color = palette.highlight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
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
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("YOUR CONVERSATION", color = palette.highlight, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                TextButton(
                    onClick = {
                        conversationId = null
                        messages = emptyList()
                        status = "New private conversation."
                    },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text(
                        "＋ New chat",
                        color = palette.highlight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (conversations.size > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("RECENT CHATS", color = palette.muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    conversations.take(5).forEach { item ->
                        TextButton(
                            onClick = {
                                if (!loading && item.id != conversationId) {
                                    scope.launch {
                                        loading = true
                                        try {
                                            messages = api.getOrinMessages(item.id)
                                            conversationId = item.id
                                            status = "Conversation loaded."
                                        } catch (error: Exception) {
                                            status = error.message ?: "Could not load this conversation."
                                        } finally {
                                            loading = false
                                        }
                                    }
                                }
                            },
                            enabled = !loading,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(
                                (if (item.id == conversationId) "●  " else "○  ") + item.title,
                                color = if (item.id == conversationId) palette.highlight else palette.muted,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (messages.isEmpty()) {
                Text(
                    "Hello! I'm ORIN. Ask me something and let's explore it together.",
                    color = Color.White,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            } else {
                messages.forEach { message ->
                    val fromUser = message.role == "user"
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = if (fromUser) 28.dp else 0.dp, end = if (fromUser) 0.dp else 28.dp)
                            .background(
                                if (fromUser) palette.accent.copy(alpha = 0.24f) else palette.panelBottom,
                                RoundedCornerShape(16.dp)
                            )
                            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            if (fromUser) "YOU" else "ORIN",
                            color = palette.highlight,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(message.content, color = Color.White, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }

            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= 6000) draft = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Message ORIN…", color = palette.muted) },
                enabled = !loading,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = palette.highlight,
                    unfocusedBorderColor = palette.border,
                    cursorColor = palette.highlight
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = palette.highlight,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.size(12.dp))
                }
                Button(
                    enabled = draft.isNotBlank() && !loading,
                    onClick = {
                        val outgoing = draft.trim()
                        draft = ""
                        loading = true
                        status = "ORIN is preparing a reply…"
                        scope.launch {
                            try {
                                val result = api.sendOrinMessage(conversationId, outgoing)
                                conversationId = result.first
                                messages = api.getOrinMessages(result.first)
                                conversations = api.getOrinConversations()
                                status = if (result.second.isDemo) "Demo reply saved to your private ORIN history." else "AI reply saved to your private ORIN history."
                            } catch (error: Exception) {
                                draft = outgoing
                                status = error.message ?: "ORIN could not reply right now."
                            } finally {
                                loading = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = Color.White,
                        disabledContainerColor = palette.accent.copy(alpha = 0.35f)
                    )
                ) {
                    Text("Ask ORIN")
                }
            }

            Text(status, color = palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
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
                "BUILT FOR YOUR HORIZON",
                color = palette.highlight,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            OrinFeatureRow("✧", "Ask anything", "Get explanations, ideas, and useful answers.")
            OrinFeatureRow("⌘", "Horizon assistant", "Get help understanding and using app features.")
            OrinFeatureRow("◷", "Private conversation history", "Your ORIN chats stay separate from friend messages.")
            OrinFeatureRow("◇", "Personal memory", "Memory is scoped to the signed-in Horizon account.")
        }
    }
}

@Composable
private fun OrinFeatureRow(symbol: String, title: String, description: String) {
    val palette = LocalHorizonPalette.current
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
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
