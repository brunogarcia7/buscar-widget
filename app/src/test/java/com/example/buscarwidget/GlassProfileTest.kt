package com.example.buscarwidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Contrato dos perfis Pure Glass do widget principal. */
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
        assertTrue(GlassProfile.GLASS_LIGHT.showsText)
        assertTrue(GlassProfile.GLASS_DARK.showsText)
    }

    @Test
    fun `icon only profile hides text`() {
        assertFalse(GlassProfile.ICON_ONLY.showsText)
    }

    @Test
    fun `all pure glass profiles are available in order`() {
        assertEquals(
            listOf(
                GlassProfile.PURE_WHITE,
                GlassProfile.FROSTED_GLASS,
                GlassProfile.SILVER_PREMIUM,
                GlassProfile.GLASS_LIGHT,
                GlassProfile.GLASS_DARK,
                GlassProfile.ICON_ONLY
            ),
            GlassProfile.ordered()
        )
    }
}
