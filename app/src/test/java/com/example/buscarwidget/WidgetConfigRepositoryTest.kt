package com.example.buscarwidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetConfigRepositoryTest {

    @Test
    fun `different widget ids keep independent configuration`() {
        val backend = MemoryPreferenceBackend()
        val repository = WidgetConfigRepository(
            backend = backend,
            legacy = WidgetInstanceConfig(
                targetPackage = SearchConfig.DEFAULT_PACKAGE,
                style = WidgetStyle.SOLID_LIGHT
            )
        )

        repository.save(
            101,
            WidgetInstanceConfig("com.brave.browser", WidgetStyle.GLASS_DARK)
        )
        repository.save(
            202,
            WidgetInstanceConfig("rk.android.app.pixelsearch", WidgetStyle.FROSTED)
        )

        assertEquals("com.brave.browser", repository.get(101).targetPackage)
        assertEquals(WidgetStyle.GLASS_DARK, repository.get(101).style)
        assertEquals("rk.android.app.pixelsearch", repository.get(202).targetPackage)
        assertEquals(WidgetStyle.FROSTED, repository.get(202).style)
    }

    @Test
    fun `missing instance inherits legacy global configuration`() {
        val repository = WidgetConfigRepository(
            backend = MemoryPreferenceBackend(),
            legacy = WidgetInstanceConfig(
                targetPackage = "com.google.android.googlequicksearchbox",
                style = WidgetStyle.GLASS_LIGHT
            )
        )

        assertEquals(
            WidgetInstanceConfig(
                "com.google.android.googlequicksearchbox",
                WidgetStyle.GLASS_LIGHT
            ),
            repository.get(303)
        )
    }

    @Test
    fun `invalid stored style falls back to legacy style`() {
        val backend = MemoryPreferenceBackend().apply {
            put("widget.404.target", "com.brave.browser")
            put("widget.404.style", "DOES_NOT_EXIST")
        }
        val repository = WidgetConfigRepository(
            backend = backend,
            legacy = WidgetInstanceConfig(
                targetPackage = SearchConfig.DEFAULT_PACKAGE,
                style = WidgetStyle.SOLID_LIGHT
            )
        )

        assertEquals(WidgetStyle.SOLID_LIGHT, repository.get(404).style)
        assertEquals("com.brave.browser", repository.get(404).targetPackage)
    }

    @Test
    fun `profile persists per instance and defaults when absent`() {
        val backend = MemoryPreferenceBackend()
        val repository = WidgetConfigRepository(
            backend = backend,
            legacy = WidgetInstanceConfig(SearchConfig.DEFAULT_PACKAGE, WidgetStyle.SOLID_LIGHT)
        )

        // Sem perfil salvo: usa o padrão.
        assertEquals(GlassProfile.PURE_WHITE, repository.get(900).profile)

        repository.save(
            901,
            WidgetInstanceConfig("com.brave.browser", WidgetStyle.SOLID_LIGHT, GlassProfile.PURE_WHITE)
        )
        assertEquals(GlassProfile.PURE_WHITE, repository.get(901).profile)
    }

    @Test
    fun `removing one instance leaves another untouched`() {
        val backend = MemoryPreferenceBackend()
        val repository = WidgetConfigRepository(
            backend = backend,
            legacy = WidgetInstanceConfig(SearchConfig.DEFAULT_PACKAGE, WidgetStyle.SOLID_LIGHT)
        )
        repository.save(1, WidgetInstanceConfig("one", WidgetStyle.GLASS_LIGHT))
        repository.save(2, WidgetInstanceConfig("two", WidgetStyle.GLASS_DARK))

        repository.remove(1)

        assertNull(backend.get("widget.1.target"))
        assertNull(backend.get("widget.1.style"))
        assertEquals("two", repository.get(2).targetPackage)
        assertEquals(WidgetStyle.GLASS_DARK, repository.get(2).style)
    }

    private class MemoryPreferenceBackend : PreferenceBackend {
        private val values = mutableMapOf<String, String>()

        override fun get(key: String): String? = values[key]

        override fun put(key: String, value: String) {
            values[key] = value
        }

        override fun remove(keys: Set<String>) {
            values.keys.removeAll(keys)
        }
    }
}
