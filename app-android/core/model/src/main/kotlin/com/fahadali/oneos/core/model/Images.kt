package com.fahadali.oneos.core.model

import java.util.Locale

/**
 * The system an image is a build of. Guest data stays with its own system:
 * a stage's ColorOS data is never kept for the Pixel image, nor Pixel data
 * for a ColorOS image (StageStatus.beginModes, root's `begin keep`, 0.3.7).
 * Infinity-X (0.4.27) is its own: its data has OPPO's and LineageOS's
 * packages too, and its updater, com.infinity.updater, tells it apart.
 */
/** PIXELOS (0.5.35): the PixelOS custom ROM, its own system (card, artwork, guest data), never Google's Pixel builds. */
enum class SystemFamily { COLOROS, PIXEL, INFINITYX, HYPEROS, NOTHING, OXYGENOS, ORIGINOS, LINEAGE, ONEUI, PIXELOS, MOTOROLA }

/**
 * One OneOS OS image as friends download it (a gzip of the ext4 system
 * image) and as root stages it (`$STAGE/system.raw`). Both hashes are pinned:
 * the app checks the .gz, root checks the unpacked bytes (AA4, XP2).
 */
data class ImageRef(
    val id: String,
    /** "ColorOS 17, Find X9 Ultra build": the technical label (All checks, the findings). */
    val label: String,
    /** "Find X9 Ultra": tells the builds of one system apart in technical messages. */
    val shortName: String,
    /**
     * The system's name as the user sees it, `{system}` in every plain text:
     * "ColorOS 17", "Pixel 11 Fold". Brand names live only here, in the
     * credits and in the legal line.
     */
    val name: String,
    /** Tells two images of the same [name] apart on the cards: "Find N6 global build", "Find X9 Ultra build"; null = none needed. */
    val variant: String?,
    /** One line for its card: "Google's Pixel software." */
    val blurb: String,
    /** The shared link "Download" opens in the browser (no in-app download yet); null = none. */
    val downloadUrl: String?,
    /** Guest SDK; must equal the host's (a guest shares One UI's system services). */
    val sdk: Int,
    val buildId: String,
    /** File name of the upload. */
    val gzName: String,
    val gzBytes: Long,
    val gzSha256: String,
    /** Unpacked size and SHA-256, as staged in `$STAGE/system.raw`. */
    val rawBytes: Long,
    val rawSha256: String,
    /** Where a session has run with it; null = untested. */
    val testedOn: String?,
    /** CPU features the image may not start without (missing = WARN). */
    val cpuRequired: List<String>,
    /** CPU features only some OPPO app and media libraries use (missing = WARN that those features may crash). */
    val cpuUsedByApps: List<String>,
    /**
     * Play services and the Play Store are in the image (the Pixel image; the
     * ColorOS CN builds have none). The image's card says so; a launch may hide
     * them only when [gmsHideable].
     */
    val googleServices: Boolean,
    /**
     * Sessions present the image's own GmsCore: its file sets stage
     * `gmssystem_payload.img`, which guest_prepare.sh mounts and presents
     * (docs/pixel-guest.md, "Google services"). Then Google services cannot be
     * hidden for a launch: oneos_switch.sh refuses `ONEOS_GUEST_HIDE_GMS=1`
     * next to that payload while `ONEOS_GUEST_GMS` is on, and session.env
     * cannot turn that off. [PackageSetsTest] keeps this equal to the sets.
     */
    val presentsGms: Boolean = false,
    /** OneOSLite: a direct download link for an image the upstream mirror does not have (the Lite image on Hugging Face); null = the mirror's. */
    val directUrl: String? = null,
    /** Whose system it is: its guest data is kept only for an image of the same family. */
    val family: SystemFamily,
) {
    /**
     * The image's own download on the SourceForge mirror (0.4.59, project oneos-mirror, folder
     * images/): one file, resumable, from a mirror near the user. [downloadUrl] (the Drive
     * folder) stays the fallback.
     */
    val mirrorUrl: String get() = directUrl ?: "${Images.MIRROR_FILES_URL}$gzName/download"

    /**
     * A launch may hide Google services (`ONEOS_GUEST_HIDE_GMS=1`, [SessionEnv],
     * root's `IMAGES_GMS`): the image has them and its sessions do not present them.
     */
    val gmsHideable: Boolean get() = googleServices && !presentsGms

    /** "Pixel 11 Fold (Android 17)", "ColorOS 17 · Find N6 global build (Android 17)": unique on a phone ([ImagesTest]). */
    val displayName: String
        get() = "$nameWithVariant (Android ${AndroidRelease.name(sdk)})"

    /** "ColorOS 17 · Find N6 global build", or just [name] when there is no [variant]. */
    val nameWithVariant: String get() = listOfNotNull(name, variant).joinToString(" · ")

    /** The gzip ISIZE trailer: the unpacked size mod 2^32 (RFC 1952), an early check before the hash. */
    val gzIsize: Long get() = rawBytes and 0xffff_ffffL

    fun gzMatches(bytes: Long, sha256: String): Boolean =
        bytes == gzBytes && sha256.lowercase(Locale.ROOT) == gzSha256

    fun rawMatches(bytes: Long, sha256: String): Boolean =
        bytes == rawBytes && sha256.lowercase(Locale.ROOT) == rawSha256
}

