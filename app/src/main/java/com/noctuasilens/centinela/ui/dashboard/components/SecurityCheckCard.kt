package com.noctuasilens.centinela.ui.dashboard.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AppBlocking
import androidx.compose.material.icons.outlined.BluetoothSearching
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.designsystem.NoctuaListRow
import com.noctuasilens.core.design.designsystem.NoctuaPersonality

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
fun SecurityCheckRow(
    check: SecurityCheck,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val isTactical = NoctuaThemeTokens.personality == NoctuaPersonality.TACTICAL
    val statusDotColor = when (check.status) {
        CheckStatus.SECURE -> colors.securityGreen
        CheckStatus.WARNING, CheckStatus.UNKNOWN -> colors.securityAmber
        CheckStatus.DANGER -> colors.securityRed
    }
    val trailingPoints = if (check.earnedPoints != null && check.resolvedEarnedPoints < check.pointsWeight) {
        "${check.resolvedEarnedPoints}/${check.pointsWeight} pts"
    } else {
        "${check.pointsWeight} pts"
    }

    NoctuaListRow(
        title = check.title,
        subtitle = if (isTactical) check.shortDescription else null,
        modifier = modifier,
        icon = iconForCheck(check),
        iconTint = if (isTactical) colors.textPrimary.copy(alpha = 0.85f) else colors.textSecondary,
        statusDotColor = statusDotColor,
        isProtectedStatus = check.isProtected,
        trailingText = if (isTactical) null else trailingPoints,
        trailingTextColor = colors.textSecondary,
        showChevron = true,
        onClick = onClick
    )
}
