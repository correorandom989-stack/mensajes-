package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.WhatsAppMessageAiRepository
import com.example.ai.configureAppCheck
import com.example.data.local.AppDatabase
import com.example.data.local.MessageRepository
import com.example.ui.MainViewModel
import com.example.ui.MainViewModelFactory
import com.example.ui.MensajeYaApp
import com.example.ui.theme.MensajeYaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before rendering UI or creating ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val messageRepository = MessageRepository(database.savedMessageDao())
        val aiRepository = WhatsAppMessageAiRepository()
        val viewModelFactory = MainViewModelFactory(
            aiRepository = aiRepository,
            messageRepository = messageRepository
        )

        setContent {
            MensajeYaTheme {
                val viewModel: MainViewModel = viewModel(factory = viewModelFactory)
                MensajeYaApp(viewModel = viewModel)
            }
        }
    }
}
