package com.noctuasilens.centinela.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import com.noctuasilens.core.design.NoctuaPrimaryButton
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.designsystem.NoctuaGroupedSurface
import com.noctuasilens.core.design.designsystem.NoctuaHalftoneBackground
import com.noctuasilens.core.design.designsystem.NoctuaListRow
import com.noctuasilens.core.design.designsystem.NoctuaSurfaceDivider
import com.noctuasilens.core.design.designsystem.rememberNoctuaHaptics
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onStartTour: () -> Unit,
    onSkip: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    val currentLang = LocalAppLanguage.current
    val haptics = rememberNoctuaHaptics()
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 2 })
    val isLastPage = pagerState.currentPage == 1

    NoctuaHalftoneBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CENTINELA",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    ),
                    color = colors.accent
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(shapes.control)
                            .background(colors.surfaceCard)
                            .border(1.dp, colors.surfaceBorder, shapes.control)
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        AppLanguage.entries.forEach { option ->
                            val selected = currentLang == option
                            Box(
                                modifier = Modifier
                                    .clip(shapes.micro)
                                    .background(if (selected) colors.accentSurface else colors.surfaceCard)
                                    .clickable {
                                        haptics.subtlePress()
                                        onLanguageChange(option)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = option.code.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) colors.accent else colors.textMuted
                                )
                            }
                        }
                    }

                    TextButton(
                        onClick = {
                            haptics.subtlePress()
                            onSkip()
                        }
                    ) {
                        Text(
                            text = tr("Omitir", "Skip"),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textMuted
                        )
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                if (page == 0) {
                    WelcomeIdentityPage()
                } else {
                    WelcomeProtectionPage()
                }
            }

            // Page indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(2) { idx ->
                    val active = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (active) 24.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) colors.accent else colors.surfaceBorder)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            NoctuaPrimaryButton(
                text = if (isLastPage) {
                    tr("Iniciar recorrido guiado", "Start guided tour")
                } else {
                    tr("Siguiente", "Next")
                },
                onClick = {
                    if (isLastPage) {
                        onStartTour()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(1) }
                    }
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (isLastPage) {
                TextButton(
                    onClick = {
                        haptics.subtlePress()
                        onSkip()
                    }
                ) {
                    Text(
                        text = tr("Omitir por ahora", "Skip for now"),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textMuted
                    )
                }
            } else {
                Text(
                    text = "by Noctua Security",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun WelcomeIdentityPage() {
    val colors = CentinelaThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OnboardingIconBadge(Icons.Outlined.Lock)

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = tr("Qué es Centinela", "What is Centinela"),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = tr(
                "Auditoría de seguridad y privacidad 100% local en tu dispositivo.",
                "A 100% local security and privacy audit right on your device."
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        NoctuaGroupedSurface {
            NoctuaListRow(
                title = tr("Sin permiso de Internet", "No Internet permission"),
                subtitle = tr("Ningún dato sale de tu teléfono.", "No data ever leaves your phone."),
                icon = Icons.Outlined.Lock,
                iconTint = colors.accent,
                showChevron = false
            )
            NoctuaSurfaceDivider(startIndent = 50.dp)
            NoctuaListRow(
                title = tr("Sin cuentas ni rastreo", "No accounts or tracking"),
                subtitle = tr("Todo ocurre en tu Android.", "Everything runs locally on Android."),
                icon = Icons.Outlined.VerifiedUser,
                iconTint = colors.accent,
                showChevron = false
            )
        }
    }
}

@Composable
private fun WelcomeProtectionPage() {
    val colors = CentinelaThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OnboardingIconBadge(Icons.Outlined.Shield)

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = tr("Cómo te protege", "How it protects you"),
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = tr(
                "Mejora tu postura real paso a paso con controles verificados y aprendizaje offline.",
                "Strengthen your real security posture step by step with verified checks and offline guides."
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        NoctuaGroupedSurface {
            NoctuaListRow(
                title = tr("19 controles reales", "19 real checks"),
                subtitle = tr("Sube de rango al blindar tu equipo.", "Rank up as you harden your device."),
                icon = Icons.Outlined.Shield,
                iconTint = colors.accent,
                showChevron = false
            )
            NoctuaSurfaceDivider(startIndent = 50.dp)
            NoctuaListRow(
                title = tr("13 videoguías offline", "13 offline video guides"),
                subtitle = tr("Aprende en Sabiduría sin conexión.", "Learn inside Wisdom with zero internet."),
                icon = Icons.Outlined.PlayCircleOutline,
                iconTint = colors.accent,
                showChevron = false
            )
        }
    }
}

@Composable
private fun OnboardingIconBadge(icon: ImageVector) {
    val colors = CentinelaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    Box(
        modifier = Modifier
            .size(92.dp)
            .clip(shapes.surface)
            .background(colors.accentSurface)
            .border(BorderStroke(1.5.dp, colors.accent.copy(alpha = 0.4f)), shapes.surface),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(42.dp)
        )
    }
}
