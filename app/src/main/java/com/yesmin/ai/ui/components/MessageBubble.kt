package com.yesmin.ai.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.yesmin.ai.data.model.ChatMessage

private sealed interface Piece
private data class Plain(val value: String) : Piece
private data class Code(val lang: String, val value: String) : Piece

private fun splitPieces(text: String): List<Piece> {
    val out = mutableListOf<Piece>()
    text.split("```").forEachIndexed { i, chunk ->
        if (i % 2 == 0) {
            if (chunk.isNotBlank()) out.add(Plain(chunk.trim()))
        } else {
            val nl = chunk.indexOf('\n')
            val lang = if (nl > 0) chunk.substring(0, nl).trim() else ""
            val code = if (nl >= 0) chunk.substring(nl + 1).trimEnd() else chunk.trim()
            out.add(Code(lang.ifEmpty { "code" }, code))
        }
    }
    return out
}

@Composable
fun MessageBubble(message: ChatMessage) {
    val mine = message.fromUser
    val pieces = remember(message.text) { splitPieces(message.text) }
    val textColor = if (mine) Color.White else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (mine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (message.text.isEmpty()) {
                    Text("…", color = textColor)
                }
                pieces.forEach { p ->
                    when (p) {
                        is Plain -> Text(p.value, color = textColor)
                        is Code -> CodeBox(p)
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun CodeBox(code: Code) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF12081F), RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(code.lang.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF6FB5))
            TextButton(onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("code", code.value))
            }) {
                Text("Copy")
            }
        }
        Text(
            code.value,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFF5E9FF),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        )
    }
}
