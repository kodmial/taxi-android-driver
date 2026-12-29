package com.taxi.driver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TaxiDriverTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DriverHomeScreen()
                }
            }
        }
    }
}

@Composable
private fun DriverHomeScreen() {
    var isOnline by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var statusMessageRes by remember { mutableStateOf(R.string.message_shift_not_started) }

    val statusLabelRes = when {
        isBusy -> R.string.status_busy
        isOnline -> R.string.status_online
        else -> R.string.status_offline
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = stringResource(R.string.driver_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.earnings),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(statusLabelRes),
                style = MaterialTheme.typography.titleMedium
            )
            Switch(
                checked = isOnline,
                enabled = !isBusy,
                onCheckedChange = { checked ->
                    isOnline = checked
                    if (!checked) {
                        isBusy = false
                    }
                    statusMessageRes = if (checked) {
                        R.string.message_online
                    } else {
                        R.string.message_shift_ended
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isOnline && !isBusy) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.demo_order_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = stringResource(R.string.demo_order_route))
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            isBusy = true
                            statusMessageRes = R.string.message_order_accepted
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.accept_order))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(statusMessageRes),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
