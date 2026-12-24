package com.fahadali.oneos.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImagesTest {
    // OneOSLite: the Find N6 and Pixel Fold images are gone; in these tests the two systems the Z Fold (F8U) takes first play their roles.
    private val n6 = Images.INFINITYX
    private val pixel = Images.NOTHING_METROID
    private val asteroids = Images.NOTHING_ASTEROIDS

    /** "the A image (a.gz) or the B image (b.gz)": the text a refusal names what a phone takes with. */
    private fun takesText(p: PhoneProfile) = p.images().joinToString(" or ") { "the " + it.shortName + " image (" + it.gzName + ")" }
    private val xin = Images.FIND_X9U_IN_1105

    /** A sample of an image an earlier build took (none is retired in 0.4.11). */
    private val old = RetiredImage(
        id = "coloros16-findx8u",
        shortName = "Find X8 Ultra",
        gzName = "OneOS_ColorOS16_FindX8Ultra.img.gz",
        gzBytes = 4_000_000_001L,
        rawBytes = 9_000_000_000L,
    )

    @Test
    fun builtInTable() {


        // The Pixel images and Infinity-X (0.4.27) have Google services and their sessions present them; the
        // Find X9 Ultra IN build, Nothing OS (0.4.33) and the Find N6 global build (0.4.38) have them in the
        // image and a launch may hide them
        // (Nothing's are product/priv-app GmsCore, Phonesky, GooglePartnerSetup, GoogleRestore, ConfigUpdater
        // and system_ext/priv-app GoogleServicesFramework: six folders guest_prepare.sh's patterns cover).
        assertEquals(
            listOf(xin, Images.INFINITYX, Images.NOTHING_METROID, Images.NOTHING_ASTEROIDS, Images.LINEAGE24, Images.ONEUI95, Images.ANDROID18_GSI, Images.HELLOUI17),
            Images.ALL.filter { it.googleServices },
        )
        assertEquals(listOf(Images.ONEUI95), Images.ALL.filter { it.presentsGms && it.family == SystemFamily.ONEUI })
        assertEquals(listOf(xin, Images.NOTHING_METROID, Images.LINEAGE24, Images.ANDROID18_GSI), Images.ALL.filter { it.gmsHideable })
        // 0.5.06: LineageOS 24 has none of its own: its Google apps are One UI's, laid over the guest at session time
        // (guest_google.sh, set "lineage"), as for the ColorOS images, so a launch may hide them (root's IMAGES_GMS)
        // and none is presented from a payload.
        assertTrue(Images.LINEAGE24.googleServices)
        assertFalse(Images.LINEAGE24.presentsGms)
        assertTrue(Images.LINEAGE24.gmsHideable)
        // switcher/assets/boot_status.sh names the boot splash "LineageOS 24" from image ids that start with "lineage".
        assertTrue(Images.ID_LINEAGE.startsWith("lineage"))
        assertEquals(SystemFamily.LINEAGE, Images.LINEAGE24.family)
        assertEquals("LineageOS 24", Images.LINEAGE24.name)
        assertEquals("OnePlus 15", Images.LINEAGE24.shortName)
        // 0.5.22: One UI 9.5 (Galaxy S26 Ultra build): its own family, Google services from its gmssystem payload, on the shared folder
        // and the mirror; boot_status.sh names the splash from ids that start with "oneui".
        val oneui = Images.ONEUI95
        assertEquals("oneui95-s948b", oneui.id)
        assertTrue(Images.ID_ONEUI95.startsWith("oneui"))
        assertEquals("One UI 9.5, Galaxy S26 Ultra build", oneui.label)
        assertEquals("Galaxy S26 Ultra", oneui.shortName)
        assertEquals("One UI 9.5", oneui.name)
        assertEquals("One UI 9.5 (Android 17)", oneui.displayName)
        assertEquals(37, oneui.sdk)
        assertEquals("OneOS_OneUI9.5b2_S26Ultra_Lite.img.gz", oneui.gzName)
        assertEquals(2_351_772_865L, oneui.gzBytes)
        assertEquals("2291b282ed569f843a2bce514aea139a0aab19680528bf71b7b01c4ee6474a23", oneui.gzSha256)
        assertEquals(4_567_040_000L, oneui.rawBytes)
        assertEquals("7b383704039b324529ae972cf917225d8a7c88d37eaac96425c52b1308e646b4", oneui.rawSha256)
        assertEquals(Images.LITE_FOLDER_URL, oneui.downloadUrl)
        assertEquals(Images.LITE_URL + "OneOS_OneUI9.5b2_S26Ultra_Lite.img.gz?download=true", oneui.mirrorUrl)
        assertEquals(null, oneui.testedOn)
        assertTrue(oneui.googleServices)
        assertTrue(oneui.presentsGms)
        assertFalse(oneui.gmsHideable)
        assertEquals(SystemFamily.ONEUI, oneui.family)
        assertEquals(
            listOf(xin, Images.INFINITYX, Images.NOTHING_METROID, Images.NOTHING_ASTEROIDS, Images.LINEAGE24, Images.ONEUI95, Images.ANDROID18_GSI, Images.HELLOUI17, Images.RESTLESSOS17),
            Images.ALL,
        )
        // RestlessOS 17 (OneOSLite, experimental, untested): the unofficial GrapheneOS-fork GSI, no Google
        // services borrowed or presented, Pixel family, on the Lite download like LineageOS.
        val restless = Images.RESTLESSOS17
        assertEquals("restlessos17", restless.id)
        assertTrue(Images.ID_RESTLESSOS17.startsWith("restless"))
        assertEquals("RestlessOS 17, GrapheneOS-based GSI", restless.label)
        assertEquals("RestlessOS 17", restless.name)
        assertEquals("RestlessOS 17 (Android 17)", restless.displayName)
        assertEquals(37, restless.sdk)
        assertEquals("CP2A.260605.016", restless.buildId)
        assertEquals("OneOS_RestlessOS17_Lite.img.gz", restless.gzName)
        assertEquals(1_358_574_649L, restless.gzBytes)
        assertEquals("b92db853474d82a8b7ce615b3a1d7f7ee58659131444704a5c0dbf4b426e80ef", restless.gzSha256)
        assertEquals(3_523_215_360L, restless.rawBytes)
        assertEquals("87314646b83dea1965528dd14e41b981105ae6de33a9f55d485b6ec8d9b05c02", restless.rawSha256)
        assertEquals(Images.LITE_FOLDER_URL, restless.downloadUrl)
        assertEquals(Images.LITE_URL + "OneOS_RestlessOS17_Lite.img.gz?download=true", restless.directUrl)
        assertEquals(null, restless.testedOn)
        assertFalse(restless.googleServices)
        assertFalse(restless.presentsGms)
        assertFalse(restless.gmsHideable)
        assertEquals(SystemFamily.PIXEL, restless.family)
        assertEquals(restless, Images.byGzSize(1_358_574_649L))
        assertEquals(restless, Images.byRawSize(3_523_215_360L))
        // Nothing OS 5.0 (docs/nothing.md): built here from the Metroid (A024) firmware with MysticGSI,
        // its own system family, untested on a phone. Its loader uses SVE/SVE2, as the Pixel 11 builds do.
        val nothing = Images.NOTHING_METROID
        assertEquals("nothingos5-metroid", nothing.id)
        assertEquals("OneOS_NothingOS5_Metroid.img.gz", nothing.gzName)
        assertEquals(3_276_156_748L, nothing.gzBytes)
        assertEquals("3026923ea476e998fd1ae828f441937106ffbe8fbaf613a316bce444998997bd", nothing.gzSha256)
        assertEquals(6_067_867_648L, nothing.rawBytes)
        assertEquals("484f0e3a3dd2929f37b3201a57ceaf56aeca98b049a6a1f58558a2139f8a0b7b", nothing.rawSha256)
        assertEquals("AQ3A.250924.001", nothing.buildId)
        assertEquals(Images.SHARED_FOLDER_URL, nothing.downloadUrl)
        assertEquals("Galaxy Z Fold8 Ultra", nothing.testedOn) // 0.5.15: the owner's runs
        assertEquals(emptyList<String>(), nothing.cpuRequired) // 0.4.36: no SVE needed after all
        assertEquals(emptyList<String>(), nothing.cpuUsedByApps)
        assertEquals(SystemFamily.NOTHING, nothing.family)
        assertEquals("Nothing OS 5.0 (Android 17)", nothing.displayName)
        assertEquals(6_067_867_648L - (1L shl 32), nothing.gzIsize)
        // 0.4.11: the Find X9 Ultra IN build is back (0.3.3-0.3.6, dropped in 0.3.7); 0.5.10: the November build is the only one.
        assertEquals("coloros17-findx9u-in-1105", xin.id)
        assertEquals("OneOS_ColorOS17_FindX9Ultra_IN_1105_Lite.img.gz", xin.gzName)
        assertEquals(3_485_257_036L, xin.gzBytes)
        assertEquals("54f3a43a10b0a170571b3a233f54c45cfd4fa1e15e2e0fbdbed3634e89d8a0dc", xin.gzSha256)
        assertEquals(6_881_280_000L, xin.rawBytes)
        assertEquals("262473b65b7d07bf3bbb2c2d3527e9293dc51d00fd15c6efe8f7e941f051e5b8", xin.rawSha256)
        assertEquals(null, xin.testedOn)
        assertEquals(xin, Images.byGzSize(3_485_257_036L))
        assertEquals(xin, Images.byRawSize(6_881_280_000L))
        // OneOSLite: the full 14.78 GB build (OneOS_ColorOS17_FindX9Ultra_IN_1105.img.gz) is not accepted.
        assertNull(Images.byGzSize(7_102_560_387L))
        assertNull(Images.byRawSize(14_782_214_144L))
        assertEquals("Find X9 Ultra IN (Nov, Lite)", Images.shortName(xin.id))
        // 0.5.10: the first Find X9 Ultra IN build is retired: still known by name, no longer a table image,
        // and its stage's data may be kept for the November build (and for nothing else, never back).
        assertNull(Images.byId(Images.ID_FIND_X9U_IN))
        assertNull(Images.byGzSize(7_071_596_999L))
        assertNull(Images.byRawSize(14_669_168_640L))
        assertEquals("Find X9 Ultra IN", Images.shortName(Images.ID_FIND_X9U_IN))
        assertEquals(mapOf(Images.ID_FIND_X9U_IN to Images.ID_FIND_X9U_IN_1105), Images.DATA_UPGRADES)
        // 0.4.51: the debloated Find X9 Ultra build is retired; a retired image's name stays known (old stages,
        // the last session), and its file is named, not called "not a OneOS image".
        assertEquals(listOf("coloros17-findx9u", "coloros17-findx9u-in"), Images.RETIRED.map { it.id })
        assertEquals(ImageIdentifier.R_RETIRED, ImageIdentifier.identify(ImageFileCheck("OneOS_ColorOS17_FindX9Ultra_S26U.img.gz", 5_290_346_735L), Profiles.S_ULTRA_8850).finding.reason)
        assertEquals("Find X8 Ultra", Images.shortName(old.id, retired = listOf(old)))
        assertEquals("not-an-image", Images.shortName("not-an-image"))
        // Guest data stays with its own system (0.3.7): ColorOS, Infinity-X, Nothing OS, LineageOS, One UI, and Android 18 (Pixel family for its data).
        assertEquals(
            listOf(SystemFamily.COLOROS, SystemFamily.INFINITYX, SystemFamily.NOTHING, SystemFamily.NOTHING, SystemFamily.LINEAGE, SystemFamily.ONEUI, SystemFamily.PIXEL, SystemFamily.MOTOROLA, SystemFamily.PIXEL),
            Images.ALL.map { it.family },
        )
        for (i in Images.ALL) assertEquals(i.id, i.id.startsWith("coloros17-"), i.family == SystemFamily.COLOROS)

        for (i in Images.ALL) {
            assertEquals(i.id, 37, i.sdk)
            for (h in listOf(i.gzSha256, i.rawSha256)) assertTrue(h.matches(Regex("[0-9a-f]{64}")))
        }
        // Sizes tell the images apart (the picker identifies by size first).
        val sizes = Images.ALL.flatMap { listOf(it.gzBytes, it.rawBytes) }
        assertEquals(sizes.size, sizes.toSet().size)
        assertEquals(xin, Images.byGzSize(xin.gzBytes))
        assertNull(Images.byGzSize(5_290_346_734L))
        assertTrue(xin.rawMatches(xin.rawBytes, xin.rawSha256.uppercase()))
        assertTrue(!xin.rawMatches(xin.rawBytes - 1, xin.rawSha256))
    }

    private fun id(check: ImageFileCheck, profile: PhoneProfile? = Profiles.S_ULTRA_8850) = ImageIdentifier.identify(check, profile)

    @Test
    fun verifiedOnlyWithTheRightSizeAndHash() {
        val ok = id(ImageFileCheck(xin.gzName, xin.gzBytes, xin.gzSha256, xin.gzBytes))
        assertEquals(ImageState.VERIFIED, ok.state)
        assertEquals(Level.OK, ok.finding.level)
        assertEquals(xin, ok.image)

        val n6OnFold = ImageIdentifier.identify(ImageFileCheck(null, n6.gzBytes, n6.gzSha256, n6.gzBytes), Profiles.F8U)
        assertEquals(ImageState.VERIFIED, n6OnFold.state)
    }

    @Test
    fun sizeOnlyIsNotEnough() {
        val r = id(ImageFileCheck(xin.gzName, xin.gzBytes))
        assertEquals(ImageState.NOT_CHECKED, r.state)
        assertEquals(Level.BLOCK, r.finding.level)
        assertEquals("Check the file first", r.finding.title)
    }

    @Test
    fun wrongHashOrTruncatedIsDamaged() {
        val badHash = id(ImageFileCheck("x.img.gz", xin.gzBytes, "0".repeat(64), xin.gzBytes))
        assertEquals(ImageState.DAMAGED, badHash.state)
        assertEquals(Level.BLOCK, badHash.finding.level)
        assertTrue(badHash.finding.detail.contains("Download it again"))

        // The provider said the right size, but the stream ended early.
        val short = id(ImageFileCheck("x.img.gz", xin.gzBytes, xin.gzSha256, xin.gzBytes - 1))
        assertEquals(Level.BLOCK, short.finding.level)

        // Hash right, provider size different: refused.
        val mixed = id(ImageFileCheck("x.img.gz", xin.gzBytes + 1, xin.gzSha256, xin.gzBytes))
        assertEquals(ImageState.DAMAGED, mixed.state)
    }

    @Test
    fun wrongImageForThePhone() {
        val asteroidsOnS26 = id(ImageFileCheck(asteroids.gzName, asteroids.gzBytes, asteroids.gzSha256, asteroids.gzBytes))
        assertEquals(ImageState.WRONG_FOR_PHONE, asteroidsOnS26.state)
        assertEquals(Level.BLOCK, asteroidsOnS26.finding.level)
        // The BLOCK names every image the phone takes.
        assertEquals("This is the " + asteroids.shortName + " image; Galaxy S26 Ultra takes " + takesText(Profiles.S_ULTRA_8850) + ".", asteroidsOnS26.finding.detail)
        // The Nothing OS A-series build is the A phones only: refused on an S Ultra and the Galaxy S25, by size alone already.
        for (p in listOf(Profiles.S_ULTRA_8850, Profiles.S_ULTRA_8750, Profiles.S_8750)) {
            for (check in listOf(ImageFileCheck(null, asteroids.gzBytes, asteroids.gzSha256, asteroids.gzBytes), ImageFileCheck(null, asteroids.gzBytes))) {
                val onBar = ImageIdentifier.identify(check, p)
                assertEquals(p.id, ImageState.WRONG_FOR_PHONE, onBar.state)
                assertEquals(asteroids, onBar.image)
                assertTrue(onBar.finding.detail, onBar.finding.detail.startsWith("This is the " + asteroids.shortName + " image; " + p.label + " takes the " + xin.shortName + " image"))
            }
        }
        // The Galaxy Z Fold7 takes no ColorOS image (the Find X9 Ultra IN build is for the bar phones), nor the A series' Nothing OS.
        val xinOnFold7 = ImageIdentifier.identify(ImageFileCheck(null, xin.gzBytes, xin.gzSha256, xin.gzBytes), Profiles.FOLD7)
        assertEquals(ImageState.WRONG_FOR_PHONE, xinOnFold7.state)
        assertEquals("This is the " + xin.shortName + " image; Galaxy Z Fold7 takes " + takesText(Profiles.FOLD7) + ".", xinOnFold7.finding.detail)
        // The owner does not want the X9U image on his Fold; by size alone already.
        for (check in listOf(ImageFileCheck(null, xin.gzBytes, xin.gzSha256, xin.gzBytes), ImageFileCheck(null, xin.gzBytes))) {
            val x9uOnFold = ImageIdentifier.identify(check, Profiles.F8U)
            assertEquals(ImageState.WRONG_FOR_PHONE, x9uOnFold.state)
            assertEquals(Level.BLOCK, x9uOnFold.finding.level)
            assertEquals(xin, x9uOnFold.image)
            assertEquals("This is the " + xin.shortName + " image; Z Fold (F8U) takes " + takesText(Profiles.F8U) + ".", x9uOnFold.finding.detail)
        }
        // The unpacked image of one the phone does not take: what it takes, not that image's .gz.
        val rawOnS25 = ImageIdentifier.identify(ImageFileCheck("asteroids.img", asteroids.rawBytes), Profiles.S_ULTRA_8750)
        assertEquals(ImageState.UNCOMPRESSED, rawOnS25.state)
        assertTrue(rawOnS25.finding.detail.contains("Galaxy S25 Ultra takes"))
    }

    /** Each profile takes its own images (0.3.3; 0.3.7: the Pixel image on the Fold only) and the check says which one the file is. */
    @Test
    fun identifiesWhichImageThePhoneTakes() {
        fun verified(i: ImageRef, p: PhoneProfile) = ImageIdentifier.identify(ImageFileCheck(i.gzName, i.gzBytes, i.gzSha256, i.gzBytes), p)
        // 0.4.27: Infinity-X, on every phone; 0.4.31: HyperOS after it, on every phone too.
        val ifx = Images.INFINITYX
        // 0.5.06: LineageOS 24 (the OnePlus 15 build) right after Infinity-X on every phone that offers it.
        val lineage = Images.LINEAGE24
        // 0.4.33: Nothing OS on the Z Fold (F8U); 0.4.35 on every SVE + SME phone.
        val nothing = Images.NOTHING_METROID
        val takes = mapOf(
            Profiles.F8U to listOf(ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            Profiles.S_ULTRA_8850 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            // 0.4.22: the Pixel 9 Pro XL image on the phones without SVE.
            Profiles.S_ULTRA_8750 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            Profiles.S_8750 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            Profiles.FOLD7 to listOf(ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            Profiles.S_PLUS_8750 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            Profiles.FOLD8 to listOf(ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            Profiles.S_8850 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            Profiles.S_ULTRA_8650 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95), // 0.4.82
            Profiles.S_8550 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95), // 0.4.82; 0.4.91 OxygenOS 16; 0.5.19 Nothing OS
            Profiles.S_9945 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95), // 0.4.83
            Profiles.S_PLUS_9945 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95), // 0.4.83
            Profiles.S_FE_9945 to listOf(xin, ifx, lineage, Images.HELLOUI17, Images.ONEUI95),
            Profiles.S_PLUS_8850 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            Profiles.S_PLUS_9965 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            Profiles.S_9965 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            Profiles.FLIP7 to listOf(xin, ifx, lineage, Images.HELLOUI17, Images.ONEUI95),
            Profiles.A57 to listOf(xin, ifx, lineage, Images.NOTHING_ASTEROIDS, Images.HELLOUI17, Images.ONEUI95),
            Profiles.FLIP5 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95), // 0.5.54 Nothing, OxygenOS, PixelOS; 0.5.46 OriginOS; 0.5.57 Evolution X
            Profiles.FLIP8 to listOf(xin, ifx, lineage, nothing, Images.HELLOUI17, Images.ONEUI95),
            Profiles.A36 to listOf(xin, ifx, lineage, Images.NOTHING_ASTEROIDS, Images.ANDROID18_GSI, Images.HELLOUI17, Images.ONEUI95), // 0.4.57: no Pixel 9 Pro XL on ARMv8.2; 0.5.15: Nothing OS (A series); 0.5.35: PixelOS
        )
        for ((p, good) in takes) {
            assertEquals(p.id, good, p.images())
            for (i in Images.ALL) {
                val r = verified(i, p)
                if (i in good) {
                    assertEquals("${p.id} ${i.id}", ImageState.VERIFIED, r.state)
                    assertEquals(i, r.image)
                    assertEquals("${i.shortName} image verified", r.finding.title)
                    assertTrue(r.finding.detail.startsWith(i.label))
                } else {
                    assertEquals("${p.id} ${i.id}", ImageState.WRONG_FOR_PHONE, r.state)
                    assertEquals(Level.BLOCK, r.finding.level)
                }
            }
        }
        // By size first: the Nothing OS file before Check file.
        val sized = ImageIdentifier.identify(ImageFileCheck(pixel.gzName, pixel.gzBytes), Profiles.F8U)
        assertEquals(ImageState.NOT_CHECKED, sized.state)
        assertEquals(pixel, sized.image)
        assertTrue(sized.finding.detail.contains(pixel.shortName + " image"))
        // The Nothing OS size with Infinity-X's hash: damaged, not Infinity-X.
        val mixed = ImageIdentifier.identify(ImageFileCheck(null, pixel.gzBytes, n6.gzSha256, pixel.gzBytes), Profiles.F8U)
        assertEquals(ImageState.DAMAGED, mixed.state)
        assertEquals(pixel, mixed.image)
        // Nothing picked: what the phone takes.
        assertEquals("Z Fold (F8U) takes " + takesText(Profiles.F8U), ImageIdentifier.accepts(Profiles.F8U))
        assertEquals("Galaxy S26 Ultra takes " + takesText(Profiles.S_ULTRA_8850), ImageIdentifier.accepts(Profiles.S_ULTRA_8850))
    }

    /** Two images of one size (not the case today): the SHA-256 decides, and a match the phone does not take is refused. */
    @Test
    fun theHashDecidesBetweenImagesOfOneSize() {
        val twin = pixel.copy(id = "pixel-twin", shortName = "Twin", gzSha256 = "1".repeat(64))
        val images = Images.ALL + twin
        val p = Profiles.F8U
        assertEquals(ImageState.VERIFIED, ImageIdentifier.identify(ImageFileCheck(null, pixel.gzBytes, pixel.gzSha256, pixel.gzBytes), p, images).state)
        val other = ImageIdentifier.identify(ImageFileCheck(null, twin.gzBytes, twin.gzSha256, twin.gzBytes), p, images)
        assertEquals(ImageState.WRONG_FOR_PHONE, other.state)
        assertEquals(twin, other.image)
        val accepts = p.copy(choices = p.choices + ImageChoice(twin.id, PackageSets.ID_NOTHING_F8U, false))
        assertEquals(twin, ImageIdentifier.identify(ImageFileCheck(null, twin.gzBytes, twin.gzSha256, twin.gzBytes), accepts, images).image)
    }

    /** "Use the image already on this phone": the stage's system.raw, by size and (root's record) SHA-256. */
    @Test
    fun imageAlreadyOnThePhone() {
        fun staged(bytes: Long?, sha: String? = null, p: PhoneProfile = Profiles.F8U) = ImageIdentifier.identifyStaged(StagedRaw(bytes, sha), p)

        // The size is enough to prepare: root hashes it in keep-raw.
        val sized = staged(pixel.rawBytes)
        assertEquals(ImageState.NOT_CHECKED, sized.state)
        assertEquals(Level.OK, sized.finding.level)
        assertEquals(pixel, sized.image)
        assertEquals(pixel.shortName + " image already on this phone", sized.finding.title)
        assertEquals(ImageState.VERIFIED, staged(pixel.rawBytes, pixel.rawSha256).state)
        assertEquals(ImageState.VERIFIED, staged(n6.rawBytes, n6.rawSha256).state)
        assertEquals(n6, staged(n6.rawBytes, n6.rawSha256.uppercase()).image)
        // Root staged another image of that size.
        val other = staged(n6.rawBytes, "2".repeat(64))
        assertEquals(ImageState.DAMAGED, other.state)
        assertEquals(Level.BLOCK, other.finding.level)
        // An image this phone does not take: BLOCK naming what it takes.
        val cnOnFold = staged(xin.rawBytes)
        assertEquals(ImageState.WRONG_FOR_PHONE, cnOnFold.state)
        assertEquals(Level.BLOCK, cnOnFold.finding.level)
        assertTrue(cnOnFold.finding.detail.contains(xin.shortName + " image; Z Fold (F8U) takes " + takesText(Profiles.F8U)))
        val asteroidsOnS26 = staged(asteroids.rawBytes, asteroids.rawSha256, Profiles.S_ULTRA_8850)
        assertEquals(ImageState.WRONG_FOR_PHONE, asteroidsOnS26.state)
        assertTrue(asteroidsOnS26.finding.detail, asteroidsOnS26.finding.detail.contains("Galaxy S26 Ultra takes " + takesText(Profiles.S_ULTRA_8850)))
        val android18OnS26 = staged(Images.ANDROID18_GSI.rawBytes, Images.ANDROID18_GSI.rawSha256, Profiles.S_ULTRA_8850)
        assertEquals(ImageState.WRONG_FOR_PHONE, android18OnS26.state)
        assertEquals(Images.ANDROID18_GSI, android18OnS26.image)
        // Nothing there, or not a OneOS image.
        assertEquals(Level.BLOCK, staged(null).finding.level)
        assertEquals(ImageState.UNKNOWN, staged(123L).state)
        assertEquals(Level.BLOCK, staged(123L).finding.level)
    }

    @Test
    fun unpackedUnknownAndSizeless() {
        val raw = id(ImageFileCheck("oneos-coloros-xin.img", xin.rawBytes))
        assertEquals(ImageState.UNCOMPRESSED, raw.state)
        assertEquals(Level.BLOCK, raw.finding.level)

        val other = id(ImageFileCheck("holiday.mp4", 123_456_789))
        assertEquals(ImageState.UNKNOWN, other.state)
        assertEquals(Level.BLOCK, other.finding.level)
        assertTrue(other.finding.detail.contains(xin.gzName))

        // A remembered .gz of a retired image: named, and not called "not a OneOS image".
        val oldGz = ImageIdentifier.identify(ImageFileCheck(old.gzName, old.gzBytes), Profiles.S_ULTRA_8850, retiredImages = listOf(old))
        assertEquals(ImageState.UNKNOWN, oldGz.state)
        assertEquals(ImageIdentifier.R_RETIRED, oldGz.finding.reason)
        assertEquals("Image no longer supported", oldGz.finding.title)
        assertTrue(oldGz.finding.detail, oldGz.finding.detail.contains("Find X8 Ultra") && oldGz.finding.detail.contains(xin.gzName))
        val oldRaw = ImageIdentifier.identifyStaged(StagedRaw(old.rawBytes), Profiles.S_ULTRA_8850, retiredImages = listOf(old))
        assertEquals(ImageIdentifier.R_RAW_NOT_OURS, oldRaw.finding.reason)
        assertTrue(oldRaw.finding.detail, oldRaw.finding.detail.contains("Find X8 Ultra"))

        val sizeless = id(ImageFileCheck(null, null))
        assertEquals(ImageState.UNKNOWN, sizeless.state)
        assertEquals(Level.BLOCK, sizeless.finding.level)

        // Without a profile the right-phone check is skipped (the profile gate refuses that phone).
        assertEquals(ImageState.VERIFIED, id(ImageFileCheck(null, n6.gzBytes, n6.gzSha256, n6.gzBytes), profile = null).state)
    }

    /** The redesign's display fields: every image has a name and a card line; a phone never offers two that read the same. */
    @Test
    fun displayNames() {
        for (i in Images.ALL) {
            assertTrue(i.id, i.name.isNotBlank())
            assertTrue(i.id, i.blurb.isNotBlank())
            assertTrue(i.id, i.displayName.startsWith(i.name))
            assertTrue(i.id, i.displayName.endsWith("(Android ${AndroidRelease.name(i.sdk)})"))
            i.downloadUrl?.let { assertTrue(i.id, it.startsWith("https://")) }
        }
        for (p in Profiles.BUILT_IN) {
            val shown = p.images().map { it.name to it.variant }
            assertEquals(p.id, shown.size, shown.toSet().size)
            val names = p.images().map { Images.systemName(it, p) }
            assertEquals(p.id, names.size, names.toSet().size)
            assertEquals(p.id, p.choices.isNotEmpty(), p.recommended != null)
        }
        assertEquals("ColorOS 17 · global build, November update, Lite (Android 17)", xin.displayName)
        assertEquals("Nothing OS 5.0", pixel.nameWithVariant)
        assertEquals("Nothing OS 5.0 (Android 17)", pixel.displayName)
        assertEquals("Nothing OS 5.0", Images.systemName(pixel, Profiles.F8U))
        // {system}: the name, with the variant only when the phone takes another of that name
        // (the Fold takes ColorOS 17 and Pixel 11 Fold; from 0.4.11 the bar phones take two ColorOS 17 builds).
        assertEquals("Infinity-X 4.1", Images.systemName(n6))
        assertEquals("Infinity-X 4.1", Images.systemName(n6, Profiles.F8U))
        // 0.5.10: the bar phones take one ColorOS 17 build again (the November update), so no variant shows.
        assertEquals("ColorOS 17", Images.systemName(xin, Profiles.S_ULTRA_8850))
        assertEquals("Find X9 Ultra", Images.shortName("coloros17-findx9u"))
        assertEquals("the other system", Images.systemName(null))
        // The Fold's recommended system is the one that has run on it.
        assertEquals(Images.ID_INFINITYX, Profiles.F8U.recommended!!.imageId)
        assertEquals(Images.ID_FIND_X9U_IN_1105, Profiles.S_ULTRA_8850.recommended!!.imageId)
    }

    @Test
    fun everyBlockHasAReason() {
        val checks = listOf(
            ImageFileCheck(null, null),
            ImageFileCheck("x", 12345),
            ImageFileCheck("x", n6.rawBytes),
            ImageFileCheck("x", xin.gzBytes),
            ImageFileCheck("x", n6.gzBytes),
            ImageFileCheck("x", n6.gzBytes, "0".repeat(64), n6.gzBytes),
            ImageFileCheck("x", old.gzBytes),
        )
        for (c in checks) {
            val f = ImageIdentifier.identify(c, Profiles.F8U, retiredImages = listOf(old)).finding
            if (f.level == Level.BLOCK) assertTrue("$c", f.reason != null)
        }
        for (raw in listOf(StagedRaw(null), StagedRaw(1), StagedRaw(xin.rawBytes), StagedRaw(n6.rawBytes, "0".repeat(64)))) {
            val f = ImageIdentifier.identifyStaged(raw, Profiles.F8U).finding
            if (f.level == Level.BLOCK) assertTrue("$raw", f.reason != null)
        }
    }

    @Test
    fun theLineageImageIsTheTrimmedLiteBuild() {
        val lineage = Images.LINEAGE24
        assertEquals("lineage24-infiniti", lineage.id)
        assertEquals("OneOS_LineageOS24_OnePlus15_Lite.img.gz", lineage.gzName)
        assertEquals(687_129_999L, lineage.gzBytes)
        assertEquals("db2a3057d0d485e46ab79f23a661cd5342ba659d7546113c34c2a9f50478f9ad", lineage.gzSha256)
        assertEquals(1_454_899_200L, lineage.rawBytes)
        assertEquals("6ca247e03ae68012b1c66b83a5a57aaacb3b946e3229b30cdc792c96f25fa2a4", lineage.rawSha256)
        assertEquals(Images.LITE_URL + "OneOS_LineageOS24_OnePlus15_Lite.img.gz?download=true", lineage.directUrl)
        assertEquals(lineage, Images.byGzSize(687_129_999L))
        assertEquals(lineage, Images.byRawSize(1_454_899_200L))
        // OneOSLite: the untrimmed 2.33 GB build is not accepted.
        assertNull(Images.byGzSize(1_076_352_597L))
        assertNull(Images.byRawSize(2_327_068_672L))
    }
}
