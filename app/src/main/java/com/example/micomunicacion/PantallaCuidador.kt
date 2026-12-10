package com.example.micomunicacion

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.micomunicacion.ui.theme.MiComunicacionTheme

const val LETRAS_NOMBRE = 30

// Lista de perfiles y botones a lo demás. El perfil marcado es el que usa la app
@Composable
fun PantallaCuidador(
    perfiles: List<Perfil>,
    idElegido: Int,
    alElegir: (Int) -> Unit,
    alEditar: (Int) -> Unit,
    alAnadir: () -> Unit,
    alAbrirPictogramas: () -> Unit,
    estaFijada: Boolean,
    alAbrirRestringido: () -> Unit,
    alCambiarPin: () -> Unit,
    alAbrirCreditos: () -> Unit,
    alVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    PantallaFormulario(stringResource(R.string.modo_cuidador), alVolver, modifier) {
        Subtitulo(stringResource(R.string.perfiles))
        Tarjeta {
            for (perfil in perfiles) {
                FilaPerfil(
                    perfil = perfil,
                    elegido = perfil.id == idElegido,
                    alElegir = { alElegir(perfil.id) },
                    alEditar = { alEditar(perfil.id) }
                )
                Separador()
            }
            FilaMenu(
                icono = R.drawable.ic_anadir,
                titulo = stringResource(R.string.anadir_perfil),
                alTocar = alAnadir
            )
        }

        Subtitulo(stringResource(R.string.opciones))
        Tarjeta {
            FilaMenu(
                icono = R.drawable.ic_pictogramas,
                titulo = stringResource(R.string.mis_pictogramas),
                ayuda = stringResource(R.string.ayuda_pictogramas),
                alTocar = alAbrirPictogramas
            )
            Separador()
            FilaMenu(
                icono = R.drawable.ic_candado,
                titulo = stringResource(R.string.uso_restringido),
                ayuda = stringResource(if (estaFijada) R.string.ayuda_restringido_si else R.string.ayuda_restringido),
                alTocar = alAbrirRestringido
            )
            Separador()
            FilaMenu(
                icono = R.drawable.ic_llave,
                titulo = stringResource(R.string.cambiar_pin),
                ayuda = stringResource(R.string.ayuda_pin),
                alTocar = alCambiarPin
            )
            Separador()
            FilaMenu(
                icono = R.drawable.ic_info,
                titulo = stringResource(R.string.creditos),
                ayuda = stringResource(R.string.ayuda_creditos),
                alTocar = alAbrirCreditos
            )
        }
    }
}

// Un perfil de la lista. Al tocar la fila se elige; al tocar el lápiz se edita
@Composable
fun FilaPerfil(perfil: Perfil, elegido: Boolean, alElegir: () -> Unit, alEditar: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 72.dp)
                .selectable(selected = elegido, role = Role.RadioButton, onClick = alElegir)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = elegido, onClick = null, modifier = Modifier.size(40.dp))
            TituloYAyuda(
                titulo = perfil.nombre,
                ayuda = stringResource(if (perfil.esMujer) R.string.voz_mujer else R.string.voz_hombre)
            )
        }
        IconButton(
            onClick = alEditar,
            modifier = Modifier
                .padding(end = 8.dp)
                .size(56.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_editar),
                // Para que el lector de pantalla diga de quién es cada botón
                contentDescription = stringResource(R.string.editar_a, perfil.nombre)
            )
        }
    }
}

// Empieza o termina el uso restringido
@Composable
fun PantallaRestringido(
    estaFijada: Boolean,
    alFijar: () -> Unit,
    alSoltar: () -> Unit,
    alAbrirSeguridad: () -> Unit,
    alVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    PantallaFormulario(stringResource(R.string.uso_restringido), alVolver, modifier) {
        if (estaFijada) {
            Texto(stringResource(R.string.restringido_activado))
            BotonPrincipal(stringResource(R.string.terminar_restringido), alSoltar)
        } else {
            Texto(stringResource(R.string.explicacion_restringido))
            BotonPrincipal(
                texto = stringResource(R.string.empezar_restringido),
                alTocar = alFijar,
                icono = R.drawable.ic_candado
            )
            Grupo {
                Subtitulo(stringResource(R.string.primera_vez))
                Texto(stringResource(R.string.explicacion_seguridad))
                BotonSecundario(stringResource(R.string.abrir_seguridad), alAbrirSeguridad)
            }
        }
    }
}

@Composable
fun PantallaCreditos(alVolver: () -> Unit, modifier: Modifier = Modifier) {
    PantallaFormulario(stringResource(R.string.creditos), alVolver, modifier) {
        Texto(stringResource(R.string.creditos_arasaac))
    }
}

