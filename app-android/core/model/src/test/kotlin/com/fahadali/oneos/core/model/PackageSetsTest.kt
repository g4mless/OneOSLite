package com.fahadali.oneos.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

class PackageSetsTest {
    private val xin = PackageSets.X9U_IN_SULTRA

    /** sha256sum of out/overlays_n6g_r3, out/overlays_x9u_r51, out/overlays_x9u_in_r53 (2026-11-03) and out/overlays_pixel_f8u_r2 without the omitted files. */
    private fun shas(set: PackageSet) = Bundles.text("packages/${set.id}.sha256")

    private fun guards(set: PackageSet) = Bundles.text("packages/${set.id}.guards.txt")

    /** The 15 APEX payloads every set carries. */
    private val commonPayloads = listOf(
        "art", "i18n", "runtime", "sdkext", "crashrecovery", "extservices", "permission", "wifi",
        "appsearch", "mediaprovider", "adservices", "rkpd", "healthfitness", "ondevicepersonalization",
        "configinfrastructure",
    ).map { "${it}_payload.img" }

    @Test
    fun setsAsData() {
        assertEquals("out/overlays_x9u_in_r75", xin.sourceDir)
        assertEquals(Images.ID_FIND_X9U_IN, xin.imageId)
        // Nothing OS 5 on One UI 8 (0.5.59, pull request #416): the nothing-a files plus the image's Android 17 modules,
        // connectivity_native and qti-telephony-utils with ims-ext-common's classes; no One UI 8 camera jars.
        val nt16 = PackageSets.NOTHING_A_A16
        assertEquals("out/overlays_nothing_a_a16_r8", nt16.sourceDir)
        assertEquals(Images.ID_NOTHING_ASTEROIDS, nt16.imageId)
        assertTrue(PackageSets.ID_NOTHING_A_A16 in PackageSets.TESTER_ONLY)
        assertTrue(PackageSets.NOTHING_A.files.all { it in nt16.files })
        assertEquals(FileRole.GUEST_FIX, nt16.file(PackageSets.A17_CONNECTIVITY_NATIVE)?.role)
        assertEquals(FileRole.FRAMEWORK_JAR, nt16.file("qti-telephony-utils_patched.jar")?.role)
        assertTrue((PackageSets.A16_EXTRA_PAYLOADS + listOf("npumanager", "webapp", "telephonycore")).all { nt16.file("${it}_payload.img")?.role == FileRole.APEX_PAYLOAD })
        assertEquals(FileRole.GUARD_JAR, nt16.file("framework_patched_oneui8.jar")?.role)
        assertEquals(FileRole.GUARD_JAR, nt16.file("framework_patched_oneui85.jar")?.role)
        assertEquals(nt16.names.size, nt16.names.toSet().size)
        assertEquals(FileRole.GUEST_FIX, nt16.file("NothingSettings_patched.apk")?.role)
        assertEquals(PackageSets.NOTHING_A.files.size + 13 + 3 + 2 + 2 + 2, nt16.files.size)
        assertEquals(PackageSets.NOTHING_A.omitted, nt16.omitted)
        // ColorOS 17 on One UI 8 (0.5.51, testers): the X9U IN files without the One UI 9.5 camera, plus One UI 8's.
        val cos16 = PackageSets.X9U_IN_1105_A16
        assertEquals("out/overlays_x9u_in_1105_a16_r27", cos16.sourceDir)
        assertEquals(Images.ID_FIND_X9U_IN_1105, cos16.imageId)
        assertNull(cos16.file("framework_patched_oneui95.jar"))
        assertEquals(FileRole.GUARD_JAR, cos16.file("framework_patched_oneui8.jar")?.role)
        assertEquals(FileRole.GUEST_FIX, cos16.file(PackageSets.A17_CONNECTIVITY_NATIVE)?.role)
        assertTrue(PackageSets.A16_EXTRA_PAYLOADS.all { cos16.file("${it}_payload.img")?.role == FileRole.APEX_PAYLOAD })
        // Infinity-X (0.4.27): both guard jars, the camera codes (Java and native), the guest vold, the
        // AOSP signal poll, the IMS backoff, the guest app, the guards and 21 payloads, GmsCore's among them.
        // Not its cellbroadcast module (0.4.28): One UI's stays, as tethering does.
        val ifx = PackageSets.INFINITYX
        assertEquals(Images.ID_INFINITYX, ifx.imageId)
        assertEquals("out/overlays_infinityx_r27", ifx.sourceDir)
        // 0.4.55 (r4): telephony-common_patched.jar (the SMS centre) and samcam.tar (the S26 Ultra's camera).
        assertEquals(39, ifx.files.size) // r22: + SystemUI_glyph.apk; r19: + the One UI 9.5 camera variants
        // 0.4.33: the status bar's corner padding, as on the Pixel images.
        assertTrue(ifx.file("OneOSPixelStatusBar.apk")?.role == FileRole.RRO)
        assertEquals(21, ifx.files.count { it.role == FileRole.APEX_PAYLOAD })
        assertEquals(listOf(PackageSets.TETHERING, PackageSets.CELLBROADCAST), ifx.omitted)
        assertTrue(ifx.file(PackageSets.CELLBROADCAST) == null)
        assertEquals(
            listOf("services_patched.jar", "oplus-services_patched.jar", "framework_patched.jar", "vold_patched",
                "service.incremental_patched.so", "libcamera_client_patched.so", "telephony-common_patched.jar", "framework_patched_oneui95.jar", "libcamera_client_patched_oneui95.so"),
            ifx.files.filter { it.role in PackageFile.GUARDED }.map { it.name },
        )
        assertTrue(ifx.file(PackageSets.GMS_PAYLOAD) != null && ifx.hasReturnApp)
        // LineageOS 24 (0.5.06): Infinity-X's shape without OPPO's jar, samcam.tar and the Google payload (its Google
        // apps are One UI's, laid over the guest by guest_google.sh at session time, keyed on this set's id), with the
        // fold and tablet overlays and the apex requirement list. 20 payloads; neither tethering nor cellbroadcast.
        val lineage = PackageSets.LINEAGE
        assertEquals("lineage", lineage.id)
        assertEquals(Images.ID_LINEAGE, lineage.imageId)
        assertEquals("out/overlays_lineage_r25", lineage.sourceDir)
        assertEquals(42, lineage.files.size) // r11: + the One UI 9.5 camera variants; 0.5.14 r6: + samcam_a.tar, samcam_bar.tar; 0.5.07 r3: + libbootanimation_preapex_patched.so; 0.5.06 r2: + OneOSPixelDoze.apk (AOD)
        assertEquals(20, lineage.files.count { it.role == FileRole.APEX_PAYLOAD })
        assertEquals(listOf(PackageSets.TETHERING, PackageSets.CELLBROADCAST), lineage.omitted)
        assertTrue(lineage.file(PackageSets.GMS_PAYLOAD) == null && lineage.file("oplus-services_patched.jar") == null && lineage.file("samcam.tar") == null)
        assertEquals(
            listOf("services_patched.jar", "framework_patched.jar", "vold_patched", "service.incremental_patched.so",
                "libcamera_client_patched.so", "telephony-common_patched.jar", "framework_patched_oneui95.jar", "libcamera_client_patched_oneui95.so"),
            lineage.files.filter { it.role in PackageFile.GUARDED }.map { it.name },
        )
        assertTrue(lineage.hasReturnApp && lineage.file(PackageSets.GUEST_APP)?.role == FileRole.GUEST_APP)
        // One UI 9.5 (0.5.22): the Galaxy S26 Ultra build's guard jars and camera libraries, the guest vold (r10), no SurfaceFlinger,
        // its gmssystem payload (presented, ImageRef.presentsGms), 22 payloads and the software floating features list.
        val oneui = PackageSets.ONEUI95
        assertEquals("oneui95", oneui.id)
        assertEquals(Images.ID_ONEUI95, oneui.imageId)
        assertEquals("out/overlays_oneui95_r14", oneui.sourceDir)
        assertEquals(41, oneui.files.size) // r14: + samsung.shell_payload.img; r12: the guest screen lock (services, OneOSGuest noknox); r11: + framework_patched_oneui95.jar; r9: + samcam_a_oneui.tar; r10: + vold_patched, service.incremental_patched.so
        assertEquals(23, oneui.files.count { it.role == FileRole.APEX_PAYLOAD })
        assertEquals(listOf(PackageSets.TETHERING), oneui.omitted)
        assertEquals(
            listOf("services_patched.jar", "framework_patched.jar", "vold_patched", "service.incremental_patched.so", "telephony-common_patched.jar", "libcamera_client_patched.so", "libcameracompatbilityinfo_patched.so", "framework_patched_oneui95.jar"),
            oneui.files.filter { it.role in PackageFile.GUARDED }.map { it.name },
        )
        assertTrue(oneui.file(PackageSets.GMS_PAYLOAD) != null && oneui.hasReturnApp && Images.ONEUI95.presentsGms)
        assertEquals(FileRole.GUEST_FIX, oneui.file("oneui_floating_add.txt")?.role)
        assertTrue(oneui.file("vold_patched")?.role == FileRole.GUARD_EXECUTABLE && oneui.file("surfaceflinger_patched") == null) // r10: the guest vold as gvld
        // Nothing OS (0.4.33), the smallest set: Nothing ships no vendor framework jar, so services.jar and
        // framework.jar carry every guard. The signal-poll injection RRO goes in /oem, after the image's own
        // TelephonyResCommon_Sys.apk in this guest's overlay order (run 10).
        val nothing = PackageSets.NOTHING_F8U
        assertEquals(Images.ID_NOTHING_METROID, nothing.imageId)
        assertEquals("out/overlays_nothing_r44", nothing.sourceDir)
        assertEquals(50, nothing.files.size) // r41: + the One UI 9.5 camera variants; 0.4.55: samcam_bar.tar, the S26 Ultra's camera for the phones
        // r12: Nothing's SystemUI with its quick settings at the screen's own density on the inner panel;
        // r13: its launcher with the drawer's category boxes per row from the width; r17: the ringtone kits
        // the boot animation on both panels and the ringtone generator's device check; 0.4.35: One UI's camera.
        assertEquals(listOf("SystemUI_patched.apk", "NothingLauncher3_patched.apk", "nothing_customringtone.tar",
                "nothing_product_media.tar", "libbootanimation_preapex_patched.so", "NothingGenerateRingtoneService_patched.apk",
                "samcam.tar", "samcam_bar.tar"),
            nothing.files.filter { it.role == FileRole.GUEST_FIX }.map { it.name })
        assertEquals(18, nothing.files.count { it.role == FileRole.APEX_PAYLOAD })
        assertEquals(listOf(PackageSets.TETHERING), nothing.omitted)
        // r2: the guest vold, so the guest registers "gvld" and the return needs no reboot.
        assertEquals(
            listOf("services_patched.jar", "framework_patched.jar", "vold_patched", "service.incremental_patched.so",
                "libcamera_client_patched.so", "framework_patched_oneui95.jar", "libcamera_client_patched_oneui95.so"),
            nothing.files.filter { it.role in PackageFile.GUARDED }.map { it.name },
        )
        // The first non-ColorOS set to carry the SurfaceFlinger patch (the QTI composer skip).
        assertEquals(listOf("surfaceflinger_patched"), nothing.files.filter { it.role == FileRole.SURFACEFLINGER }.map { it.name })
        // Its Google services are hidden by folder, not staged as a payload ([ImageRef.gmsHideable]).
        assertTrue(nothing.file(PackageSets.GMS_PAYLOAD) == null)
        assertTrue(nothing.hasReturnApp && nothing.file(PackageSets.CELLBROADCAST) != null)
        for (s in PackageSets.ALL) {
            assertEquals(s.names.size, s.names.toSet().size)
            assertTrue(s.omitted.none { it in s.names })
            assertTrue(s.names.none { it == Images.STAGE_NAME })
            assertTrue(s.id, s.names.containsAll(commonPayloads + "guards.txt" + "services_patched.jar"))
            assertEquals(s.id, FileRole.GUARDS, s.file("guards.txt")!!.role)
            // Executable: surfaceflinger_patched and vold_patched only (root's file_mode, deploy-phone.sh's push).
            for (f in s.files) assertEquals("${s.id} ${f.name}", if (f.name in setOf("surfaceflinger_patched", "vold_patched")) "0755" else "0644", f.mode)
            // The guest vold's two binaries: both or none (oneos_switch.sh and guest_prepare.sh refuse one alone).
            assertEquals(s.id, s.file("vold_patched") != null, s.file("service.incremental_patched.so") != null)
            // Back to One UI in the guest exactly when the set stages the in-guest app (guest_prepare.sh installs it).
            assertEquals(s.id, PackageSets.GUEST_APP in s.names, s.hasReturnApp)
        }
        // The ColorOS sets (0.4.8, rebuilt 2026-10-25): both guard jars, the guest vold
        // as gvld (ColorOS 17 CP2A.260605.016) and the in-guest app.
        // 0.4.37: the Find N6 and IN sets with One UI's camera codes too (framework_patched.jar,
        // libcamera_client_patched.so); the CN set's image is not on the server yet.
        // 0.4.39: and the SMS service centre fix in telephony-common_patched.jar (a guard jar, after framework_patched.jar).
        val camera = listOf("framework_patched.jar", "telephony-common_patched.jar", "libcamera_client_patched.so")
        assertEquals(listOf(PackageSets.TETHERING, PackageSets.WALLPAPER_GRID_RRO), xin.omitted)
        assertEquals(16, xin.files.count { it.role == FileRole.APEX_PAYLOAD })
        assertEquals(
            listOf("services_patched.jar", "oplus-services_patched.jar", "vold_patched", "service.incremental_patched.so") + camera,
            xin.files.filter { it.role in PackageFile.GUARDED }.map { it.name },
        )
        assertTrue(xin.hasReturnApp)
    }