/**
 * The built-in image table. Sizes and hashes verified on the server on
 * 2026-10-22 (the Pixel 11 Fold image on 2026-10-24): the gunzip of each
 * upload is byte-identical to the server image. 0.3.7 dropped the Find X9
 * Ultra IN build (`coloros17-findx9u-in`); 0.4.11 takes it again.
 */
object Images {
    /**
     * The owner's shared folder the images are downloaded from (owner, 2026-10-24: no in-app download yet).
     * 0.4.41: the owner's Google Drive ("safer and easier for users"); 0.4.42: every image is there
     * (scripts/gofile-to-drive.py checked each against its pinned size and SHA-256).
     */
    const val SHARED_FOLDER_URL = "https://drive.google.com/drive/folders/1KuyNegquzVGxX3WfqyjQW5NErAYNEsUv"
    /** OneOSLite: where the Lite ColorOS image is hosted (Hugging Face dataset, resumable direct download). */
    const val LITE_FOLDER_URL = "https://huggingface.co/datasets/ggg4mless/OneOSLite-images/tree/main/images"
    const val LITE_URL = "https://huggingface.co/datasets/ggg4mless/OneOSLite-images/resolve/main/images/"
    /** The SourceForge mirror's image folder (0.4.59); [ImageRef.mirrorUrl] adds `<gzName>/download`. */
    const val MIRROR_FILES_URL = "https://sourceforge.net/projects/oneos-mirror/files/images/"

    /** The gofile folder every image up to 0.4.40 was uploaded to; a manual mirror now, not linked from the app. */
    const val GOFILE_FOLDER_URL = "https://github.com/fahadalijaved/OneOS#where-the-images-come-from"

    /** What fixed texts say when no image is known: they never name a system. */
    const val OTHER_SYSTEM = "the other system"

    const val ID_FIND_X9U_IN = "coloros17-findx9u-in"
    const val ID_FIND_X9U_IN_1105 = "coloros17-findx9u-in-1105"
    const val ID_INFINITYX = "infinityx41-findx9u"
    const val ID_NOTHING_METROID = "nothingos5-metroid"
    const val ID_NOTHING_ASTEROIDS = "nothingos5-asteroids"
    /** Starts with "lineage": switcher/assets/boot_status.sh names the boot splash from it. */
    const val ID_LINEAGE = "lineage24-infiniti"
    /** Starts with "oneui": switcher/assets/boot_status.sh names the boot splash from it. */
    const val ID_ONEUI95 = "oneui95-s948b"
    const val ID_ANDROID18_GSI = "android18-gsi"
    const val ID_PIXEL18_PANTHER = "pixel18-panther"
    const val ID_HELLOUI17 = "helloui17-wukong"
    /** Starts with "restless": switcher/assets/boot_status.sh names the boot splash from it. */
    const val ID_RESTLESSOS17 = "restlessos17"

    /** Where root stages the unpacked image. */
    const val STAGE_NAME = "system.raw"

    /** The ext4 superblock magic 0xEF53, little endian at byte 1080 of the unpacked image. */
    const val EXT4_MAGIC_OFFSET = 1080L
    const val EXT4_MAGIC = 0xEF53

    /**
     * The global (India) build of the same phone, back in 0.4.11 (0.3.3-0.3.6
     * took it; 0.3.7 dropped it when its server build was deleted for space):
     * Google's mainline modules, Play services and the Play Store in
     * my_product (owner: "IN build is just better"; friends run it). The
     * upload of 2026-10-25 is the 0.3.3 file, byte for byte. 0.4.38: rebuilt
     * from the same OTA (CPH2841IN) without MysticGSI's debloat, like the
     * Find N6 build (UMS, Aod, Metis kept: the Dynamic Island, Live Alerts).
     */
    val FIND_X9U_IN = ImageRef(
        id = ID_FIND_X9U_IN,
        label = "ColorOS 17, Find X9 Ultra IN build",
        shortName = "Find X9 Ultra IN",
        name = "ColorOS 17",
        variant = "global build",
        blurb = "OPPO's global system from the Find X9 Ultra, with Google Play, Live Alerts and the Dynamic Island.",
        downloadUrl = SHARED_FOLDER_URL,
        sdk = 37,
        buildId = "CP2A.260605.016",
        gzName = "OneOS_ColorOS17_FindX9Ultra_IN_Full.img.gz",
        gzBytes = 7_071_596_999L,
        gzSha256 = "c2eadd7e4ca2a136a91aa28f806fd99498b829d45929ff3d6fb6865d66f89bab",
        rawBytes = 14_669_168_640L,
        rawSha256 = "92c7cd8485dd6ef80d1f5c734ea13a8744510c15b77a18471eb11078df84ddb6",
        testedOn = null,
        cpuRequired = emptyList(),
        cpuUsedByApps = listOf("sve2", "sme"),
        googleServices = true,
        family = SystemFamily.COLOROS,
    )

