package com.example.domotica

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.net.wifi.WifiManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.ServerSocket
import java.net.Socket

class BulbActivity : Activity() {

    private lateinit var rootLayout: ConstraintLayout
    private lateinit var infoTextView: TextView
    private var serverSocket: ServerSocket? = null
    private var isRunning = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Mantener pantalla encendida
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        rootLayout = ConstraintLayout(this)
        rootLayout.layoutParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.MATCH_PARENT,
            ConstraintLayout.LayoutParams.MATCH_PARENT
        )
        
        infoTextView = TextView(this)
        infoTextView.setTextColor(Color.WHITE)
        infoTextView.textSize = 20f
        infoTextView.setPadding(50, 50, 50, 50)
        rootLayout.addView(infoTextView)

        setContentView(rootLayout)
        
        // Estado inicial: Apagado
        setBulbState(false)

        // Iniciar servidor
        val ip = getIpAddress()
        infoTextView.text = "MODO FOCO\nIP: $ip\nEsperando conexión..."
        startServer()
    }

    private fun startServer() {
        Thread {
            try {
                serverSocket = ServerSocket(8080)
                while (isRunning) {
                    val socket = serverSocket?.accept()
                    socket?.let { handleClient(it) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    private fun handleClient(socket: Socket) {
        try {
            val input = BufferedReader(InputStreamReader(socket.getInputStream()))
            val message = input.readLine()
            
            Handler(Looper.getMainLooper()).post {
                if (message == "ON") {
                    setBulbState(true)
                    Toast.makeText(this, "Encendido por WiFi", Toast.LENGTH_SHORT).show()
                } else if (message == "OFF") {
                    setBulbState(false)
                    Toast.makeText(this, "Apagado por WiFi", Toast.LENGTH_SHORT).show()
                }
            }
            socket.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setBulbState(isOn: Boolean) {
        if (isOn) {
            rootLayout.setBackgroundColor(Color.YELLOW)
            infoTextView.setTextColor(Color.BLACK)
            infoTextView.text = "FOCO ENCENDIDO"
        } else {
            rootLayout.setBackgroundColor(Color.BLACK)
            infoTextView.setTextColor(Color.WHITE)
            infoTextView.text = "FOCO APAGADO\nEsperando..."
        }
    }

    private fun getIpAddress(): String {
        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val ipAddress = wifiManager.connectionInfo.ipAddress
        return String.format(
            "%d.%d.%d.%d",
            ipAddress and 0xff,
            ipAddress shr 8 and 0xff,
            ipAddress shr 16 and 0xff,
            ipAddress shr 24 and 0xff
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        serverSocket?.close()
    }
}