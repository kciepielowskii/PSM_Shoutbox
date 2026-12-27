package com.example.shoutbox

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.Duration
import java.time.Instant
import java.time.format.DateTimeParseException

@Composable
fun MessagesScreen(viewModel: MessagesViewModel = viewModel()) {
    when (val state = viewModel.uiState) {
        MessagesUiState.Loading -> CenteredBox {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.messages_loading))
        }

        MessagesUiState.Empty -> CenteredBox {
            Text(stringResource(R.string.messages_empty))
        }

        is MessagesUiState.Error -> CenteredBox {
            Text(
                text = stringResource(R.string.messages_error),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = { viewModel.loadMessages() }) {
                Text(stringResource(R.string.retry))
            }
        }

        is MessagesUiState.Success -> LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // key = trwały identyfikator wpisu – bez niego w konspekcie 11
            // przy usuwaniu znikałby niewłaściwy wiersz
            items(state.messages, key = { it.id }) { message ->
                MessageItem(message)
            }
        }
    }
}

@Composable
private fun MessageItem(message: Message) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = message.login,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = relativeTime(message.date),
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(text = message.content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun CenteredBox(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            content()
        }
    }
}

// Zamiana daty ISO-8601 ("2026-04-29T20:13:45.811Z") na czas względny.
// Polskie formy liczby mnogiej (1 minutę / 2 minuty / 5 minut) biorą się
// z zasobów <plurals> – warunkiem nie da się ich zrobić poprawnie.
@Composable
fun relativeTime(date: String): String {
    val instant = remember(date) {
        try {
            if (date.isBlank()) null else Instant.parse(date)
        } catch (e: DateTimeParseException) {
            null
        }
    } ?: return stringResource(R.string.date_unknown) // pusta lub błędna data

    val duration = Duration.between(instant, Instant.now())
    val minutes = duration.toMinutes().toInt()
    val hours = duration.toHours().toInt()
    val days = duration.toDays().toInt()

    return when {
        minutes < 1 -> stringResource(R.string.just_now) // także data z przyszłości
        minutes < 60 -> pluralStringResource(R.plurals.minutes_ago, minutes, minutes)
        hours < 24 -> pluralStringResource(R.plurals.hours_ago, hours, hours)
        else -> pluralStringResource(R.plurals.days_ago, days, days)
    }
}