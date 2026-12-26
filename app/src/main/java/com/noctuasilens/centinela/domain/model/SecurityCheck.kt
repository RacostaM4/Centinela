package com.noctuasilens.centinela.domain.model

import androidx.compose.runtime.Immutable

/**
 * Estado del diagnóstico de seguridad.
 */
enum class CheckStatus {
    SECURE,    // Cumple con el criterio de seguridad
    WARNING,   // Advertencia: configuración no óptima o desactualizada
    DANGER,    // Riesgo inminente: vulnerabilidad física o lógica
    UNKNOWN    // No se pudo determinar el estado en el dispositivo
}

/**
 * Categorías de seguridad para organizar misiones.
 */
enum class CheckCategory {
    PHYSICAL_DEVICE,
    STORAGE_ENCRYPTION,
    DEVELOPMENT_INTERFACE,
    SYSTEM_INTEGRITY,
    NETWORK_PRIVACY,
    APP_PERMISSIONS,
    IDENTITY_CREDENTIALS,
    NETWORK_TUNNEL,
    TWO_FACTOR_AUTH,
    APP_INSTALLATION,
    OS_INTEGRITY,
    LOCKSCREEN_PRIVACY,
    WIRELESS_SURFACE,
    ACCESSIBILITY_GUARD,
    SESSION_TIMEOUT,
    DIGITAL_HABIT,
    PRIVATE_BROWSER,
    PRIVATE_KEYBOARD,
    ENCRYPTED_STORAGE
}

/**
 * Opción recomendada de aplicación con puntuación diferenciada según su nivel de privacidad y seguridad.
 */
@Immutable
data class RecommendedAppOption(
    val name: String,
    val packageNames: List<String>,
    val points: Int,
    val tierLabel: String,
    val reason: String,
    val storeUrl: String,
    val storeLabel: String,
    val isInstalled: Boolean = false
)

/**
 * Contenido educativo estructurado para que el usuario entienda el riesgo y cómo corregirlo.
 */
@Immutable
data class CheckEducation(
    val whyItMatters: String,
    val whatWeCheck: String,
    val stepByStepFix: List<String>,
    val securityScale: List<Pair<String, String>> = emptyList()
)

/**
 * Acción de remedio interactiva para redirigir al usuario a la pantalla del SO correspondiente.
 */
sealed class RemedyAction {
    data class OpenSettings(
        val intentAction: String,
        val label: String,
        val fallbackActions: List<String> = emptyList(),
        val dataUri: String? = null
    ) : RemedyAction()

    data object None : RemedyAction()
}

/**
 * Representa una misión de verificación de seguridad individual.
 */
@Immutable
data class SecurityCheck(
    val id: String,
    val title: String,
    val shortDescription: String,
    val status: CheckStatus,
    val technicalDetails: String,
    val category: CheckCategory,
    val rank: UserRank = UserRank.POLLUELO,
    val pointsWeight: Int = 5,
    val earnedPoints: Int? = null,
    val remedyAction: RemedyAction = RemedyAction.None,
    val education: CheckEducation? = null,
    val recommendedApps: List<RecommendedAppOption> = emptyList()
) {
    val resolvedEarnedPoints: Int
        get() = (earnedPoints ?: if (status == CheckStatus.SECURE) pointsWeight else 0)
            .coerceIn(0, pointsWeight.coerceAtLeast(1))

    val isProtected: Boolean
        get() = status == CheckStatus.SECURE

    val isPending: Boolean
        get() = !isProtected
}
