package com.example.ucp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.ucp2.ui.component.FunSnackbarHost
import com.example.ucp2.ui.component.FunSnackbarState
import com.example.ucp2.ui.component.LocalFunSnackbar
import com.example.ucp2.ui.navigation.TernakNavHost
import com.example.ucp2.ui.theme.TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TernakApplication).container

        setContent {
            TernakKUTheme {
                val navController = rememberNavController()
                val snackbarState = remember { FunSnackbarState() }

                CompositionLocalProvider(LocalFunSnackbar provides snackbarState) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        TernakNavHost(
                            navController = navController,
                            tokenManager = container.tokenManager
                        )
                        FunSnackbarHost(state = snackbarState)
                    }
                }
            }
        }
    }
}