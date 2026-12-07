package com.yesmin.ai.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yesmin.ai.ui.components.ChatInputBar
import com.yesmin.ai.ui.components.StatusChip
import com.yesmin.ai.ui.components.YesminAvatar
import com.yesmin.ai.ui.components.rememberVoiceAction
import com.yesmin.ai.ui.theme.PinkGlow
import com.yesmin.ai.ui.theme.PurpleAccent
import com.yesmin.ai.ui.viewmodel.YesminViewModel

@Composable
fun HomeScreen(
    vm: YesminViewModel,
    onOpenChat: () -> Unit,
    onOpenPhone: () -> Unit,
    onOpenCoding: () -> Unit
) {
    val messages by vm.messages.collectAsState()
    val online by vm.online.collectAsState()
    val busy by vm.busy.collectAsState()
    val listening by vm.listening.collectAsState()
    val speaking by vm.speaking.collectAsState()
    val notice by vm.notice.collectAsState()
    val lastReply = messages.lastOrNull { !it.fromUser }?.text

    val startVoice = rememberVoiceAction(
        onStart = { vm.startVoice() },
        onDenied = { vm.showNotice("Mic ki ijazat zaroori hai, tabhi main sun sakti hoon 🎤") }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "YESMIN AI",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))
        StatusChip(online)
        Spacer(Modifier.height(12.dp))

        YesminAvatar(modifier = Modifier.size(170.dp), speaking = speaking)

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Assalam o Alaikum! Main Yesmin hoon ❤️",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))
        VoiceButton(
            listening = listening,
            onClick = { if (listening) vm.stopVoice() else startVoice() }
        )
        Text(
            text = if (listening) "Sun rahi hoon… bolein" else "Bolne ke liye dabayein",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        notice?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
        }

        if (busy) {
            Spacer(Modifier.height(8.dp))
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(onClick = onOpenChat, label = { Text("💬 Chat") })
            AssistChip(onClick = onOpenPhone, label = { Text("📱 Phone") })
            AssistChip(onClick = onOpenCoding, label = { Text("💻 Coding") })
            AssistChip(onClick = { vm.clearHistory() }, label = { Text("🧹 Clear") })
        }

        Spacer(Modifier.height(16.dp))
        if (lastReply != null) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("YESMIN", style = MaterialTheme.typography.labelLarge, color = PinkGlow)
                    Spacer(Modifier.height(4.dp))
                    Text(lastReply, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        ChatInputBar(onSend = { vm.send(it) }, onMic = startVoice)
    }
}

@Composable
private fun VoiceButton(listening: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(90.dp)
            .clip(CircleShape)
            .background(
                if (listening) Brush.linearGradient(listOf(PinkGlow, PinkGlow))
                else Brush.linearGradient(listOf(PurpleAccent, PinkGlow))
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.Mic, contentDescription = "Voice", tint = Color.White)
    }
}
