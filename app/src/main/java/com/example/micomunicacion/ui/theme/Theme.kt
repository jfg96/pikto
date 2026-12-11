// Tema de Material 3 en modo claro y oscuro.
package com.example.micomunicacion.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Colores del modo claro. Material 3 los usa en botones, textos y fondos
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

// Colores del modo oscuro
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

// Aplica los colores claros u oscuros a todo lo que va dentro
@Composable
fun MiComunicacionTheme(oscuro: Boolean = false, content: @Composable () -> Unit) {
    if (oscuro) {
        MaterialTheme(colorScheme = ColoresOscuros, content = content)
    } else {
        MaterialTheme(colorScheme = ColoresClaros, content = content)
    }
}
