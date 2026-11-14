package dev.tohure.muchik_dictionary.feature.dictionary

import dev.tohure.muchik_dictionary.feature.dictionary.data.repository.toFtsPrefixQuery
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FtsPrefixQueryTest {
    @Test
    fun `cada token se convierte en prefijo entre comillas`() {
        assertEquals("\"agua\"* \"fr\"*", "agua fr".toFtsPrefixQuery())
    }

    @Test
    fun `espacios multiples no generan tokens vacios`() {
        assertEquals("\"agua\"* \"fria\"*", "  agua   fria ".toFtsPrefixQuery())
    }

    @Test
    fun `comillas del usuario se escapan`() {
        assertEquals("\"a\"\"b\"*", "a\"b".toFtsPrefixQuery())
    }

    @Test
    fun `operadores y simbolos de FTS quedan como texto literal`() {
        assertEquals("\"NOT\"* \"-x\"* \"(y)\"*", "NOT -x (y)".toFtsPrefixQuery())
    }

    @Test
    fun `texto en blanco devuelve null`() {
        assertNull("   ".toFtsPrefixQuery())
    }
}
