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

                val decoded = resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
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

                val outUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error(
                        trSync(
                            "No se pudo crear la imagen limpia en la galería",
                            "Could not create the clean image in the gallery"
                        )
                    )

                resolver.openOutputStream(outUri)?.use { out ->
                    cleanBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                } ?: error(
                    trSync(
                        "No se pudo guardar la imagen limpia",
                        "Could not save the clean image"
                    )
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(outUri, values, null, null)
                }

                cleanBitmap.recycle()
                fileName
            }
        }

    private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
