// Pantallas para escribir, crear y cambiar el PIN del cuidador.
package com.example.micomunicacion

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.sp

const val CIFRAS_PIN = 4

// Pide el PIN para entrar en el modo cuidador
@Composable
fun PantallaPedirPin(
    pinCorrecto: String,
    alAcertar: () -> Unit,
    alVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pin by remember { mutableStateOf("") }
    var haFallado by remember { mutableStateOf(false) }

    // Si el PIN es correcto entra; si no, lo borra y avisa del fallo
    fun comprobar() {
        if (pin == pinCorrecto) {
            alAcertar()
        } else {
            pin = ""
            haFallado = true
        }
    }

    PantallaFormulario(stringResource(R.string.modo_cuidador), alVolver, modifier) {
        CampoPin(
            // La etiqueta también avisa del fallo: con el móvil tumbado, el teclado tapa lo de abajo
            etiqueta = stringResource(if (haFallado) R.string.pin_mal else R.string.escribe_pin),
            hayError = haFallado,
            valor = pin,
            alCambiar = {
                pin = it
                haFallado = false
            },
            alTerminar = { comprobar() }
        )
        if (haFallado) {
            TextoError(stringResource(R.string.pin_incorrecto))
        }
        BotonPrincipal(
            texto = stringResource(R.string.entrar),
            activado = pin.length == CIFRAS_PIN,
            alTocar = { comprobar() }
        )
    }
}

// Sirve para crear el PIN la primera vez y para cambiarlo después
@Composable
fun PantallaCrearPin(
    alGuardar: (String) -> Unit,
    alVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pin by remember { mutableStateOf("") }
    var repetido by remember { mutableStateOf("") }
    val correcto = pin.length == CIFRAS_PIN && pin == repetido

    PantallaFormulario(stringResource(R.string.nuevo_pin), alVolver, modifier) {
        Text(
            text = stringResource(R.string.explicacion_pin),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp
        )
        CampoPin(
            etiqueta = stringResource(R.string.nuevo_pin_campo),
            valor = pin,
            alCambiar = { pin = it },
            tecla = ImeAction.Next // La tecla del teclado pasa al campo siguiente
        )
        CampoPin(
            etiqueta = stringResource(R.string.repite_pin),
            valor = repetido,
            alCambiar = { repetido = it },
            alTerminar = {
                if (correcto) {
                    alGuardar(pin)
                }
            }
        )

        if (repetido.length == CIFRAS_PIN && pin != repetido) {
            TextoError(stringResource(R.string.pin_distinto))
        }
        BotonPrincipal(
            texto = stringResource(R.string.guardar),
            activado = correcto,
            alTocar = { alGuardar(pin) }
        )
    }
}

// Campo que solo admite cifras y las enseña como puntos.
// alTerminar se llama al pulsar ✓ en el teclado con todas las cifras puestas
@Composable
fun CampoPin(
    etiqueta: String,
    valor: String,
    alCambiar: (String) -> Unit,
    alTerminar: () -> Unit = {},
    hayError: Boolean = false,
    tecla: ImeAction = ImeAction.Done
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { texto ->
            if (texto.length <= CIFRAS_PIN && texto.all { it in '0'..'9' }) {
                alCambiar(texto)
            }
        },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = etiqueta) },
        isError = hayError,
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = tecla),
        keyboardActions = KeyboardActions(
            onDone = {
                if (valor.length == CIFRAS_PIN) {
                    alTerminar()
                }
            }
        )
    )
}

// Mensaje de error en rojo
@Composable
fun TextoError(texto: String) {
    Text(
        text = texto,
        // El lector de pantalla lo lee en cuanto aparece
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        color = MaterialTheme.colorScheme.error,
        fontSize = 18.sp
    )
}
