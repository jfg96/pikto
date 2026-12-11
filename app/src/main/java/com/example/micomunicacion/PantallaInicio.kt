// Pantalla de inicio con las cuatro categorías.
package com.example.micomunicacion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.micomunicacion.ui.theme.AzulMarino
import com.example.micomunicacion.ui.theme.MiComunicacionTheme

// Primera pantalla: la cabecera y una tarjeta por categoría
@Composable
fun PantallaInicio(
    alAbrirCategoria: (Int) -> Unit,
    alAbrirCuidador: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Cabecera(alAbrirCuidador)

        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            // En vertical, una tarjeta por fila. En horizontal, dos
            val columnas = if (maxWidth > maxHeight) 2 else 1
            val filas = 4 / columnas

            // La letra depende del tamaño de la tarjeta, así el nombre siempre cabe
            val letraSegunAncho = maxWidth / columnas / 14f
            val letraSegunAlto = maxHeight / filas / 5.5f
            val letra = with(LocalDensity.current) { min(letraSegunAncho, letraSegunAlto).toSp() }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                for (fila in categorias.indices.chunked(columnas)) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        for (posicion in fila) {
                            TarjetaCategoria(
                                categoria = categorias[posicion],
                                letra = letra,
                                alTocar = { alAbrirCategoria(posicion) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Logo, nombre de la app y engranaje para entrar en el modo cuidador
@Composable
fun Cabecera(alAbrirCuidador: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Con la letra muy grande se quita el logo para dejar sitio al nombre
        if (LocalDensity.current.fontScale < 1.3f) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = null,
                modifier = Modifier.size(56.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.semantics { heading() },
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = if (esTableta()) 40.sp else 28.sp,
                // Letra propia solo para el nombre, como si fuera el logotipo
                fontFamily = FontFamily(Font(R.font.titan_one))
            )
            Text(
                text = stringResource(R.string.lema),
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = if (esTableta()) 20.sp else 16.sp
            )
        }
        FilledTonalIconButton(
            onClick = alAbrirCuidador,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_ajustes),
                contentDescription = stringResource(R.string.modo_cuidador)
            )
        }
    }
}

// Tarjeta grande del inicio que abre el tablero de una categoría. Vibra al tocarla
@Composable
fun TarjetaCategoria(
    categoria: Categoria,
    letra: TextUnit,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vibracion = LocalHapticFeedback.current

    Card(
        onClick = {
            vibracion.performHapticFeedback(HapticFeedbackType.VirtualKey)
            alTocar()
        },
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = categoria.color),
        border = BorderStroke(3.dp, categoria.colorBorde)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // La imagen no lleva descripción porque el lector de pantalla ya lee el nombre
            Image(
                painter = painterResource(categoria.imagen),
                contentDescription = null,
                modifier = Modifier
                    .weight(2f)
                    .fillMaxHeight()
            )
            Text(
                text = categoria.nombre,
                modifier = Modifier.weight(3f),
                color = AzulMarino,
                fontSize = letra,
                lineHeight = letra * 1.2f,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 800)
@Preview(showBackground = true, widthDp = 1280, heightDp = 750)
@Composable
fun PantallaInicioPreview() {
    MiComunicacionTheme {
        PantallaInicio(alAbrirCategoria = {}, alAbrirCuidador = {})
    }
}
