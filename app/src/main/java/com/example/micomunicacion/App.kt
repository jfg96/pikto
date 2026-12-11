// Navegación entre pantallas y estado compartido de la app.
package com.example.micomunicacion

import android.app.ActivityManager
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.micomunicacion.ui.theme.MiComunicacionTheme
import kotlinx.coroutines.launch

// Todas las pantallas de la app. Solo se ve una cada vez
enum class Pantalla {
    INICIO,
    TABLERO,
    PEDIR_PIN,
    CUIDADOR,
    EDITAR_PERFIL,
    CAMBIAR_PIN,
    RESTRINGIDO,
    CREDITOS,
    PICTOGRAMAS,
    NUEVO_PICTOGRAMA
}

// Guarda en qué pantalla estamos y enseña la que toca
@Composable
fun App(ajustes: Ajustes, almacen: PictogramasPropios, voz: Voz) {
    var pantalla by rememberSaveable { mutableStateOf(Pantalla.INICIO) }
    var categoriaAbierta by rememberSaveable { mutableIntStateOf(0) }

    // Perfil que se está editando. Es null cuando se crea uno nuevo
    var idEditado by rememberSaveable { mutableStateOf<Int?>(null) }

    var perfiles by remember { mutableStateOf(ajustes.leerPerfiles()) }
    var propios by remember { mutableStateOf(almacen.leer()) }
    var idElegido by remember { mutableIntStateOf(ajustes.leerIdPerfilElegido()) }

    val perfilElegido = perfiles.first { it.id == idElegido }

    // Cambia el perfil en uso y lo guarda
    fun elegirPerfil(id: Int) {
        idElegido = id
        ajustes.guardarIdPerfilElegido(id)
    }

    // Cambia la lista de perfiles y la guarda
    fun cambiarPerfiles(nuevos: List<Perfil>) {
        perfiles = nuevos
        ajustes.guardarPerfiles(nuevos)
    }

    // Pictograma cuya frase está sonando, para resaltar su tarjeta
    var sonando by remember { mutableStateOf<Pictograma?>(null) }

    // Mensaje corto abajo para confirmar que algo se ha guardado o borrado
    val mensajes = remember { SnackbarHostState() }
    val corrutinas = rememberCoroutineScope()
    val recursos = LocalResources.current

    // Enseña un mensaje corto abajo. «texto» es el id de un texto de strings.xml
    fun avisar(texto: Int) {
        corrutinas.launch {
            mensajes.showSnackbar(recursos.getString(texto))
        }
    }

    // La galería es otra app, pero abrirla no cuenta como salir de la nuestra
    var galeriaAbierta by rememberSaveable { mutableStateOf(false) }

    // Al salir de la app se cierra el modo cuidador, para que haya que volver a poner el PIN.
    // Girar la pantalla no cuenta como salir.
    val activity = LocalActivity.current
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        val girando = activity != null && activity.isChangingConfigurations
        if (pantalla != Pantalla.TABLERO && !girando && !galeriaAbierta) {
            pantalla = Pantalla.INICIO
        }
    }

    val oscuro = when (perfilElegido.modo) {
        Modo.DISPOSITIVO -> isSystemInDarkTheme()
        Modo.CLARO -> false
        Modo.OSCURO -> true
    }

    // La hora y la batería se ven oscuras sobre fondo claro, y al revés
    LaunchedEffect(oscuro) {
        if (activity != null) {
            val barras = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            barras.isAppearanceLightStatusBars = !oscuro
            barras.isAppearanceLightNavigationBars = !oscuro
        }
    }

    MiComunicacionTheme(oscuro) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(mensajes) }
        ) { innerPadding ->
            // imePadding deja sitio al teclado para que no tape los botones
            val modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()

            when (pantalla) {
                Pantalla.INICIO -> {
                    PantallaInicio(
                        alAbrirCategoria = {
                            categoriaAbierta = it
                            pantalla = Pantalla.TABLERO
                        },
                        alAbrirCuidador = { pantalla = Pantalla.PEDIR_PIN },
                        modifier = modifier
                    )
                }

                Pantalla.TABLERO -> {
                    // El botón o gesto «atrás» de Android hace lo mismo que «Volver»
                    BackHandler { pantalla = Pantalla.INICIO }

                    PantallaTablero(
                        categoria = categorias[categoriaAbierta],
                        alVolver = { pantalla = Pantalla.INICIO },
                        propios = propios.filter { it.categoria == categoriaAbierta },
                        sonando = sonando,
                        imagenDe = { almacen.imagen(it) },
                        columnasElegidas = perfilElegido.columnas,
                        filasElegidas = perfilElegido.filas,
                        alTocarPictograma = { pictograma ->
                            sonando = pictograma
                            val alTerminar = { sonando = null }
                            when (pictograma) {
                                is PictogramaIncluido -> voz.decir(pictograma, perfilElegido.esMujer, alTerminar)
                                is PictogramaPropio -> voz.decir(almacen.audio(pictograma), alTerminar)
                            }
                        },
                        modifier = modifier
                    )
                }

                Pantalla.PEDIR_PIN -> {
                    BackHandler { pantalla = Pantalla.INICIO }

                    val pin = ajustes.leerPin()
                    if (pin == null) {
                        // La primera vez todavía no hay PIN: el cuidador lo crea
                        PantallaCrearPin(
                            alGuardar = {
                                ajustes.guardarPin(it)
                                pantalla = Pantalla.CUIDADOR
                            },
                            alVolver = { pantalla = Pantalla.INICIO },
                            modifier = modifier
                        )
                    } else {
                        PantallaPedirPin(
                            pinCorrecto = pin,
                            alAcertar = { pantalla = Pantalla.CUIDADOR },
                            alVolver = { pantalla = Pantalla.INICIO },
                            modifier = modifier
                        )
                    }
                }

                Pantalla.CUIDADOR -> {
                    BackHandler { pantalla = Pantalla.INICIO }

                    PantallaCuidador(
                        perfiles = perfiles,
                        idElegido = idElegido,
                        alElegir = { elegirPerfil(it) },
                        alEditar = {
                            idEditado = it
                            pantalla = Pantalla.EDITAR_PERFIL
                        },
                        alAnadir = {
                            idEditado = null
                            pantalla = Pantalla.EDITAR_PERFIL
                        },
                        alAbrirPictogramas = { pantalla = Pantalla.PICTOGRAMAS },
                        estaFijada = estaFijada(),
                        alAbrirRestringido = { pantalla = Pantalla.RESTRINGIDO },
                        alCambiarPin = { pantalla = Pantalla.CAMBIAR_PIN },
                        alAbrirCreditos = { pantalla = Pantalla.CREDITOS },
                        alVolver = { pantalla = Pantalla.INICIO },
                        modifier = modifier
                    )
                }

                Pantalla.RESTRINGIDO -> {
                    BackHandler { pantalla = Pantalla.CUIDADOR }

                    PantallaRestringido(
                        estaFijada = estaFijada(),
                        alFijar = {
                            // Android pide confirmación. Volvemos al inicio para no dejar
                            // abierto el modo cuidador
                            activity?.startLockTask()
                            pantalla = Pantalla.INICIO
                        },
                        alSoltar = {
                            activity?.stopLockTask()
                            pantalla = Pantalla.INICIO
                        },
                        alAbrirSeguridad = {
                            activity?.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                        },
                        alVolver = { pantalla = Pantalla.CUIDADOR },
                        modifier = modifier
                    )
                }

                Pantalla.CREDITOS -> {
                    BackHandler { pantalla = Pantalla.CUIDADOR }

                    PantallaCreditos(alVolver = { pantalla = Pantalla.CUIDADOR }, modifier = modifier)
                }

                Pantalla.EDITAR_PERFIL -> {
                    val perfil = perfiles.find { it.id == idEditado }
                    PantallaPerfil(
                        perfil = perfil,
                        // Siempre tiene que quedar un perfil
                        sePuedeBorrar = perfil != null && perfiles.size > 1,
                        idNuevo = perfiles.maxOf { it.id } + 1,
                        alGuardar = { guardado ->
                            if (perfil == null) {
                                cambiarPerfiles(perfiles + guardado)
                                elegirPerfil(guardado.id)
                            } else {
                                cambiarPerfiles(perfiles.map { if (it.id == guardado.id) guardado else it })
                            }
                            avisar(R.string.perfil_guardado)
                            pantalla = Pantalla.CUIDADOR
                        },
                        alBorrar = {
                            val quedan = perfiles.filter { it.id != idEditado }
                            // Si borramos el perfil elegido, pasa a estar elegido el primero que queda
                            if (idElegido == idEditado) {
                                elegirPerfil(quedan.first().id)
                            }
                            cambiarPerfiles(quedan)
                            avisar(R.string.perfil_borrado)
                            pantalla = Pantalla.CUIDADOR
                        },
                        alVolver = { pantalla = Pantalla.CUIDADOR },
                        modifier = modifier
                    )
                }

                Pantalla.CAMBIAR_PIN -> {
                    BackHandler { pantalla = Pantalla.CUIDADOR }

                    PantallaCrearPin(
                        alGuardar = {
                            ajustes.guardarPin(it)
                            avisar(R.string.pin_guardado)
                            pantalla = Pantalla.CUIDADOR
                        },
                        alVolver = { pantalla = Pantalla.CUIDADOR },
                        modifier = modifier
                    )
                }

                Pantalla.PICTOGRAMAS -> {
                    BackHandler { pantalla = Pantalla.CUIDADOR }

                    PantallaPictogramas(
                        propios = propios,
                        imagenDe = { almacen.imagen(it) },
                        alAnadir = { pantalla = Pantalla.NUEVO_PICTOGRAMA },
                        alBorrar = {
                            almacen.borrar(it)
                            propios = almacen.leer()
                            avisar(R.string.pictograma_borrado)
                        },
                        alVolver = { pantalla = Pantalla.CUIDADOR },
                        modifier = modifier
                    )
                }

                Pantalla.NUEVO_PICTOGRAMA -> {
                    PantallaNuevoPictograma(
                        almacen = almacen,
                        voz = voz,
                        alAbrirGaleria = { galeriaAbierta = true },
                        alCerrarGaleria = { galeriaAbierta = false },
                        alGuardar = { palabra, categoria ->
                            almacen.anadir(palabra, categoria)
                            propios = almacen.leer()
                            avisar(R.string.pictograma_guardado)
                            pantalla = Pantalla.PICTOGRAMAS
                        },
                        alVolver = { pantalla = Pantalla.PICTOGRAMAS },
                        modifier = modifier
                    )
                }
            }
        }
    }
}

// Uso restringido: Android fija la app y no deja salir de ella
@Composable
fun estaFijada(): Boolean {
    val tareas = LocalContext.current.getSystemService(ActivityManager::class.java)
    return tareas.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
}
