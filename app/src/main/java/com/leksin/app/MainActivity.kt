package com.leksin.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.leksin.app.ui.viewmodel.auth.AuthFlow
import com.leksin.app.ui.screens.child.ChildMainScreen
import com.leksin.app.ui.screens.parent.ParentMainScreen
import com.leksin.app.ui.theme.LeksinTheme
import com.leksin.app.ui.viewmodel.auth.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LeksinTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AuthFlow(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = authViewModel,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChildMainPreview() {
    LeksinTheme {
        ChildMainScreen(
            onStartGameSession = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ParentMainPreview() {
    LeksinTheme {
        ParentMainScreen()
    }
}