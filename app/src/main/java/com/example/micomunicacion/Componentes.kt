// Piezas de interfaz que se repiten en varias pantallas.
package com.example.micomunicacion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Para usar letra más grande en las tabletas
@Composable
fun esTableta(): Boolean = LocalConfiguration.current.smallestScreenWidthDp >= 600

// Botón «Volver» grande y el título de la pantalla
@Composable
fun BarraSuperior(titulo: String, alVolver: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = alVolver,
            modifier = Modifier.heightIn(min = 64.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(painter = painterResource(R.drawable.ic_volver), contentDescription = null)
            Text(
                text = stringResource(R.string.volver),
                modifier = Modifier.padding(start = 8.dp),
                fontSize = if (esTableta()) 26.sp else 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = titulo,
            modifier = Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = if (esTableta()) 30.sp else 20.sp,
            letterSpacing = 0.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// Base de las pantallas del cuidador: barra arriba, contenido que se puede desplazar
// y, si hace falta, un pie que siempre está a la vista (el botón «Guardar»).
// En tableta el contenido no pasa de 600.dp para que no quede estirado.
@Composable
fun PantallaFormulario(
    titulo: String,
    alVolver: () -> Unit,
    modifier: Modifier = Modifier,
    pie: @Composable () -> Unit = {},
    contenido: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Con el móvil tumbado y el teclado abierto casi no queda altura:
        // la barra se desplaza con el contenido para dejarle sitio
        val pocaAltura = maxHeight < 240.dp

        // El pie solo se queda fijo si hay altura de sobra
        val pieFijo = maxHeight >= 480.dp

        Column(modifier = Modifier.fillMaxSize()) {
            if (!pocaAltura) {
                BarraSuperior(titulo, alVolver)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterHorizontally)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = if (pocaAltura) 0.dp else 24.dp),
                verticalArrangement = Arrangement.spacedBy(if (pocaAltura) 8.dp else 16.dp)
            ) {
                if (pocaAltura) {
                    BarraSuperior(titulo, alVolver)
                }
                contenido()
                if (!pieFijo) {
                    pie()
                }
            }
            if (pieFijo) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .widthIn(max = 600.dp)
                        .padding(start = 8.dp, top = 8.dp, end = 8.dp)
                ) {
                    pie()
                }
            }
        }
    }
}

// Recuadro que agrupa filas
@Composable
fun Tarjeta(contenido: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(content = contenido)
    }
}

// Línea entre dos filas de una tarjeta
@Composable
fun Separador() {
    HorizontalDivider(color = MaterialTheme.colorScheme.secondaryContainer)
}

// Recuadro con margen, para agrupar las partes de un formulario
@Composable
fun Grupo(contenido: @Composable ColumnScope.() -> Unit) {
    Tarjeta {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = contenido
        )
    }
}

// Fila que abre otra pantalla: icono, título, una ayuda corta y una flecha
@Composable
fun FilaMenu(icono: Int, titulo: String, alTocar: () -> Unit, ayuda: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clickable(role = Role.Button, onClick = alTocar)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(icono),
            contentDescription = null,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp))
                .padding(8.dp),
            tint = MaterialTheme.colorScheme.onSecondaryContainer
        )
        TituloYAyuda(titulo, ayuda, Modifier.weight(1f))
        Icon(
            painter = painterResource(R.drawable.ic_siguiente),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Título con una línea de ayuda debajo, más pequeña. Si «ayuda» es null, solo el título
@Composable
fun TituloYAyuda(titulo: String, ayuda: String?, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = titulo,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
        if (ayuda != null) {
            Text(text = ayuda, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp)
        }
    }
}

// Botón ancho para la acción importante de la pantalla
@Composable
fun BotonPrincipal(texto: String, alTocar: () -> Unit, activado: Boolean = true, icono: Int? = null) {
    Button(
        onClick = alTocar,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        enabled = activado,
        shape = RoundedCornerShape(16.dp)
    ) {
        ContenidoBoton(texto, icono)
    }
}

// Botón ancho, solo con borde, para el resto de acciones
@Composable
fun BotonSecundario(
    texto: String,
    alTocar: () -> Unit,
    icono: Int? = null,
    color: Color = MaterialTheme.colorScheme.primary,
    activado: Boolean = true
) {
    OutlinedButton(
        onClick = alTocar,
        enabled = activado,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color)
    ) {
        ContenidoBoton(texto, icono)
    }
}

// Lo de dentro de un botón: un icono opcional y el texto
@Composable
fun ContenidoBoton(texto: String, icono: Int?) {
    if (icono != null) {
        Icon(
            painter = painterResource(icono),
            contentDescription = null,
            modifier = Modifier.padding(end = 8.dp)
        )
    }
    Text(text = texto, fontSize = 18.sp)
}

// Para elegir una sola opción entre dos o tres. «elegida» es su posición, o -1 si no hay ninguna
@Composable
fun Selector(opciones: List<String>, elegida: Int, alElegir: (Int) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        // Con la letra grande los textos no caben en una barra: se ponen uno debajo de otro
        val anchoOpcion = maxWidth / opciones.size
        val caben = anchoOpcion / LocalDensity.current.fontScale >= 94.dp

        if (caben) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                for (posicion in opciones.indices) {
                    SegmentedButton(
                        selected = posicion == elegida,
                        onClick = { alElegir(posicion) },
                        modifier = Modifier.heightIn(min = 56.dp),
                        shape = SegmentedButtonDefaults.itemShape(posicion, opciones.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primary,
                            activeContentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(4.dp),
                        icon = {}
                    ) {
                        Text(text = opciones[posicion], fontSize = 16.sp, letterSpacing = 0.sp)
                    }
                }
            }
        } else {
            Column(modifier = Modifier.selectableGroup()) {
                for (posicion in opciones.indices) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .selectable(
                                selected = posicion == elegida,
                                role = Role.RadioButton,
                                onClick = { alElegir(posicion) }
                            ),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = posicion == elegida, onClick = null)
                        Texto(opciones[posicion])
                    }
                }
            }
        }
    }
}

// Pregunta antes de hacer algo que no se puede deshacer
@Composable
fun Aviso(
    titulo: String,
    texto: String,
    textoAceptar: String,
    textoCancelar: String,
    alAceptar: () -> Unit,
    alCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = alCancelar,
        title = { Text(text = titulo) },
        text = { Text(text = texto, fontSize = 18.sp) },
        confirmButton = {
            TextButton(onClick = alAceptar) { Text(text = textoAceptar, fontSize = 18.sp) }
        },
        dismissButton = {
            TextButton(onClick = alCancelar) { Text(text = textoCancelar, fontSize = 18.sp) }
        }
    )
}

// Aviso de los formularios cuando se sale con cambios sin guardar
@Composable
fun AvisoSalir(alSalir: () -> Unit, alSeguir: () -> Unit) {
    Aviso(
        titulo = stringResource(R.string.pregunta_salir),
        texto = stringResource(R.string.aviso_salir),
        textoAceptar = stringResource(R.string.salir),
        textoCancelar = stringResource(R.string.seguir),
        alAceptar = alSalir,
        alCancelar = alSeguir
    )
}
