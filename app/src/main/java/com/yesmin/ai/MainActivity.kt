package com.yesmin.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.yesmin.ai.ui.navigation.YesminRoot
import com.yesmin.ai.ui.theme.YesminTheme
import com.yesmin.ai.ui.viewmodel.YesminViewModel

class MainActivity : ComponentActivity() {

    private val vm: YesminViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dark by vm.darkTheme.collectAsState()
            YesminTheme(darkTheme = dark) {
                YesminRoot(vm)
            }
        }
    }
}
