package com.noctuasilens.centinela.ui.dashboard

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.core.security.AuditEngine
import com.noctuasilens.centinela.data.preferences.AppPreferences
import com.noctuasilens.centinela.domain.model.AuditReport
import com.noctuasilens.centinela.domain.model.RemedyAction
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Success(val report: AuditReport) : DashboardUiState
    data class Error(val message: String) : DashboardUiState
}

class DashboardViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val auditEngine = AuditEngine()
    private val appPreferences = AppPreferences(application.applicationContext)

    val userProgress = appPreferences.progress

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var auditJob: Job? = null

    init {
        runAudit()
    }

    fun runAudit(forceSpinner: Boolean = false) {
        if (auditJob?.isActive == true) return
        auditJob = viewModelScope.launch {
            if (forceSpinner || _uiState.value !is DashboardUiState.Success) {
                _uiState.value = DashboardUiState.Loading
            }
            try {
                val report = auditEngine.audit(getApplication())
                val completedLevel = AuditEngine.resolveCompletedRankLevel(report.checks)
                appPreferences.recordAuditResult(
                    completedRankLevel = completedLevel,
                    securityScore = report.securityScore,
                    timestamp = report.timestamp
                )
                _uiState.value = DashboardUiState.Success(report)
            } catch (e: Exception) {
                if (_uiState.value !is DashboardUiState.Success) {
                    _uiState.value = DashboardUiState.Error(
                        e.localizedMessage ?: trSync(
                            "Error inesperado durante la auditoría",
                            "Unexpected error during audit"
                        )
                    )
                }
            }
        }
    }

    fun executeRemedy(context: Context, remedyAction: RemedyAction.OpenSettings) {
        val candidateActions = buildList {
            add(remedyAction.intentAction)
            addAll(remedyAction.fallbackActions)
            add(Settings.ACTION_SETTINGS)
        }

        for (index in candidateActions.indices) {
            val action = candidateActions[index]
            val intent = Intent(action).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                if (index == 0 && !remedyAction.dataUri.isNullOrBlank()) {
                    data = Uri.parse(remedyAction.dataUri)
                }
            }
            try {
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                // Intenta el siguiente fallback compatible con el fabricante
            }
        }

        Toast.makeText(
            context,
            trSync(
                "No se pudo abrir la pantalla de ajustes solicitada.",
                "Could not open the requested settings screen."
            ),
            Toast.LENGTH_SHORT
        ).show()
    }
}
