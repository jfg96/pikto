// Datos de los pictogramas: las cuatro categorías con sus imágenes y sus frases.
package com.example.micomunicacion

import androidx.compose.ui.graphics.Color

// Hay dos tipos: los que vienen con la app y los que añade el cuidador
sealed class Pictograma {
    abstract val palabra: String // Lo que se lee en la tarjeta
}

// Pictograma que viene con la app. Los números son ids de res/drawable y res/raw
class PictogramaIncluido(
    override val palabra: String,
    val imagen: Int,
    val audioHombre: Int, // Lo que se oye al tocarla
    val audioMujer: Int
) : Pictograma()

// Su imagen y su audio están en archivos que llevan el id en el nombre
data class PictogramaPropio(
    val id: Long,
    val categoria: Int, // Posición en la lista de categorías
    override val palabra: String
) : Pictograma()

// Grupo de pictogramas. «color» es el fondo de sus tarjetas y «colorBorde», su borde
class Categoria(
    val nombre: String,
    val imagen: Int,
    val color: Color,
    val colorBorde: Color,
    val pictogramas: List<PictogramaIncluido>
)

// Los 16 pictogramas de cada categoría, en el orden en que salen en el tablero
private val comida = listOf(
    PictogramaIncluido("Zumo", R.drawable.comida_zumo, R.raw.comida_zumo_hombre, R.raw.comida_zumo_mujer),
    PictogramaIncluido("Yogur", R.drawable.comida_yogurt, R.raw.comida_yogurt_hombre, R.raw.comida_yogurt_mujer),
    PictogramaIncluido("Galletas", R.drawable.comida_galletas, R.raw.comida_galletas_hombre, R.raw.comida_galletas_mujer),
    PictogramaIncluido("Chocolate", R.drawable.comida_chocolate, R.raw.comida_chocolate_hombre, R.raw.comida_chocolate_mujer),
    PictogramaIncluido("Sándwich", R.drawable.comida_sandwich, R.raw.comida_sandwich_hombre, R.raw.comida_sandwich_mujer),
    PictogramaIncluido("Palomitas", R.drawable.comida_palomitas, R.raw.comida_palomitas_hombre, R.raw.comida_palomitas_mujer),
    PictogramaIncluido("Fruta", R.drawable.comida_fruta, R.raw.comida_fruta_hombre, R.raw.comida_fruta_mujer),
    PictogramaIncluido("Lacasitos", R.drawable.comida_lacasitos, R.raw.comida_lacasitos_hombre, R.raw.comida_lacasitos_mujer),
    PictogramaIncluido("Chuches", R.drawable.comida_chuches, R.raw.comida_chuches_hombre, R.raw.comida_chuches_mujer),
    PictogramaIncluido("Café", R.drawable.comida_cafe, R.raw.comida_cafe_hombre, R.raw.comida_cafe_mujer),
    PictogramaIncluido("Frutos secos", R.drawable.comida_frutos_secos, R.raw.comida_frutos_secos_hombre, R.raw.comida_frutos_secos_mujer),
    PictogramaIncluido("Bolsa de patatas", R.drawable.comida_patatas, R.raw.comida_patatas_hombre, R.raw.comida_patatas_mujer),
    PictogramaIncluido("Tostada", R.drawable.comida_tostada, R.raw.comida_tostada_hombre, R.raw.comida_tostada_mujer),
    PictogramaIncluido("Batido", R.drawable.comida_batido, R.raw.comida_batido_hombre, R.raw.comida_batido_mujer),
    PictogramaIncluido("Magdalena", R.drawable.comida_magdalena, R.raw.comida_magdalena_hombre, R.raw.comida_magdalena_mujer),
    PictogramaIncluido("Helado", R.drawable.comida_helado, R.raw.comida_helado_hombre, R.raw.comida_helado_mujer)
)