    @Test
    fun shaListsNameExactlyTheSetsFiles() {
        for (s in PackageSets.ALL) assertEquals(s.id, emptyList<String>(), s.check(shas(s)))

        val extra = shas(xin) + "${"a".repeat(64)}  OneOSPixelStatusBar.apk\n"
        assertEquals(listOf("x9u-in-sultra: OneOSPixelStatusBar.apk is not in this set"), xin.check(extra))
        val tether = shas(xin) + "${"a".repeat(64)}  tethering_payload.img\n"
        assertEquals(listOf("x9u-in-sultra: tethering_payload.img is left out of this set"), xin.check(tether))
        val dup = shas(xin) + shas(xin).lines().first() + "\n"
        assertEquals(listOf("${shas(xin).lines().first().substringAfter("  ")} listed twice"), xin.check(dup))
    }

    @Test
    fun guardsMatchTheGuardJars() {
        for (s in PackageSets.ALL) assertEquals(s.id, emptyList<String>(), s.checkGuards(guards(s), shas(s)))
        // A guards.txt that lists something else, or misses a jar.
        assertTrue(xin.checkGuards(guards(xin) + "${"b".repeat(64)}  OneOSGuest.apk\n", shas(xin)).single().contains("not a guard jar"))
        assertTrue(xin.checkGuards(guards(xin).lines().filterNot { it.endsWith("oplus-services_patched.jar") }.joinToString("\n"), shas(xin)).single().contains("missing"))
    }

