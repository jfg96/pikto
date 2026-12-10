package com.example.micomunicacion

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {

    private lateinit var voz: Voz

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        voz = Voz(this)
        val ajustes = Ajustes(this)
        val almacen = PictogramasPropios(this)

        // Los botones de volumen cambian siempre el volumen de las frases
        volumeControlStream = AudioManager.STREAM_MUSIC

        enableEdgeToEdge()
        setContent {
            App(ajustes = ajustes, almacen = almacen, voz = voz)
        }
    }

    override fun onDestroy() {
        voz.callar()
        super.onDestroy()
    }
}