private val emociones = listOf(
    PictogramaIncluido("Feliz", R.drawable.emociones_feliz, R.raw.emociones_feliz_hombre, R.raw.emociones_feliz_mujer),
    PictogramaIncluido("Triste", R.drawable.emociones_triste, R.raw.emociones_triste_hombre, R.raw.emociones_triste_mujer),
    PictogramaIncluido("Ansiedad", R.drawable.emociones_ansiedad, R.raw.emociones_ansiedad_hombre, R.raw.emociones_ansiedad_mujer),
    PictogramaIncluido("Enfado", R.drawable.emociones_enfado, R.raw.emociones_enfado_hombre, R.raw.emociones_enfado_mujer),
    PictogramaIncluido("Mareo", R.drawable.emociones_mareo, R.raw.emociones_mareo_hombre, R.raw.emociones_mareo_mujer),
    PictogramaIncluido("Asco", R.drawable.emociones_asco, R.raw.emociones_asco_hombre, R.raw.emociones_asco_mujer),
    PictogramaIncluido("Empatía", R.drawable.emociones_empatia, R.raw.emociones_empatia_hombre, R.raw.emociones_empatia_mujer),
    PictogramaIncluido("Amor", R.drawable.emociones_amor, R.raw.emociones_amor_hombre, R.raw.emociones_amor_mujer),
    PictogramaIncluido("Orgullo", R.drawable.emociones_orgullo, R.raw.emociones_orgullo_hombre, R.raw.emociones_orgullo_mujer),
    PictogramaIncluido("Gracias", R.drawable.emociones_gracias, R.raw.emociones_gracias_hombre, R.raw.emociones_gracias_mujer),
    PictogramaIncluido("Sorpresa", R.drawable.emociones_sorpresa, R.raw.emociones_sorpresa_hombre, R.raw.emociones_sorpresa_mujer),
    PictogramaIncluido("Frío", R.drawable.emociones_frio, R.raw.emociones_frio_hombre, R.raw.emociones_frio_mujer),
    PictogramaIncluido("Calor", R.drawable.emociones_calor, R.raw.emociones_calor_hombre, R.raw.emociones_calor_mujer),
    PictogramaIncluido("Miedo", R.drawable.emociones_miedo, R.raw.emociones_miedo_hombre, R.raw.emociones_miedo_mujer),
    PictogramaIncluido("Normal", R.drawable.emociones_normal, R.raw.emociones_normal_hombre, R.raw.emociones_normal_mujer),
    PictogramaIncluido("Vergüenza", R.drawable.emociones_verguenza, R.raw.emociones_verguenza_hombre, R.raw.emociones_verguenza_mujer)
)

private val dolores = listOf(
    PictogramaIncluido("Dolor de cabeza", R.drawable.dolores_cabeza, R.raw.dolores_cabeza_hombre, R.raw.dolores_cabeza_mujer),
    PictogramaIncluido("Dolor de barriga", R.drawable.dolores_barriga, R.raw.dolores_barriga_hombre, R.raw.dolores_barriga_mujer),
    PictogramaIncluido("Dolor de muelas", R.drawable.dolores_muelas, R.raw.dolores_muelas_hombre, R.raw.dolores_muelas_mujer),
    PictogramaIncluido("Dolor de garganta", R.drawable.dolores_garganta, R.raw.dolores_garganta_hombre, R.raw.dolores_garganta_mujer),
    PictogramaIncluido("Dolor de oído", R.drawable.dolores_oido, R.raw.dolores_oido_hombre, R.raw.dolores_oido_mujer),
    PictogramaIncluido("Dolor de espalda", R.drawable.dolores_espalda, R.raw.dolores_espalda_hombre, R.raw.dolores_espalda_mujer),
    PictogramaIncluido("Dolor de cuello", R.drawable.dolores_cuello, R.raw.dolores_cuello_hombre, R.raw.dolores_cuello_mujer),
    PictogramaIncluido("Dolor de pierna", R.drawable.dolores_pierna, R.raw.dolores_pierna_hombre, R.raw.dolores_pierna_mujer),
    PictogramaIncluido("Dolor de brazo", R.drawable.dolores_brazo, R.raw.dolores_brazo_hombre, R.raw.dolores_brazo_mujer),
    PictogramaIncluido("Dolor de rodilla", R.drawable.dolores_rodilla, R.raw.dolores_rodilla_hombre, R.raw.dolores_rodilla_mujer),
    PictogramaIncluido("Dolor de pie", R.drawable.dolores_pie, R.raw.dolores_pie_hombre, R.raw.dolores_pie_mujer),
    PictogramaIncluido("Dolor de mano", R.drawable.dolores_mano, R.raw.dolores_mano_hombre, R.raw.dolores_mano_mujer),
    PictogramaIncluido("Dolor de pecho", R.drawable.dolores_pecho, R.raw.dolores_pecho_hombre, R.raw.dolores_pecho_mujer),
    PictogramaIncluido("Dolor de ojos", R.drawable.dolores_ojos, R.raw.dolores_ojos_hombre, R.raw.dolores_ojos_mujer),
    PictogramaIncluido("Dolor de dientes", R.drawable.dolores_dientes, R.raw.dolores_dientes_hombre, R.raw.dolores_dientes_mujer),
    PictogramaIncluido("Dolor de tobillo", R.drawable.dolores_tobillo, R.raw.dolores_tobillo_hombre, R.raw.dolores_tobillo_mujer)
)

