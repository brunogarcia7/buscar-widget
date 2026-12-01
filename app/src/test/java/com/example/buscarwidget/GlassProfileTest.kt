package com.example.buscarwidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Contrato dos quatro perfis Pure Glass do widget principal. */
class GlassProfileTest {

    @Test
    fun `pure white is the default profile`() {
        assertEquals(GlassProfile.PURE_WHITE, GlassProfile.default())
    }

    @Test
    fun `unknown stored name falls back to default`() {
        assertEquals(GlassProfile.PURE_WHITE, GlassProfile.fromStoredName("DOES_NOT_EXIST"))
        assertEquals(GlassProfile.PURE_WHITE, GlassProfile.fromStoredName(null))
    }

    @Test
    fun `stored name round trips`() {
        GlassProfile.entries.forEach { profile ->
            assertEquals(profile, GlassProfile.fromStoredName(profile.name))
        }
    }

    @Test
    fun `bar profiles show text`() {
        assertTrue(GlassProfile.PURE_WHITE.showsText)
        assertTrue(GlassProfile.FROSTED_GLASS.showsText)
        assertTrue(GlassProfile.SILVER_PREMIUM.showsText)
    }

    @Test
    fun `icon only profile hides text`() {
        assertFalse(GlassProfile.ICON_ONLY.showsText)
    }

    @Test
    fun `all four pure glass profiles are available`() {
        assertEquals(
            listOf(
                GlassProfile.PURE_WHITE,
                GlassProfile.FROSTED_GLASS,
                GlassProfile.SILVER_PREMIUM,
                GlassProfile.ICON_ONLY
            ),
            GlassProfile.ordered()
        )
    }
}
