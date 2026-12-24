package com.example.firebase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.google.firebase.Firebase
import com.google.firebase.storage.StorageMetadata
import com.google.firebase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

const val MAX_PARTNER_PHOTO_BYTES: Long = 5L * 1024L * 1024L

sealed class PhotoPrepareResult {
    data class Success(val croppedUri: Uri, val sizeBytes: Long) : PhotoPrepareResult()
    data object TooLarge : PhotoPrepareResult()
    data object InvalidImage : PhotoPrepareResult()
}

object PartnerPhotoHelper {
    private const val CACHE_FOLDER = "partner_photos"
    private const val TARGET_SQUARE_PX = 800

    private fun photoDir(context: Context): File {
        val dir = File(context.cacheDir, CACHE_FOLDER)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun createCameraCaptureUri(context: Context): Uri {
        val file = File(photoDir(context), "cam_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun getUriSizeBytes(context: Context, uri: Uri): Long {
        return runCatching {
            var size = -1L
            if (uri.scheme == "content") {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                    val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0 && cursor.moveToFirst() && !cursor.isNull(idx)) {
                        size = cursor.getLong(idx)
                    }
                }
            }
            if (size <= 0L) {
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    size = afd.length
                }
            }
            if (size <= 0L) {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val buf = ByteArray(8192)
                    var total = 0L
                    while (true) {
                        val read = stream.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_PARTNER_PHOTO_BYTES) {
                            return@use total
                        }
                    }
                    total
                } ?: -1L
            } else {
                size
            }
        }.getOrDefault(-1L)
    }

    /**
     * Validates <= 5 MB original size, corrects EXIF orientation, center-crops to a square
     * (never stretching), and writes a compressed JPEG to cache for preview & upload.
     */
    suspend fun validateAndSquareCrop(context: Context, sourceUri: Uri): PhotoPrepareResult =
        withContext(Dispatchers.IO) {
            val origSize = getUriSizeBytes(context, sourceUri)
            if (origSize > MAX_PARTNER_PHOTO_BYTES) {
                return@withContext PhotoPrepareResult.TooLarge
            }

            // First decode bounds only
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            runCatching {
                context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
            }.getOrNull()

            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return@withContext PhotoPrepareResult.InvalidImage
            }

            var sampleSize = 1
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxDim / sampleSize > 1600) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = runCatching {
                context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                }
            }.getOrNull() ?: return@withContext PhotoPrepareResult.InvalidImage

            val rotationDegrees = readExifRotationDegrees(context, sourceUri)
            val oriented = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            // Center square crop (strictly preserves aspect ratio — zero stretching)
            val side = min(oriented.width, oriented.height)
            val xOffset = (oriented.width - side) / 2
            val yOffset = (oriented.height - side) / 2
            val square = Bitmap.createBitmap(oriented, xOffset, yOffset, side, side)
            if (square !== oriented) oriented.recycle()

            val finalBitmap = if (side > TARGET_SQUARE_PX) {
                Bitmap.createScaledBitmap(square, TARGET_SQUARE_PX, TARGET_SQUARE_PX, true).also {
                    if (it !== square) square.recycle()
                }
            } else {
                square
            }

            val outFile = File(photoDir(context), "partner_crop_${System.currentTimeMillis()}.jpg")
            return@withContext runCatching {
                FileOutputStream(outFile).use { fos ->
                    finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                }
                finalBitmap.recycle()
                val savedSize = outFile.length()
                if (savedSize > MAX_PARTNER_PHOTO_BYTES) {
                    outFile.delete()
                    PhotoPrepareResult.TooLarge
                } else {
                    PhotoPrepareResult.Success(Uri.fromFile(outFile), savedSize)
                }
            }.getOrElse {
                finalBitmap.recycle()
                PhotoPrepareResult.InvalidImage
            }
        }

    private fun readExifRotationDegrees(context: Context, uri: Uri): Float {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)
    }

    suspend fun uploadPartnerPhoto(
        uid: String,
        collectionName: String,
        docId: String,
        localPhotoUri: Uri
    ): Result<String> = try {
        val ref = Firebase.storage.reference
            .child("partner_photos")
            .child(uid)
            .child(collectionName)
            .child("${docId}_${System.currentTimeMillis()}.jpg")

        val metadata = StorageMetadata.Builder()
            .setContentType("image/jpeg")
            .build()

        ref.putFile(localPhotoUri, metadata).await()
        val downloadUrl = ref.downloadUrl.await().toString()
        Result.success(downloadUrl)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
