package com.yesmin.ai

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.yesmin.ai.ui.navigation.YesminRoot
import com.yesmin.ai.ui.theme.YesminTheme
import com.yesmin.ai.ui.viewmodel.YesminViewModel

class MainActivity : ComponentActivity() {

    private val vm: YesminViewModel by viewModels()
    private var allowed by mutableStateOf(false)
    private var asked by mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        asked = true
        allowed = hasAll()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        allowed = hasAll()
        setContent {
            val dark by vm.darkTheme.collectAsState()
            YesminTheme(darkTheme = dark) {
                if (allowed) {
                    YesminRoot(vm)
                } else {
                    PermissionGate(
                        asked = asked,
                        onAllow = {
                            asked = true
                            permissionLauncher.launch(requiredPermissions())
                        }
                    )
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        vm.stopAll()
    }

    private fun requiredPermissions(): Array<String> {
        val list = mutableListOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        return list.toTypedArray()
    }

    private fun hasAll(): Boolean = requiredPermissions().all {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }
}

@Composable
private fun PermissionGate(asked: Boolean, onAllow: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("YESMIN AI", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text(
            "Yesmin ko Microphone, Notification aur Camera ki ijazat chahiye. Ek baar Allow karein, phir app khul jayegi.",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onAllow) {
            Text(if (asked) "Dobara koshish karein" else "Permissions allow karein")
        }
    }
}
