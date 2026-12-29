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
    var statusMessage by remember { mutableStateOf("Смена не начата") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Кабинет водителя",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Заработок за смену: 0 ₽",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isOnline) "На линии" else "Офлайн",
                style = MaterialTheme.typography.titleMedium
            )
            Switch(
                checked = isOnline,
                onCheckedChange = { checked ->
                    isOnline = checked
                    statusMessage = if (checked) {
                        "Вы на линии. Ожидайте заказ."
                    } else {
                        "Смена завершена"
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isOnline) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Новый заказ (демо)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "ул. Ленина, 1 → Аэропорт")
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            isOnline = false
                            statusMessage = "Заказ принят. Следуйте к клиенту."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Принять заказ")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = statusMessage,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
