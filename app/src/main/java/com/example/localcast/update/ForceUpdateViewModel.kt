package com.example.localcast.update

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Lifecycle-aware ViewModel coordinating Firebase Force Update checks, session dismissal for
 * optional updates, validated update URL launching, and automatic listener cleanup.
 */
class ForceUpdateViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ForceUpdateRepository(application.applicationContext)

    // Tracks the latestVersionCode dismissed via "Later" during this app session ONLY.
    // Never suppresses ForceUpdate states.
    private val dismissedOptionalVersionCode = MutableStateFlow<Long?>(null)

    private val _urlErrorMessage = MutableStateFlow<String?>(null)
    val urlErrorMessage: StateFlow<String?> = _urlErrorMessage.asStateFlow()

    val isChecking: StateFlow<Boolean> = repository.isChecking

    val uiState: StateFlow<UpdateUiState> = combine(
        repository.updateState,
        dismissedOptionalVersionCode
    ) { repoState, dismissedVersion ->
        when (repoState) {
            is UpdateUiState.ForceUpdate -> repoState
            is UpdateUiState.OptionalUpdate -> {
                if (dismissedVersion != null && dismissedVersion == repoState.config.latestVersionCode) {
                    UpdateUiState.UpToDate
                } else {
                    repoState
                }
            }
            is UpdateUiState.UpToDate -> UpdateUiState.UpToDate
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = repository.updateState.value
    )

    init {
        repository.startListening()
    }

    fun recheckOnResume() {
        _urlErrorMessage.value = null
        repository.recheckNow(forceFetch = false)
    }

    fun manualRecheck() {
        _urlErrorMessage.value = null
        repository.recheckNow(forceFetch = true)
    }

    fun dismissOptionalUpdate() {
        val current = repository.updateState.value
        if (current is UpdateUiState.OptionalUpdate) {
            dismissedOptionalVersionCode.value = current.config.latestVersionCode
            _urlErrorMessage.value = null
        }
    }

    fun openUpdateUrl(context: Context, rawUrl: String) {
        val trimmed = rawUrl.trim()
        if (!UpdatePolicyEvaluator.isValidUpdateUrl(trimmed)) {
            _urlErrorMessage.value = context.getString(R.string.update_url_invalid_error)
            return
        }

        _urlErrorMessage.value = null
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            _urlErrorMessage.value = context.getString(R.string.update_browser_error)
        } catch (_: SecurityException) {
            _urlErrorMessage.value = context.getString(R.string.update_url_invalid_error)
        }
    }

    override fun onCleared() {
        repository.stopListening()
        super.onCleared()
    }
}
