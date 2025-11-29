package com.example.calculadora

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.tan
import kotlin.math.sqrt
import kotlin.math.PI

class MainActivity : AppCompatActivity() {

    // DISPLAY
    private lateinit var pantalla: TextView
    private lateinit var operacion: TextView

    // NÚMEROS
    private lateinit var btn0: AppCompatButton
    private lateinit var btn1: AppCompatButton
    private lateinit var btn2: AppCompatButton
    private lateinit var btn3: AppCompatButton
    private lateinit var btn4: AppCompatButton
    private lateinit var btn5: AppCompatButton
    private lateinit var btn6: AppCompatButton
    private lateinit var btn7: AppCompatButton
    private lateinit var btn8: AppCompatButton
    private lateinit var btn9: AppCompatButton

    // OPERADORES
    private lateinit var btnMas: AppCompatButton
    private lateinit var btnMenos: AppCompatButton
    private lateinit var btnMultiplicar: AppCompatButton
    private lateinit var btnDividir: AppCompatButton
    private lateinit var btnPorcentaje: AppCompatButton
    private lateinit var btnComa: AppCompatButton
    private lateinit var btnCamSig: AppCompatButton   // -/+
    private lateinit var btnIgual: AppCompatButton

    // ESPECIALES
    private lateinit var btnBorrar: AppCompatButton
    private lateinit var btnLimpiar: AppCompatButton

    // CIENTÍFICA son opcionales
    private var btnSin: AppCompatButton? = null
    private var btnCos: AppCompatButton? = null
    private var btnTan: AppCompatButton? = null
    private var btnSqrt: AppCompatButton? = null
    private var btnCuadrado: AppCompatButton? = null

    // ESTADO DE LA CALCULADORA
    private var numeroActual = "0"
    private var acumulado = 0.0
    private var operacionPendiente: String? = null
    private var limpiarEnSiguiente = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // DISPLAY
        pantalla  = findViewById(R.id.pantalla)
        operacion = findViewById(R.id.operacion)

        // NÚMEROS
        btn0 = findViewById(R.id.btn0)
        btn1 = findViewById(R.id.btn1)
        btn2 = findViewById(R.id.btn2)
        btn3 = findViewById(R.id.btn3)
        btn4 = findViewById(R.id.btn4)
        btn5 = findViewById(R.id.btn5)
        btn6 = findViewById(R.id.btn6)
        btn7 = findViewById(R.id.btn7)
        btn8 = findViewById(R.id.btn8)
        btn9 = findViewById(R.id.btn9)

        // OPERADORES
        btnMas         = findViewById(R.id.btnMas)
        btnMenos       = findViewById(R.id.btnMenos)
        btnMultiplicar = findViewById(R.id.btnMultiplicar)
        btnDividir     = findViewById(R.id.btnDividir)
        btnPorcentaje  = findViewById(R.id.btnPorcentaje)
        btnComa        = findViewById(R.id.btnComa)
        btnCamSig      = findViewById(R.id.btnCamSig)
        btnIgual       = findViewById(R.id.btnIgual)

        // ESPECIALES
        btnBorrar  = findViewById(R.id.btnBorrar)
        btnLimpiar = findViewById(R.id.btnLimpiar)

        // CIENTÍFICOS en vertical estos devuelven null
        btnSin      = findViewById(R.id.btnSin)
        btnCos      = findViewById(R.id.btnCos)
        btnTan      = findViewById(R.id.btnTan)
        btnSqrt     = findViewById(R.id.btnSqrt)
        btnCuadrado = findViewById(R.id.btnCuadrado)

