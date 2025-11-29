package com.example.calculadora

class LogicaCalculadora {
    private var current = "0"
    private var stored = 0.0
    private var pendingOp: String? = null
    private var resetOnNext = false

    fun inputDigit(d: String): String {
        if (resetOnNext) {
            current = "0"
            resetOnNext = false
        }

        if (d == ".") {
            if (current.contains(".")) return current
            current += "."
            return current
        }

        current = if (current == "0") d else current + d
        return current
    }

    fun inputOperation(op: String): String {
        stored = current.toDouble()
        pendingOp = op
        resetOnNext = true
        return current
    }

    fun calculate(): String {
        if (pendingOp == null) return current

        val second = current.toDouble()
        val result = when (pendingOp) {
            "+" -> stored + second
            "-" -> stored - second
            "×" -> stored * second
            "÷" -> if (second != 0.0) stored / second else return "Error"
            else -> return current
        }

        current = if (result % 1 == 0.0) result.toInt().toString() else result.toString()
        pendingOp = null
        return current
    }

    fun clear(): String {
        current = "0"
        stored = 0.0
        pendingOp = null
        resetOnNext = false
        return current
    }
}