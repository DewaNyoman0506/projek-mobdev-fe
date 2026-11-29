package com.leksin.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.leksin.app.data.local.seeder.GameStageSeeder
import com.leksin.app.ui.navigation.navhost.AuthNavHost
import com.leksin.app.ui.screens.child.ChildMainScreen
import com.leksin.app.ui.screens.parent.ParentMainScreen
import com.leksin.app.ui.theme.LeksinTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var gameStageSeeder: GameStageSeeder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            LeksinTheme {
                GameStageStartupGate(
                    seeder = gameStageSeeder
                )
            }
        }
    }
}

@Composable
private fun GameStageStartupGate(
    seeder: GameStageSeeder
) {
    var retryKey by remember { mutableIntStateOf(0) }
    var isReady by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(retryKey) {
        isReady = false
        errorMessage = null

        try {
            withContext(Dispatchers.IO) {
                seeder.seedIfNeeded()
            }

            isReady = true
        } catch (exception: Exception) {
            errorMessage = exception.message
                ?: "Gagal menyiapkan data permainan."
        }
    }

    if (isReady) {
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            AuthNavHost(
                modifier = Modifier.padding(innerPadding)
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (errorMessage == null) {
            CircularProgressIndicator()
            Text(
                text = "Menyiapkan permainan..."
            )
        } else {
            Text(text = errorMessage.orEmpty())

            Button(
                onClick = { retryKey++ }
            ) {
                Text("Coba Lagi")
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
        ParentMainScreen(
            onLogoutClick = {}
        )
    }
}