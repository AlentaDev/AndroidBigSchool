package com.alentadev.androidbigscool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.alentadev.androidbigscool.data.network.ConnectivityCheckerImpl
import com.alentadev.androidbigscool.data.repository.CharacterRepositoryImpl
import com.alentadev.androidbigscool.presentation.viewmodel.CharacterViewModelFactory
import com.alentadev.androidbigscool.ui.screen.CharacterScreen
import com.alentadev.androidbigscool.ui.theme.AndroidBigSchoolTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidBigSchoolTheme {
                val connectivityChecker = remember { ConnectivityCheckerImpl(this@MainActivity) }
                val repository = remember { CharacterRepositoryImpl(connectivityChecker) }
                val factory = remember { CharacterViewModelFactory(repository) }

                CharacterScreen(
                    viewModelFactory = factory,
                    modifier = Modifier
                )
            }
        }
    }
}


