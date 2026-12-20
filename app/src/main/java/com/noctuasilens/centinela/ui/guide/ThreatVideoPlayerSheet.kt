package com.noctuasilens.centinela.ui.guide

import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreatVideoPlayerSheet(
    threat: ThreatGuideItem,
    onDismiss: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var surfaceRef by remember { mutableStateOf<Surface?>(null) }
    var isPrepared by remember(threat.id) { mutableStateOf(false) }
    var isPlaying by remember(threat.id) { mutableStateOf(false) }
    var isCompleted by remember(threat.id) { mutableStateOf(false) }
    var hasError by remember(threat.id) { mutableStateOf(false) }
    var currentMs by remember(threat.id) { mutableIntStateOf(0) }
    var durationMs by remember(threat.id) { mutableIntStateOf(26_500) }
    var reloadKey by remember(threat.id) { mutableIntStateOf(0) }
    var isSeeking by remember(threat.id) { mutableStateOf(false) }

    // Narración offline opcional usando el motor TTS nativo de Android (sin permiso de Internet)
    var ttsReady by remember { mutableStateOf(false) }
    var isVoiceActive by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    fun releasePlayer() {
        val mp = mediaPlayerRef
        mediaPlayerRef = null
        val surface = surfaceRef
        surfaceRef = null
        runCatching {
            if (mp != null) {
                if (mp.isPlaying) {
                    mp.stop()
                }
                mp.release()
            }
        }
        runCatching {
            surface?.release()
        }
    }

    fun togglePlayback() {
        val mp = mediaPlayerRef ?: return
        if (!isPrepared || hasError) return
        runCatching {
            if (isCompleted) {
                mp.seekTo(0)
                mp.start()
                isCompleted = false
                isPlaying = true
                currentMs = 0
            } else if (mp.isPlaying) {
                mp.pause()
                isPlaying = false
            } else {
                mp.start()
                isPlaying = true
            }
        }
    }

    DisposableEffect(threat.id) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val mxResult = engine?.setLanguage(Locale("es", "MX"))
                if (mxResult == TextToSpeech.LANG_MISSING_DATA || mxResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.setLanguage(Locale("es", "ES"))
                }
                engine?.setSpeechRate(0.98f)
                engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        mainHandler.post { isVoiceActive = false }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post { isVoiceActive = false }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        mainHandler.post { isVoiceActive = false }
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        mainHandler.post { isVoiceActive = false }
                    }
                })
                mainHandler.post { ttsReady = true }
            }
        }
        ttsEngine = engine
        onDispose {
            runCatching {
                engine?.stop()
                engine?.shutdown()
            }
            ttsEngine = null
            isVoiceActive = false
            releasePlayer()
        }
    }

    DisposableEffect(threat.id, reloadKey) {
        onDispose {
            releasePlayer()
        }
    }

    DisposableEffect(lifecycleOwner, threat.id, reloadKey) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                runCatching {
                    val mp = mediaPlayerRef
                    if (mp != null && isPrepared && mp.isPlaying) {
                        mp.pause()
                    }
                }
                isPlaying = false
                runCatching {
                    ttsEngine?.stop()
                }
                isVoiceActive = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(isPlaying, isPrepared, isSeeking, mediaPlayerRef) {
        while (isPlaying && isPrepared) {
            val mp = mediaPlayerRef
            if (mp != null && !isSeeking) {
                runCatching {
                    if (mp.isPlaying) {
                        currentMs = mp.currentPosition.coerceAtLeast(0)
                        if (mp.duration > 0) durationMs = mp.duration
                    }
                }
            }
            delay(200L)
        }
    }

    val severityColor = when (threat.severity) {
        ThreatSeverity.CRITICA -> colors.securityRed
        ThreatSeverity.ALTA -> colors.securityAmber
        ThreatSeverity.MEDIA -> colors.accent
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceElevated,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header con logo de la amenaza y nivel de riesgo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ThreatEmblem(
                    threatId = threat.id,
                    accentColor = threat.accentColor,
                    size = 48.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = threat.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = threat.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(severityColor.copy(alpha = 0.16f))
                        .border(1.dp, severityColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = threat.severity.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = severityColor
                    )
                }
            }

            // Reproductor MP4 integrado 100% offline (16:9) basado en TextureView + MediaPlayer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0B1220))
                    .border(1.dp, threat.accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color(0xFF0B1220))
                        .clickable(enabled = isPrepared && !hasError) { togglePlayback() },
                    contentAlignment = Alignment.Center
                ) {
                    key(threat.id, reloadKey) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                isPrepared = false
                                isPlaying = false
                                isCompleted = false
                                hasError = false
                                currentMs = 0

                                fun initPlayerForSurface(surfaceTexture: SurfaceTexture) {
                                    if (mediaPlayerRef != null) return
                                    val surface = Surface(surfaceTexture)
                                    surfaceRef = surface
                                    val mp = MediaPlayer()
                                    mediaPlayerRef = mp

                                    val prepared = runCatching {
                                        mp.setAudioAttributes(
                                            AudioAttributes.Builder()
                                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                                .build()
                                        )
                                        ctx.resources.openRawResourceFd(threat.videoResId).use { afd ->
                                            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                        }
                                        mp.setSurface(surface)
                                        mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT)
                                        mp.setOnPreparedListener { player ->
                                            mainHandler.post {
                                                if (mediaPlayerRef !== player) return@post
                                                durationMs = player.duration.coerceAtLeast(1000)
                                                isPrepared = true
                                                hasError = false
                                                isCompleted = false
                                                isPlaying = true
                                                runCatching { player.start() }
                                            }
                                        }
                                        mp.setOnCompletionListener { player ->
                                            mainHandler.post {
                                                if (mediaPlayerRef !== player) return@post
                                                isPlaying = false
                                                isCompleted = true
                                                currentMs = durationMs
                                            }
                                        }
                                        mp.setOnErrorListener { player, _, _ ->
                                            mainHandler.post {
                                                if (mediaPlayerRef === player) {
                                                    releasePlayer()
                                                }
                                                hasError = true
                                                isPrepared = false
                                                isPlaying = false
                                            }
                                            true
                                        }
                                        mp.prepareAsync()
                                    }
                                    if (prepared.isFailure) {
                                        releasePlayer()
                                        hasError = true
                                        isPrepared = false
                                        isPlaying = false
                                    }
                                }

                                TextureView(ctx).apply {
                                    isOpaque = true
                                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                        override fun onSurfaceTextureAvailable(
                                            surfaceTexture: SurfaceTexture,
                                            width: Int,
                                            height: Int
                                        ) {
                                            initPlayerForSurface(surfaceTexture)
                                        }

                                        override fun onSurfaceTextureSizeChanged(
                                            surfaceTexture: SurfaceTexture,
                                            width: Int,
                                            height: Int
                                        ) = Unit

                                        override fun onSurfaceTextureDestroyed(
                                            surfaceTexture: SurfaceTexture
                                        ): Boolean {
                                            releasePlayer()
                                            isPrepared = false
                                            isPlaying = false
                                            return true
                                        }

                                        override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                                    }
                                    if (isAvailable) {
                                        surfaceTexture?.let { initPlayerForSurface(it) }
                                    }
                                }
                            }
                        )
                    }

                    if (!isPrepared && !hasError) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xCC0B1220)),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = colors.accent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Cargando video offline...",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }

                    if (hasError) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xEB0B1220))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = colors.securityAmber,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "No se pudo cargar el video",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFE2E8F0)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    releasePlayer()
                                    hasError = false
                                    isPrepared = false
                                    isPlaying = false
                                    isCompleted = false
                                    currentMs = 0
                                    reloadKey += 1
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.accent,
                                    contentColor = Color(0xFF0B1220)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Replay,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Reintentar",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                // Barra de progreso interactiva + controles
                val progress = if (durationMs > 0) (currentMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
                Slider(
                    value = progress,
                    onValueChange = { fraction ->
                        isSeeking = true
                        val targetMs = (fraction * durationMs).toInt().coerceIn(0, durationMs)
                        currentMs = targetMs
                        if (isPrepared && !hasError) {
                            runCatching { mediaPlayerRef?.seekTo(targetMs) }
                        }
                    },
                    onValueChangeFinished = {
                        isSeeking = false
                        if (isCompleted && currentMs < durationMs - 250) {
                            isCompleted = false
                        }
                    },
                    enabled = isPrepared && !hasError,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.accent,
                        activeTrackColor = colors.accent,
                        inactiveTrackColor = Color(0xFF1E293B),
                        disabledThumbColor = Color(0xFF475569),
                        disabledActiveTrackColor = Color(0xFF334155),
                        disabledInactiveTrackColor = Color(0xFF1E293B)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .height(28.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { togglePlayback() },
                        enabled = isPrepared && !hasError,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = Color(0xFF0B1220)
                        )
                    ) {
                        Icon(
                            imageVector = when {
                                isCompleted -> Icons.Outlined.Replay
                                isPlaying -> Icons.Outlined.Pause
                                else -> Icons.Outlined.PlayArrow
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when {
                                isCompleted -> "Repetir"
                                isPlaying -> "Pausar"
                                else -> "Reproducir"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            if (!ttsReady) return@OutlinedButton
                            if (isVoiceActive) {
                                ttsEngine?.stop()
                                isVoiceActive = false
                            } else {
                                ttsEngine?.speak(
                                    threat.narrationScript,
                                    TextToSpeech.QUEUE_FLUSH,
                                    null,
                                    "centinela_threat_${threat.id}"
                                )
                                isVoiceActive = true
                            }
                        },
                        enabled = ttsReady,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isVoiceActive) colors.accent else colors.surfaceBorder
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isVoiceActive) colors.accentSurface else Color.Transparent,
                            contentColor = if (isVoiceActive) colors.accent else Color(0xFFE2E8F0)
                        )
                    ) {
                        Icon(
                            imageVector = if (isVoiceActive) Icons.Outlined.VolumeOff else Icons.Outlined.RecordVoiceOver,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isVoiceActive) "Silenciar voz" else "Narrar en voz",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "${formatMs(currentMs)} / ${formatMs(durationMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            // Resumen estructurado debajo del video
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceCard)
                    .border(1.dp, colors.surfaceBorder, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "¿QUÉ ES EN PALABRAS SIMPLES?",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                    color = colors.accent
                )
                Text(
                    text = threat.whatIs,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.accentSurface)
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "EJEMPLO REAL",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.accent
                        )
                        Text(
                            text = threat.simpleExample,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            // Por qué importa y riesgos
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceCard)
                    .border(1.dp, colors.securityRed.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "¿POR QUÉ IMPORTA Y QUÉ RIESGOS TIENE?",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                    color = colors.securityRed
                )
                Text(
                    text = threat.whyItMatters,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary
                )
                threat.risks.forEach { risk ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = severityColor,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp)
                        )
                        Text(
                            text = risk,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            // Cómo protegerte
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceCard)
                    .border(1.dp, colors.securityGreen.copy(alpha = 0.38f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "¿CÓMO PROTEGERTE EN ANDROID?",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                    color = colors.securityGreen
                )
                threat.howToProtect.forEachIndexed { idx, step ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(colors.securityGreen.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = colors.securityGreen,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

private fun formatMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val mins = totalSec / 60
    val secs = totalSec % 60
    return "%d:%02d".format(mins, secs)
}