    @Test
    fun shaListParsing() {
        val h = "0123456789abcdef".repeat(4)
        val ok = ShaList.parse("# comment\n$h  a.jar\n${h.uppercase()} *b_payload.img\n\n")
        assertEquals(mapOf("a.jar" to h, "b_payload.img" to h), ok.entries)
        assertTrue(ok.problems.isEmpty())
        assertEquals("$h  a.jar\n$h  b_payload.img\n", ShaList.render(ok.entries))

        for (bad in listOf("$h a.jar b", "$h  ../x", "$h  dir/x", "$h  .hidden", "${h.dropLast(1)}  a.jar", "$h\ta.jar")) {
            assertFalse(bad, ShaList.parse(bad).problems.isEmpty())
            assertTrue(bad, ShaList.parse(bad).entries.isEmpty())
        }
    }

    /** B2's checked-in lists (app-android/packages), when they exist, name exactly these sets. */
    @Test
    fun checkedInPackageListsMatchTheSets() {
        val dir = System.getProperty("oneos.packagesDir")?.let(::File)
        assumeTrue("app-android/packages not there yet", dir != null && dir.isDirectory)
        for (s in PackageSets.ALL) {
            val f = File(dir, "${s.id}.sha256")
            assumeTrue("${f.name} not there yet", f.isFile)
            assertEquals(s.id, emptyList<String>(), s.check(f.readText()))
        }
        // The retired IN set's list is gone with its image (0.5.10; the CN set's in 0.3.7).
        assertEquals(PackageSets.ALL.map { "${it.id}.sha256" }.toSet(), dir!!.list()!!.filter { it.endsWith(".sha256") }.toSet())
    }

