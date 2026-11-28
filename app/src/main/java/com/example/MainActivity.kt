package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.database.CalculatorDatabase
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.CalculatorRepository
import com.example.viewmodel.CalculatorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = CalculatorDatabase.getInstance(applicationContext)
        val settingsDataStore = SettingsDataStore(applicationContext)
        val repository = CalculatorRepository(
            historyDao = database.historyDao(),
            settingsDataStore = settingsDataStore,
        )

        setContent {
            val viewModel: CalculatorViewModel = viewModel(
                factory = CalculatorViewModel.Factory(repository)
            )
            CalculatorApp(viewModel = viewModel)
        }
    }
}
