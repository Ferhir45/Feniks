package com.example.customphone.calculator

import kotlin.math.round

/** Полноценный калькулятор: 4 операции, процент, смена знака, удаление символа. */
class CalculatorEngine {
    var display: String = "0"
        private set

    private var acc: Double? = null
    private var op: String? = null
    private var typing = false

    fun inputDigit(d: String) {
        if (display == "Ошибка") {
            clear()
        }
        if (!typing) {
            display = if (d == ".") "0." else d
            typing = true
            return
        }
        if (d == "." && display.contains(".")) return
        display = if (display == "0" && d != ".") d else display + d
    }

    fun setOperation(newOp: String) {
        if (display == "Ошибка") {
            clear()
            return
        }
        if (op != null && typing) compute()
        acc = display.toDoubleOrNull()
        op = newOp
        typing = false
    }

    fun equals() {
        if (op == null) return
        compute()
        op = null
        typing = false
    }

    private fun compute() {
        val a = acc ?: return
        val b = display.toDoubleOrNull() ?: return
        val currentOp = op ?: return
        val result = when (currentOp) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            "÷" -> a / b
            else -> return
        }
        if (result.isNaN() || result.isInfinite()) {
            display = "Ошибка"
            acc = null
            op = null
        } else {
            display = format(result)
            acc = result
        }
    }

    fun percent() {
        val v = display.toDoubleOrNull() ?: return
        display = if (op == "+" || op == "-") {
            format(if (acc != null) acc!! * v / 100.0 else v / 100.0)
        } else {
            format(v / 100.0)
        }
        typing = false
    }

    fun toggleSign() {
        val v = display.toDoubleOrNull() ?: return
        display = format(-v)
    }

    fun clear() {
        display = "0"
        acc = null
        op = null
        typing = false
    }

    fun delete() {
        if (typing && display.length > 1 && display != "Ошибка") {
            display = display.dropLast(1)
        } else {
            display = "0"
            typing = false
        }
    }

    private fun format(v: Double): String {
        val rounded = round(v * 1e10) / 1e10
        return if (rounded == rounded.toLong().toDouble()) {
            rounded.toLong().toString()
        } else {
            rounded.toString()
        }
    }
}
