package com.fahadali.oneos.core.model

import org.junit.Assert.*
import org.junit.Test

class PatchSourceTest {
    private val target = PatchSource.Target(Profiles.FOLD7.id, Images.ID_INFINITYX, PackageSets.ID_INFINITYX)
    private val source = PatchSource("another-contributor", "Another contributor's patches", "another-contributor/patches", "testing", listOf(target))

    @Test fun additionalContributorAndDeviceNeedOnlyADeclaration() {
        assertTrue(source.check().isEmpty())
        assertTrue(source.supports(target.profile, target.image, target.set))
        assertFalse(source.supports(Profiles.FOLD8.id, target.image, target.set))
        assertFalse(source.supports(target.profile, Images.NOTHING_METROID.id, target.set))
        assertFalse(source.supports(target.profile, target.image, PackageSets.NOTHING_F8U.id))
    }
    @Test fun requiresExplicitSupportedDeviceImageAndSet() {
        assertTrue(source.copy(targets = emptyList()).check().isNotEmpty())
        assertTrue(source.copy(targets = listOf(target.copy(profile = "unknown"))).check().isNotEmpty())
        assertTrue(source.copy(targets = listOf(target.copy(set = PackageSets.NOTHING_F8U.id))).check().isNotEmpty())
        assertTrue(source.copy(targets = listOf(target, target)).check().isNotEmpty())
        // Infinity-X has a replaceable SystemUI overlay.
        assertTrue(source.copy(targets = listOf(PatchSource.Target(Profiles.FOLD8.id, Images.ID_INFINITYX, PackageSets.ID_INFINITYX))).check().isEmpty())
    }
    @Test fun discoveryAcceptsSupportedOsWithoutAnEmbeddedTarget() {
        val dynamic=source.copy(targets=emptyList(),discover=true)
        assertTrue(dynamic.check().isEmpty())
        assertTrue(dynamic.supports(Profiles.FOLD8.id,Images.ID_LINEAGE,PackageSets.ID_LINEAGE))
        assertTrue(dynamic.supports(Profiles.FOLD8.id,Images.ID_INFINITYX,PackageSets.ID_INFINITYX))
        assertFalse(dynamic.supports("unknown",Images.ID_LINEAGE,PackageSets.ID_LINEAGE))
        assertFalse(dynamic.supports(Profiles.FOLD8.id,Images.ID_LINEAGE,PackageSets.ID_NOTHING_F8U))
    }
    @Test fun repositoriesAndReleaseTagsCannotInjectUrlsOrPaths() {
        assertTrue(source.copy(repository = "https://example.com/patches").check().isNotEmpty())
        assertTrue(source.copy(repository = "../patches").check().isNotEmpty())
        assertTrue(source.copy(tag = "../../other").check().isNotEmpty())
    }
    @Test fun manifestTrustBelongsToTheSelectedContributor() {
        val set = PackageSets.INFINITYX
        val manifest = PatchManifest(1, set.id, Images.INFINITYX.rawSha256, "test", set.names.map {
            PatchManifest.File(it, "a".repeat(64), 1, "gh:${source.repository}:${source.tag}")
        })
        val base = set.names.associateWith { "a".repeat(64) }
        assertTrue(manifest.check(set, Images.INFINITYX, base = base).isNotEmpty())
        assertTrue(manifest.check(set, Images.INFINITYX, setOf(source.repository), base = base).isEmpty())
        val scoped = manifest.copy(profileId = Profiles.FOLD7.id)
        assertTrue(scoped.check(set, Images.INFINITYX, setOf(source.repository), Profiles.FOLD7.id, base = base).isEmpty())
        assertTrue(scoped.check(set, Images.INFINITYX, setOf(source.repository), Profiles.FOLD8.id, base = base).isNotEmpty())
    }
}