    /**
     * 0.5.02: the newer Find X9 Ultra IN OTA (CPH2841IN, OPPO's bug fixes, security patch 2026-11-01),
     * offered next to [FIND_X9U_IN] on the same phones, untested (the owner's Fold cannot take the
     * IN build). Since 0.5.10 the only Find X9 Ultra IN build; a stage of the first one keeps its ColorOS
     * data when its phone moves to it ([DATA_UPGRADES]). Built
     * without debloat (`--type=coloros --no-debloat`), then slimmed by hand for OneOSLite: 51 app folders removed
     * (docs/lite-image.md), ext4 shrunk and recompressed; its set has its own surfaceflinger and vold pins. Since the
     * 141-app build (raw 60f0cdf8…) also without the Google app (GoogleVelvet_CTS), Global Search, Shelf
     * (AssistantScreen) and my_product/etc/aisubsystem.
     */
    val FIND_X9U_IN_1105 = ImageRef(
        id = ID_FIND_X9U_IN_1105,
        label = "ColorOS 17, Find X9 Ultra IN build (November update, Lite)",
        shortName = "Find X9 Ultra IN (Nov, Lite)",
        name = "ColorOS 17",
        variant = "global build, November update, Lite",
        blurb = "OPPO's newer global build from the Find X9 Ultra, with OPPO's latest fixes, trimmed of 144 bundled apps (Google app, Global Search and Shelf among them) and its AI models to save storage. Untested: try it and send a report.",
        downloadUrl = LITE_FOLDER_URL,
        directUrl = LITE_URL + "OneOS_ColorOS17_FindX9Ultra_IN_1105_Lite.img.gz?download=true",
        sdk = 37,
        buildId = "CP2A.260605.016",
        gzName = "OneOS_ColorOS17_FindX9Ultra_IN_1105_Lite.img.gz",
        gzBytes = 3_485_257_036L,
        gzSha256 = "54f3a43a10b0a170571b3a233f54c45cfd4fa1e15e2e0fbdbed3634e89d8a0dc",
        rawBytes = 6_881_280_000L,
        rawSha256 = "262473b65b7d07bf3bbb2c2d3527e9293dc51d00fd15c6efe8f7e941f051e5b8",
        testedOn = null,
        cpuRequired = emptyList(),
        cpuUsedByApps = listOf("sve2", "sme"),
        googleServices = true,
        family = SystemFamily.COLOROS,
    )

    /**
     * Project Infinity-X 4.1 for the Find X9 Ultra (lighthouse,
     * `infinity_lighthouse-user`, CP2A.260605.016), from 0.4.27 on every phone:
     * a custom Android 17 built from source on LineageOS, with Google's apps
     * (Play services in a product gmssystem APEX, as Pixel 17 keeps it, so its
     * set stages the payload and sessions present it) and OPPO's framework jars of
     * ColorOS 16 (oplus-fwk.jar, oplus-services.jar) for its camera port. The
     * unofficial 2026-10-18 GAPPS build, made with MysticGSI (which takes it
     * for ColorOS) and not changed. Its own vold and service.incremental.so
     * (make-overlays.sh pins them for the guest vold as gvld); its duress-PIN
     * wipe and OPPO's extended wipe never run in the guest
     * (guest_no_wipe_secrets.py). Disassembly (llvm-objdump, 2026-10-29) finds
     * no SVE or SME in libutils, libbinder, libhwui, libgui,
     * libandroid_runtime, libc++, surfaceflinger, servicemanager,
     * app_process64 or init; only the loader's compiler-rt routines (cntd,
     * rdsvl), behind the CPU feature bit. OPPO's camera and gallery libraries
     * were not scanned. Untested.
     */
    val INFINITYX = ImageRef(
        id = ID_INFINITYX,
        label = "Infinity-X 4.1, Find X9 Ultra build",
        shortName = "Infinity-X",
        name = "Infinity-X 4.1",
        variant = null,
        blurb = "A custom Android 17 system made for the Find X9 Ultra, with Google Play and Google's apps.",
        downloadUrl = SHARED_FOLDER_URL,
        sdk = 37,
        buildId = "CP2A.260605.016",
        gzName = "OneOS_InfinityX_FindX9Ultra.img.gz",
        gzBytes = 3_321_412_981L,
        gzSha256 = "608bb8602dcc0c85fc80127a2f9713a695508438b8c2d31eef3df25d23109bb5",
        rawBytes = 6_677_426_176L,
        rawSha256 = "899ce57a069959b6463263074f35e5aadadeb7bb46f0c0a756d2ba64168545e2",
        testedOn = "Galaxy Z Fold8 Ultra", // 0.5.15: the owner's own runs
        cpuRequired = emptyList(),
        cpuUsedByApps = listOf("sve2", "sme"),
        googleServices = true,
        presentsGms = true,
        family = SystemFamily.INFINITYX,
    )

    /**
     * Nothing OS 5.0 (0.4.33), from the Nothing Archive dump of the A024
     * "Metroid" (nothing_archive, Metroid_C5.0-260924-2115). Android 17 on a
     * Qualcomm qssi_64 system image, like the ColorOS and Infinity-X builds.
     *
     * It keeps Google services (GmsCore and the Play Store are ordinary
     * priv-apps in its product partition, not the APEX the Pixel images
     * present), so a launch may hide them. No CPU requirement (0.4.36): the
     * linker's and libc's SVE/SME instructions are the SME support routines,
     * run only when the CPU reports SME (the Pixel 9 Pro XL, which runs on the
     * S25 Ultra, has the same two), and of its ~1000 native files only
     * libraries that choose their code at run time (libjxl, BoringSSL) hold
     * SVE; the core libraries have none, unlike the Pixel 11 images'.
     */
    val NOTHING_METROID = ImageRef(
        id = ID_NOTHING_METROID,
        label = "Nothing OS 5.0, Metroid build",
        shortName = "Nothing OS",
        name = "Nothing OS 5.0",
        variant = null,
        blurb = "Nothing's system from the A024 (Metroid). With Google apps.",
        downloadUrl = SHARED_FOLDER_URL,
        sdk = 37,
        buildId = "AQ3A.250924.001",
        gzName = "OneOS_NothingOS5_Metroid.img.gz",
        gzBytes = 3_276_156_748L,
        gzSha256 = "3026923ea476e998fd1ae828f441937106ffbe8fbaf613a316bce444998997bd",
        rawBytes = 6_067_867_648L,
        rawSha256 = "484f0e3a3dd2929f37b3201a57ceaf56aeca98b049a6a1f58558a2139f8a0b7b",
        testedOn = "Galaxy Z Fold8 Ultra", // 0.5.15: the owner's own runs
        cpuRequired = emptyList(),
        cpuUsedByApps = emptyList(),
        googleServices = true,
        family = SystemFamily.NOTHING,
    )

