package com.noctuasilens.centinela.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AppBlocking
import androidx.compose.material.icons.outlined.BluetoothSearching
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.EnhancedEncryption
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.PhonelinkLock
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.VpnLock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

/**
 * Devuelve un ícono claramente identificable para cada control de seguridad.
 */
fun iconForCheck(check: SecurityCheck): ImageVector = when (check.id) {
    "screen_lock" -> Icons.Outlined.PhonelinkLock
    "storage_encryption" -> Icons.Outlined.EnhancedEncryption
    "adb_debugging" -> Icons.Outlined.Usb
    "security_patch" -> Icons.Outlined.SystemUpdate
    "auto_lock_timeout" -> Icons.Outlined.LockClock
    "private_dns" -> Icons.Outlined.Dns
    "sensitive_permissions" -> Icons.Outlined.AppBlocking
    "password_manager" -> Icons.Outlined.Password
    "vpn_tunnel" -> Icons.Outlined.VpnLock
    "authenticator_2fa" -> Icons.Outlined.Key
    "unknown_sources" -> Icons.Outlined.InstallMobile
    "system_integrity" -> Icons.Outlined.AdminPanelSettings
    "lockscreen_privacy" -> Icons.Outlined.NotificationsOff
    "wireless_surface" -> Icons.Outlined.BluetoothSearching
    "accessibility_guard" -> Icons.Outlined.AccessibilityNew
    "audit_habit" -> Icons.Outlined.EventRepeat
    "private_browser" -> Icons.Outlined.Language
    "private_keyboard" -> Icons.Outlined.Keyboard
    "encrypted_storage" -> Icons.Outlined.CloudDone
    else -> when (check.category) {
        CheckCategory.PHYSICAL_DEVICE, CheckCategory.SESSION_TIMEOUT -> Icons.Outlined.PhonelinkLock
        CheckCategory.STORAGE_ENCRYPTION -> Icons.Outlined.EnhancedEncryption
        CheckCategory.NETWORK_PRIVACY, CheckCategory.NETWORK_TUNNEL -> Icons.Outlined.VpnLock
        else -> Icons.Outlined.AdminPanelSettings
    }
}

@Composable
fun SecurityCheckCard(
    check: SecurityCheck,
    onCardClick: () -> Unit,
    onRemedyClick: (RemedyAction.OpenSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val (statusColor, statusText) = when (check.status) {
        CheckStatus.SECURE -> colors.securityGreen to tr("Protegido", "Protected")
        CheckStatus.WARNING -> colors.securityAmber to tr("Atención", "Warning")
        CheckStatus.DANGER -> colors.securityRed to tr("Riesgo", "Risk")
        CheckStatus.UNKNOWN -> colors.textMuted to tr("Sin datos", "No data")
    }
    val checkIcon = iconForCheck(check)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceCard)
            .border(1.dp, colors.surfaceBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onCardClick)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(statusColor.copy(alpha = 0.13f))
                    .border(1.dp, statusColor.copy(alpha = 0.28f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = checkIcon,
                    contentDescription = check.title,
                    tint = statusColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = check.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(statusColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        val ptsLabel = if (check.earnedPoints != null) {
                            "$statusText · ${check.resolvedEarnedPoints}/${check.pointsWeight} pts"
                        } else {
                            "$statusText · ${check.pointsWeight} pts"
                        }
                        Text(
                            text = ptsLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = check.shortDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = tr("Ver guía", "View guide"),
                tint = colors.textMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        if (check.status != CheckStatus.SECURE && check.remedyAction is RemedyAction.OpenSettings) {
            val action = check.remedyAction
            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = { onRemedyClick(action) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = action.label,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
