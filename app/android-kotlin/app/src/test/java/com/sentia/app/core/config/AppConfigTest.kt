package com.sentia.app.core.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AppConfigTest {
    @Test
    fun `flavorFrom traduce los flavors de Gradle`() {
        assertEquals(Flavor.DEV, AppConfig.flavorFrom("dev"))
        assertEquals(Flavor.STAGING, AppConfig.flavorFrom("staging"))
        assertEquals(Flavor.PROD, AppConfig.flavorFrom("prod"))
    }

    @Test
    fun `flavorFrom rechaza un flavor desconocido`() {
        assertThrows(IllegalStateException::class.java) { AppConfig.flavorFrom("qa") }
    }
}
