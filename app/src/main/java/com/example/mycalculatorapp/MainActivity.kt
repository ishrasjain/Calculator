package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private lateinit var tvExpression: TextView

    private var currentInput = StringBuilder()
    private var operator = ""
    private var operand1 = 0.0
    private var isOperatorPressed = false
    private var isResultShown = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay = findViewById(R.id.tvDisplay)
        tvExpression = findViewById(R.id.tvExpression)

        val buttonIds = mapOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2",
            R.id.btn3 to "3", R.id.btn4 to "4", R.id.btn5 to "5",
            R.id.btn6 to "6", R.id.btn7 to "7", R.id.btn8 to "8",
            R.id.btn9 to "9", R.id.btnDot to "."
        )

        for ((id, value) in buttonIds) {
            findViewById<Button>(id).setOnClickListener { onDigitClick(value) }
        }

        findViewById<Button>(R.id.btnAdd).setOnClickListener { onOperatorClick("+") }
        findViewById<Button>(R.id.btnSubtract).setOnClickListener { onOperatorClick("-") }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { onOperatorClick("×") }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { onOperatorClick("÷") }
        findViewById<Button>(R.id.btnPercent).setOnClickListener { onPercentClick() }
        findViewById<Button>(R.id.btnToggleSign).setOnClickListener { onToggleSign() }
        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEqualsClick() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { onClearClick() }
        findViewById<Button>(R.id.btnBackspace).setOnClickListener { onBackspaceClick() }
    }

    private fun onDigitClick(digit: String) {
        if (isResultShown) {
            currentInput.clear()
            isResultShown = false
        }
        if (digit == "." && currentInput.contains(".")) return
        if (digit == "." && currentInput.isEmpty()) currentInput.append("0")
        currentInput.append(digit)
        isOperatorPressed = false
        tvDisplay.text = currentInput.toString()
    }

    private fun onOperatorClick(op: String) {
        if (currentInput.isNotEmpty() && !isOperatorPressed) {
            if (operator.isNotEmpty()) {
                calculate()
            } else {
                operand1 = currentInput.toString().toDouble()
            }
        }
        operator = op
        isOperatorPressed = true
        isResultShown = false
        tvExpression.text = "${formatNumber(operand1)} $op"
        currentInput.clear()
    }

    private fun onEqualsClick() {
        if (operator.isEmpty() || currentInput.isEmpty()) return
        val expression = "${tvExpression.text} ${currentInput}"
        calculate()
        tvExpression.text = "$expression ="
        isResultShown = true
        operator = ""
    }

    private fun calculate() {
        val operand2 = currentInput.toString().toDoubleOrNull() ?: return
        val result = when (operator) {
            "+" -> operand1 + operand2
            "-" -> operand1 - operand2
            "×" -> operand1 * operand2
            "÷" -> if (operand2 != 0.0) operand1 / operand2 else {
                tvDisplay.text = "Error"
                currentInput.clear()
                operator = ""
                return
            }
            else -> return
        }
        operand1 = result
        currentInput.clear()
        currentInput.append(formatNumber(result))
        tvDisplay.text = currentInput.toString()
    }

    private fun onClearClick() {
        currentInput.clear()
        operator = ""
        operand1 = 0.0
        isOperatorPressed = false
        isResultShown = false
        tvDisplay.text = "0"
        tvExpression.text = ""
    }

    private fun onBackspaceClick() {
        if (isResultShown) return
        if (currentInput.isNotEmpty()) {
            currentInput.deleteCharAt(currentInput.length - 1)
            tvDisplay.text = if (currentInput.isEmpty()) "0" else currentInput.toString()
        }
    }

    private fun onPercentClick() {
        val value = currentInput.toString().toDoubleOrNull() ?: return
        val result = value / 100
        currentInput.clear()
        currentInput.append(formatNumber(result))
        tvDisplay.text = currentInput.toString()
    }

    private fun onToggleSign() {
        val value = currentInput.toString().toDoubleOrNull() ?: return
        val result = value * -1
        currentInput.clear()
        currentInput.append(formatNumber(result))
        tvDisplay.text = currentInput.toString()
    }

    private fun formatNumber(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            value.toBigDecimal().stripTrailingZeros().toPlainString()
        }
    }
}
