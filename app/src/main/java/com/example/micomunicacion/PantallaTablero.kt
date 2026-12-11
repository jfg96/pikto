// Tablero de pictogramas de una categoría.
package com.example.micomunicacion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.micomunicacion.ui.theme.AzulMarino
import com.example.micomunicacion.ui.theme.MiComunicacionTheme
import java.io.File

// Espacio entre las tarjetas del tablero
private val SEPARACION = 8.dp

// Tablero de una categoría: sus pictogramas en una cuadrícula.
// Si no caben todos, se desliza hacia abajo para ver el resto
@Composable
fun PantallaTablero(
    categoria: Categoria,
    propios: List<PictogramaPropio>,
    sonando: Pictograma?,
    imagenDe: (PictogramaPropio) -> File,
    columnasElegidas: Int,
    filasElegidas: Int,
    alVolver: () -> Unit,
    alTocarPictograma: (Pictograma) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BarraSuperior(categoria.nombre, alVolver)

        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            var columnas = columnasElegidas
            var filas = filasElegidas

            // En un móvil tumbado casi no hay altura: el doble de columnas y la mitad de filas
            if (maxWidth > maxHeight * 2) {
                columnas = columnasElegidas * 2
                filas = (filasElegidas + 1) / 2
            }

            val filasDePictogramas = (categoria.pictogramas + propios).chunked(columnas)
            val cabenTodas = filasDePictogramas.size <= filas

            // Si caben todas, las filas ocupan justo la altura de la pantalla.
            // Si no, hay que desplazarse: asoma un trozo de la fila siguiente para que se note.
            val filasALaVista = if (cabenTodas) filas.toFloat() else filas + 0.3f
            val alto = (maxHeight - SEPARACION * filas) / filasALaVista
            val ancho = (maxWidth - SEPARACION * columnas) / columnas

            // La letra depende del tamaño de la tarjeta, así la palabra siempre cabe
            val letra = with(LocalDensity.current) { min(ancho / 6f, alto / 6.7f).toSp() }

            Column(
                modifier = Modifier.verticalScroll(rememberScrollState(), enabled = !cabenTodas),
                verticalArrangement = Arrangement.spacedBy(SEPARACION)
            ) {
                for (fila in filasDePictogramas) {
                    Row(
                        modifier = Modifier.height(alto),
                        horizontalArrangement = Arrangement.spacedBy(SEPARACION)
                    ) {
                        for (pictograma in fila) {
                            TarjetaPictograma(
                                pictograma = pictograma,
                                categoria = categoria,
                                suena = pictograma == sonando,
                                letra = letra,
                                imagenDe = imagenDe,
                                alTocar = { alTocarPictograma(pictograma) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        // Huecos para que la última fila no se estire si está incompleta
                        repeat(columnas - fila.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

// Tarjeta de un pictograma. Al tocarla suena su frase y se resalta mientras suena
@Composable
fun TarjetaPictograma(
    pictograma: Pictograma,
    categoria: Categoria,
    suena: Boolean,
    letra: TextUnit,
    imagenDe: (PictogramaPropio) -> File,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vibracion = LocalHapticFeedback.current

    // En cada línea caben 9 letras. Si la palabra más larga, o la mitad de la frase,
    // pasa de 9, la letra se reduce para que no se corte
    val palabraMasLarga = pictograma.palabra.split(" ").maxOf { it.length }
    val mitadDeLaFrase = pictograma.palabra.length / 2 + 1
    val letrasPorLinea = maxOf(palabraMasLarga, mitadDeLaFrase)
    val letraFinal = if (letrasPorLinea > 9) letra * 9 / letrasPorLinea else letra

    // Mientras suena la frase, la tarjeta se pone blanca y con un borde oscuro más grueso
    val fondo = if (suena) Color.White else categoria.color
    val borde = if (suena) BorderStroke(4.dp, AzulMarino) else BorderStroke(2.dp, categoria.colorBorde)

    Card(
        onClick = {
            vibracion.performHapticFeedback(HapticFeedbackType.VirtualKey)
            alTocar()
        },
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = fondo),
        border = borde
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // La imagen no lleva descripción porque el lector de pantalla ya lee la palabra
            val modifierImagen = Modifier
                .weight(1f)
                .fillMaxWidth()
            when (pictograma) {
                is PictogramaIncluido -> Image(
                    painter = painterResource(pictograma.imagen),
                    contentDescription = null,
                    modifier = modifierImagen
                )

                is PictogramaPropio -> ImagenDeArchivo(imagenDe(pictograma), modifierImagen)
            }
            Text(
                text = pictograma.palabra,
                color = AzulMarino,
                fontSize = letraFinal,
                lineHeight = letraFinal * 1.15f,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 800)
@Preview(showBackground = true, widthDp = 1280, heightDp = 750)
@Composable
fun PantallaTableroPreview() {
    MiComunicacionTheme {
        PantallaTablero(
            categoria = categorias[2],
            propios = emptyList(),
            sonando = categorias[2].pictogramas[0],
            imagenDe = { File("") },
            columnasElegidas = 4,
            filasElegidas = 4,
            alVolver = {},
            alTocarPictograma = {}
        )
    }
}