    /**
     * Nothing OS 5.0 for the Galaxy A series (0.5.15, untested), from the Nothing Archive dump of the
     * Phone (3a) "Asteroids" (Asteroids_C5.0-261106-1007, CQ2A.260522.002-CP2A.260605.016, security
     * patch 2026-11-01): Nothing's mid-range build for mid-range Galaxies, the same Nothing banner. Its
     * core binaries hold no instruction past ARMv8.2 (the bionic linker's and libc's SVE/SME/MTE/MOPS
     * routines run only when the CPU reports them) and its boot image is compiled for plain ARMv8
     * (features a53 + crc), so it runs on the A-series chips (Cortex-A78/A55), unlike the Pixel images.
     */
    val NOTHING_ASTEROIDS = ImageRef(
        id = ID_NOTHING_ASTEROIDS,
        label = "Nothing OS 5.0, A series build",
        shortName = "Nothing OS",
        name = "Nothing OS 5.0",
        variant = "A series",
        blurb = "Nothing's system from the Phone (3a), for the Galaxy A series. With Google apps.",
        downloadUrl = SHARED_FOLDER_URL,
        sdk = 37,
        buildId = "CQ2A.260522.002-CP2A.260605.016",
        gzName = "OneOS_NothingOS5_ASeries.img.gz",
        gzBytes = 3_065_595_491L,
        gzSha256 = "c64cddcff3c56c21a26c6fdb7350fddaa32b1a9c8b4edebdb713b20f52dce9fe",
        rawBytes = 5_972_463_616L,
        rawSha256 = "d21ded7b8b36b9cd8896e8159e7c274ae160f08de0f270eb17c14c63e66f6de6",
        testedOn = null,
        cpuRequired = emptyList(),
        cpuUsedByApps = emptyList(),
        googleServices = true,
        // GmsCore in its product gmssystem APEX, Pixel's layout (the Metroid build's is a priv-app).
        presentsGms = true,
        family = SystemFamily.NOTHING,
    )

    /**
     * LineageOS 24 (0.5.06, experimental): LineageOS's Android 17 (SDK 37) nightly of 2026-11-11 for the OnePlus 15
     * (infiniti; security patch 2026-11-01), built from source and prepared with MysticGSI. The image has no Google
     * apps: a session with Google services takes One UI's Play services, Play Store and Services Framework as
     * overlays on the guest's product partition (guest_google.sh, set id "lineage"). Its data has LineageOS's
     * packages (org.lineageos.), which other families' data has too. Untested. googleServices is true, as for the
     * ColorOS images whose Google apps also come from One UI: a launch may hide them (root IMAGES_GMS; guest_google.sh
     * then adds nothing). presentsGms stays false: no gmssystem payload in the set.
     */
    val LINEAGE24 = ImageRef(
        id = ID_LINEAGE,
        label = "LineageOS 24, OnePlus 15 build",
        shortName = "OnePlus 15",
        name = "LineageOS 24",
        variant = null,
        blurb = "LineageOS 24 (Android 17) from the OnePlus 15, trimmed of unused apps (Recorder, Calendar, AudioFX), debug tools, 32-bit WebView and extra keyboard dictionaries to save storage, with Wallpaper & style kept. Experimental. Google apps come from One UI.",
        downloadUrl = LITE_FOLDER_URL,
        directUrl = LITE_URL + "OneOS_LineageOS24_OnePlus15_Lite.img.gz?download=true",
        sdk = 37,
        buildId = "CP2A.260605.016",
        gzName = "OneOS_LineageOS24_OnePlus15_Lite.img.gz",
        gzBytes = 687_129_999L,
        gzSha256 = "db2a3057d0d485e46ab79f23a661cd5342ba659d7546113c34c2a9f50478f9ad",
        rawBytes = 1_454_899_200L,
        rawSha256 = "6ca247e03ae68012b1c66b83a5a57aaacb3b946e3229b30cdc792c96f25fa2a4",
        testedOn = "Galaxy Z Fold8 Ultra", // 0.5.15: the owner's own runs
        cpuRequired = emptyList(),
        cpuUsedByApps = emptyList(),
        googleServices = true,
        presentsGms = false,
        family = SystemFamily.LINEAGE,
    )

