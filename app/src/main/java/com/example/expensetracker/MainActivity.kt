package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.expensetracker.domain.model.AppTheme
import com.example.expensetracker.presentation.MainViewModel
import com.example.expensetracker.presentation.navigation.ExpenseTrackerNavHost
import com.example.expensetracker.presentation.navigation.Screen
import com.example.expensetracker.presentation.theme.ExpenseTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenseTrackerRoot()
        }
    }
}

@Composable
private fun ExpenseTrackerRoot() {
    val viewModel: MainViewModel = hiltViewModel()
    val preferences by viewModel.preferences.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isSessionResolved by viewModel.isSessionResolved.collectAsState()
    val systemDark = isSystemInDarkTheme()

    val useDarkTheme = when (preferences.theme) {
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
        AppTheme.SYSTEM -> systemDark
    }

    ExpenseTrackerTheme(darkTheme = useDarkTheme) {
        if (!isSessionResolved) {
            // Avoids flashing the login screen for an already-logged-in
            // user while the stored session is still being looked up.
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val startDestination = if (currentUser != null) Screen.Home.route else Screen.Auth.route
            ExpenseTrackerNavHost(startDestination = startDestination)
        }
    }
}
