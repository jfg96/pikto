package com.example.micomunicacion

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException

private const val LADO_IMAGEN = 480

// Guarda los pictogramas que añade el cuidador.
// La lista va en los ajustes; cada imagen y cada audio, en un archivo privado de la app.
class PictogramasPropios(private val context: Context) {

    private val datos = context.getSharedPreferences("pictogramas", Context.MODE_PRIVATE)

    // Lo que se elige y se graba va aquí hasta que se pulsa «Guardar»
    val imagenNueva = File(context.cacheDir, "imagen_nueva.png")
    val audioNuevo = File(context.cacheDir, "audio_nuevo.m4a")

    fun imagen(pictograma: PictogramaPropio): File {
        return File(context.filesDir, "imagen_${pictograma.id}.png")
    }

    fun audio(pictograma: PictogramaPropio): File {
        return File(context.filesDir, "audio_${pictograma.id}.m4a")
    }

    fun leer(): List<PictogramaPropio> {
        val pictogramas = mutableListOf<PictogramaPropio>()
        val lista = JSONArray(datos.getString("lista", "[]"))
        for (i in 0 until lista.length()) {
            val objeto = lista.getJSONObject(i)
            pictogramas.add(
                PictogramaPropio(
                    id = objeto.getLong("id"),
                    categoria = objeto.getInt("categoria"),
                    palabra = objeto.getString("palabra")
                )
            )
        }
        return pictogramas
    }

    fun anadir(palabra: String, categoria: Int) {
        // La hora en milisegundos sirve como número que no se repite
        val pictograma = PictogramaPropio(System.currentTimeMillis(), categoria, palabra)
        imagenNueva.renameTo(imagen(pictograma))
        audioNuevo.renameTo(audio(pictograma))
        guardar(leer() + pictograma)
    }

    fun borrar(pictograma: PictogramaPropio) {
        guardar(leer().filter { it.id != pictograma.id })
        imagen(pictograma).delete()
        audio(pictograma).delete()
    }

    private fun guardar(pictogramas: List<PictogramaPropio>) {
        val lista = JSONArray()
        for (pictograma in pictogramas) {
            val objeto = JSONObject()
            objeto.put("id", pictograma.id)
            objeto.put("categoria", pictograma.categoria)
            objeto.put("palabra", pictograma.palabra)
            lista.put(objeto)
        }
        datos.edit().putString("lista", lista.toString()).apply()
    }

    // Copia la imagen de la galería en pequeño, para que no ocupe tanto.
    // Devuelve false si el archivo no se puede leer.
    fun copiarImagen(origen: Uri): Boolean {
        try {
            val fuente = ImageDecoder.createSource(context.contentResolver, origen)
            val bitmap = ImageDecoder.decodeBitmap(fuente) { decodificador, info, _ ->
                decodificador.allocator = ImageDecoder.ALLOCATOR_SOFTWARE

                val ladoMayor = maxOf(info.size.width, info.size.height)
                if (ladoMayor > LADO_IMAGEN) {
                    decodificador.setTargetSize(
                        maxOf(1, info.size.width * LADO_IMAGEN / ladoMayor),
                        maxOf(1, info.size.height * LADO_IMAGEN / ladoMayor)
                    )
                }
            }
            imagenNueva.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            return true
        } catch (e: IOException) {
            return false
        }
    }
}
