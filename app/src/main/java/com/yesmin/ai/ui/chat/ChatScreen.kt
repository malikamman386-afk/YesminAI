package com.yesmin.ai.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yesmin.ai.ui.components.ChatInputBar
import com.yesmin.ai.ui.components.MessageBubble
import com.yesmin.ai.ui.components.rememberVoiceAction
import com.yesmin.ai.ui.viewmodel.YesminViewModel

@Composable
fun ChatScreen(vm: YesminViewModel) {
    val messages by vm.messages.collectAsState()
    val busy by vm.busy.collectAsState()
    val notice by vm.notice.collectAsState()
    val listState = rememberLazyListState()

    val startVoice = rememberVoiceAction(
        onStart = { vm.startVoice() },
        onDenied = { vm.showNotice("Mic ki ijazat dein, tabhi main sun sakti hoon 🎤") }
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(messages, key = { it.id }) { msg -> MessageBubble(msg) }
            if (busy) {
                item {
                    Text(
                        "Yesmin soch rahi hai… 💭",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        notice?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }
        ChatInputBar(onSend = { vm.send(it) }, onMic = startVoice)
    }
}
