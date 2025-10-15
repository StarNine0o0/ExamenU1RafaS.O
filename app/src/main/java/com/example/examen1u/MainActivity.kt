package com.example.examen1u


import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var btnRojo: Button
    private lateinit var btnVerde: Button
    private lateinit var btnAzul: Button
    private lateinit var btnAmarillo: Button
    private lateinit var btnIniciar: Button
    private lateinit var btnRendirse: Button
    private lateinit var txtRonda: TextView

    // Mapa para almacenar los colores originales (base) de los botones
    private val coloresOriginales = mutableMapOf<Int, Int>()

    private val secuencia = mutableListOf<Int>()
    private val seleccionJugador = mutableListOf<Int>()
    private val handler = Handler(Looper.getMainLooper())

    private var ronda = 1
    private var enPartida = false
    private var mostrandoSecuencia = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Inicialización de Vistas
        btnRojo = findViewById(R.id.btnRojo)
        btnVerde = findViewById(R.id.btnVerde)
        btnAzul = findViewById(R.id.btnAzul)
        btnAmarillo = findViewById(R.id.btnAmarillo)
        btnIniciar = findViewById(R.id.btnIniciar)
        btnRendirse = findViewById(R.id.btnRendirse)
        txtRonda = findViewById(R.id.txtRonda)

        coloresOriginales[0] = Color.parseColor("#FF0000") // Rojo
        coloresOriginales[1] = Color.parseColor("#00FF00") // Verde
        coloresOriginales[2] = Color.parseColor("#0000FF") // Azul
        coloresOriginales[3] = Color.parseColor("#FFFF00") // Amarillo

        // se usa el  setBackgroundColor para anular el backgroundTin por que luego se ve fellito
        btnRojo.setBackgroundColor(coloresOriginales[0]!!)
        btnVerde.setBackgroundColor(coloresOriginales[1]!!)
        btnAzul.setBackgroundColor(coloresOriginales[2]!!)
        btnAmarillo.setBackgroundColor(coloresOriginales[3]!!)


        val botones = listOf(btnRojo, btnVerde, btnAzul, btnAmarillo)

        // 3. Listeners
        btnIniciar.setOnClickListener {
            if (!enPartida) {
                iniciarJuego()
            } else {
                reiniciarJuego()
            }
        }

        btnRendirse.setOnClickListener {
            if (enPartida) {
                terminarJuego("Te rendiste , todo tonto")
            }
        }

        botones.forEachIndexed { index, boton ->
            boton.setOnClickListener {
                if (enPartida && !mostrandoSecuencia) {
                    // Feedback visual: Oscurece temporalmente el botón presionado
                    animarColor(index)

                    presionarColor(index)
                }
            }
        }
    }

    private fun darkenColor(color: Int): Int {
        val factor = 0.7f // 0.7 reduce el brillo al 70%. Ajusta para más/menos oscuridad.
        val r = (Color.red(color) * factor).coerceAtLeast(0f).toInt()
        val g = (Color.green(color) * factor).coerceAtLeast(0f).toInt()
        val b = (Color.blue(color) * factor).coerceAtLeast(0f).toInt()
        return Color.rgb(r, g, b)
    }

    /**
     * Aplica la animación de oscurecimiento al botón y lo restaura.
     */
    private fun animarColor(index: Int) {
        val boton = when (index) {
            0 -> btnRojo
            1 -> btnVerde
            2 -> btnAzul
            3 -> btnAmarillo
            else -> null
        }

        boton?.let {
            // Obtenemos el color original desde nuestro mapa
            val originalColor = coloresOriginales[index] ?: Color.GRAY

            // Aplicamos el color oscurecido
            val darkened = darkenColor(originalColor)
            it.setBackgroundColor(darkened)

            handler.postDelayed({
                // Restauramos el color original, garantizando el color base
                it.setBackgroundColor(originalColor)
            }, 400) // 400ms de duración del oscurecimiento
        }
    }


    private fun iniciarJuego() {
        enPartida = true
        ronda = 1
        secuencia.clear()
        seleccionJugador.clear()
        btnIniciar.text = "Reiniciar"
        txtRonda.text = "Simón dice: Ronda $ronda"
        generarSecuencia()
    }

    private fun reiniciarJuego() {
        Toast.makeText(this, "Juego reiniciado", Toast.LENGTH_SHORT).show()
        iniciarJuego()
    }

    private fun generarSecuencia() {
        seleccionJugador.clear()
        secuencia.add(Random.nextInt(4))
        mostrarSecuencia()
    }

    private fun mostrarSecuencia() {
        mostrandoSecuencia = true
        btnRendirse.isEnabled = false
        var delay = 0L

        secuencia.forEach { colorIndex ->
            handler.postDelayed({
                animarColor(colorIndex) // <- Usamos el oscurecimiento para mostrar la secuencia
            }, delay)
            delay += 600
        }

        handler.postDelayed({
            mostrandoSecuencia = false
            btnRendirse.isEnabled = true
        }, delay)
    }

    private fun presionarColor(index: Int) {
        seleccionJugador.add(index)

        if (seleccionJugador.last() != secuencia[seleccionJugador.size - 1]) {
            terminarJuego("Te equivocaste 😢")
            return
        }

        if (seleccionJugador.size == secuencia.size) {
            Toast.makeText(this, "¡Bien hecho! Pasas a la siguiente ronda 👏", Toast.LENGTH_SHORT).show()
            ronda++
            txtRonda.text = "Simón dice: Ronda $ronda"
            // Retraso para ver el Toast antes de la siguiente secuencia
            handler.postDelayed({
                generarSecuencia()
            }, 1000)
        }
    }

    private fun terminarJuego(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
        enPartida = false
        btnIniciar.text = "Iniciar"
        btnRendirse.isEnabled = false
        txtRonda.text = "Juego terminado"
        secuencia.clear()
        seleccionJugador.clear()

        // Restaurar todos los botones a su color original al terminar
        val botones = listOf(btnRojo, btnVerde, btnAzul, btnAmarillo)
        botones.forEachIndexed { index, button ->
            button.setBackgroundColor(coloresOriginales[index] ?: Color.GRAY)
        }
    }
}