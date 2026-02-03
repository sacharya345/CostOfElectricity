package com.example.costofelectricity

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@SuppressLint("DefaultLocale")
@Composable
fun ElectricityCostCalculator() {
    var electricityUsed by remember { mutableStateOf("1000") }
    var priceText by remember { mutableStateOf("0.25") }
    var priceSlider by remember { mutableFloatStateOf(0.25f) }
    var winterVatChecked by remember { mutableStateOf(true) }
    var resultText by remember { mutableStateOf("") }

    LaunchedEffect(electricityUsed, priceSlider, winterVatChecked) {
        calculateBill(
            used = electricityUsed,
            price = priceSlider,
            winterVat = winterVatChecked
        ) { result ->
            resultText = result
        }
    }

    LaunchedEffect(priceText) {
        val priceNumber = priceText.toFloatOrNull()
        if (priceNumber != null && priceNumber in 0.0f..1.0f) {
            priceSlider = priceNumber
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Electricity Bill Calculator",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        OutlinedTextField(
            value = electricityUsed,
            onValueChange = { electricityUsed = it },
            label = { Text("Electricity used (kWh)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Price per kWh: ${String.format("%.3f", priceSlider)} €",
            style = MaterialTheme.typography.bodyLarge
        )

        Slider(
            value = priceSlider,
            onValueChange = {
                priceSlider = it
                priceText = String.format("%.3f", it)
            },
            valueRange = 0.0f..1.0f,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = winterVatChecked,
                onCheckedChange = { winterVatChecked = it }
            )
            Text(
                text = "Winter 2023 VAT (10%)",
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Text(
            text = if (winterVatChecked) "Using 10% VAT" else "Using normal 24% VAT",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 8.dp,
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Your Bill",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (resultText.isNotEmpty()) {
                    Text(
                        text = resultText,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "Enter values to calculate",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@SuppressLint("DefaultLocale")
fun calculateBill(
    used: String,
    price: Float,
    winterVat: Boolean,
    onResult: (String) -> Unit
) {
    val kWh = used.toFloatOrNull() ?: 0f

    val vatPercent = if (winterVat) 10f else 24f

    if (kWh > 0 && price > 0) {
        val costNoVat = kWh * price
        val roundedCost = (costNoVat * 100).roundToInt() / 100.0

        val vatAmount = (roundedCost * vatPercent / 100 * 100).roundToInt() / 100.0

        val total = roundedCost + vatAmount

        val result = """
            Used: ${kWh.toInt()} kWh
            Price: ${String.format("%.3f", price)} €/kWh
            VAT: ${vatPercent.toInt()}%
            
            Cost: ${String.format("%.2f", roundedCost)} €
            VAT: ${String.format("%.2f", vatAmount)} €
            
            TOTAL: ${String.format("%.2f", total)} €
        """.trimIndent()

        onResult(result)
    } else {
        onResult("Enter electricity amount and price")
    }
}