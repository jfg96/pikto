// Reproducción de las frases de los pictogramas.
package com.example.micomunicacion

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import java.io.File

// Reproduce las frases. Nunca suenan dos a la vez
class Voz(private val context: Context) {

    private var reproductor: MediaPlayer? = null

    // Frase que viene con la app, con la voz de hombre o de mujer
    fun decir(pictograma: PictogramaIncluido, esMujer: Boolean, alTerminar: () -> Unit) {
        val audio = if (esMujer) pictograma.audioMujer else pictograma.audioHombre
        reproducir(MediaPlayer.create(context, audio), alTerminar)
    }

    // Frase grabada por el cuidador
    fun decir(archivo: File, alTerminar: () -> Unit) {
        reproducir(MediaPlayer.create(context, Uri.fromFile(archivo)), alTerminar)
    }

    // Para la frase que suene y empieza la nueva
    private fun reproducir(nuevo: MediaPlayer?, alTerminar: () -> Unit) {
        callar()
        if (nuevo == null) {
            alTerminar() // El audio no se puede abrir
        } else {
            nuevo.setOnCompletionListener {
                callar() // Al acabar, se libera el reproductor para no ocupar memoria
                alTerminar()
            }
            nuevo.start()
            reproductor = nuevo
        }
    }

    // Para la frase que suene y libera el reproductor
    fun callar() {
        reproductor?.release()
        reproductor = null
    }
}
