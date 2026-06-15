package com.skincare.tracker.data

import com.skincare.tracker.data.photo.PHOTOS_DIRECTORY_NAME
import com.skincare.tracker.data.photo.buildPhotoRelativePath
import com.skincare.tracker.data.photo.copyPhotoToStorage
import com.skincare.tracker.data.photo.resolvePhotoFile
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream

class PhotoStorageTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `relative path is placed under the photos directory`() {
        val relativePath = buildPhotoRelativePath("example.jpg")

        assertEquals("$PHOTOS_DIRECTORY_NAME/example.jpg", relativePath)
    }

    @Test
    fun `copying a photo writes its bytes under the base directory`() {
        val baseDir = tempFolder.root
        val relativePath = buildPhotoRelativePath("photo.jpg")
        val content = byteArrayOf(1, 2, 3, 4)

        val storedPath = copyPhotoToStorage(ByteArrayInputStream(content), baseDir, relativePath)

        val storedFile = resolvePhotoFile(baseDir, storedPath)
        assertTrue(storedFile.exists())
        assertArrayEquals(content, storedFile.readBytes())
    }

    @Test
    fun `copying creates the photos directory if missing`() {
        val baseDir = tempFolder.root
        val relativePath = buildPhotoRelativePath("new-photo.jpg")

        copyPhotoToStorage(ByteArrayInputStream(byteArrayOf(9)), baseDir, relativePath)

        val photosDir = resolvePhotoFile(baseDir, PHOTOS_DIRECTORY_NAME)
        assertTrue(photosDir.isDirectory)
    }
}
