package com.example.pw6

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sqrt

class CalculatorViewModel : ViewModel() {
    var pc by mutableStateOf("")
    var sigma1 by mutableStateOf("")
    var sigma2 by mutableStateOf("")
    var b by mutableStateOf("")

    var result1 by mutableStateOf<Double?>(null)
    var result2 by mutableStateOf<Double?>(null)

    var errorMessage by mutableStateOf<String?>(null)
    var infoMessage by mutableStateOf<String?>(null)

    private fun parseDouble(s: String): Double? =
        s.trim().replace(',', '.').toDoubleOrNull()

    private fun normalPdf(p: Double, sigma: Double, pc: Double): Double {
        if (sigma <= 0.0) return 0.0
        val z = p - pc
        return (1.0 / (sigma * sqrt(2.0 * PI))) * exp(-(z * z) / (2.0 * sigma * sigma))
    }

    // Просте адаптивне інтегрування трапеціями з контролем точності
    private fun integrateAdaptive(
        f: (Double) -> Double,
        a: Double,
        b: Double,
        initialN: Int = 128,
        maxN: Int = 1 shl 20,
        relTol: Double = 1e-6,
        absTol: Double = 1e-12
    ): Double {
        var n = if (initialN % 2 == 0) initialN else initialN + 1
        var prev = trap(f, a, b, n)
        while (n < maxN) {
            n *= 2
            val cur = trap(f, a, b, n)
            val err = abs(cur - prev)
            val scale = max(1.0, abs(cur))
            if (err <= absTol + relTol * scale) return cur
            prev = cur
        }
        return prev
    }

    private fun trap(f: (Double) -> Double, a: Double, b: Double, n: Int): Double {
        val h = (b - a) / n
        var sum = 0.5 * (f(a) + f(b))
        var x = a + h
        for (i in 1 until n) {
            sum += f(x)
            x += h
        }
        return sum * h
    }

    fun calculate() {
        errorMessage = null
        infoMessage = null
        result1 = null
        result2 = null

        val pcVal = parseDouble(pc)
        val s1 = parseDouble(sigma1)
        val s2 = parseDouble(sigma2)
        val bVal = parseDouble(b)

        if (pcVal == null || s1 == null || s2 == null || bVal == null) {
            errorMessage = "Перевірте введені значення: очікуються числа. Десятковий роздільник — крапка або кома."
            return
        }
        if (pcVal <= 0.0) {
            errorMessage = "Pc має бути > 0."
            return
        }
        if (s1 <= 0.0 || s2 <= 0.0) {
            errorMessage = "sigma1 і sigma2 мають бути > 0."
            return
        }

        val a = pcVal * 0.95
        val c = pcVal * 1.05

        // qW1
        val qW1 = integrateAdaptive({ p -> normalPdf(p, s1, pcVal) }, a, c)
        val w1 = pcVal * 24.0 * qW1
        val p1 = w1 * bVal
        val w2 = pcVal * 24.0 * (1.0 - qW1)
        val sh1 = w2 * bVal
        result1 = p1 - sh1

        // qW2
        val qW2 = integrateAdaptive({ p -> normalPdf(p, s2, pcVal) }, a, c)
        val w3 = pcVal * 24.0 * qW2
        val p2 = w3 * bVal
        val w4 = pcVal * 24.0 * (1.0 - qW2)
        val sh2 = w4 * bVal
        result2 = p2 - sh2

        infoMessage = "Обчислення виконано."
    }
}