        configurarListeners()
    }

    // LÓGICA DE BOTONES

    private fun configurarListeners() {

        // NÚMEROS
        btn0.setOnClickListener { agregarNumero("0") }
        btn1.setOnClickListener { agregarNumero("1") }
        btn2.setOnClickListener { agregarNumero("2") }
        btn3.setOnClickListener { agregarNumero("3") }
        btn4.setOnClickListener { agregarNumero("4") }
        btn5.setOnClickListener { agregarNumero("5") }
        btn6.setOnClickListener { agregarNumero("6") }
        btn7.setOnClickListener { agregarNumero("7") }
        btn8.setOnClickListener { agregarNumero("8") }
        btn9.setOnClickListener { agregarNumero("9") }
        btnComa.setOnClickListener { agregarNumero(",") }

        // OPERADORES
        btnMas.setOnClickListener         { seleccionarOperacion("+") }
        btnMenos.setOnClickListener       { seleccionarOperacion("-") }
        btnMultiplicar.setOnClickListener { seleccionarOperacion("X") }
        btnDividir.setOnClickListener     { seleccionarOperacion("/") }
        btnPorcentaje.setOnClickListener  { seleccionarOperacion("%") }
        btnCamSig.setOnClickListener      { cambiarSigno() }

        // ESPECIALES
        btnIgual.setOnClickListener   { calcularResultado() }
        btnLimpiar.setOnClickListener { limpiarTodo() }
        btnBorrar.setOnClickListener  { borrarUltimo() }

        // CIENTÍFICOS solo horizontal
        btnSin?.setOnClickListener      { aplicarFuncionUnaria("sin") }
        btnCos?.setOnClickListener      { aplicarFuncionUnaria("cos") }
        btnTan?.setOnClickListener      { aplicarFuncionUnaria("tan") }
        btnSqrt?.setOnClickListener     { aplicarFuncionUnaria("sqrt") }
        btnCuadrado?.setOnClickListener { aplicarFuncionUnaria("square") }
    }

    //  LÓGICA

    private fun agregarNumero(num: String) {
        if (limpiarEnSiguiente) {
            numeroActual = "0"
            limpiarEnSiguiente = false
        }

        if (num == "," && numeroActual.contains(",")) return

        numeroActual = when {
            numeroActual == "0" && num != "," -> num
            numeroActual == "0" && num == "," -> "0,"
            else -> numeroActual + num
        }

        actualizarPantallas()
    }

    private fun seleccionarOperacion(op: String) {
        val valor = numeroActual.replace(",", ".").toDoubleOrNull() ?: return

        if (operacionPendiente == null) {
            acumulado = valor
        } else {
            acumulado = aplicarOperacion(acumulado, valor, operacionPendiente!!)
        }

        operacionPendiente = op
        limpiarEnSiguiente = true
        numeroActual = formatearResultado(acumulado)
        actualizarPantallas()
    }

    private fun calcularResultado() {
        val op = operacionPendiente ?: return
        val valor = numeroActual.replace(",", ".").toDoubleOrNull() ?: return

        val resultado = aplicarOperacion(acumulado, valor, op)

        operacionPendiente = null
        acumulado = resultado
        limpiarEnSiguiente = true

        numeroActual = formatearResultado(resultado)
        actualizarPantallas()
    }

    private fun aplicarOperacion(a: Double, b: Double, op: String): Double {
        return when (op) {
            "+" -> a + b
            "-" -> a - b
            "X" -> a * b
            "/" -> if (b != 0.0) a / b else Double.NaN
            "%" -> a * b / 100.0
            else -> b
        }
    }

    private fun aplicarFuncionUnaria(tipo: String) {
        val valor = numeroActual.replace(",", ".").toDoubleOrNull() ?: return

        val resultado = when (tipo) {
            "sin"    -> sin(valor * PI / 180.0)   // valor en grados
            "cos"    -> cos(valor * PI / 180.0)
            "tan"    -> tan(valor * PI / 180.0)
            "sqrt"   -> if (valor >= 0) sqrt(valor) else Double.NaN
            "square" -> valor * valor
            else     -> valor
        }

        numeroActual = formatearResultado(resultado)
        acumulado = resultado
        operacionPendiente = null
        limpiarEnSiguiente = true
        actualizarPantallas()
    }

    private fun cambiarSigno() {
        if (numeroActual == "0") return
        numeroActual = if (numeroActual.startsWith("-")) {
            numeroActual.drop(1)
        } else {
            "-$numeroActual"
        }
        actualizarPantallas()
    }

    private fun formatearResultado(valor: Double): String {
        if (valor.isNaN() || valor.isInfinite()) return "Error"

        val texto = if (valor % 1.0 == 0.0)
            valor.toLong().toString()
        else
            valor.toString()

        return texto.replace(".", ",")
    }

    private fun borrarUltimo() {
        numeroActual = if (numeroActual.length <= 1) {
            "0"
        } else {
            numeroActual.dropLast(1)
        }
        actualizarPantallas()
    }

    private fun limpiarTodo() {
        numeroActual = "0"
        acumulado = 0.0
        operacionPendiente = null
        limpiarEnSiguiente = false
        actualizarPantallas()
    }

    private fun actualizarPantallas() {

        pantalla.text = numeroActual

        // La línea pequeña operación
        operacion.text = if (operacionPendiente == null) {
            numeroActual
        } else {
            val izq = formatearResultado(acumulado)
            "$izq $operacionPendiente $numeroActual"
        }
    }
}

