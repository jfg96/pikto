// Lista de pictogramas propios y formulario para crear uno nuevo.
package com.example.micomunicacion

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.micomunicacion.ui.theme.AzulMarino
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val LETRAS_PALABRA = 25

// Lista de los pictogramas que ha añadido el cuidador
@Composable
fun PantallaPictogramas(
    propios: List<PictogramaPropio>,
    imagenDe: (PictogramaPropio) -> File,
    alAnadir: () -> Unit,
    alBorrar: (PictogramaPropio) -> Unit,
    alVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Pictograma por el que se está preguntando si se borra
    var aBorrar by remember { mutableStateOf<PictogramaPropio?>(null) }

    PantallaFormulario(stringResource(R.string.mis_pictogramas), alVolver, modifier) {
        BotonPrincipal(
            texto = stringResource(R.string.anadir_pictograma),
            alTocar = alAnadir,
            icono = R.drawable.ic_anadir
        )

        if (propios.isEmpty()) {
            Texto(stringResource(R.string.sin_pictogramas))
        } else {
            Tarjeta {
                for (propio in propios) {
                    if (propio != propios.first()) {
                        Separador()
                    }
                    FilaPictograma(propio, imagenDe(propio), alBorrar = { aBorrar = propio })
                }
            }
        }
    }

    val pictograma = aBorrar
    if (pictograma != null) {
        Aviso(
            titulo = stringResource(R.string.pregunta_borrar_pictograma, pictograma.palabra),
            texto = stringResource(R.string.aviso_borrar),
            textoAceptar = stringResource(R.string.borrar),
            textoCancelar = stringResource(R.string.cancelar),
            alAceptar = {
                alBorrar(pictograma)
                aBorrar = null
            },
            alCancelar = { aBorrar = null }
        )
    }
}

// Una fila de la lista de pictogramas propios, con el botón para borrarlo
@Composable
fun FilaPictograma(propio: PictogramaPropio, imagen: File, alBorrar: () -> Unit) {
    Row(
        modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ImagenDeArchivo(imagen, Modifier.size(64.dp))
        TituloYAyuda(
            titulo = propio.palabra,
            ayuda = categorias[propio.categoria].nombre,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = alBorrar, modifier = Modifier.size(56.dp)) {
            Icon(
                painter = painterResource(R.drawable.ic_borrar),
                contentDescription = stringResource(R.string.borrar_a, propio.palabra)
            )
        }
    }
}

