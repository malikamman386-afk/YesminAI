package com.yesmin.ai.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.yesmin.ai.ui.viewmodel.YesminViewModel

private val models = listOf("gemini-1.5-flash", "gemini-1.5-pro", "gemini-2.0-flash")
private val languageOptions = listOf("Roman Urdu", "Urdu", "Hindi", "English")

@Composable
fun SettingsScreen(vm: YesminViewModel) {
    val apiKey by vm.apiKey.collectAsState()
    val model by vm.geminiModel.collectAsState()
    val dark by vm.darkTheme.collectAsState()
    val memory by vm.memoryEnabled.collectAsState()
    val speed by vm.speechSpeed.collectAsState()
    val language by vm.language.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        Section("Gemini API") {
            OutlinedTextField(
                value = apiKey,
                onValueChange = { vm.apiKey.value = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Gemini API Key") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            Text("Model", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                models.forEach { m ->
                    FilterChip(selected = model == m, onClick = { vm.geminiModel.value = m }, label = { Text(m) })
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { vm.showNotice("Connection test Phase 2 mein aayega") }) {
                Text("Test Connection")
            }
            Text(
                "Note: Phase 2 mein key encrypted storage mein save hogi. Client-side API key ka risk yaad rakhein.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        Section("Appearance") {
            SwitchRow("Dark theme", dark) { vm.darkTheme.value = it }
        }

        Section("AI Behavior") {
            SwitchRow("AI memory", memory) { vm.memoryEnabled.value = it }
            Spacer(Modifier.height(8.dp))
            Text("Speech speed: ${"%.1f".format(speed)}x", style = MaterialTheme.typography.labelLarge)
            Slider(value = speed, onValueChange = { vm.speechSpeed.value = it }, valueRange = 0.5f..2f)
            Text("Language", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                languageOptions.forEach { l ->
                    FilterChip(selected = language == l, onClick = { vm.language.value = l }, label = { Text(l) })
                }
            }
        }

        Section("Permissions & Services") {
            Text("Microphone: Phase 3 mein request hogi", style = MaterialTheme.typography.bodyMedium)
            Text("Notifications: Phase 7 mein request hogi", style = MaterialTheme.typography.bodyMedium)
            Text("Accessibility Service: Phase 4 mein setup hoga", style = MaterialTheme.typography.bodyMedium)
        }

        Section("About") {
            Text("YESMIN AI · v1.0.0-phase1", style = MaterialTheme.typography.bodyMedium)
            Text("Female AI companion + Jarvis-style Android assistant", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
