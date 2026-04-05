package com.github.igorergin.gigaflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.igorergin.gigaflow.app.ui.GigaFlowApp
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ThemeRepository
import com.github.igorergin.gigaflow.ui.theme.GigaFlowTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var themeRepository: ThemeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            val isDarkTheme by themeRepository.isDarkTheme.collectAsStateWithLifecycle()


            GigaFlowTheme(darkTheme = isDarkTheme) {
                GigaFlowApp()
            }
        }
    }
}