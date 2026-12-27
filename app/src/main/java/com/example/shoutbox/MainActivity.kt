package com.example.shoutbox

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
    val context = LocalContext.current
    val loginStore = remember { LoginStore(context.applicationContext) }

    // Login odczytany przy starcie (null = pierwsze uruchomienie)
    var login by rememberSaveable {
        mutableStateOf(
            loginStore.getLogin().also { Log.d("Shoutbox", "Login przy starcie: $it") }
        )
    }

    // Brak loginu -> zaczynamy od ustawień, w przeciwnym razie od listy
    var currentScreen by rememberSaveable {
        mutableStateOf(if (login == null) Screen.Settings else Screen.Messages)
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val hasLogin = login != null

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = hasLogin, // bez loginu nie da się uciec z ustawień
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Shoutbox",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
                )
                Text(
                    text = "Zalogowany jako: ${login ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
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
                        if (hasLogin) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Otwórz menu")
                            }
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
                    Screen.Settings -> SettingsScreen(
                        currentLogin = login,
                        onSave = { newLogin ->
                            loginStore.saveLogin(newLogin)
                            login = newLogin
                            currentScreen = Screen.Messages
                        }
                    )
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
fun SettingsScreen(currentLogin: String?, onSave: (String) -> Unit) {
    // Pole wypełnione bieżącym loginem (puste przy pierwszym uruchomieniu)
    var text by rememberSaveable { mutableStateOf(currentLogin ?: "") }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Wybierz nazwę, którą będą podpisywane Twoje wiadomości.")
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Login") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onSave(text.trim()) },
            enabled = text.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Zapisz")
        }
    }
}