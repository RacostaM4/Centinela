package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.data.preferences.AppPreferences
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Gran Búho): Hábito de Auditoría Continua
 * Criterio: Confirma constancia real en higiene digital (>= 3 días distintos auditados localmente).
 */
class AuditStreakAuditor : SecurityAuditor {
    override val checkId: String = "audit_habit"

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "La seguridad es un hábito, no un producto: las apps cambian permisos con cada actualización, los parches caducan y a veces olvidamos apagar la depuración USB o revisar servicios activos.",
            "Security is a habit, not a product: apps change permissions with updates, patches age out, and it's easy to forget USB debugging or active services switched on."
        ),
        whatWeCheck = trSync(
            "Centinela registra únicamente en tu dispositivo los días distintos en que realizas auditorías para fomentar revisiones periódicas de higiene digital.",
            "Centinela records only on your device the distinct days you run audits to encourage regular digital hygiene checkups."
        ),
        stepByStepFix = listOf(
            trSync(
                "Abre Centinela de forma periódica (al menos en 3 días distintos) para verificar que tus configuraciones siguen intactas.",
                "Open Centinela periodically (on at least 3 distinct days) to verify that your settings remain intact."
            ),
            trSync(
                "Comparte buenas prácticas y el Protocolo Familiar con tus cercanos desde la pestaña Rangos.",
                "Share best practices and the Family Protocol with your loved ones from the Ranks tab."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val education = buildEducation()
        val daysCount = AppPreferences(context).progress.value.auditDaysCount.coerceAtLeast(1)

        return if (daysCount >= 3) {
            SecurityCheck(
                id = checkId,
                title = trSync("Hábito de Higiene Digital", "Digital Hygiene Habit"),
                shortDescription = trSync(
                    "Constancia verificada ($daysCount días auditados).",
                    "Verified consistency ($daysCount days audited)."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "Has auditado tu dispositivo en $daysCount días distintos, demostrando un hábito constante de prevención digital.",
                    "You have audited your device on $daysCount distinct days, demonstrating a consistent digital prevention habit."
                ),
                category = CheckCategory.DIGITAL_HABIT,
                rank = UserRank.GRAN_BUHO,
                pointsWeight = 4,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = trSync("Hábito de Higiene Digital", "Digital Hygiene Habit"),
                shortDescription = trSync(
                    "$daysCount de 3 días de revisión periódica.",
                    "$daysCount of 3 periodic checkup days."
                ),
                status = CheckStatus.WARNING,
                technicalDetails = trSync(
                    "Llevas $daysCount día(s) registrado(s) de auditoría local. Realiza revisiones en al menos 3 días distintos para consolidar el hábito de Gran Búho.",
                    "You have $daysCount day(s) of local auditing recorded. Run checkups on at least 3 distinct days to lock in the Great Owl habit."
                ),
                category = CheckCategory.DIGITAL_HABIT,
                rank = UserRank.GRAN_BUHO,
                pointsWeight = 4,
                remedyAction = RemedyAction.None,
                education = education
            )
        }
    }
}
