package com.sentia.app.shared.layout

import androidx.compose.ui.unit.dp
import com.sentia.app.app.theme.Spacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Clases de tamaño en los tamaños de prueba de docs/04 §Responsive. */
class WindowSizeTest {

    @Test
    fun `teléfono vertical es Compact con una columna`() {
        val window = WindowSize.fromDp(360.dp, 640.dp)
        assertEquals(SizeClass.COMPACT, window.width)
        assertEquals(1, window.cardColumns)
        assertEquals(Spacing.margin, window.margin)
        assertFalse(window.showsTwoPanes)
    }

    @Test
    fun `teléfono horizontal es poco alto aunque su ancho sea Expanded`() {
        val window = WindowSize.fromDp(915.dp, 412.dp)
        assertEquals(SizeClass.COMPACT, window.height)
        assertTrue(window.isShort)
        // Por su lado largo cabe lista + detalle; con isShort la pantalla recorta espacios verticales.
        assertEquals(SizeClass.EXPANDED, window.width)
        assertTrue(window.showsTwoPanes)
    }

    @Test
    fun `plegable abierto y tablet vertical son Medium`() {
        listOf(WindowSize.fromDp(673.dp, 841.dp), WindowSize.fromDp(600.dp, 1024.dp), WindowSize.fromDp(800.dp, 1280.dp))
            .forEach {
                assertEquals(SizeClass.MEDIUM, it.width)
                assertEquals(2, it.cardColumns)
                assertEquals(Spacing.marginTablet, it.margin)
            }
    }

    @Test
    fun `tablet horizontal es Expanded con lista y detalle`() {
        val window = WindowSize.fromDp(1280.dp, 800.dp)
        assertEquals(SizeClass.EXPANDED, window.width)
        assertEquals(3, window.cardColumns)
        assertTrue(window.showsTwoPanes)
        assertEquals(Spacing.marginDesktop, window.margin)
    }

    @Test
    fun `los límites son inclusivos hacia la clase mayor`() {
        assertEquals(SizeClass.COMPACT, WindowSize.fromDp(599.dp, 800.dp).width)
        assertEquals(SizeClass.MEDIUM, WindowSize.fromDp(600.dp, 800.dp).width)
        assertEquals(SizeClass.EXPANDED, WindowSize.fromDp(840.dp, 800.dp).width)
        assertEquals(SizeClass.MEDIUM, WindowSize.fromDp(400.dp, 480.dp).height)
    }
}
