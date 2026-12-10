package com.example.micomunicacion

import org.junit.Assert.assertEquals
import org.junit.Test

class PictogramasTest {

    @Test
    fun cadaCategoriaTiene16Pictogramas() {
        assertEquals(4, categorias.size)
        for (categoria in categorias) {
            assertEquals(16, categoria.pictogramas.size)
        }
    }

    @Test
    fun ningunaImagenNiAudioSeRepite() {
        val pictogramas = categorias.flatMap { it.pictogramas }
        assertEquals(64, pictogramas.map { it.imagen }.distinct().size)
        assertEquals(128, pictogramas.flatMap { listOf(it.audioHombre, it.audioMujer) }.distinct().size)
    }
}