// Formulario con los cuatro pasos: categoría, palabra, imagen y frase
@Composable
fun PantallaNuevoPictograma(
    almacen: PictogramasPropios,
    voz: Voz,
    alAbrirGaleria: () -> Unit,
    alCerrarGaleria: () -> Unit,
    alGuardar: (String, Int) -> Unit,
    alVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val corrutinas = rememberCoroutineScope()
    val foco = LocalFocusManager.current
    val grabadora = remember { Grabadora(context) }

    var categoria by rememberSaveable { mutableStateOf<Int?>(null) }
    var palabra by rememberSaveable { mutableStateOf("") }
    var errorImagen by rememberSaveable { mutableStateOf(false) }
    var hayAudio by rememberSaveable { mutableStateOf(false) }
    var errorAudio by rememberSaveable { mutableStateOf<Int?>(null) }
    var grabando by remember { mutableStateOf(false) }

    // Cuenta las imágenes elegidas. Con 0 todavía no hay ninguna
    var imagenesElegidas by rememberSaveable { mutableIntStateOf(0) }

    // Si se ha empezado a rellenar algo, se pregunta antes de salir sin guardar
    var saliendo by rememberSaveable { mutableStateOf(false) }
    val hayCambios = categoria != null || palabra != "" || imagenesElegidas > 0 || hayAudio || grabando

    // Vuelve atrás, pero antes pregunta si hay algo sin guardar
    fun salir() {
        if (hayCambios) {
            saliendo = true
        } else {
            alVolver()
        }
    }

    // El botón o gesto «atrás» de Android hace lo mismo que «Volver»
    BackHandler { salir() }

    // Al salir de esta pantalla, se suelta el micrófono y se calla la frase
    DisposableEffect(Unit) {
        onDispose {
            grabadora.soltar()
            voz.callar()
        }
    }

    // Selector de fotos de Android: la app solo recibe la foto elegida y no necesita permiso
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        alCerrarGaleria()
        if (uri != null) {
            corrutinas.launch {
                // Copiar la foto puede tardar, así que se hace fuera del hilo de la pantalla
                val copiada = withContext(Dispatchers.IO) { almacen.copiarImagen(uri) }
                errorImagen = !copiada
                if (copiada) {
                    imagenesElegidas++
                }
            }
        }
    }

    // Calla la frase que suene y empieza a grabar encima del audio anterior
    fun empezarAGrabar() {
        voz.callar()
        hayAudio = false
        grabando = grabadora.empezar(almacen.audioNuevo)
        errorAudio = if (grabando) null else R.string.error_microfono
    }

    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) {
            empezarAGrabar()
        } else {
            errorAudio = R.string.sin_permiso
        }
    }

    val categoriaElegida = categoria
    val completo = categoriaElegida != null && palabra.isNotBlank() && imagenesElegidas > 0 && hayAudio

    PantallaFormulario(
        titulo = stringResource(R.string.pictograma_nuevo),
        alVolver = { salir() },
        modifier = modifier,
        pie = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!completo) {
                    Texto(stringResource(R.string.faltan_pasos))
                }
                BotonPrincipal(
                    texto = stringResource(R.string.guardar),
                    activado = completo,
                    alTocar = {
                        if (categoriaElegida != null) {
                            alGuardar(palabra.trim(), categoriaElegida)
                        }
                    }
                )
            }
        }
    ) {
        Grupo {
            Subtitulo(stringResource(R.string.paso_categoria))
            SelectorCategoria(categoria, alElegir = { categoria = it })
        }

        Grupo {
            Subtitulo(stringResource(R.string.paso_palabra))
            OutlinedTextField(
                value = palabra,
                onValueChange = { palabra = it.take(LETRAS_PALABRA) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.palabra)) },
                singleLine = true
            )
        }

        Grupo {
            Subtitulo(stringResource(R.string.paso_imagen))
            if (imagenesElegidas > 0) {
                ImagenDeArchivo(
                    archivo = almacen.imagenNueva,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    version = imagenesElegidas
                )
            }
            if (errorImagen) {
                TextoError(stringResource(R.string.error_imagen))
            }
            BotonSecundario(
                texto = stringResource(if (imagenesElegidas > 0) R.string.cambiar_imagen else R.string.elegir_imagen),
                icono = R.drawable.ic_pictogramas,
                alTocar = {
                    foco.clearFocus() // Cierra el teclado para que no tape los botones
                    alAbrirGaleria()
                    galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                // Al abrir la galería se sale de la app y la grabación se cortaría a medias
                activado = !grabando
            )
            if (grabando) {
                Texto(stringResource(R.string.parar_para_imagen))
            }
        }

        Grupo {
            Subtitulo(stringResource(R.string.paso_frase))
            Texto(stringResource(R.string.explicacion_frase))
            if (grabando) {
                AvisoGrabando()
                BotonPrincipal(
                    texto = stringResource(R.string.parar),
                    icono = R.drawable.ic_parar,
                    alTocar = {
                        hayAudio = grabadora.parar()
                        grabando = false
                        errorAudio = if (hayAudio) null else R.string.error_corto
                    }
                )
            } else {
                BotonSecundario(
                    texto = stringResource(if (hayAudio) R.string.repetir_grabacion else R.string.grabar),
                    icono = R.drawable.ic_microfono,
                    alTocar = {
                        foco.clearFocus()
                        val estado = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                        if (estado == PackageManager.PERMISSION_GRANTED) {
                            empezarAGrabar()
                        } else {
                            permiso.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                )
            }
            if (hayAudio) {
                BotonSecundario(
                    texto = stringResource(R.string.escuchar),
                    icono = R.drawable.ic_escuchar,
                    alTocar = { voz.decir(almacen.audioNuevo, alTerminar = {}) }
                )
            }
            val error = errorAudio
            if (error != null) {
                TextoError(stringResource(error))
            }
        }
    }

    if (saliendo) {
        AvisoSalir(alSalir = alVolver, alSeguir = { saliendo = false })
    }
}

// Las cuatro categorías con su color y su dibujo, como en el inicio
@Composable
fun SelectorCategoria(elegida: Int?, alElegir: (Int) -> Unit) {
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (fila in categorias.indices.chunked(2)) {
            Row(
                modifier = Modifier.height(IntrinsicSize.Max), // Las dos de la fila, igual de altas
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (posicion in fila) {
                    TarjetaElegirCategoria(
                        categoria = categorias[posicion],
                        elegida = posicion == elegida,
                        alTocar = { alElegir(posicion) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

// Tarjeta para elegir la categoría de un pictograma nuevo
@Composable
fun TarjetaElegirCategoria(
    categoria: Categoria,
    elegida: Boolean,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier
) {
    // La elegida lleva un borde más grueso y un ✓
    val borde = if (elegida) BorderStroke(4.dp, AzulMarino) else BorderStroke(2.dp, categoria.colorBorde)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(categoria.color)
            .border(borde, RoundedCornerShape(12.dp))
            .selectable(selected = elegida, role = Role.RadioButton, onClick = alTocar)
            .padding(horizontal = 4.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(categoria.imagen),
                contentDescription = null,
                modifier = Modifier.size(56.dp)
            )
            Text(
                text = categoria.nombre,
                color = AzulMarino,
                fontSize = 16.sp,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
        if (elegida) {
            Icon(
                painter = painterResource(R.drawable.ic_elegido),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(AzulMarino, CircleShape)
                    .padding(4.dp),
                tint = Color.White
            )
        }
    }
}

// Punto rojo y tiempo que se lleva grabando
@Composable
fun AvisoGrabando() {
    var segundos by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            segundos++
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(MaterialTheme.colorScheme.error, CircleShape)
        )
        Texto(stringResource(R.string.grabando, segundos))
    }
}

// Enseña una imagen guardada en un archivo. Si cambia «version», la vuelve a leer
@Composable
fun ImagenDeArchivo(archivo: File, modifier: Modifier = Modifier, version: Int = 0) {
    val bitmap = remember(archivo, version) { BitmapFactory.decodeFile(archivo.path) }
    if (bitmap != null) {
        // No lleva descripción porque la palabra está escrita al lado
        Image(bitmap = bitmap.asImageBitmap(), contentDescription = null, modifier = modifier)
    }
}

// Texto normal de los formularios, con el tamaño y el color de la app
@Composable
fun Texto(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = 18.sp
    )
}
