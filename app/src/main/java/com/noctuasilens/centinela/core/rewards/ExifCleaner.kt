package com.noctuasilens.centinela.core.rewards

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.AppLocale
import com.noctuasilens.centinela.core.i18n.trSync
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ExifInspection(
    val hasGps: Boolean,
    val deviceModel: String?,
    val dateTaken: String?,
    val software: String?
) {
    val foundItems: List<String>
        get() = localizedFoundItems(AppLocale.current)

    fun localizedFoundItems(lang: AppLanguage = AppLocale.current): List<String> = buildList {
        if (hasGps) add(trSync("Coordenadas GPS exactas", "Exact GPS coordinates", lang))
        if (!deviceModel.isNullOrBlank()) {
            add(trSync("Dispositivo: $deviceModel", "Device: $deviceModel", lang))
        }
        if (!dateTaken.isNullOrBlank()) {
            add(trSync("Fecha y hora: $dateTaken", "Date & time: $dateTaken", lang))
        }
        if (!software.isNullOrBlank()) {
            add(trSync("Software: $software", "Software: $software", lang))
        }
    }
}

object ExifCleaner {

    suspend fun inspect(context: Context, uri: Uri): Result<ExifInspection> =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    val lat = exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE)
                    val lon = exif.getAttribute(ExifInterface.TAG_GPS_LONGITUDE)
                    val make = exif.getAttribute(ExifInterface.TAG_MAKE)?.trim()
                    val model = exif.getAttribute(ExifInterface.TAG_MODEL)?.trim()
                    val combinedModel = listOfNotNull(make, model)
                        .filter { it.isNotBlank() }
                        .distinct()
                        .joinToString(" ")
                        .ifBlank { null }

                    val dateTaken = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                        ?: exif.getAttribute(ExifInterface.TAG_DATETIME)
                    val software = exif.getAttribute(ExifInterface.TAG_SOFTWARE)?.trim()?.ifBlank { null }

                    ExifInspection(
                        hasGps = !lat.isNullOrBlank() && !lon.isNullOrBlank(),
                        deviceModel = combinedModel,
                        dateTaken = dateTaken?.trim()?.ifBlank { null },
                        software = software
                    )
                } ?: error(
                    trSync(
                        "No se pudo abrir la imagen seleccionada",
                        "Could not open the selected image"
                    )
                )
            }
        }

    /**
     * Decodifica la imagen respetando su orientación y la re-codifica desde el Bitmap puro,
     * eliminando el 100% de metadatos EXIF, GPS, XMP e IPTC sin alterar la foto original.
     */
    suspend fun cleanAndSaveCopy(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val orientation = resolver.openInputStream(uri)?.use { stream ->
                    ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL

                val boundsOptions = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
                resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOptions)
                }
                val decodeOptions = BitmapFactory.Options().apply {
                    inSampleSize = calculateInSampleSize(
                        width = boundsOptions.outWidth,
                        height = boundsOptions.outHeight
                    )
                }

                val decoded = resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOptions)
                } ?: error(
                    trSync(
                        "No se pudo decodificar la imagen",
                        "Could not decode the image"
                    )
                )

                val cleanBitmap = applyOrientation(decoded, orientation)
                if (cleanBitmap !== decoded) {
                    decoded.recycle()
                }

                val fileName = "Centinela_Clean_${System.currentTimeMillis()}.jpg"
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/Centinela"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }

                val outUri = try {
                    resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error(
                            trSync(
                                "No se pudo crear la imagen limpia en la galería",
                                "Could not create the clean image in the gallery"
                            )
                        )
                } catch (e: Throwable) {
                    cleanBitmap.recycle()
                    throw e
                }

                try {
                    val outStream = resolver.openOutputStream(outUri)
                        ?: error(
                            trSync(
                                "No se pudo guardar la imagen limpia",
                                "Could not save the clean image"
                            )
                        )
                    outStream.use { out ->
                        check(cleanBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)) {
                            trSync(
                                "No se pudo comprimir la imagen limpia",
                                "Could not compress the clean image"
                            )
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        values.clear()
                        values.put(MediaStore.Images.Media.IS_PENDING, 0)
                        resolver.update(outUri, values, null, null)
                    }
                } catch (e: Throwable) {
                    runCatching { resolver.delete(outUri, null, null) }
                    throw e
                } finally {
                    cleanBitmap.recycle()
                }

                fileName
            }
        }

    internal const val MAX_IMAGE_DIMENSION = 4096

    internal fun calculateInSampleSize(
        width: Int,
        height: Int,
        maxDim: Int = MAX_IMAGE_DIMENSION
    ): Int {
        if (width <= 0 || height <= 0 || maxDim <= 0) return 1
        var inSampleSize = 1
        while (
            ((width.toLong() + inSampleSize - 1L) / inSampleSize) > maxDim ||
            ((height.toLong() + inSampleSize - 1L) / inSampleSize) > maxDim
        ) {
            if (inSampleSize >= Int.MAX_VALUE / 2) break
            inSampleSize *= 2
        }
        return inSampleSize
    }

    private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.setRotate(180f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
