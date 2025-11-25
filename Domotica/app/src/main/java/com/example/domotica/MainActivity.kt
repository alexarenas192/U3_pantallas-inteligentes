package com.example.domotica

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import com.google.android.material.button.MaterialButton
import java.io.PrintWriter
import java.net.Socket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.random.Random

class MainActivity : FragmentActivity() {

    private lateinit var timeTextView: TextView
    private lateinit var dateTextView: TextView
    private lateinit var temperatureTextView: TextView
    private lateinit var bulbButton: MaterialButton
    private lateinit var ipEditText: EditText
    private lateinit var modeSwitchButton: ImageButton

    private val handler = Handler(Looper.getMainLooper())
    private var isBulbOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timeTextView = findViewById(R.id.timeTextView)
        dateTextView = findViewById(R.id.dateTextView)
        temperatureTextView = findViewById(R.id.temperatureTextView)
        bulbButton = findViewById(R.id.bulbButton)
        ipEditText = findViewById(R.id.ipEditText)
        modeSwitchButton = findViewById(R.id.modeSwitchButton)

        startClock()
        updateWeather()

        bulbButton.setOnClickListener {
            toggleBulb()
        }
        
        modeSwitchButton.setOnClickListener {
            startActivity(Intent(this, BulbActivity::class.java))
        }
    }

    private fun startClock() {
        val runnable = object : Runnable {
            override fun run() {
                val currentTime = Date()
                // 12:00
                val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                // Configurar Zona Horaria de Saltillo (Central Time)
                timeFormat.timeZone = TimeZone.getTimeZone("America/Mexico_City")
                
                // LUNES, 1 ENERO
                val dateFormat = SimpleDateFormat("EEEE, d MMMM", Locale("es", "MX"))
                dateFormat.timeZone = TimeZone.getTimeZone("America/Mexico_City")

                timeTextView.text = timeFormat.format(currentTime)
                dateTextView.text = dateFormat.format(currentTime).uppercase()
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(runnable)
    }

    private fun updateWeather() {
        val temp = 22 + Random.nextInt(-5, 5)
        temperatureTextView.text = "$temp°"
    }

    private fun toggleBulb() {
        val ip = ipEditText.text.toString()
        if (ip.isEmpty()) {
            Toast.makeText(this, "Ingresa la IP del teléfono foco", Toast.LENGTH_SHORT).show()
            return
        }

        isBulbOn = !isBulbOn
        val command = if (isBulbOn) "ON" else "OFF"

        // Interfaz visual local con Material Button
        if (isBulbOn) {
            bulbButton.text = "APAGAR"
            bulbButton.setBackgroundColor(Color.parseColor("#FFD700")) // Dorado
            bulbButton.setTextColor(Color.BLACK)
            bulbButton.setIconTintResource(android.R.color.black)
        } else {
            bulbButton.text = "ENCENDER"
            bulbButton.setBackgroundColor(Color.parseColor("#33FFFFFF")) // Glass semitransparente
            bulbButton.setTextColor(Color.WHITE)
            bulbButton.setIconTintResource(android.R.color.white)
        }

        // Enviar comando por red en un hilo separado
        Thread {
            try {
                val socket = Socket(ip, 8080)
                val output = PrintWriter(socket.getOutputStream(), true)
                output.println(command)
                socket.close()
                
                runOnUiThread {
                    // Toast opcional para confirmar envio
                    // Toast.makeText(this, "Señal enviada", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this, "Error: Verifica la IP", Toast.LENGTH_SHORT).show()
                    // Revertir estado si falló
                    isBulbOn = !isBulbOn
                    // Restaurar botón... (simplificado para este ejemplo)
                }
            }
        }.start()
    }
}