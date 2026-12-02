package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.ai.SakhiAiService
import com.example.data.local.SakhiDatabase
import com.example.data.repository.SakhiRepository
import com.example.data.voice.VoiceAssistantHelper
import com.example.security.VaultSecurityManager
import com.example.security.configureAppCheck
import com.example.ui.navigation.AppNavGraph
import com.example.ui.viewmodel.CalculatorViewModel
import com.example.ui.viewmodel.SakhiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or ViewModel creation
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val securityManager = VaultSecurityManager(applicationContext)
        val database = SakhiDatabase.getInstance(applicationContext, securityManager)
        val repository = SakhiRepository(
            dao = database.sakhiDao(),
            securityManager = securityManager,
            aiService = SakhiAiService()
        )
        val voiceHelper = VoiceAssistantHelper(applicationContext)

        val calculatorViewModel = ViewModelProvider(
            this,
            CalculatorViewModel.Factory(securityManager)
        )[CalculatorViewModel::class.java]

        val sakhiViewModel = ViewModelProvider(
            this,
            SakhiViewModel.Factory(repository, voiceHelper)
        )[SakhiViewModel::class.java]

        setContent {
            AppNavGraph(
                calculatorViewModel = calculatorViewModel,
                sakhiViewModel = sakhiViewModel
            )
        }
    }
}
