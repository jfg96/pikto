package com.example.micomunicacion

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.io.File
import kotlinx.coroutines.Dispatchers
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

    PantallaFormulario(stringResource(R.string.pictograma_nuevo), { salir() }, modifier) {
        Grupo {
            Subtitulo(stringResource(R.string.paso_categoria))
            FilaOpciones {
                for (posicion in categorias.indices) {
                    Pastilla(categorias[posicion].nombre, categoria == posicion, { categoria = posicion })
                }
            }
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
                }
            )
        }

        Grupo {
            Subtitulo(stringResource(R.string.paso_frase))
            Texto(stringResource(R.string.explicacion_frase))
            if (grabando) {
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

        val categoriaElegida = categoria
        val completo = categoriaElegida != null && palabra.isNotBlank() && imagenesElegidas > 0 && hayAudio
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

    if (saliendo) {
        AvisoSalir(alSalir = alVolver, alSeguir = { saliendo = false })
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

@Composable
fun Texto(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = 18.sp
    )
}