    /**
     * One UI 9.5 (0.5.22, untested): Samsung's own Android 17 (SDK 37) system from the Galaxy S26 Ultra
     * (S948BXXU6ZZKN, ro.build.version.oneui 90500), for the phones on One UI 9. Its own family: Samsung's
     * data is not another system's. Google services from the image's own gmssystem payload, presented as on
     * the Pixel images. The session scripts already know a One UI image (guest_prepare.sh: the modules One UI 9.0
     * lacks, the phone's camera modes and software features, the Samsung apps that cannot work in a guest).
     * cpuRequired is empty until a session shows what the build's libraries need.
     */
    val ONEUI95 = ImageRef(
        id = ID_ONEUI95,
        label = "One UI 9.5, Galaxy S26 Ultra build",
        shortName = "Galaxy S26 Ultra",
        name = "One UI 9.5",
        variant = null,
        blurb = "Samsung's One UI 9.5 (Android 17) from the Galaxy S26 Ultra, for phones on One UI 9, stripped to save storage: most Samsung and Google apps, Galaxy AI, camera AI libraries and stock wallpapers removed (Gallery kept, no browser). Experimental.",
        downloadUrl = LITE_FOLDER_URL,
        directUrl = LITE_URL + "OneOS_OneUI9.5b2_S26Ultra_Lite.img.gz?download=true",
        sdk = 37,
        // 0.5.57 (oneui95-beta2 branch): One UI 9.5 beta 2 (S948BXXU6ZZKU, 2026-12-05 patch); beta 1 was S948BXXU6ZZKN.
        // Lite: the beta 2 image (raw b3056a46…) with 244 app folders, 33 camera/gallery AI libraries (arcsoft,
        // dualcam, spenocr, videoeditor and their public.libraries lists), AI models in /system/etc, /system/hidden
        // and Noto Serif CJK (fonts XMLs edited) removed: 14.28 GB raw → 4.57 GB, 7.92 GB gz → 2.35 GB.
        buildId = "S948BXXU6ZZKU",
        gzName = "OneOS_OneUI9.5b2_S26Ultra_Lite.img.gz",
        gzBytes = 2_351_772_865L,
        gzSha256 = "2291b282ed569f843a2bce514aea139a0aab19680528bf71b7b01c4ee6474a23",
        rawBytes = 4_567_040_000L,
        rawSha256 = "7b383704039b324529ae972cf917225d8a7c88d37eaac96425c52b1308e646b4",
        testedOn = null,
        cpuRequired = emptyList(),
        cpuUsedByApps = emptyList(),
        googleServices = true,
        presentsGms = true,
        family = SystemFamily.ONEUI,
    )

    /**
     * 0.5.10: a stage whose guest data an image (key) made may keep it when its phone is set up with the
     * newer build of the same system (value), as an over-the-air update would: the first Find X9 Ultra IN
     * build is retired for the 1105 build (owner), and nothing else moves. Never the other way.
     */
    val DATA_UPGRADES: Map<String, String> = mapOf(ID_FIND_X9U_IN to ID_FIND_X9U_IN_1105)

    /**
     * Android 18 Developer Preview (testing on the Galaxy A36, owner 12-05: "Android18 is up. Wanna try it on A36"):
     * Google's own GSI with Google's apps, gsi_gms_arm64-exp-DP21.261120.006 from developer.android.com (SDK 37.2,
     * security patch 2026-11-05), prepared with MysticGSI (--type=custom, no debloat). Its linker64 carries MOPS, SME and
     * SVE paths behind runtime CPU checks, as PixelOS's did. In the Pixel family for its data (Google's launcher), with
     * a card of its own (its default wallpaper behind "18 Android").
     */
    val ANDROID18_GSI = ImageRef(
        id = ID_ANDROID18_GSI,
        label = "Android 18 Developer Preview, Google GSI",
        shortName = "Android 18",
        name = "Android 18",
        variant = null,
        blurb = "Android 18 Developer Preview: Google's own build with Google's apps. A preview: expect rough edges.",
        downloadUrl = SHARED_FOLDER_URL,
        sdk = 37,
        buildId = "DP21.261120.006",
        gzName = "OneOS_Android18_GSI_DP21.img.gz",
        gzBytes = 2_132_809_999L,
        gzSha256 = "9bb2391ff46e16ac10b4579782966c66d339a1584c3e282ac8d104defcacf532",
        rawBytes = 4_274_835_456L,
        rawSha256 = "276649ea4a7af0c2dc8bf540dc5c59eb130592601ae244eda170a5b4fdcbfa22",
        testedOn = null,
        cpuRequired = emptyList(),
        cpuUsedByApps = emptyList(),
        googleServices = true,
        // Google's apps are in its product partition: no gmssystem module staged, nothing to present.
        presentsGms = false,
        family = SystemFamily.PIXEL,
    )


    /**
     * Motorola Hello UI 17 (owner's A36 test, 12-19: "I wanna try HelloUI 17", "Its Motorolas new UI"): the motorola
     * signature 27 (wukong) build A172CW.36-35-1 (RETAIL, 2026-11-07), Android 17 with Google's apps and the new Hello UI
     * (12-20: the edge 70 fusion build booted but "doesnt have the new HelloUi UI that Moto Signature 27 has"). Its system,
     * system_ext and product made one image with MysticGSI (--no-debloat). Motorola's own family for its data
     * (com.motorola. packages), with Moto's boot visual as the card.
     */
    val HELLOUI17 = ImageRef(
        id = ID_HELLOUI17,
        label = "Hello UI 17, motorola signature 27 build",
        shortName = "Hello UI",
        name = "Hello UI 17",
        variant = null,
        blurb = "Motorola's Hello UI (Android 17) with Moto's own apps and gestures.",
        downloadUrl = SHARED_FOLDER_URL,
        sdk = 37,
        buildId = "A172CW.36-35-1",
        gzName = "OneOS_HelloUI17_Signature27.img.gz",
        gzBytes = 10_111_011_035L,
        gzSha256 = "69090d54bba7a020ba37599e1a56b3b120ff31b049bf4c19ba8b4ac89c86e8ba",
        rawBytes = 17_787_023_360L,
        rawSha256 = "678135b00a9e708f9e688b1358214d486cad0466dfa094c236669a496e785416",
        testedOn = null,
        cpuRequired = emptyList(),
        cpuUsedByApps = emptyList(),
        googleServices = true,
        presentsGms = true,
        family = SystemFamily.MOTOROLA,
    )

