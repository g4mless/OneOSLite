package com.fahadali.oneos.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class RootScriptImageTableTest {
    @Test
    fun theRootScriptsImageTableMatchesTheCatalogue() {
        val script = java.io.File("../../app/src/full/assets/root/oneos_root.sh")
        if (!script.exists()) return
        val text = script.readText()
        for (i in Images.ALL) {
            val line = Regex("""\s""" + Regex.escape(i.id) + """\) echo "(\d+) ([0-9a-f]{64})" ;;""").find(text)
            assertNotNull("oneos_root.sh image_raw has no " + i.id, line)
            assertEquals(i.id, i.rawBytes.toString(), line!!.groupValues[1])
            assertEquals(i.id, i.rawSha256, line.groupValues[2])
        }
    }
}
