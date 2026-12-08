package com.yadha.dharmasya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.yadha.dharmasya.data.db.DharmasyaDatabase
import com.yadha.dharmasya.data.db.importer.ScriptureDatasetImporter
import com.yadha.dharmasya.data.provider.AndroidSpeechRecognitionProvider
import com.yadha.dharmasya.data.provider.AndroidSpeechSynthesisProvider
import com.yadha.dharmasya.data.provider.GeminiAiProvider
import com.yadha.dharmasya.data.repository.InMemoryConversationRepository
import com.yadha.dharmasya.data.repository.RoomScriptureRepository
import com.yadha.dharmasya.data.service.DefaultCitationValidator
import com.yadha.dharmasya.data.service.DefaultRetrievalService
import com.yadha.dharmasya.ui.ask.AskViewModel
import com.yadha.dharmasya.ui.explore.ExploreViewModel
import com.yadha.dharmasya.ui.home.HomeViewModel
import com.yadha.dharmasya.ui.navigation.MainAppContainer
import com.yadha.dharmasya.ui.saved.SavedViewModel
import com.yadha.dharmasya.ui.settings.SettingsViewModel
import com.yadha.dharmasya.ui.theme.DharmasyaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            com.google.firebase.FirebaseApp.initializeApp(applicationContext)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Database & Repository Initialization
        val db = DharmasyaDatabase.getInstance(applicationContext)
        val scriptureRepo = RoomScriptureRepository(db)
        val conversationRepo = InMemoryConversationRepository()
        val aiProvider = GeminiAiProvider()
        val retrievalService = DefaultRetrievalService(scriptureRepo)
        val citationValidator = DefaultCitationValidator()
        val speechRecognitionProvider = AndroidSpeechRecognitionProvider(this)
        val speechSynthesisProvider = AndroidSpeechSynthesisProvider(this)

        // Seed initial verified Bhagavad Gita dataset if database is empty
        lifecycleScope.launch(Dispatchers.IO) {
            if (db.scriptureDao().getWorksCount() == 0) {
                try {
                    ScriptureDatasetImporter(db).importFromAssets(
                        applicationContext,
                        "scriptures/bhagavad_gita_verified.json",
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        // ViewModel Factory
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return when {
                    modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                        HomeViewModel(scriptureRepo) as T
                    modelClass.isAssignableFrom(AskViewModel::class.java) ->
                        AskViewModel(
                            aiProvider,
                            conversationRepo,
                            retrievalService,
                            citationValidator,
                            speechRecognitionProvider,
                            speechSynthesisProvider
                        ) as T
                    modelClass.isAssignableFrom(ExploreViewModel::class.java) ->
                        ExploreViewModel(scriptureRepo) as T
                    modelClass.isAssignableFrom(SavedViewModel::class.java) ->
                        SavedViewModel(scriptureRepo) as T
                    modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                        SettingsViewModel(conversationRepo) as T
                    else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
        }

        val homeViewModel: HomeViewModel by viewModels { factory }
        val askViewModel: AskViewModel by viewModels { factory }
        val exploreViewModel: ExploreViewModel by viewModels { factory }
        val savedViewModel: SavedViewModel by viewModels { factory }
        val settingsViewModel: SettingsViewModel by viewModels { factory }

        setContent {
            DharmasyaTheme {
                MainAppContainer(
                    homeViewModel = homeViewModel,
                    askViewModel = askViewModel,
                    exploreViewModel = exploreViewModel,
                    savedViewModel = savedViewModel,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}
