package com.noctuasilens.centinela.core.rewards

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.noctuasilens.centinela.R
import com.noctuasilens.centinela.core.i18n.AppLocale
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.domain.model.GlobalStanding
import com.noctuasilens.centinela.domain.model.UserRank
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object WallpaperGenerator {

    suspend fun saveRankWallpaper(context: Context, rank: UserRank): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val lang = AppLocale.current
                val rankTitle = rank.localizedTitle(lang)
                val bitmap = renderWallpaperBitmap(rank)
                val fileName = "Centinela_${rankTitle}_AMOLED.png"
                saveBitmapToGallery(context, bitmap, fileName)
                bitmap.recycle()
                fileName
            }
        }

    suspend fun saveRankCardImage(
        context: Context,
        rank: UserRank,
        standing: GlobalStanding
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val lang = AppLocale.current
            val rankTitle = rank.localizedTitle(lang)
            val bitmap = renderRankCardBitmap(context, rank, standing)
            val fileName = trSync(
                "Centinela_Tarjeta_$rankTitle.png",
                "Centinela_Card_$rankTitle.png",
                lang
            )
            saveBitmapToGallery(context, bitmap, fileName)
            bitmap.recycle()
            fileName
        }
    }

    suspend fun shareRankCardImage(
        context: Context,
        rank: UserRank,
        standing: GlobalStanding
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = renderRankCardBitmap(context, rank, standing)
            val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
            val imageFile = File(sharedDir, "centinela_tarjeta_${rank.levelNumber}.png")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )

            val lang = AppLocale.current
            val rankTitle = rank.localizedTitle(lang)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    trSync(
                        "Rango $rankTitle en Centinela · Top ${standing.topPercent}% mundial (por encima del ${standing.aheadOfPercent}% en higiene digital). By Noctua Security.",
                        "$rankTitle Rank in Centinela · Top ${standing.topPercent}% worldwide (ahead of ${standing.aheadOfPercent}% in digital hygiene). By Noctua Security.",
                        lang
                    )
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            withContext(Dispatchers.Main) {
                context.startActivity(
                    Intent.createChooser(
                        shareIntent,
                        trSync("Compartir tarjeta de rango", "Share rank card", lang)
                    )
                )
            }
        }
    }

    private fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String) {
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/Centinela"
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        ) ?: error(
            trSync(
                "No se pudo crear el archivo en la galería",
                "Could not create file in gallery"
            )
        )

        try {
            val outStream = resolver.openOutputStream(uri) ?: error(
                trSync(
                    "No se pudo escribir la imagen",
                    "Could not write image"
                )
            )
            outStream.use { out ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    trSync(
                        "No se pudo comprimir la imagen",
                        "Could not compress image"
                    )
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
        } catch (e: Throwable) {
            runCatching { resolver.delete(uri, null, null) }
            throw e
        }
    }

    /**
     * Tarjeta compartible 1080x1350:
     * - Arriba izquierda: logo pequeño + "Centinela"
     * - Centro: emblema grande del rango (con 1..5 plumas por lado)
     * - Debajo: nombre del rango y posición mundial (Top XX% / Por encima del XX%)
     * - Abajo derecha: "By Noctua Security" en letras pequeñas
     */
    private fun renderRankCardBitmap(
        context: Context,
        rank: UserRank,
        standing: GlobalStanding
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val accent = OwlEmblemDrawer.accentColorForRank(rank)

        // Fondo oscuro pizarra profesional + marco fino elegante
        canvas.drawColor(Color.parseColor("#0A0E14"))

        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#233042")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(
            RectF(36f, 36f, width - 36f, height - 36f),
            36f,
            36f,
            framePaint
        )

        // Esquina superior izquierda: Ícono oficial de la app + "Centinela"
        val iconBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0A1624")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(72f, 72f, 152f, 152f), 20f, 20f, iconBoxPaint)
        ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground)?.let { drawable ->
            drawable.setBounds(68, 68, 156, 156)
            drawable.draw(canvas)
        }
        val appTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1F5F9")
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText("Centinela", 170f, 124f, appTitlePaint)

        // Centro: Emblema grande del rango con sus 1..5 plumas laterales
        val cx = width / 2f
        val emblemY = height * 0.43f
        OwlEmblemDrawer.draw(
            canvas = canvas,
            centerX = cx,
            centerY = emblemY,
            size = 470f,
            rank = rank,
            accentColor = accent,
            drawAura = true
        )

        // Debajo del emblema: Rango y posición mundial
        val lang = AppLocale.current
        val rankTitle = rank.localizedTitle(lang)
        val rankSubtitle = rank.localizedSubtitle(lang)
        val badgeText = trSync(
            "TOP ${standing.topPercent}% MUNDIAL",
            "TOP ${standing.topPercent}% WORLDWIDE",
            lang
        )
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 30f
            letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val badgeWidth = badgeTextPaint.measureText(badgeText) + 64f
        val badgeTop = emblemY + 275f
        val badgeRect = RectF(cx - badgeWidth / 2f, badgeTop, cx + badgeWidth / 2f, badgeTop + 56f)
        val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(34, Color.red(accent), Color.green(accent), Color.blue(accent))
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(badgeRect, 14f, 14f, badgeBgPaint)
        canvas.drawText(badgeText, cx, badgeTop + 39f, badgeTextPaint)

        val rankTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1F5F9")
            textSize = 62f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            trSync("Rango $rankTitle", "$rankTitle Rank", lang),
            cx,
            badgeTop + 132f,
            rankTitlePaint
        )

        val standingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            trSync(
                "Por encima del ${standing.aheadOfPercent}% en higiene digital",
                "Ahead of ${standing.aheadOfPercent}% in digital hygiene",
                lang
            ),
            cx,
            badgeTop + 190f,
            standingPaint
        )

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            trSync(
                "Nivel ${rank.levelNumber} · $rankSubtitle",
                "Level ${rank.levelNumber} · $rankSubtitle",
                lang
            ),
            cx,
            badgeTop + 242f,
            subtitlePaint
        )

        // Esquina inferior derecha: "By Noctua Security" en letras pequeñas
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 26f
            letterSpacing = 0.06f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("By Noctua Security", width - 72f, height - 74f, brandPaint)

        return bitmap
    }

    private fun renderWallpaperBitmap(rank: UserRank): Bitmap {
        val width = 1080
        val height = 2400
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(Color.parseColor("#04070B"))

        val accentColor = OwlEmblemDrawer.accentColorForRank(rank)

        // Marco perimetral azul cian con efecto neón sutil en capas para bordes de pantalla
        val frameInset = 24f
        val cornerRadius = 76f
        val borderRect = RectF(frameInset, frameInset, width - frameInset, height - frameInset)

        val outerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(115, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
            style = Paint.Style.STROKE
            strokeWidth = 22f
            maskFilter = BlurMaskFilter(34f, BlurMaskFilter.Blur.NORMAL)
        }
        val midGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(190, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
            style = Paint.Style.STROKE
            strokeWidth = 10f
            maskFilter = BlurMaskFilter(12f, BlurMaskFilter.Blur.NORMAL)
        }
        val coreLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7DD3FC")
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
        }
        canvas.drawRoundRect(borderRect, cornerRadius, cornerRadius, outerGlowPaint)
        canvas.drawRoundRect(borderRect, cornerRadius, cornerRadius, midGlowPaint)
        canvas.drawRoundRect(borderRect, cornerRadius, cornerRadius, coreLinePaint)

        val cx = width / 2f
        val cy = height * 0.42f

        OwlEmblemDrawer.draw(
            canvas = canvas,
            centerX = cx,
            centerY = cy,
            size = 420f,
            rank = rank,
            accentColor = accentColor,
            drawAura = true
        )

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1F5F9")
            textSize = 68f
            letterSpacing = 0.22f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 30f
            letterSpacing = 0.16f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val mottoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 32f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 26f
            letterSpacing = 0.14f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val lang = AppLocale.current
        val rankTitleUpper = rank.localizedTitle(lang).uppercase()
        canvas.drawText("CENTINELA", cx, cy + 295f, titlePaint)
        canvas.drawText(
            trSync("RANGO $rankTitleUpper", "$rankTitleUpper RANK", lang),
            cx,
            cy + 355f,
            subtitlePaint
        )
        canvas.drawText(
            trSync(
                "La sabiduría es tu mejor defensa",
                "Wisdom is your best defense",
                lang
            ),
            cx,
            cy + 425f,
            mottoPaint
        )
        canvas.drawText("BY NOCTUA SECURITY", cx, height - 150f, brandPaint)

        return bitmap
    }
}
