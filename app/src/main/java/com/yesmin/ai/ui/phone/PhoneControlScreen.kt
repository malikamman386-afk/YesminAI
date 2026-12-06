package com.yesmin.ai.ui.phone

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yesmin.ai.ui.viewmodel.YesminViewModel

private data class PhoneFeature(val title: String, val description: String, val phase: String)

private val features = listOf(
    PhoneFeature("Apps kholna", "Installed apps voice command se open karna", "Phase 4"),
    PhoneFeature("YouTube", "Gaane search aur YouTube links kholna", "Phase 5"),
    PhoneFeature("Home / Back", "Home screen par wapas jana aur back navigation", "Phase 4"),
    PhoneFeature("Tap & Scroll", "Accessibility Service se screen par tap aur scroll", "Phase 4"),
    PhoneFeature("Text likhna", "User ki ijazat se supported fields mein text dalna", "Phase 4"),
    PhoneFeature("Camera / Gallery", "Camera kholna aur user-selected images process karna", "Phase 7")
)

@Composable
fun PhoneControlScreen(vm: YesminViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Phone Control", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(4.dp))
        Text(
            "Ye features Android ke official APIs se chalenge. Abhi ye sirf UI hain.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Accessibility Service", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Status: Inactive. Phase 4 mein user ko Settings se manually enable karna hoga.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        features.forEach { f ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(f.title, style = MaterialTheme.typography.titleMedium)
                        Text(f.description, style = MaterialTheme.typography.bodySmall)
                    }
                    AssistChip(
                        onClick = { vm.showNotice("${f.title}: ${f.phase} mein active hoga") },
                        label = { Text(f.phase) }
                    )
                }
            }
        }
    }
}