    /**
     * RestlessOS 17 (OneOSLite, experimental, untested): the RestlessOS
     * 17.0.0-202611021750 arm64 GSI, an unofficial GrapheneOS-fork build
     * (Android 17, SDK 37, CP2A.260605.016, security patch 2026-10-05),
     * converted ext4 and grown only (resize2fs), no debloat. It has no
     * Google services and none are borrowed or presented
     * (googleServices/presentsGms false, not in root's IMAGES_GMS), no VNDK
     * APEX of its own (the host's v31 stays) and its own TrichromeWebView,
     * so the WebView borrow is a no-op. Pixel family for its data, like
     * the Android 18 GSI; its own os_restlessos artwork since 0.5.85. Offered on the Helio G99
     * (MT6789) phones only (Galaxy A07, A17, A16 4G, A15), untested.
     */
    val RESTLESSOS17 = ImageRef(
        id = ID_RESTLESSOS17,
        label = "RestlessOS 17, GrapheneOS-based GSI",
        shortName = "RestlessOS",
        name = "RestlessOS 17",
        variant = null,
        blurb = "RestlessOS 17, an unofficial GrapheneOS-fork GSI (Android 17) with no Google services. Experimental and untested: expect rough edges.",
        downloadUrl = LITE_FOLDER_URL,
        directUrl = LITE_URL + "OneOS_RestlessOS17_Lite.img.gz?download=true",
        sdk = 37,
        buildId = "CP2A.260605.016",
        gzName = "OneOS_RestlessOS17_Lite.img.gz",
        gzBytes = 1_358_574_649L,
        gzSha256 = "b92db853474d82a8b7ce615b3a1d7f7ee58659131444704a5c0dbf4b426e80ef",
        rawBytes = 3_523_215_360L,
        rawSha256 = "87314646b83dea1965528dd14e41b981105ae6de33a9f55d485b6ec8d9b05c02",
        testedOn = null,
        cpuRequired = emptyList(),
        cpuUsedByApps = emptyList(),
        googleServices = false,
        presentsGms = false,
        family = SystemFamily.PIXEL,
    )

    val ALL: List<ImageRef> = listOf(FIND_X9U_IN_1105, INFINITYX, NOTHING_METROID, NOTHING_ASTEROIDS, LINEAGE24, ONEUI95, ANDROID18_GSI, HELLOUI17, RESTLESSOS17)

    fun byId(id: String, images: List<ImageRef> = ALL): ImageRef? = images.firstOrNull { it.id == id }

    /**
     * Images earlier builds took and this one no longer sets up, for their
     * names only (an old stage's marker, a copy set aside, the last session, a
     * remembered download). None since 0.4.11: the Find X9 Ultra IN build,
     * dropped in 0.3.7, is back in [ALL].
     */
    val RETIRED: List<RetiredImage> = listOf(
        // 0.4.51: the debloated Find X9 Ultra build (0.4.11 to 0.4.50); the full IN build takes its phones.
        RetiredImage("coloros17-findx9u", "Find X9 Ultra", "OneOS_ColorOS17_FindX9Ultra_S26U.img.gz", 5_290_346_735L, 10_385_141_760L),
        // 0.5.10: the first Find X9 Ultra IN build (0.4.11 to 0.5.09); its 1105 build takes its phones, and a stage
        // of it keeps its data there (DATA_UPGRADES).
        RetiredImage(ID_FIND_X9U_IN, FIND_X9U_IN.shortName, FIND_X9U_IN.gzName, FIND_X9U_IN.gzBytes, FIND_X9U_IN.rawBytes),
    )

    /** "Find N6", a retired image's name, or the id itself when no build knew it. */
    fun shortName(id: String, images: List<ImageRef> = ALL, retired: List<RetiredImage> = RETIRED): String =
        byId(id, images)?.shortName ?: retired.firstOrNull { it.id == id }?.shortName ?: id

    /** The image whose .gz has exactly this size (`OpenableColumns.SIZE`). */
    fun byGzSize(bytes: Long, images: List<ImageRef> = ALL): ImageRef? = images.firstOrNull { it.gzBytes == bytes }

    fun byRawSize(bytes: Long, images: List<ImageRef> = ALL): ImageRef? = images.firstOrNull { it.rawBytes == bytes }

    /**
     * `{system}` in a plain text: [image]'s name ("ColorOS 17", "Pixel 11
     * Fold"), with its variant when [profile] takes another image of the same
     * name, so the two are never confused ("ColorOS 17 · Find N6 global build"); "the
     * other system" when no image is known.
     */
    fun systemName(image: ImageRef?, profile: PhoneProfile? = null, images: List<ImageRef> = ALL): String {
        if (image == null) return OTHER_SYSTEM
        val twin = profile?.images(images).orEmpty().any { it.id != image.id && it.name == image.name }
        return if (twin) image.nameWithVariant else image.name
    }
}

