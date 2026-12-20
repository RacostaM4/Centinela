package com.noctuasilens.centinela.ui.guide

import com.noctuasilens.centinela.core.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ThreatGuideCatalogTest {

    @Test
    fun `catalog contains all 13 required threats with complete offline content`() {
        val threats = ThreatGuideCatalog.threats
        assertEquals(13, threats.size)

        val expectedIds = setOf(
            "phishing",
            "sim_swapping",
            "malware",
            "ransomware",
            "apnd",
            "adware",
            "monitorizacion",
            "ofuscacion",
            "fraude_bancario",
            "mineria",
            "apps_ocultas",
            "apps_inseguras",
            "copias_no_oficiales"
        )
        assertEquals(expectedIds, threats.map { it.id }.toSet())

        threats.forEach { threat ->
            assertTrue("Missing whatIs for ${threat.id}", threat.whatIs.isNotBlank())
            assertTrue("Missing simpleExample for ${threat.id}", threat.simpleExample.isNotBlank())
            assertTrue("Missing whyItMatters for ${threat.id}", threat.whyItMatters.isNotBlank())
            assertEquals("Expected 3 risks for ${threat.id}", 3, threat.risks.size)
            assertEquals("Expected 3 protection steps for ${threat.id}", 3, threat.howToProtect.size)
            assertTrue("Missing narrationScript for ${threat.id}", threat.narrationScript.isNotBlank())
        }
    }

    @Test
    fun `all 13 offline threat mp4 assets exist and have even H264 dimensions`() {
        val rawDir = listOf(File("src/main/res/raw"), File("app/src/main/res/raw"))
            .firstOrNull { it.isDirectory }
            ?: error("Could not locate res/raw directory")

        ThreatGuideCatalog.threats.forEach { threat ->
            val file = File(rawDir, "threat_${threat.id}.mp4")
            assertTrue("Missing offline video ${file.path}", file.isFile)
            assertTrue("Video too small: ${file.name} (${file.length()} B)", file.length() > 50_000L)

            val bytes = file.readBytes()
            val latin1 = String(bytes, Charsets.ISO_8859_1)
            assertTrue("Missing ftyp box in ${file.name}", latin1.contains("ftyp"))
            assertTrue("Missing moov box in ${file.name}", latin1.contains("moov"))
            assertTrue("Missing avcC box in ${file.name}", latin1.contains("avcC"))
            assertTrue("Missing mp4a box in ${file.name}", latin1.contains("mp4a"))

            val avc1Idx = latin1.lastIndexOf("avc1")
            assertTrue("Missing avc1 VisualSampleEntry in ${file.name}", avc1Idx >= 0 && avc1Idx + 32 <= bytes.size)
            val width = ((bytes[avc1Idx + 28].toInt() and 0xFF) shl 8) or (bytes[avc1Idx + 29].toInt() and 0xFF)
            val height = ((bytes[avc1Idx + 30].toInt() and 0xFF) shl 8) or (bytes[avc1Idx + 31].toInt() and 0xFF)

            assertTrue("Width < 320 for ${file.name}: $width", width >= 320)
            assertTrue("Height < 180 for ${file.name}: $height", height >= 180)
            assertEquals("Odd width for ${file.name}: $width", 0, width % 2)
            assertEquals("Odd height for ${file.name}: $height", 0, height % 2)
        }
    }

    @Test
    fun `english threat catalog contains all 13 threats with distinct translations`() {
        val esThreats = ThreatGuideCatalog.threatsFor(AppLanguage.SPANISH)
        val enThreats = ThreatGuideCatalog.threatsFor(AppLanguage.ENGLISH)
        assertEquals(13, enThreats.size)
        assertEquals(esThreats.map { it.id }.toSet(), enThreats.map { it.id }.toSet())

        val esById = esThreats.associateBy { it.id }
        enThreats.forEach { en ->
            val es = esById.getValue(en.id)
            assertEquals("Expected 3 EN risks for ${en.id}", 3, en.risks.size)
            assertEquals("Expected 3 EN protection steps for ${en.id}", 3, en.howToProtect.size)
            assertTrue("EN whatIs matches ES for ${en.id}", en.whatIs.isNotBlank() && en.whatIs != es.whatIs)
            assertTrue("EN whyItMatters matches ES for ${en.id}", en.whyItMatters.isNotBlank() && en.whyItMatters != es.whyItMatters)
            assertTrue("EN subtitle matches ES for ${en.id}", en.subtitle.isNotBlank() && en.subtitle != es.subtitle)
        }
    }
}