// Crea un perfil nuevo (perfil es null) o cambia uno que ya existe
@Composable
fun PantallaPerfil(
    perfil: Perfil?,
    idNuevo: Int,
    sePuedeBorrar: Boolean,
    alGuardar: (Perfil) -> Unit,
    alBorrar: () -> Unit,
    alVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nombre by rememberSaveable { mutableStateOf(perfil?.nombre ?: "") }

    // Es null hasta que se elige, para no decidir por el cuidador en un perfil nuevo
    var esMujer by rememberSaveable { mutableStateOf(perfil?.esMujer) }
    var columnas by rememberSaveable { mutableIntStateOf(perfil?.columnas ?: 4) }
    var filas by rememberSaveable { mutableIntStateOf(perfil?.filas ?: 4) }
    var modo by rememberSaveable { mutableStateOf(perfil?.modo ?: Modo.DISPOSITIVO) }
    var preguntando by rememberSaveable { mutableStateOf(false) }
    var saliendo by rememberSaveable { mutableStateOf(false) }

    // Si se ha cambiado algo, se pregunta antes de salir sin guardar
    val hayCambios = nombre != (perfil?.nombre ?: "") ||
        esMujer != perfil?.esMujer ||
        columnas != (perfil?.columnas ?: 4) ||
        filas != (perfil?.filas ?: 4) ||
        modo != (perfil?.modo ?: Modo.DISPOSITIVO)

    fun salir() {
        if (hayCambios) {
            saliendo = true
        } else {
            alVolver()
        }
    }

    // El botón o gesto «atrás» de Android hace lo mismo que «Volver»
    BackHandler { salir() }

    val titulo = if (perfil == null) R.string.perfil_nuevo else R.string.editar_perfil

    PantallaFormulario(stringResource(titulo), { salir() }, modifier) {
        Grupo {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it.take(LETRAS_NOMBRE) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.nombre)) },
                singleLine = true
            )

            Subtitulo(stringResource(R.string.voz))
            FilaOpciones {
                Pastilla(stringResource(R.string.mujer), esMujer == true, { esMujer = true })
                Pastilla(stringResource(R.string.hombre), esMujer == false, { esMujer = false })
            }
        }

        Grupo {
            // Cuanto más grandes son los pictogramas, menos caben a lo ancho
            Subtitulo(stringResource(R.string.tamano))
            FilaOpciones {
                Pastilla(stringResource(R.string.normal), columnas == 4, { columnas = 4 })
                Pastilla(stringResource(R.string.grande), columnas == 3, { columnas = 3 })
                Pastilla(stringResource(R.string.muy_grande), columnas == 2, { columnas = 2 })
            }

            Subtitulo(stringResource(R.string.filas))
            FilaOpciones {
                for (numero in 4 downTo 2) {
                    Pastilla(numero.toString(), filas == numero, { filas = numero })
                }
            }
            if (columnas * filas < 16) {
                Text(
                    text = stringResource(R.string.aviso_desplazar),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp
                )
            }

            Subtitulo(stringResource(R.string.modo))
            FilaOpciones {
                Pastilla(stringResource(R.string.automatico), modo == Modo.DISPOSITIVO, { modo = Modo.DISPOSITIVO })
                Pastilla(stringResource(R.string.claro), modo == Modo.CLARO, { modo = Modo.CLARO })
                Pastilla(stringResource(R.string.oscuro), modo == Modo.OSCURO, { modo = Modo.OSCURO })
            }
        }

        val vozElegida = esMujer
        BotonPrincipal(
            texto = stringResource(R.string.guardar),
            activado = nombre.isNotBlank() && vozElegida != null,
            alTocar = {
                if (vozElegida != null) {
                    alGuardar(
                        Perfil(
                            id = perfil?.id ?: idNuevo,
                            nombre = nombre.trim(),
                            esMujer = vozElegida,
                            columnas = columnas,
                            filas = filas,
                            modo = modo
                        )
                    )
                }
            }
        )

        if (sePuedeBorrar) {
            BotonSecundario(
                texto = stringResource(R.string.borrar_perfil),
                alTocar = { preguntando = true },
                icono = R.drawable.ic_borrar,
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    if (preguntando) {
        Aviso(
            titulo = stringResource(R.string.pregunta_borrar, perfil?.nombre ?: ""),
            texto = stringResource(R.string.aviso_borrar),
            textoAceptar = stringResource(R.string.borrar),
            textoCancelar = stringResource(R.string.cancelar),
            alAceptar = alBorrar,
            alCancelar = { preguntando = false }
        )
    }
    if (saliendo) {
        AvisoSalir(alSalir = alVolver, alSeguir = { saliendo = false })
    }
}

// Opciones cortas una al lado de otra. Si no caben, pasan a la línea siguiente
@Composable
fun FilaOpciones(opciones: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        opciones()
    }
}

@Composable
fun Pastilla(texto: String, elegida: Boolean, alElegir: () -> Unit) {
    FilterChip(
        selected = elegida,
        onClick = alElegir,
        label = {
            Text(
                text = texto,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                fontSize = 18.sp
            )
        },
        leadingIcon = {
            if (elegida) {
                Icon(painter = painterResource(R.drawable.ic_elegido), contentDescription = null)
            }
        },
        colors = FilterChipDefaults.filterChipColors(
            labelColor = MaterialTheme.colorScheme.onBackground,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Composable
fun Subtitulo(texto: String) {
    Text(
        text = texto,
        modifier = Modifier.semantics { heading() },
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold
    )
}

@Preview(showBackground = true, widthDp = 411, heightDp = 800)
@Composable
fun PantallaCuidadorPreview() {
    MiComunicacionTheme {
        PantallaCuidador(
            perfiles = listOf(Perfil(1, "Ana", true), Perfil(2, "Luis", false)),
            idElegido = 1,
            alElegir = {},
            alEditar = {},
            alAnadir = {},
            alAbrirPictogramas = {},
            estaFijada = false,
            alAbrirRestringido = {},
            alCambiarPin = {},
            alAbrirCreditos = {},
            alVolver = {}
        )
    }
}
