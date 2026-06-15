package com.skincare.tracker.data.photo

import java.io.File
import java.io.InputStream
import java.util.UUID

/** Directory (relative to a base files dir) where check-in photos are stored. */
const val PHOTOS_DIRECTORY_NAME = "photos"

/** Builds the relative path (under filesDir) for a newly generated photo file. */
fun buildPhotoRelativePath(fileName: String = "${UUID.randomUUID()}.jpg"): String =
    "$PHOTOS_DIRECTORY_NAME/$fileName"

/**
 * Copies [input] into [baseDir]/[relativePath], creating parent directories as needed.
 * Returns the [relativePath] that was written to, so it can be stored alongside a [DailyLog][com.skincare.tracker.data.local.DailyLog].
 */
fun copyPhotoToStorage(input: InputStream, baseDir: File, relativePath: String): String {
    val destination = File(baseDir, relativePath)
    destination.parentFile?.mkdirs()
    destination.outputStream().use { output ->
        input.copyTo(output)
    }
    return relativePath
}

/** Resolves a [DailyLog.photoPath][com.skincare.tracker.data.local.DailyLog.photoPath] to an absolute [File] under [baseDir]. */
fun resolvePhotoFile(baseDir: File, relativePath: String): File = File(baseDir, relativePath)
