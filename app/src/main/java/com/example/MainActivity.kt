package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.goodgiftdigital.agent.app.AgentViewModel
import com.goodgiftdigital.agent.design.GgdAgentTheme
import com.goodgiftdigital.agent.navigation.GgdAppScaffold

class MainActivity : ComponentActivity() {
    private val viewModel: AgentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GgdAgentTheme {
                GgdAppScaffold(viewModel = viewModel)
            }
        }
    }
}
