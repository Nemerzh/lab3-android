package com.example.pw6

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CalculatorScreen(vm: CalculatorViewModel = viewModel()) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Розрахунок економічного ефекту", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        InputField("Середньодобова потужність, МВт", vm.pc) { vm.pc = it }
        InputField("Середньоквадратичне відхилення, МВт", vm.sigma1) { vm.sigma1 = it }
        InputField("Зменшене середньоквадратичне відхилення, МВт", vm.sigma2) { vm.sigma2 = it }
        InputField("Тариф, грн/кВт*год", vm.b) { vm.b = it }

        Spacer(Modifier.height(24.dp))

        Button(onClick = { vm.calculate() }) {
            Text("Розрахувати")
        }

        Spacer(Modifier.height(16.dp))

        vm.errorMessage?.let { msg ->
            Text(msg, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }
        vm.infoMessage?.let { msg ->
            Text(msg, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
        }

        vm.result1?.let { res1 ->
            Text("Прибуток до: ${"%.2f тис.грн".format(res1)}", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
        }
        vm.result2?.let { res2 ->
            Text("Прибуток після: ${"%.2f тис.грн".format(res2)}", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun InputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
}