package ru.poryadok.core.data.perm

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit-тест логики проверки READ_MEDIA_IMAGES / READ_MEDIA_VIDEO
 * (выделена из StoragePermissionRepository, чтобы тестировать без Android-контекста).
 *
 * Правила:
 * - Android 13+ (API >= 33): нужны ОБА разрешения (images AND videos).
 * - Android 11-12.1 (API 30-32): MediaStore доступен без runtime-разрешений -> true.
 */
class MediaReadPermissionsLogicTest {

    /** Чистая копия логики hasMediaReadAccess. */
    private fun mediaReadGranted(isTiramisuOrNewer: Boolean, images: Boolean, videos: Boolean): Boolean =
        if (isTiramisuOrNewer) images && videos else true

    @Test
    fun android13BothGranted() {
        assertTrue(mediaReadGranted(true, images = true, videos = true))
    }

    @Test
    fun android13OnlyImagesNotEnough() {
        assertFalse(mediaReadGranted(true, images = true, videos = false))
    }

    @Test
    fun android13OnlyVideosNotEnough() {
        assertFalse(mediaReadGranted(true, images = false, videos = true))
    }

    @Test
    fun android13NoneGranted() {
        assertFalse(mediaReadGranted(true, images = false, videos = false))
    }

    @Test
    fun android11To12NoRuntimePermissionNeeded() {
        assertTrue(mediaReadGranted(false, images = false, videos = false))
    }
}
