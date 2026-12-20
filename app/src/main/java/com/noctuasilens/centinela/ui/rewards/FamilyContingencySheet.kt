package com.noctuasilens.centinela.ui.rewards

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Share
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

@Composable
private fun localizedFamilyRules(): List<Pair<String, String>> = listOf(
    tr(
        "Palabra clave familiar contra estafas",
        "Family safe word against scams"
    ) to tr(
        "Acuerden una palabra o pregunta secreta que solo conozca la familia. Si alguien llama pidiendo dinero urgente (incluso con voz clonada por IA), pidan la clave antes de actuar.",
        "Agree on a secret word or question known only to your family. If someone calls asking for urgent money (even with an AI-cloned voice), ask for the safe word before acting."
    ),
    tr(
        "PIN de verificación en WhatsApp",
        "WhatsApp verification PIN"
    ) to tr(
        "Activen la verificación en dos pasos (6 dígitos) en WhatsApp para toda la familia: evita el secuestro de cuentas por robo de código SMS.",
        "Enable two-step verification (6 digits) in WhatsApp for the whole family: it prevents account hijacking via stolen SMS codes."
    ),
    tr(
        "Regla de oro ante códigos y bancos",
        "Golden rule for codes and banks"
    ) to tr(
        "Ningún banco, familiar ni soporte técnico legítimo pedirá jamás un código que llegó por SMS ni instalar apps de control remoto.",
        "No legitimate bank, family member, or tech support will ever ask for an SMS code or ask you to install remote-control apps."
    ),
    tr(
        "Contactos y números bancarios en papel",
        "Contacts and bank numbers on paper"
    ) to tr(
        "Tengan anotados fuera del teléfono los teléfonos de bloqueo de tarjetas y operadora móvil para actuar en menos de 5 minutos ante un robo.",
        "Write down card-blocking and mobile carrier phone numbers outside your phone so you can act in under 5 minutes if it is stolen."
    ),
    tr(
        "Revisión periódica de higiene digital",
        "Regular digital hygiene checkup"
    ) to tr(
        "Una vez al mes, revisen juntos apps desconocidas, actualizaciones pendientes y copias de seguridad de fotos importantes.",
        "Once a month, review unknown apps, pending updates, and backups of important photos together."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyContingencySheet(
    onDismiss: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val familyRules = localizedFamilyRules()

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
                text = tr("MENTORÍA · NIVEL GRAN BÚHO", "MENTORSHIP · GRAND OWL LEVEL"),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.accent
            )
            Text(
                text = tr(
                    "Protocolo de Contingencia Familiar",
                    "Family Contingency Protocol"
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Text(
                text = tr(
                    "La ciberseguridad se multiplica cuando se comparte. Comparte estas 5 reglas clave con tu familia para prevenir estafas y emergencias digitales.",
                    "Cybersecurity multiplies when shared. Share these 5 key rules with your family to prevent scams and digital emergencies."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            HorizontalDivider(color = colors.surfaceBorder)

            familyRules.forEachIndexed { index, (title, body) ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.surfaceBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${index + 1}. $title",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedButton(
                onClick = {
                    val shareText = buildString {
                        appendLine(
                            trSync(
                                "PROTOCOLO FAMILIAR DE CIBERSEGURIDAD · Centinela (by Noctua Security)",
                                "FAMILY CYBERSECURITY PROTOCOL · Centinela (by Noctua Security)",
                                lang
                            )
                        )
                        appendLine()
                        familyRules.forEachIndexed { idx, (t, b) ->
                            appendLine("${idx + 1}. $t: $b")
                            appendLine()
                        }
                        append(
                            trSync(
                                "“La sabiduría es tu mejor defensa” · https://racostam4.github.io/Centinela/",
                                "“Wisdom is your best defense” · https://racostam4.github.io/Centinela/",
                                lang
                            )
                        )
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_SUBJECT,
                            trSync(
                                "Protocolo Familiar de Seguridad Digital",
                                "Family Digital Security Protocol",
                                lang
                            )
                        )
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(
                        Intent.createChooser(
                            intent,
                            trSync(
                                "Compartir protocolo familiar",
                                "Share family protocol",
                                lang
                            )
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = colors.accentSurface,
                    contentColor = colors.accent
                )
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(tr("Compartir guía con mi familia", "Share guide with my family"))
            }
        }
    }
}
