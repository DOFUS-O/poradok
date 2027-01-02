package ru.poryadok.core.data.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit-тесты классификации папок (ТЗ п.6): служебные/скрытые/защищённые.
 * Чистая логика без Android — гоняется на JVM.
 */
class FolderClassifierTest {

    private val root = "/storage/emulated/0"

    // ---------- Служебные папки ----------

    @Test
    fun `dot-prefixed folders are service`() {
        assertTrue(FolderClassifier.isServicePath("$root/Pictures/.thumbnails"))
        assertTrue(FolderClassifier.isServicePath("$root/.hidden"))
        assertTrue(FolderClassifier.isServicePath("$root/DCIM/.camera-temp/sub"))
    }

    @Test
    fun `android dir is service`() {
        assertTrue(FolderClassifier.isServicePath("$root/Android/media/com.whatsapp/Media/Images"))
        assertTrue(FolderClassifier.isServicePath("$root/Android/data/ru.example/files"))
    }

    @Test
    fun `app caches are service`() {
        assertTrue(FolderClassifier.isServicePath("$root/Android/data/com.app/cache"))
        assertTrue(FolderClassifier.isServicePath("$root/Pictures/cache"))
    }

    @Test
    fun `normal folders are not service`() {
        assertFalse(FolderClassifier.isServicePath("$root/DCIM/Camera"))
        assertFalse(FolderClassifier.isServicePath("$root/Pictures/Коты"))
        assertFalse(FolderClassifier.isServicePath("$root/Movies"))
        // «cache» внутри имени не сегмент — не служебная
        assertFalse(FolderClassifier.isServicePath("$root/Pictures/cached_memories"))
    }

    @Test
    fun `thumbnails is hidden via dot rule`() {
        assertTrue(FolderClassifier.isHiddenPath("$root/Pictures/.thumbnails"))
        assertFalse(FolderClassifier.isHiddenPath("$root/Pictures/Telegram"))
    }

    // ---------- Защищённые папки (мессенджеры, ТЗ п.6) ----------

    @Test
    fun `telegram paths from TZ are protected`() {
        assertTrue(FolderClassifier.isProtectedPath("$root/Pictures/Telegram"))
        assertTrue(FolderClassifier.isProtectedPath("$root/Movies/Telegram"))
        assertTrue(FolderClassifier.isProtectedPath("$root/Download/Telegram"))
        assertTrue(FolderClassifier.isProtectedPath("$root/Telegram"))
    }

    @Test
    fun `whatsapp path from TZ is protected`() {
        assertTrue(
            FolderClassifier.isProtectedPath("$root/Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Images")
        )
    }

    @Test
    fun `other messengers by template are protected`() {
        assertTrue(FolderClassifier.isProtectedPath("$root/Pictures/Signal"))
        assertTrue(FolderClassifier.isProtectedPath("$root/Pictures/Viber"))
        assertTrue(FolderClassifier.isProtectedPath("$root/Pictures/WeChat"))
        assertTrue(FolderClassifier.isProtectedPath("$root/Pictures/KakaoTalk"))
        // альтернативные сборки Telegram в Android/media
        assertTrue(FolderClassifier.isProtectedPath("$root/Android/media/org.telegram.messenger/files"))
    }

    @Test
    fun `case insensitive matching`() {
        assertTrue(FolderClassifier.isProtectedPath("$root/Pictures/TELEGRAM"))
        assertTrue(FolderClassifier.isProtectedPath("$root/pictures/telegram/stickers"))
        assertTrue(FolderClassifier.isProtectedPath("$root/Android/media/com.WhatsApp/WhatsApp/Media"))
    }

    @Test
    fun `ordinary folders are not protected`() {
        assertFalse(FolderClassifier.isProtectedPath("$root/DCIM/Camera"))
        assertFalse(FolderClassifier.isProtectedPath("$root/Download"))
        // подстрока «line» внутри слова не является сегментом пути
        assertFalse(FolderClassifier.isProtectedPath("$root/Pictures/outline"))
        assertFalse(FolderClassifier.isProtectedPath("$root/Documents/telegram-notes"))
    }

    @Test
    fun `folder name is last segment`() {
        assertEquals("Camera", FolderClassifier.folderName("$root/DCIM/Camera"))
        assertEquals(".thumbnails", FolderClassifier.folderName("$root/Pictures/.thumbnails"))
    }
}
