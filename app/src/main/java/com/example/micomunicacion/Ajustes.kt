// Ajustes que se guardan en el móvil: el PIN, los perfiles y el perfil elegido.
package com.example.micomunicacion

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// Colores de la app: claros, oscuros o los mismos que el móvil
enum class Modo {
    DISPOSITIVO, // El que tenga puesto el móvil o la tableta
    CLARO,
    OSCURO
}

// Persona cuidada y cómo ve la app.
// Con 4 columnas y 4 filas se ven los 16 pictogramas a la vez.
data class Perfil(
    val id: Int,
    val nombre: String,
    val esMujer: Boolean, // Decide con qué voz habla la app
    val columnas: Int = 4,
    val filas: Int = 4,
    val modo: Modo = Modo.DISPOSITIVO
)

// Guarda y lee los datos que deben seguir ahí al cerrar la app.
// Están en el almacenamiento privado: las demás apps no pueden leerlos.
class Ajustes(context: Context) {

    private val datos = context.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    // Es null hasta que el cuidador crea su PIN
    fun leerPin(): String? {
        return datos.getString("pin", null)
    }

    // Se llama al crear el PIN y al cambiarlo
    fun guardarPin(pin: String) {
        datos.edit().putString("pin", pin).apply()
    }

    // La lista de perfiles se guarda como un texto en formato JSON
    fun leerPerfiles(): List<Perfil> {
        val texto = datos.getString("perfiles", null)

        // La primera vez no hay nada guardado: empezamos con un perfil para que la app ya funcione
        if (texto == null) {
            return listOf(Perfil(id = 1, nombre = "Perfil 1", esMujer = false))
        }

        val perfiles = mutableListOf<Perfil>()
        val lista = JSONArray(texto)
        for (i in 0 until lista.length()) {
            val objeto = lista.getJSONObject(i)
            perfiles.add(
                Perfil(
                    id = objeto.getInt("id"),
                    nombre = objeto.getString("nombre"),
                    esMujer = objeto.getBoolean("esMujer"),
                    // Los perfiles guardados con la versión anterior no tienen estos tres datos
                    columnas = objeto.optInt("columnas", 4),
                    filas = objeto.optInt("filas", 4),
                    modo = Modo.valueOf(objeto.optString("modo", "DISPOSITIVO"))
                )
            )
        }
        return perfiles
    }

    // Convierte la lista en texto JSON y la guarda entera
    fun guardarPerfiles(perfiles: List<Perfil>) {
        val lista = JSONArray()
        for (perfil in perfiles) {
            val objeto = JSONObject()
            objeto.put("id", perfil.id)
            objeto.put("nombre", perfil.nombre)
            objeto.put("esMujer", perfil.esMujer)
            objeto.put("columnas", perfil.columnas)
            objeto.put("filas", perfil.filas)
            objeto.put("modo", perfil.modo.name)
            lista.put(objeto)
        }
        datos.edit().putString("perfiles", lista.toString()).apply()
    }

    // Perfil con el que se abre la app. Si no hay ninguno guardado, el 1
    fun leerIdPerfilElegido(): Int {
        return datos.getInt("perfilElegido", 1)
    }

    // Recuerda el perfil elegido para la próxima vez que se abra la app
    fun guardarIdPerfilElegido(id: Int) {
        datos.edit().putInt("perfilElegido", id).apply()
    }
}
