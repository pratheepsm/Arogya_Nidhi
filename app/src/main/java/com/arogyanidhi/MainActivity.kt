package com.arogyanidhi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.arogyanidhi.data.local.ArogyaDatabase
import com.arogyanidhi.data.repository.ArogyaRepository
import com.arogyanidhi.ui.navigation.ArogyaNavHost
import com.arogyanidhi.ui.theme.ArogyaNidhiTheme
import com.arogyanidhi.viewmodel.ArogyaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = ArogyaDatabase.getDatabase(applicationContext)
        val repository = ArogyaRepository(applicationContext, database.arogyaDao())
        val viewModelFactory = ArogyaViewModelFactory(repository)

        setContent {
            ArogyaNidhiTheme {
                ArogyaNavHost(viewModelFactory = viewModelFactory)
            }
        }
    }
}
