package com.example.shoutbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.shoutbox.ui.theme.ShoutboxTheme
import kotlinx.coroutines.launch

// Ekrany dostępne z szuflady
enum class Screen(val title: String) {
    Messages("Wiadomości"),
    Settings("Ustawienia")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShoutboxTheme {
                ShoutboxApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoutboxApp() {
    // Stan szuflady – przeżywa obrót telefonu
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    // Zakres korutyn – open()/close() to funkcje zawieszające
    val scope = rememberCoroutineScope()
    // Aktualny ekran – rememberSaveable, żeby przeżył obrót
    var currentScreen by rememberSaveable { mutableStateOf(Screen.Messages) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Shoutbox",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
                HorizontalDivider()
                Screen.entries.forEach { screen ->
                    NavigationDrawerItem(
                        label = { Text(screen.title) },
                        selected = currentScreen == screen,
                        onClick = {
                            currentScreen = screen
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(currentScreen.title) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Otwórz menu")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                when (currentScreen) {
                    Screen.Messages -> MessagesScreen()
                    Screen.Settings -> SettingsScreen()
                }
            }
        }
    }
}

@Composable
fun MessagesScreen() {
    Text("Lista wiadomości", modifier = Modifier.padding(16.dp))
}

@Composable
fun SettingsScreen() {
    Text("Ustawienia", modifier = Modifier.padding(16.dp))
}