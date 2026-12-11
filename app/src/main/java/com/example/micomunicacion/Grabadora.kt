// Grabación con el micrófono de las frases de los pictogramas propios.
package com.example.micomunicacion

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.io.IOException

// Graba la voz del cuidador con el micrófono
class Grabadora(private val context: Context) {

    private var grabador: MediaRecorder? = null

    // Devuelve false si el micrófono no está disponible
    fun empezar(archivo: File): Boolean {
        val nuevo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        grabador = nuevo

        try {
            nuevo.setAudioSource(MediaRecorder.AudioSource.MIC)
            nuevo.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            nuevo.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            nuevo.setAudioSamplingRate(44100)
            nuevo.setAudioEncodingBitRate(128000)
            nuevo.setOutputFile(archivo)
            nuevo.prepare()
            nuevo.start()
            return true
        } catch (e: IOException) {
            soltar()
            return false
        } catch (e: RuntimeException) {
            soltar()
            return false
        }
    }

    // Devuelve false si no se ha llegado a grabar nada
    fun parar(): Boolean {
        try {
            grabador?.stop()
            return true
        } catch (e: RuntimeException) {
            // Android da este error si se para nada más empezar
            return false
        } finally {
            soltar()
        }
    }

    // Libera el micrófono para que otras apps puedan usarlo
    fun soltar() {
        grabador?.release()
        grabador = null
    }
}
