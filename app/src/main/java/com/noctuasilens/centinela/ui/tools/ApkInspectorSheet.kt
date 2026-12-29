package com.noctuasilens.centinela.ui.tools

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.core.inspector.ApkInspectionResult
import com.noctuasilens.centinela.core.inspector.ApkRiskLevel
import com.noctuasilens.centinela.core.inspector.ApkRiskScorer
import com.noctuasilens.centinela.core.inspector.ApkSecurityInspector
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.designsystem.noctuaPressScale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApkInspectorSheet(
    onDismiss: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    val context = LocalContext.current
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isInspecting by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<ApkInspectionResult?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val apkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isInspecting = true
        errorMessage = null
        scope.launch {
            val inspection = ApkSecurityInspector.inspect(context, uri)
            inspection
                .onSuccess { result = it }
                .onFailure {
                    result = null
                    errorMessage = it.localizedMessage ?: if (isEnglish) {
                        "Could not analyze the APK file."
                    } else {
                        "No se pudo analizar el archivo APK."
                    }
                }
            isInspecting = false
        }
    }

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
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = tr("Inspector APK local", "Local APK Inspector"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = tr(
                        "Selecciona un archivo .apk para auditar permisos, bandera debuggable y huella SHA-256 sin salir del dispositivo.",
                        "Pick an .apk file to inspect permissions, debuggable flag, and SHA-256 signature entirely offline."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            Button(
                onClick = {
                    apkPicker.launch(arrayOf("application/vnd.android.package-archive"))
                },
                enabled = !isInspecting,
                modifier = Modifier
                    .fillMaxWidth()
                    .noctuaPressScale(),
                shape = shapes.control,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (result == null) {
                        tr("Seleccionar archivo .apk", "Select .apk file")
                    } else {
                        tr("Analizar otro .apk", "Inspect another .apk")
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (isInspecting) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = colors.accent,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = tr("Analizando APK localmente...", "Inspecting APK locally..."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            errorMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.surface)
                        .background(colors.securityRed.copy(alpha = 0.10f))
                        .border(1.dp, colors.securityRed.copy(alpha = 0.35f), shapes.surface)
                        .padding(12.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.securityRed
                    )
                }
            }

            result?.let { info ->
                val (riskColor, riskIcon, riskLabel) = when (info.riskLevel) {
                    ApkRiskLevel.LOW -> Triple(
                        colors.securityGreen,
                        Icons.Outlined.VerifiedUser,
                        tr("Riesgo BAJO", "LOW Risk")
                    )
                    ApkRiskLevel.MEDIUM -> Triple(
                        colors.securityAmber,
                        Icons.Outlined.WarningAmber,
                        tr("Riesgo MEDIO", "MEDIUM Risk")
                    )
                    ApkRiskLevel.HIGH -> Triple(
                        colors.securityRed,
                        Icons.Outlined.ErrorOutline,
                        tr("Riesgo ALTO", "HIGH Risk")
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.surface)
                        .background(riskColor.copy(alpha = 0.10f))
                        .border(1.dp, riskColor.copy(alpha = 0.35f), shapes.surface)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = riskIcon,
                        contentDescription = riskLabel,
                        tint = riskColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$riskLabel · ${info.riskScore}/100",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = riskColor
                        )
                        Text(
                            text = info.fileName,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.surface)
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.surfaceBorder, shapes.surface)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ApkMetaRow(tr("Paquete", "Package"), info.packageName)
                    ApkMetaRow(tr("Versión", "Version"), "${info.versionName} (${info.versionCode})")
                    ApkMetaRow("SDK (min / target)", "${info.minSdk} / ${info.targetSdk}")
                    ApkMetaRow(
                        "DEBUGGABLE",
                        if (info.isDebuggable) tr("SÍ (Riesgo)", "YES (Risk)") else tr("No", "No")
                    )
                    ApkMetaRow(
                        "INTERNET",
                        if (info.requestsInternet) tr("Solicitado", "Requested") else tr("No solicitado", "Not requested")
                    )
                    ApkMetaRow(
                        tr("Permisos totales", "Total permissions"),
                        info.allPermissionsCount.toString()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr("Factores detectados", "Detected factors"),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accent
                    )
                    val reasons = if (isEnglish) info.riskReasonsEn else info.riskReasonsEs
                    reasons.forEach { reason ->
                        Text(
                            text = "• $reason",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                }

                if (info.dangerousPermissions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = tr(
                                "Permisos sensibles (${info.dangerousPermissions.size})",
                                "Sensitive permissions (${info.dangerousPermissions.size})"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.securityAmber
                        )
                        info.dangerousPermissions.forEach { perm ->
                            Text(
                                text = "• ${ApkRiskScorer.shortPermissionName(perm)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                HorizontalDivider(color = colors.subtleDivider, thickness = 0.75.dp)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr("Certificado SHA-256", "Certificate SHA-256"),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accent
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.surface)
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.surfaceBorder, shapes.surface)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = info.certSha256,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = colors.textPrimary
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = shapes.control,
                border = BorderStroke(1.dp, colors.surfaceBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textSecondary)
            ) {
                Text(text = tr("Cerrar", "Close"))
            }
        }
    }
}

@Composable
private fun ApkMetaRow(label: String, value: String) {
    val colors = CentinelaThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textMuted
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary
        )
    }
}
