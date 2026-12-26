package com.noctuasilens.centinela.ui.rewards

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.R
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.core.rewards.AppIconManager
import com.noctuasilens.centinela.core.rewards.AppIconOption
import com.noctuasilens.centinela.core.rewards.ExifCleaner
import com.noctuasilens.centinela.core.rewards.ExifInspection
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExifCleanerSheet(
    onDismiss: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var inspection by remember { mutableStateOf<ExifInspection?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
            scope.launch {
                ExifCleaner.inspect(context, uri)
                    .onSuccess { inspection = it }
                    .onFailure {
                        Toast.makeText(
                            context,
                            trSync(
                                "No se pudo analizar la imagen",
                                "Could not analyze image",
                                lang
                            ),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = tr("Arsenal · Nivel Centinela", "Arsenal · Sentinel Level"),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.accent
            )
            Text(
                text = tr("Limpiador de Metadatos EXIF", "EXIF Metadata Cleaner"),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Text(
                text = tr(
                    "Las fotos suelen guardar coordenadas GPS exactas, modelo de teléfono y fecha. Selecciona una imagen para inspeccionarla y guardar una copia 100% limpia sin alterar la original.",
                    "Photos often store exact GPS coordinates, phone model, and date. Select an image to inspect it and save a 100% clean copy without modifying the original."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            OutlinedButton(
                onClick = { pickerLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = colors.accentSurface,
                    contentColor = colors.accent
                )
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (selectedUri == null) {
                        tr("Seleccionar foto de la galería", "Select photo from gallery")
                    } else {
                        tr("Elegir otra foto", "Choose another photo")
                    }
                )
            }

            inspection?.let { result ->
                HorizontalDivider(color = colors.surfaceBorder)
                val items = result.localizedFoundItems(lang)
                val statusColor = if (items.isEmpty()) colors.securityGreen else colors.securityRed

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusColor.copy(alpha = 0.08f))
                        .border(1.dp, statusColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (items.isEmpty()) {
                                tr(
                                    "Sin metadatos sensibles detectados",
                                    "No sensitive metadata detected"
                                )
                            } else {
                                tr(
                                    "Metadatos ocultos encontrados (${items.size}):",
                                    "Hidden metadata found (${items.size}):"
                                )
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = statusColor
                        )
                        if (items.isEmpty()) {
                            Text(
                                text = tr(
                                    "Esta imagen no contiene coordenadas GPS ni modelo de cámara visibles en EXIF. Aun así puedes generar una copia re-codificada limpia.",
                                    "This image contains no visible GPS coordinates or camera model in EXIF. You can still generate a clean re-encoded copy."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        } else {
                            items.forEach { tag ->
                                Text(
                                    text = "• $tag",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = statusColor
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        val uri = selectedUri ?: return@OutlinedButton
                        isProcessing = true
                        scope.launch {
                            ExifCleaner.cleanAndSaveCopy(context, uri)
                                .onSuccess { fileName ->
                                    Toast.makeText(
                                        context,
                                        trSync(
                                            "Copia limpia guardada en Galería/Centinela ($fileName)",
                                            "Clean copy saved to Gallery/Centinela ($fileName)",
                                            lang
                                        ),
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                                .onFailure {
                                    Toast.makeText(
                                        context,
                                        trSync(
                                            "No se pudo guardar la copia limpia",
                                            "Could not save clean copy",
                                            lang
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            isProcessing = false
                        }
                    },
                    enabled = !isProcessing,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.securityGreen.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.securityGreen.copy(alpha = 0.12f),
                        contentColor = colors.securityGreen
                    )
                ) {
                    Icon(Icons.Outlined.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isProcessing) {
                            tr("Limpiando...", "Cleaning...")
                        } else {
                            tr("Limpiar y guardar copia segura", "Clean and save safe copy")
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppIconSwitcherSheet(
    onDismiss: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var currentOption by remember { mutableStateOf(AppIconManager.getCurrentIcon(context)) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = tr(
                    "Privacidad física · Nivel Centinela",
                    "Physical privacy · Sentinel Level"
                ),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.accent
            )
            Text(
                text = tr(
                    "Selector de Ícono y Modo Discreto",
                    "App Icon & Discreet Mode Selector"
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Text(
                text = tr(
                    "Elige cómo aparece Centinela en tu pantalla de inicio. Android puede tardar unos segundos en actualizar el ícono del lanzador.",
                    "Choose how Centinela appears on your home screen. Android may take a few seconds to update the launcher icon."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            HorizontalDivider(color = colors.surfaceBorder)

            AppIconOption.entries.forEach { option ->
                val selected = option == currentOption
                val iconRes = when (option) {
                    AppIconOption.DEFAULT -> R.drawable.ic_launcher_foreground
                    AppIconOption.GOLD -> R.drawable.ic_launcher_gold_foreground
                    AppIconOption.DISCREET -> R.drawable.ic_launcher_discreet_foreground
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.accentSurface else colors.surfaceElevated)
                        .border(
                            1.dp,
                            if (selected) colors.accent.copy(alpha = 0.5f) else colors.surfaceBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            AppIconManager.applyIcon(context, option)
                            currentOption = option
                            Toast.makeText(
                                context,
                                trSync(
                                    "Ícono '${option.localizedTitle(lang)}' aplicado",
                                    "Icon '${option.localizedTitle(lang)}' applied",
                                    lang
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0A1624)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = iconRes),
                            contentDescription = option.localizedTitle(lang),
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.localizedTitle(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = option.localizedDescription(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }

                    if (selected) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = tr("Activo", "Active"),
                            tint = colors.securityGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
