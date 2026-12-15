# Pikto

**Exprésate, elige, comunica.** · [Descargar para Android](https://jfg96.github.io/pikto/)

Pikto es una app Android de comunicación aumentativa y alternativa (CAA). La persona
usuaria toca un pictograma y el móvil dice la frase en voz alta: «Tengo frío»,
«Me duele la cabeza», «Me gustaría ir al parque»…

La prepara un cuidador o cuidadora, que elige la voz y el tamaño del tablero y puede
añadir pictogramas propios con una foto y su propia voz.

![Inicio y tablero de Emociones de Pikto, en modo oscuro](docs/capturas/inicio.png)

## Qué hace

**Para la persona usuaria**

- Cuatro categorías: Comida, Emociones, Dolores del cuerpo y Actividades de la vida diaria.
- 64 pictogramas de ARASAAC, cada uno con su frase grabada en voz de mujer y de hombre.
- Al tocar una tarjeta, suena la frase, la tarjeta se resalta y el móvil vibra.
- Funciona sin internet.

**Para el cuidador o cuidadora** (protegido con PIN)

- Perfiles para varias personas, cada uno con su voz, el tamaño del tablero
  (columnas y filas) y modo claro u oscuro.
- Pictogramas propios: una foto de la galería y una frase grabada con el micrófono.
- Uso restringido: fija la app en pantalla para que no se pueda salir sin querer.
- Cambio de PIN y pantalla de créditos.

**Accesibilidad**

- Se adapta a móvil, tableta, horizontal y letra grande del sistema.
- Textos y botones grandes, con buen contraste en los dos modos.
- Pensada para el lector de pantalla (TalkBack): títulos marcados, botones con nombre y avisos de error que se leen solos.

## Requisitos

- Android 9 o superior (API 28).
- Para compilar: Android Studio con su JDK incluido.

## Instalar y compilar

Para probarla sin compilar, descárgala desde **[jfg96.github.io/pikto](https://jfg96.github.io/pikto/)**,
que también explica cómo instalarla. La página está en la rama `gh-pages`.

Para compilarla:

```bash
git clone https://github.com/jfg96/pikto.git
cd pikto
./gradlew assembleDebug
```

El APK sale en `app/build/outputs/apk/debug/app-debug.apk`. Si el sistema no
encuentra Java, usa el que trae Android Studio:

```bash
JAVA_HOME=/opt/android-studio/jbr ./gradlew assembleDebug
```

También se puede abrir la carpeta en Android Studio y pulsar *Run*.

### Pruebas

```bash
./gradlew testDebugUnitTest lintDebug
```

Las pruebas comprueban que cada categoría tiene 16 pictogramas y que no se repite
ninguna imagen ni ningún audio.

## Cómo está hecho

Kotlin y Jetpack Compose con Material 3, sin librerías aparte. Los datos se guardan
en el almacenamiento privado de la app, al que no pueden acceder otras apps.

```
app/src/main/
├── java/com/example/micomunicacion/
│   ├── MainActivity.kt          Punto de entrada
│   ├── App.kt                   Navegación entre pantallas y estado compartido
│   ├── PantallaInicio.kt        Inicio con las cuatro categorías
│   ├── PantallaTablero.kt       Tablero de pictogramas de una categoría
│   ├── PantallaPin.kt           Escribir, crear y cambiar el PIN
│   ├── PantallaCuidador.kt      Menú del cuidador, perfiles, uso restringido y créditos
│   ├── PantallaPictogramas.kt   Lista y creación de pictogramas propios
│   ├── Componentes.kt           Piezas de interfaz que se repiten
│   ├── Pictogramas.kt           Categorías y pictogramas que trae la app
│   ├── PictogramasPropios.kt    Guardado de los pictogramas propios
│   ├── Ajustes.kt               PIN, perfiles y perfil elegido
│   ├── Voz.kt                   Reproduce las frases
│   ├── Grabadora.kt             Graba con el micrófono
│   └── ui/theme/                Colores y tema claro y oscuro
└── res/
    ├── drawable-nodpi/          Imágenes de los pictogramas (WebP)
    ├── raw/                     Frases grabadas: <categoría>_<palabra>_<hombre|mujer>.mp3
    ├── font/                    Letra del nombre (Titan One)
    └── values/strings.xml       Todos los textos de la app
```

### Añadir un pictograma a la app

1. Pon la imagen en `res/drawable-nodpi/` y los dos audios en `res/raw/`, con
   nombres como `comida_agua.webp`, `comida_agua_hombre.mp3` y `comida_agua_mujer.mp3`.
2. Añade una línea a la lista de su categoría en `Pictogramas.kt`.
3. Las pruebas esperan 16 pictogramas por categoría: si cambias la cantidad,
   cambia también `PictogramasTest.kt`.

## Créditos y licencias

- **Pictogramas:** Sergio Palao. Origen: [ARASAAC](https://arasaac.org).
  Licencia: CC BY-NC-SA. Propiedad: Gobierno de Aragón (España).
- **Voces:** generadas con [ElevenLabs](https://elevenlabs.io): Sara Martin y Antonio.
- **Letra del nombre:** Titan One, de Rodrigo Fuenzalida, con licencia
  SIL Open Font License 1.1 (ver [`licencias/OFL-TitanOne.txt`](licencias/OFL-TitanOne.txt)).

La licencia de ARASAAC no permite el uso comercial, así que Pikto tampoco puede
venderse ni usarse con fines comerciales.