/** An image an earlier build took ([Images.RETIRED]): its name and sizes, so it is told apart from a file that is no OneOS image. */
data class RetiredImage(val id: String, val shortName: String, val gzName: String, val gzBytes: Long, val rawBytes: Long)

/** What the app knows about the file the user picked (ImageActivity, AA1). */
data class ImageFileCheck(
    /** `OpenableColumns.DISPLAY_NAME`, for messages only. */
    val displayName: String?,
    /** `OpenableColumns.SIZE`; null when the provider does not say. */
    val bytes: Long?,
    /** SHA-256 of the whole stream; null until "Check file" has run. */
    val sha256: String? = null,
    /** Bytes read while hashing; null until hashed. */
    val hashedBytes: Long? = null,
)

/** The stage's `system.raw` as root's read-only check found it ("Use the image already on this phone"). */
data class StagedRaw(
    /** Its size now; null = there is none. */
    val bytes: Long?,
    /**
     * The SHA-256 root checked when it staged the file (`system.raw.id`), only
     * while the file is unchanged since (same size and dev:inode:size:mtime);
     * null = not known.
     */
    val verifiedSha256: String? = null,
)

enum class ImageState {
    /** Size and SHA-256 are an image this phone accepts. */
    VERIFIED,
    /** Size matches an image this phone accepts; not hashed yet. */
    NOT_CHECKED,
    /** A OneOS image, but not one this phone accepts. */
    WRONG_FOR_PHONE,
    /** Size or SHA-256 differ: damaged or incomplete download. */
    DAMAGED,
    /** The unpacked image; the app stages only the .img.gz. */
    UNCOMPRESSED,
    /** Not a OneOS image, or the size is unknown. */
    UNKNOWN,
}

data class ImageIdentity(val state: ImageState, val image: ImageRef?, val finding: Finding)

/**
 * Identifies the picked file against the images the phone's profile accepts
 * ([PhoneProfile.choices]) and says which one it is: by size first (cheap,
 * before any hashing), then by SHA-256 after "Check file". Only
 * [ImageState.VERIFIED] is OK; everything else is a BLOCK, and an image the
 * phone does not accept names the ones it does. [profile] null skips the
 * "right image for this phone" check (the profile gate refuses that phone anyway).
 */
object ImageIdentifier {
    const val ID = "gate-image"

    /** [Finding.reason]s of the picked .gz ([identify]). */
    const val R_SIZE_UNKNOWN = "size-unknown"
    const val R_UNCOMPRESSED = "uncompressed"
    const val R_NOT_OURS = "not-ours"
    const val R_WRONG_PHONE = "wrong-phone"
    const val R_NOT_CHECKED = "not-checked"
    const val R_DAMAGED = "damaged"

    /** The .gz of an image an earlier build took ([Images.RETIRED]). */
    const val R_RETIRED = "retired"

    /** [Finding.reason]s of the stage's system.raw ([identifyStaged]). */
    const val R_NO_RAW = "no-raw"
    const val R_RAW_NOT_OURS = "raw-not-ours"
    const val R_RAW_WRONG_PHONE = "raw-wrong-phone"
    const val R_RAW_DAMAGED = "raw-damaged"

    /** "Z Fold (F8U) takes the Find N6 image (….gz) or the Pixel 11 Fold image (….gz)". */
    fun accepts(profile: PhoneProfile?, images: List<ImageRef> = Images.ALL): String {
        val want = profile?.images(images).orEmpty()
        return if (profile != null && want.isNotEmpty()) {
            "${profile.label} takes " + want.joinToString(" or ") { "the ${it.shortName} image (${it.gzName})" }
        } else {
            "the OneOS images are ${images.joinToString(" and ") { it.gzName }}"
        }
    }

