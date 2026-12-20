package com.sentia.app.features.safety

import com.sentia.app.features.safety.domain.SafetyLinks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Datos de prueba ficticios: no son servicios ni teléfonos reales.
class SafetyLinksTest {
    @Test
    fun `acepta solo enlaces https con host`() {
        assertEquals("https://example.invalid/fuente", SafetyLinks.httpsUrlOrNull("https://example.invalid/fuente"))
        assertEquals("HTTPS://example.invalid", SafetyLinks.httpsUrlOrNull(" HTTPS://example.invalid "))
    }

    @Test
    fun `rechaza cualquier otro esquema o enlace mal formado`() {
        listOf(
            "http://example.invalid",
            "javascript:alert(1)",
            "intent://example.invalid#Intent;end",
            "file:///sdcard/x.html",
            "content://com.example/x",
            "tel:0000000000",
            "https:///sin-host",
            "https://",
            "example.invalid",
            "no es un enlace",
            "",
            null,
        ).forEach { assertNull(it, SafetyLinks.httpsUrlOrNull(it)) }
    }

    @Test
    fun `acepta telefonos con digitos espacios guiones y mas`() {
        assertEquals("0000000000", SafetyLinks.dialablePhoneOrNull("0000000000"))
        assertEquals("+00 000-000 0000", SafetyLinks.dialablePhoneOrNull(" +00 000-000 0000 "))
    }

    @Test
    fun `rechaza telefonos con otros caracteres o sin digitos`() {
        listOf("000*000#", "000,000", "000;000", "000000000a", "tel:0000000000", "000(000)", "+ - ", "", null)
            .forEach { assertNull(it, SafetyLinks.dialablePhoneOrNull(it)) }
    }
}
