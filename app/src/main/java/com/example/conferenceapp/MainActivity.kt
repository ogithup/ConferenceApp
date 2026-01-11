package com.example.conferenceapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.example.conferenceapp.data.AppDatabase
import com.example.conferenceapp.data.ParticipantRepository
import com.example.conferenceapp.u_i.AppNavGraph
import com.example.conferenceapp.ui.theme.ConferenceAppTheme
import com.example.conferenceapp.viewmodel.AppViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Room + Repo
        val db = AppDatabase.get(applicationContext)
        val repo = ParticipantRepository(db.participantDao())
        val factory = AppViewModelFactory(repo)

        setContent {
            ConferenceAppTheme {
                val navController = rememberNavController()
                AppNavGraph(navController = navController, factory = factory)
            }
        }
    }
}
