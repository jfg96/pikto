package com.example.micomunicacion.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ColoresClaros = lightColorScheme(
    primary = AzulMarino,
    onPrimary = Crema,
    secondaryContainer = AzulSuave,
    onSecondaryContainer = AzulMarino,
    background = Crema,
    onBackground = AzulMarino,
    surface = Crema,
    onSurface = AzulMarino,
    onSurfaceVariant = GrisAzulado,
    surfaceContainerHigh = FondoAvisoClaro,
    outline = BordeClaro,
    outlineVariant = BordeClaro,
    inverseSurface = AzulMarino,
    inverseOnSurface = Crema
)

private val ColoresOscuros = darkColorScheme(
    primary = AzulClaro,
    onPrimary = AzulNoche,
    secondaryContainer = AzulMedio,
    onSecondaryContainer = AzulClaro,
    background = AzulNoche,
    onBackground = AzulClaro,
    surface = AzulNoche,
    onSurface = AzulClaro,
    onSurfaceVariant = GrisAzuladoClaro,
    surfaceContainerHigh = FondoAvisoOscuro,
    outline = BordeOscuro,
    outlineVariant = BordeOscuro,
    inverseSurface = AzulClaro,
    inverseOnSurface = AzulNoche
)

@Composable
fun MiComunicacionTheme(oscuro: Boolean = false, content: @Composable () -> Unit) {
    if (oscuro) {
        MaterialTheme(colorScheme = ColoresOscuros, content = content)
    } else {
        MaterialTheme(colorScheme = ColoresClaros, content = content)
    }
}