    /**
     * The set's own guards.txt (the file the phone stages, listed in <set>.sha256) is the checked-in <set>.guards.txt.
     * 0.5.79 test 4: services_patched.jar was rebuilt and only the checked-in copy got its new hash; the set dir kept
     * the old guards.txt, and every phone on those sets was refused before the switch ("services_patched.jar is
     * missing or not the guarded build in guards.txt", S25+ R3714, S24 Ultra).
     */
    @Test
    fun eachSetStagesItsCheckedInGuards() {
        val dir = System.getProperty("oneos.packagesDir")?.let(::File)
        assumeTrue("app-android/packages not there yet", dir != null && dir.isDirectory)
        for (s in PackageSets.ALL) {
            val list = File(dir, "${s.id}.sha256")
            val g = File(dir, "${s.id}.guards.txt")
            if (!list.isFile || !g.isFile) continue
            val staged = ShaList.parse(list.readText()).entries["guards.txt"] ?: continue
            val own = java.security.MessageDigest.getInstance("SHA-256").digest(g.readBytes()).joinToString("") { "%02x".format(it) }
            assertEquals("${s.id}: guards.txt in ${list.name} is not ${g.name}", own, staged)
        }
    }

    @Test
    fun spaceToStage() {
        // AA17: about 27.1 GB for the S Ultra (0.4.51: the X9U IN image + its files + 11 GiB).
        val need = SpaceRule.toStage(Images.FIND_X9U_IN, xin)
        assertEquals("27.2 GB", Units.bytes(need)) // 0.4.97: + the wallpaper AOD SystemUI
        assertEquals(11L * SpaceRule.GIB, SpaceRule.LAUNCH_BYTES)
        assertEquals(Images.FIND_X9U_IN.rawBytes + SpaceRule.LAUNCH_BYTES, SpaceRule.toStage(Images.FIND_X9U_IN, null))
    }
}
