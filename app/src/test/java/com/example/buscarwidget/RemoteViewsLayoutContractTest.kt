package com.example.buscarwidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Protege o contrato mais importante dos App Widgets: todos os elementos dos
 * layouts precisam pertencer ao conjunto aceito por RemoteViews.
 *
 * Este teste teria impedido a regressão da tentativa Pure White, que introduziu
 * `<View>` e fez o Motorola Launcher exibir "Não é possível carregar o widget".
 */
class RemoteViewsLayoutContractTest {

    private val widgetLayouts = listOf(
        "widget_buscar.xml",
        "widget_buscar_thin.xml",
        "widget_dock.xml",
        "widget_aura_compact.xml",
        "widget_aura_medium.xml",
        "widget_aura_large.xml",
        "widget_aura_icon.xml"
    )

    private val allowedTags = setOf(
        "AdapterViewFlipper",
        "AnalogClock",
        "Button",
        "Chronometer",
        "FrameLayout",
        "GridLayout",
        "GridView",
        "ImageButton",
        "ImageView",
        "LinearLayout",
        "ListView",
        "ProgressBar",
        "RelativeLayout",
        "StackView",
        "TextClock",
        "TextView",
        "ViewFlipper"
    )

    @Test
    fun `all widget layouts only use RemoteViews supported classes`() {
        widgetLayouts.forEach { name ->
            val file = File("src/main/res/layout/$name")
            assertTrue("Layout ausente: ${file.path}", file.isFile)

            val document = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(file)
            val all = document.getElementsByTagName("*")
            val invalid = buildList {
                for (index in 0 until all.length) {
                    val raw = all.item(index).nodeName
                    val simple = raw.substringAfterLast('.')
                    if (simple !in allowedTags) add(raw)
                }
            }

            assertTrue(
                "$name contém classes não permitidas em RemoteViews: $invalid",
                invalid.isEmpty()
            )
        }
    }

    @Test
    fun `widget layouts never declare a plain View element`() {
        widgetLayouts.forEach { name ->
            val document = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(File("src/main/res/layout/$name"))
            // Verifica o nome exato do elemento no DOM (ignora comentários/texto).
            val plainViews = document.getElementsByTagName("View").length
            assertEquals("$name declara um elemento <View> incompatível com RemoteViews", 0, plainViews)
        }
    }
}
