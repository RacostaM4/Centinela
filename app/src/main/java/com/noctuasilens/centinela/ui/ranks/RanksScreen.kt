package com.noctuasilens.centinela.ui.ranks

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AppShortcut
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.core.rewards.WallpaperGenerator
import com.noctuasilens.centinela.core.security.AuditEngine
import com.noctuasilens.centinela.data.preferences.ThemeMode
import com.noctuasilens.centinela.data.preferences.UserProgress
import com.noctuasilens.centinela.domain.model.AuditReport
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RankReward
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.RewardKind
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.domain.model.calculateGlobalStanding
import com.noctuasilens.centinela.domain.model.rewardsForRank
import com.noctuasilens.centinela.ui.dashboard.components.CheckDetailSheet
import com.noctuasilens.centinela.ui.dashboard.components.iconForCheck
import com.noctuasilens.centinela.ui.ranks.components.RankEmblem
import com.noctuasilens.centinela.ui.rewards.AppIconSwitcherSheet
import com.noctuasilens.centinela.ui.rewards.EmergencyProtocolSheet
import com.noctuasilens.centinela.ui.rewards.ExifCleanerSheet
import com.noctuasilens.centinela.ui.rewards.FamilyContingencySheet
import com.noctuasilens.centinela.ui.rewards.PasswordGeneratorSheet
import com.noctuasilens.centinela.ui.rewards.RankCardPreviewSheet
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.designsystem.NoctuaGroupedSurface
import com.noctuasilens.core.design.designsystem.NoctuaListRow
import com.noctuasilens.core.design.designsystem.NoctuaMotion
import com.noctuasilens.core.design.designsystem.NoctuaPersonality
import com.noctuasilens.core.design.designsystem.NoctuaSectionHeader
import com.noctuasilens.core.design.designsystem.NoctuaSurfaceDivider
import com.noctuasilens.core.design.designsystem.NoctuaThinProgressBar
import com.noctuasilens.core.design.designsystem.rememberAnimationsEnabled
import com.noctuasilens.core.design.designsystem.rememberNoctuaHaptics
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RanksScreen(
    currentRank: UserRank,
    report: AuditReport?,
    progress: UserProgress,
    activeThemeMode: ThemeMode,
    onApplyTheme: (ThemeMode) -> Unit,
    onRemedyClick: (Context, RemedyAction.OpenSettings) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberNoctuaHaptics()
    val animationsEnabled = rememberAnimationsEnabled()
    val isTactical = NoctuaThemeTokens.personality == NoctuaPersonality.TACTICAL
    val standing = calculateGlobalStanding(report, lang)

    val liveCompletedLevel = report?.let { AuditEngine.resolveCompletedRankLevel(it.checks) } ?: 0
    val effectiveCompletedLevel = maxOf(liveCompletedLevel, progress.highestCompletedRankLevel)
    val heroRank = if (effectiveCompletedLevel >= 1) {
        UserRank.fromLevel(effectiveCompletedLevel)
    } else {
        UserRank.POLLUELO
    }

    var selectedRankForSheet by remember { mutableStateOf<UserRank?>(null) }
    var selectedCheckId by remember { mutableStateOf<String?>(null) }
    var showStandingInfo by remember { mutableStateOf(false) }

    var showPasswordGenerator by remember { mutableStateOf(false) }
    var showEmergencyProtocol by remember { mutableStateOf(false) }
    var showExifCleaner by remember { mutableStateOf(false) }
    var showIconSwitcher by remember { mutableStateOf(false) }
    var showFamilyProtocol by remember { mutableStateOf(false) }
    var rankCardPreviewTarget by remember { mutableStateOf<UserRank?>(null) }

    if (showPasswordGenerator) {
        PasswordGeneratorSheet(onDismiss = { showPasswordGenerator = false })
    }
    if (showEmergencyProtocol) {
        EmergencyProtocolSheet(onDismiss = { showEmergencyProtocol = false })
    }
    if (showExifCleaner) {
        ExifCleanerSheet(onDismiss = { showExifCleaner = false })
    }
    if (showIconSwitcher) {
        AppIconSwitcherSheet(onDismiss = { showIconSwitcher = false })
    }
    if (showFamilyProtocol) {
        FamilyContingencySheet(onDismiss = { showFamilyProtocol = false })
    }
    rankCardPreviewTarget?.let { targetRank ->
        RankCardPreviewSheet(
            rank = targetRank,
            standing = standing,
            onDismiss = { rankCardPreviewTarget = null }
        )
    }

    val selectedCheck = selectedCheckId?.let { id ->
        report?.checks?.firstOrNull { it.id == id }
    }
    selectedCheck?.let { check ->
        CheckDetailSheet(
            check = check,
            onDismiss = { selectedCheckId = null },
            onRemedyClick = { action -> onRemedyClick(context, action) }
        )
    }

    if (showStandingInfo) {
        ModalBottomSheet(
            onDismissRequest = { showStandingInfo = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surfaceCard,
            contentColor = colors.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(
                        "Posición global · Top ${standing.topPercent}%",
                        "Global standing · Top ${standing.topPercent}%"
                    ),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textPrimary
                )
                Text(
                    text = standing.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }
    }

    selectedRankForSheet?.let { sheetRank ->
        val sheetThreshold = AuditEngine.requiredScoreForRank(sheetRank)
        val isSheetCompleted = effectiveCompletedLevel >= sheetRank.levelNumber
        val isSheetInProgress = sheetRank.levelNumber == (effectiveCompletedLevel + 1) && !isSheetCompleted
        RankRewardsSheet(
            rank = sheetRank,
            rankThreshold = sheetThreshold,
            isUnlocked = isSheetCompleted,
            isHighlighted = isSheetCompleted || isSheetInProgress,
            activeThemeMode = activeThemeMode,
            onDismiss = { selectedRankForSheet = null },
            onRewardClick = { reward ->
                if (!isSheetCompleted) {
                    haptics.caution()
                    Toast.makeText(
                        context,
                        trSync(
                            "Alcanza $sheetThreshold% de defensa en Auditoría para desbloquear ${sheetRank.localizedTitle(lang)}",
                            "Reach $sheetThreshold% defense in Audit to unlock ${sheetRank.localizedTitle(lang)}",
                            lang
                        ),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@RankRewardsSheet
                }

                haptics.subtlePress()
                when (reward.kind) {
                    RewardKind.THEME -> {
                        reward.themeMode?.let { mode ->
                            onApplyTheme(mode)
                            Toast.makeText(
                                context,
                                trSync(
                                    "Tema '${mode.localizedLabel(lang)}' activado",
                                    "Theme '${mode.localizedLabel(lang)}' activated",
                                    lang
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    RewardKind.PASSWORD_GENERATOR -> {
                        selectedRankForSheet = null
                        showPasswordGenerator = true
                    }
                    RewardKind.EMERGENCY_PROTOCOL -> {
                        selectedRankForSheet = null
                        showEmergencyProtocol = true
                    }
                    RewardKind.SHARE_RANK_CARD -> {
                        selectedRankForSheet = null
                        rankCardPreviewTarget = sheetRank
                    }
                    RewardKind.WALLPAPER -> {
                        scope.launch {
                            val result = WallpaperGenerator.saveRankWallpaper(context, sheetRank)
                            result.onSuccess { fileName ->
                                Toast.makeText(
                                    context,
                                    trSync(
                                        "Fondo guardado en Galería/Centinela ($fileName)",
                                        "Wallpaper saved to Gallery/Centinela ($fileName)",
                                        lang
                                    ),
                                    Toast.LENGTH_LONG
                                ).show()
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    trSync(
                                        "No se pudo guardar el fondo en la galería",
                                        "Could not save wallpaper to gallery",
                                        lang
                                    ),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                    RewardKind.EXIF_CLEANER -> {
                        selectedRankForSheet = null
                        showExifCleaner = true
                    }
                    RewardKind.APP_ICON_SWITCHER -> {
                        selectedRankForSheet = null
                        showIconSwitcher = true
                    }
                    RewardKind.FAMILY_PROTOCOL -> {
                        selectedRankForSheet = null
                        showFamilyProtocol = true
                    }
                }
            }
        )
    }

    val nextRank = if (effectiveCompletedLevel < 5) {
        UserRank.fromLevel(effectiveCompletedLevel + 1)
    } else {
        UserRank.GRAN_BUHO
    }
    val targetThreshold = AuditEngine.requiredScoreForRank(nextRank)
    val currentScore = report?.securityScore ?: 0
    val maxPts = report?.maxPoints ?: 0
    val earnedPts = report?.earnedPoints ?: 0
    val requiredPts = if (maxPts > 0) ((targetThreshold * maxPts) + 99) / 100 else 0
    val missingPts = (requiredPts - earnedPts).coerceAtLeast(1)

    val goalProgress by animateFloatAsState(
        targetValue = when {
            effectiveCompletedLevel >= 5 -> 1f
            targetThreshold > 0 -> (currentScore.toFloat() / targetThreshold.toFloat()).coerceIn(0f, 1f)
            else -> 0f
        },
        animationSpec = if (animationsEnabled) NoctuaMotion.gentleSpring() else snap(),
        label = "heroGoalProgress"
    )

    val topPendingChecks: List<SecurityCheck> = report?.checks
        ?.filter { it.resolvedEarnedPoints < it.pointsWeight }
        ?.sortedByDescending { it.pointsWeight - it.resolvedEarnedPoints }
        ?.take(3)
        .orEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(
            horizontal = NoctuaThemeTokens.spacing.screenHorizontal,
            vertical = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Single Merged Hero Block (or Tactical RPG emblem hero)
        item {
            if (isTactical) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Stars row representing current rank level
                    val starCount = heroRank.levelNumber.coerceIn(1, 5)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) { idx ->
                            TacticalStarGlyph(
                                filled = idx < starCount,
                                color = colors.accent,
                                mutedColor = colors.textMuted.copy(alpha = 0.35f)
                            )
                        }
                    }

                    // Emblem with radial halo and side laurels
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(160.dp)) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        colors.accent.copy(alpha = 0.22f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.width * 0.5f
                                ),
                                radius = size.width * 0.5f,
                                center = Offset(size.width / 2f, size.height / 2f)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TacticalLaurelBranch(color = colors.accent, mirror = false)
                            RankEmblem(
                                rank = heroRank,
                                isActive = true,
                                size = 86.dp
                            )
                            TacticalLaurelBranch(color = colors.accent, mirror = true)
                        }
                    }

                    // Rank name flanked by thin horizontal rules
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(colors.accent.copy(alpha = 0.35f))
                        )
                        Text(
                            text = heroRank.localizedTitle(lang),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(colors.accent.copy(alpha = 0.35f))
                        )
                    }

                    // Standing + record + info icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val metaText = if (progress.bestSecurityScore > 0) {
                            tr(
                                "Top ${standing.topPercent}% · Récord ${progress.bestSecurityScore}%",
                                "Top ${standing.topPercent}% · Best ${progress.bestSecurityScore}%"
                            )
                        } else {
                            "Top ${standing.topPercent}%"
                        }
                        Text(
                            text = metaText,
                            style = NoctuaThemeTokens.typography.tabularMeta,
                            color = colors.textSecondary
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Button,
                                    onClick = {
                                        haptics.subtlePress()
                                        showStandingInfo = true
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = tr(
                                    "Información de posición global",
                                    "Global standing info"
                                ),
                                tint = colors.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Compact tactical progression card
                    NoctuaGroupedSurface {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (effectiveCompletedLevel >= 5) {
                                        tr("Rango máximo", "Max rank")
                                    } else {
                                        "$currentScore% → $targetThreshold%"
                                    },
                                    style = NoctuaThemeTokens.typography.metricValue,
                                    color = colors.accent
                                )
                                Text(
                                    text = if (effectiveCompletedLevel >= 5) {
                                        "Top 1%"
                                    } else {
                                        nextRank.localizedTitle(lang)
                                    },
                                    style = NoctuaThemeTokens.typography.tabularMeta,
                                    color = colors.textSecondary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceElevated)
                            ) {
                                if (goalProgress > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(goalProgress)
                                            .height(7.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(
                                                        colors.accent.copy(alpha = 0.72f),
                                                        colors.accent
                                                    )
                                                )
                                            )
                                    )
                                }
                            }

                            Text(
                                text = when {
                                    effectiveCompletedLevel >= 5 -> tr(
                                        "Todas las defensas y recompensas activas",
                                        "All defenses and rewards active"
                                    )
                                    maxPts > 0 -> tr(
                                        "Faltan +$missingPts pts para ascender",
                                        "+$missingPts pts needed to rank up"
                                    )
                                    else -> tr(
                                        "Ejecuta una auditoría para medir tu progreso",
                                        "Run an audit to measure your progress"
                                    )
                                },
                                style = NoctuaThemeTokens.typography.tabularMeta,
                                color = if (effectiveCompletedLevel >= 5) colors.securityGreen else colors.textSecondary
                            )
                        }
                    }
                }
            } else {
                NoctuaGroupedSurface {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RankEmblem(
                                rank = heroRank,
                                isActive = true,
                                size = 56.dp
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val metaText = if (progress.bestSecurityScore > 0) {
                                        tr(
                                            "Top ${standing.topPercent}% · Récord ${progress.bestSecurityScore}%",
                                            "Top ${standing.topPercent}% · Best ${progress.bestSecurityScore}%"
                                        )
                                    } else {
                                        "Top ${standing.topPercent}%"
                                    }
                                    Text(
                                        text = metaText,
                                        style = NoctuaThemeTokens.typography.tabularMeta,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable(
                                                role = Role.Button,
                                                onClick = {
                                                    haptics.subtlePress()
                                                    showStandingInfo = true
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = tr(
                                                "Información de posición global",
                                                "Global standing info"
                                            ),
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                val heroHeading = when {
                                    effectiveCompletedLevel >= 5 -> "${heroRank.localizedTitle(lang)} · Top 1%"
                                    effectiveCompletedLevel >= 1 ->
                                        "${heroRank.localizedTitle(lang)} → ${nextRank.localizedTitle(lang)} ($targetThreshold%)"
                                    else -> tr("Polluelo (25%)", "Owlet (25%)")
                                }
                                Text(
                                    text = heroHeading,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.textPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        NoctuaThinProgressBar(
                            progress = goalProgress,
                            color = if (effectiveCompletedLevel >= 5) colors.securityGreen else colors.accent
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        when {
                            effectiveCompletedLevel >= 5 -> {
                                Text(
                                    text = tr(
                                        "Todas las defensas y recompensas activas",
                                        "All defenses and rewards active"
                                    ),
                                    style = NoctuaThemeTokens.typography.tabularMeta,
                                    color = colors.securityGreen
                                )
                            }
                            maxPts > 0 -> {
                                Text(
                                    text = tr(
                                        "Faltan +$missingPts pts para ascender",
                                        "+$missingPts pts needed to rank up"
                                    ),
                                    style = NoctuaThemeTokens.typography.tabularMeta,
                                    color = colors.textSecondary
                                )
                            }
                            else -> {
                                Text(
                                    text = tr(
                                        "Ejecuta una auditoría para medir tu progreso",
                                        "Run an audit to measure your progress"
                                    ),
                                    style = NoctuaThemeTokens.typography.tabularMeta,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Highest-Impact Actions
        if (topPendingChecks.isNotEmpty()) {
            item {
                Column {
                    NoctuaSectionHeader(
                        title = if (isTactical) {
                            tr("Acciones prioritarias", "Priority actions")
                        } else {
                            tr("Acciones de mayor impacto", "Highest-impact actions")
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    NoctuaGroupedSurface {
                        topPendingChecks.forEachIndexed { index, check ->
                            val gain = (check.pointsWeight - check.resolvedEarnedPoints).coerceAtLeast(1)
                            val dotColor = when (check.status) {
                                CheckStatus.SECURE -> colors.securityGreen
                                CheckStatus.WARNING -> colors.securityAmber
                                CheckStatus.DANGER -> colors.securityRed
                                CheckStatus.UNKNOWN -> colors.textMuted
                            }
                            if (isTactical) {
                                NoctuaListRow(
                                    title = check.title,
                                    icon = iconForCheck(check),
                                    iconTint = colors.textPrimary.copy(alpha = 0.85f),
                                    trailingControl = {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(colors.accent.copy(alpha = 0.16f))
                                                .border(
                                                    1.dp,
                                                    colors.accent.copy(alpha = 0.35f),
                                                    CircleShape
                                                )
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "+$gain pts",
                                                style = NoctuaThemeTokens.typography.tabularMeta.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = colors.accent
                                            )
                                        }
                                    },
                                    onClick = { selectedCheckId = check.id }
                                )
                            } else {
                                NoctuaListRow(
                                    title = check.title,
                                    icon = iconForCheck(check),
                                    statusDotColor = dotColor,
                                    trailingText = "+$gain pts",
                                    trailingTextColor = colors.accent,
                                    onClick = { selectedCheckId = check.id }
                                )
                            }
                            if (index < topPendingChecks.lastIndex) {
                                NoctuaSurfaceDivider(startIndent = 50.dp)
                            }
                        }
                    }
                }
            }
        }

        // Rank Progression
        item {
            Column {
                NoctuaSectionHeader(
                    title = tr("Evolución de Rangos", "Rank Progression")
                )
                Spacer(modifier = Modifier.height(8.dp))
                NoctuaGroupedSurface {
                    UserRank.entries.forEachIndexed { index, rank ->
                        val rankThreshold = AuditEngine.requiredScoreForRank(rank)
                        val isCompleted = effectiveCompletedLevel >= rank.levelNumber
                        val isInProgress = rank.levelNumber == (effectiveCompletedLevel + 1) && !isCompleted
                        val isHighlighted = isCompleted || isInProgress

                        val (trailingLabel, trailingColor) = when {
                            isCompleted -> tr("Conquistado", "Achieved") to colors.securityGreen
                            isInProgress -> "$currentScore% / $rankThreshold%" to colors.textSecondary
                            else -> "$rankThreshold%" to colors.textMuted
                        }

                        NoctuaListRow(
                            title = "${rank.levelNumber}. ${rank.localizedTitle(lang)}",
                            leadingContent = {
                                RankEmblem(
                                    rank = rank,
                                    isActive = isHighlighted,
                                    size = 34.dp
                                )
                            },
                            trailingText = trailingLabel,
                            trailingTextColor = trailingColor,
                            onClick = { selectedRankForSheet = rank }
                        )

                        if (index < UserRank.entries.lastIndex) {
                            NoctuaSurfaceDivider(startIndent = 64.dp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RankRewardsSheet(
    rank: UserRank,
    rankThreshold: Int,
    isUnlocked: Boolean,
    isHighlighted: Boolean,
    activeThemeMode: ThemeMode,
    onDismiss: () -> Unit,
    onRewardClick: (RankReward) -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val lang = LocalAppLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val rewards = rewardsForRank(rank, lang)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceCard,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RankEmblem(
                    rank = rank,
                    isActive = isHighlighted,
                    size = 48.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${rank.levelNumber}. ${rank.localizedTitle(lang)}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${rank.localizedSubtitle(lang)} · ${tr("Meta", "Goal")} $rankThreshold%",
                        style = NoctuaThemeTokens.typography.tabularMeta,
                        color = if (isUnlocked) colors.securityGreen else colors.textSecondary
                    )
                }
            }

            NoctuaGroupedSurface {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GppGood,
                        contentDescription = null,
                        tint = if (isUnlocked) colors.securityGreen else colors.accent,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = shieldProtectionForRank(rank),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            if (rewards.isNotEmpty()) {
                Column {
                    NoctuaSectionHeader(
                        title = if (isUnlocked) {
                            tr("Recompensas desbloqueadas", "Unlocked rewards")
                        } else {
                            tr(
                                "Recompensas al alcanzar $rankThreshold%",
                                "Rewards at $rankThreshold%"
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    NoctuaGroupedSurface {
                        rewards.forEachIndexed { index, reward ->
                            val isThemeApplied = reward.themeMode != null && reward.themeMode == activeThemeMode
                            val rewardIcon = when (reward.kind) {
                                RewardKind.THEME -> Icons.Outlined.Palette
                                RewardKind.WALLPAPER -> Icons.Outlined.Wallpaper
                                RewardKind.PASSWORD_GENERATOR -> Icons.Outlined.Password
                                RewardKind.EMERGENCY_PROTOCOL -> Icons.Outlined.Shield
                                RewardKind.SHARE_RANK_CARD -> Icons.Outlined.Share
                                RewardKind.EXIF_CLEANER -> Icons.Outlined.CleaningServices
                                RewardKind.APP_ICON_SWITCHER -> Icons.Outlined.AppShortcut
                                RewardKind.FAMILY_PROTOCOL -> Icons.Outlined.Groups
                            }

                            val (trailingLabel, trailingColor) = when {
                                isThemeApplied -> tr("Activo", "Active") to colors.securityGreen
                                isUnlocked -> when (reward.kind) {
                                    RewardKind.THEME -> tr("Aplicar", "Apply")
                                    RewardKind.WALLPAPER -> tr("Guardar", "Save")
                                    RewardKind.SHARE_RANK_CARD -> tr("Compartir", "Share")
                                    else -> tr("Abrir", "Open")
                                } to colors.accent
                                else -> null to null
                            }

                            NoctuaListRow(
                                title = reward.title,
                                subtitle = reward.description,
                                icon = if (isUnlocked) rewardIcon else Icons.Outlined.Lock,
                                iconTint = if (isUnlocked) colors.accent else colors.textMuted,
                                statusDotColor = if (isThemeApplied) colors.securityGreen else null,
                                trailingText = trailingLabel,
                                trailingTextColor = trailingColor,
                                showChevron = isUnlocked && !isThemeApplied,
                                onClick = { onRewardClick(reward) }
                            )

                            if (index < rewards.lastIndex) {
                                NoctuaSurfaceDivider(startIndent = 50.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TacticalStarGlyph(
    filled: Boolean,
    color: Color,
    mutedColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(16.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension * 0.48f
        val innerR = outerR * 0.44f
        val path = Path()
        for (i in 0 until 10) {
            val angle = Math.toRadians((i * 36 - 90).toDouble())
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * kotlin.math.cos(angle)).toFloat()
            val y = cy + (r * kotlin.math.sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = if (filled) color else mutedColor)
    }
}

@Composable
private fun TacticalLaurelBranch(
    color: Color,
    mirror: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = 34.dp, height = 74.dp)) {
        val w = size.width
        val h = size.height
        fun fx(x: Float) = if (mirror) w - x else x
        val stem = Path().apply {
            moveTo(fx(w * 0.85f), h * 0.90f)
            quadraticBezierTo(fx(w * 0.20f), h * 0.56f, fx(w * 0.62f), h * 0.14f)
        }
        drawPath(
            path = stem,
            color = color.copy(alpha = 0.72f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        val leafPairs = listOf(
            Offset(fx(w * 0.44f), h * 0.78f) to Offset(fx(w * 0.68f), h * 0.80f),
            Offset(fx(w * 0.24f), h * 0.64f) to Offset(fx(w * 0.50f), h * 0.62f),
            Offset(fx(w * 0.18f), h * 0.46f) to Offset(fx(w * 0.44f), h * 0.46f),
            Offset(fx(w * 0.26f), h * 0.28f) to Offset(fx(w * 0.52f), h * 0.30f),
            Offset(fx(w * 0.46f), h * 0.14f) to Offset(fx(w * 0.66f), h * 0.20f)
        )
        leafPairs.forEach { (tip, base) ->
            drawLine(
                color = color,
                start = base,
                end = tip,
                strokeWidth = 2.4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun shieldProtectionForRank(rank: UserRank): String = when (rank) {
    UserRank.POLLUELO -> tr(
        "Blindaje: frena acceso físico casual por robo o extravío, extracción de archivos sin cifrar y manipulación vía cable USB.",
        "Protection: blocks casual physical access after theft or loss, extraction of unencrypted files, and USB cable tampering."
    )
    UserRank.APRENDIZ -> tr(
        "Blindaje: frena espionaje de navegación DNS por operadoras, robo por contraseñas repetidas y apps con permisos abusivos.",
        "Protection: blocks ISP DNS browsing snooping, reused-password theft, and apps with abusive permissions."
    )
    UserRank.VIGILANTE -> tr(
        "Blindaje: frena secuestro de cuentas por SIM Swapping, espionaje en redes Wi-Fi públicas e instalación de troyanos APK.",
        "Protection: blocks SIM swapping account takeovers, public Wi-Fi snooping, and trojan APK installs."
    )
    UserRank.CENTINELA -> tr(
        "Blindaje: frena lectura de códigos 2FA en pantalla bloqueada, rastreo inalámbrico BLE/NFC y alteraciones de integridad del sistema.",
        "Protection: blocks reading 2FA codes on the lock screen, BLE/NFC wireless tracking, and system integrity tampering."
    )
    UserRank.GRAN_BUHO -> tr(
        "Blindaje: frena stalkerware por abuso de accesibilidad, degradación silenciosa de defensas y ataques de ingeniería social.",
        "Protection: blocks accessibility-abusing stalkerware, silent defense degradation, and social engineering attacks."
    )
}