private val actividades = listOf(
    PictogramaIncluido("Bailar", R.drawable.actividades_bailar, R.raw.actividades_bailar_hombre, R.raw.actividades_bailar_mujer),
    PictogramaIncluido("Conocer", R.drawable.actividades_conocer, R.raw.actividades_conocer_hombre, R.raw.actividades_conocer_mujer),
    PictogramaIncluido("Ir al médico", R.drawable.actividades_medico, R.raw.actividades_medico_hombre, R.raw.actividades_medico_mujer),
    PictogramaIncluido("Ir de compras", R.drawable.actividades_compras, R.raw.actividades_compras_hombre, R.raw.actividades_compras_mujer),
    PictogramaIncluido("Cantar", R.drawable.actividades_cantar, R.raw.actividades_cantar_hombre, R.raw.actividades_cantar_mujer),
    PictogramaIncluido("Pintar", R.drawable.actividades_pintar, R.raw.actividades_pintar_hombre, R.raw.actividades_pintar_mujer),
    PictogramaIncluido("Jugar", R.drawable.actividades_jugar, R.raw.actividades_jugar_hombre, R.raw.actividades_jugar_mujer),
    PictogramaIncluido("Dormir", R.drawable.actividades_dormir, R.raw.actividades_dormir_hombre, R.raw.actividades_dormir_mujer),
    PictogramaIncluido("Ir al parque", R.drawable.actividades_parque, R.raw.actividades_parque_hombre, R.raw.actividades_parque_mujer),
    PictogramaIncluido("Ducha", R.drawable.actividades_ducha, R.raw.actividades_ducha_hombre, R.raw.actividades_ducha_mujer),
    PictogramaIncluido("Peinarme", R.drawable.actividades_peinarme, R.raw.actividades_peinarme_hombre, R.raw.actividades_peinarme_mujer),
    PictogramaIncluido("Descansar", R.drawable.actividades_descansar, R.raw.actividades_descansar_hombre, R.raw.actividades_descansar_mujer),
    PictogramaIncluido("Pasear", R.drawable.actividades_pasear, R.raw.actividades_pasear_hombre, R.raw.actividades_pasear_mujer),
    PictogramaIncluido("Vestirme", R.drawable.actividades_vestirme, R.raw.actividades_vestirme_hombre, R.raw.actividades_vestirme_mujer),
    PictogramaIncluido("Ir al baño", R.drawable.actividades_bano, R.raw.actividades_bano_hombre, R.raw.actividades_bano_mujer),
    PictogramaIncluido("Leer", R.drawable.actividades_leer, R.raw.actividades_leer_hombre, R.raw.actividades_leer_mujer)
)

// Las cuatro categorías, en el orden en que salen en el inicio
val categorias = listOf(
    Categoria("Comida", R.drawable.comida_sandwich, Color(0xFFFFDFA9), Color(0xFFB86200), comida),
    Categoria("Emociones", R.drawable.emociones_feliz, Color(0xFFFADDFB), Color(0xFFB84FBD), emociones),
    Categoria("Dolores del cuerpo", R.drawable.dolores_barriga, Color(0xFFA8D8FD), Color(0xFF1565C0), dolores),
    Categoria("Actividades de la vida diaria", R.drawable.actividades_jugar, Color(0xFFB4E2B4), Color(0xFF2E7D32), actividades)
)
