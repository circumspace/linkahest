package com.hermeticvm.linkahest.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hermeticvm.linkahest.data.models.UserSettings
import com.hermeticvm.linkahest.data.models.DefaultInstances
import com.hermeticvm.linkahest.data.models.Frontend
import com.hermeticvm.linkahest.data.repository.InstanceAvailabilityRepository
import com.hermeticvm.linkahest.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val availabilityRepository: InstanceAvailabilityRepository = InstanceAvailabilityRepository()
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(UserSettings())
    val uiState: StateFlow<UserSettings> = _uiState.asStateFlow()
    private val _instanceAvailability = MutableStateFlow<Map<String, InstanceAvailability>>(emptyMap())
    val instanceAvailability: StateFlow<Map<String, InstanceAvailability>> =
        _instanceAvailability.asStateFlow()
    private val _isCheckingInstances = MutableStateFlow(false)
    val isCheckingInstances: StateFlow<Boolean> = _isCheckingInstances.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.userSettings.collect { settings ->
                _uiState.value = settings
            }
        }
    }
    
    fun selectNitterInstance(instance: String) {
        viewModelScope.launch {
            settingsRepository.updateNitterInstance(instance)
        }
    }
    
    fun updateCustomNitterInstance(instance: String) {
        viewModelScope.launch {
            settingsRepository.updateCustomNitterInstance(instance)
        }
    }
    
    fun selectInvidiousInstance(instance: String) {
        viewModelScope.launch {
            settingsRepository.updateInvidiousInstance(instance)
        }
    }
    
    fun updateCustomInvidiousInstance(instance: String) {
        viewModelScope.launch {
            settingsRepository.updateCustomInvidiousInstance(instance)
        }
    }
    
    fun selectRedlibInstance(instance: String) {
        viewModelScope.launch {
            settingsRepository.updateRedlibInstance(instance)
        }
    }
    
    fun updateCustomRedlibInstance(instance: String) {
        viewModelScope.launch {
            settingsRepository.updateCustomRedlibInstance(instance)
        }
    }

    fun selectScribeInstance(instance: String) {
        viewModelScope.launch {
            settingsRepository.updateScribeInstance(instance)
        }
    }

    fun updateCustomScribeInstance(instance: String) {
        viewModelScope.launch {
            settingsRepository.updateCustomScribeInstance(instance)
        }
    }

    fun updateThemeMode(themeMode: String) {
        viewModelScope.launch {
            settingsRepository.updateThemeMode(themeMode)
        }
    }

    fun updateHistoryEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateHistoryEnabled(enabled)
        }
    }

    fun updatePureBlackDark(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updatePureBlackDark(enabled)
        }
    }

    fun updateDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateDynamicColor(enabled)
        }
    }

    fun selectInstance(frontend: Frontend, instance: String) = when (frontend) {
        Frontend.YOUTUBE -> selectInvidiousInstance(instance)
        Frontend.TWITTER -> selectNitterInstance(instance)
        Frontend.REDDIT -> selectRedlibInstance(instance)
        Frontend.MEDIUM -> selectScribeInstance(instance)
    }

    fun updateCustomInstance(frontend: Frontend, instance: String) = when (frontend) {
        Frontend.YOUTUBE -> updateCustomInvidiousInstance(instance)
        Frontend.TWITTER -> updateCustomNitterInstance(instance)
        Frontend.REDDIT -> updateCustomRedlibInstance(instance)
        Frontend.MEDIUM -> updateCustomScribeInstance(instance)
    }

    fun checkInstances(frontend: Frontend) {
        if (_isCheckingInstances.value) return

        val targets = (frontend.instances + frontend.customInstance(_uiState.value))
            .map(::normalizeInstance)
            .filter { it.isNotBlank() }
            .distinct()

        viewModelScope.launch {
            _isCheckingInstances.value = true
            try {
                _instanceAvailability.update { current ->
                    current + targets.associateWith { InstanceAvailability.CHECKING }
                }
                val results = targets.map { instance ->
                    async(Dispatchers.IO) {
                        val available = availabilityRepository.isAvailable(instance, frontend.probePath)
                        instance to if (available) {
                            InstanceAvailability.RESPONDING
                        } else {
                            InstanceAvailability.NOT_RESPONDING
                        }
                    }
                }.awaitAll().toMap()
                _instanceAvailability.update { current -> current + results }
            } finally {
                _isCheckingInstances.value = false
            }
        }
    }
}

enum class InstanceAvailability {
    CHECKING,
    RESPONDING,
    NOT_RESPONDING
}

fun normalizeInstance(instance: String): String {
    return instance
        .trim()
        .removePrefix("https://")
        .removePrefix("http://")
        .trimEnd('/')
}

fun isRedirectingInstance(instance: String): Boolean =
    normalizeInstance(instance) in DefaultInstances.NITTER_REDIRECTORS

class SettingsViewModelFactory(
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