    fun identify(
        check: ImageFileCheck,
        profile: PhoneProfile?,
        images: List<ImageRef> = Images.ALL,
        retiredImages: List<RetiredImage> = Images.RETIRED,
    ): ImageIdentity {
        val name = check.displayName?.takeIf { it.isNotBlank() }?.let { "'${it.take(120)}'" } ?: "This file"
        val size = check.hashedBytes ?: check.bytes
        val wantText = accepts(profile, images)

        if (size == null) {
            return ImageIdentity(
                ImageState.UNKNOWN, null,
                block("Image size unknown", "$name has no size. Tap Check file to read it; $wantText.", R_SIZE_UNKNOWN),
            )
        }
        val bySize = images.filter { it.gzBytes == size }
        if (bySize.isEmpty()) {
            val raw = Images.byRawSize(size, images)
            val retired = retiredImages.firstOrNull { it.gzBytes == size }
            return if (raw == null && retired != null) {
                ImageIdentity(
                    ImageState.UNKNOWN, null,
                    block(
                        "Image no longer supported",
                        "$name has the size of the ${retired.shortName} image (${retired.gzName}), which this version of OneOS no longer sets up: $wantText.",
                        R_RETIRED,
                    ),
                )
            } else if (raw != null) {
                val pick = if (profile == null || profile.choice(raw.id) != null) "pick ${raw.gzName}" else wantText
                ImageIdentity(
                    ImageState.UNCOMPRESSED, raw,
                    block("Pick the .img.gz file", "$name is the unpacked ${raw.shortName} image. OneOS unpacks the image itself: $pick.", R_UNCOMPRESSED),
                )
            } else {
                ImageIdentity(
                    ImageState.UNKNOWN, null,
                    block("Not a OneOS image", "$name (${Units.bytes(size)}) is not a OneOS image: $wantText.", R_NOT_OURS),
                )
            }
        }
        val accepted = if (profile == null) bySize else bySize.filter { profile.choice(it.id) != null }
        val sha = check.sha256?.lowercase(Locale.ROOT)
        // Hashed: the image whose size and SHA-256 both match, if any.
        val exact = sha?.let { h -> bySize.firstOrNull { it.gzMatches(size, h) } }
        if (accepted.isEmpty() || (exact != null && exact !in accepted)) {
            val other = exact ?: bySize.first()
            return ImageIdentity(
                ImageState.WRONG_FOR_PHONE, other,
                block("Wrong image for this phone", "This is the ${other.shortName} image; $wantText.", R_WRONG_PHONE),
            )
        }
        val image = exact ?: accepted.first()
        if (sha == null) {
            return ImageIdentity(
                ImageState.NOT_CHECKED, image,
                block("Check the file first", "$name has the size of the ${image.shortName} image. Tap Check file to verify it.", R_NOT_CHECKED),
            )
        }
        if (exact == null || (check.bytes != null && check.bytes != size)) {
            return ImageIdentity(
                ImageState.DAMAGED, image,
                block(
                    "The file is damaged or incomplete",
                    "$name does not match the ${image.shortName} image (SHA-256 ${sha.take(12)}..., expected " +
                        "${image.gzSha256.take(12)}...). Download it again.",
                    R_DAMAGED,
                ),
            )
        }
        return ImageIdentity(
            ImageState.VERIFIED, image,
            Finding(
                ID, Level.OK, "${image.shortName} image verified",
                "${image.label}: ${image.gzName}, ${Units.bytes(image.gzBytes)}, SHA-256 matches.",
            ),
        )
    }

    /**
     * "Use the image already on this phone": the stage's system.raw against the
     * images [profile] accepts, by size and, while root still vouches for the
     * file (system.raw.id), by SHA-256. Its size is enough to prepare (OK,
     * [ImageState.NOT_CHECKED]): root hashes it in keep-raw before anything
     * uses it, and moves it to the attic when it differs.
     */
    fun identifyStaged(
        raw: StagedRaw,
        profile: PhoneProfile?,
        images: List<ImageRef> = Images.ALL,
        retiredImages: List<RetiredImage> = Images.RETIRED,
    ): ImageIdentity {
        val wantText = accepts(profile, images)
        val size = raw.bytes ?: return ImageIdentity(
            ImageState.UNKNOWN, null,
            block("No image on this phone", "The stage has no system.raw. Pick the downloaded file instead: $wantText.", R_NO_RAW),
        )
        val bySize = images.filter { it.rawBytes == size }
        if (bySize.isEmpty()) {
            val retired = retiredImages.firstOrNull { it.rawBytes == size }
            return ImageIdentity(
                ImageState.UNKNOWN, null,
                if (retired != null) {
                    block(
                        "Image no longer supported",
                        "system.raw in the stage has the size of the ${retired.shortName} image, which this version of OneOS no longer sets up. " +
                            "Pick the downloaded file instead: $wantText.",
                        R_RAW_NOT_OURS,
                    )
                } else {
                    block(
                        "Not a OneOS image on this phone",
                        "system.raw in the stage (${Units.bytes(size)}) is not a OneOS image. Pick the downloaded file instead: $wantText.",
                        R_RAW_NOT_OURS,
                    )
                },
            )
        }
        val accepted = if (profile == null) bySize else bySize.filter { profile.choice(it.id) != null }
        val sha = raw.verifiedSha256?.lowercase(Locale.ROOT)
        val exact = sha?.let { h -> bySize.firstOrNull { it.rawMatches(size, h) } }
        if (accepted.isEmpty() || (exact != null && exact !in accepted)) {
            val other = exact ?: bySize.first()
            return ImageIdentity(
                ImageState.WRONG_FOR_PHONE, other,
                block(
                    "Wrong image on this phone",
                    "system.raw in the stage is the ${other.shortName} image; $wantText. Pick the downloaded file instead.",
                    R_RAW_WRONG_PHONE,
                ),
            )
        }
        val image = exact ?: accepted.first()
        return when {
            sha != null && exact == null -> ImageIdentity(
                ImageState.DAMAGED, image,
                block(
                    "Not the ${image.shortName} image",
                    "system.raw has the ${image.shortName} image's size, but root staged it with another SHA-256 " +
                        "(${sha.take(12)}...). Pick ${image.gzName} instead.",
                    R_RAW_DAMAGED,
                ),
            )
            exact != null -> ImageIdentity(
                ImageState.VERIFIED, image,
                Finding(
                    ID, Level.OK, "${image.shortName} image already on this phone",
                    "system.raw is the ${image.shortName} image (${Units.bytes(size)}), checked by root when it was staged. " +
                        "Prepare has root check its SHA-256 again (about a minute).",
                ),
            )
            else -> ImageIdentity(
                ImageState.NOT_CHECKED, image,
                Finding(
                    ID, Level.OK, "${image.shortName} image already on this phone",
                    "system.raw has the size of the ${image.shortName} image (${Units.bytes(size)}). Prepare has root " +
                        "check its SHA-256 (about a minute); if it differs, it is moved to the attic and you pick the .gz.",
                ),
            )
        }
    }

    private fun block(title: String, detail: String, reason: String) = Finding(ID, Level.BLOCK, title, detail, reason)
}
