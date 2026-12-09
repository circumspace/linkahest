package com.hermeticvm.linkahest.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hermeticvm.linkahest.data.models.Frontend
import com.hermeticvm.linkahest.data.models.TransformationOption
import com.hermeticvm.linkahest.data.models.UserSettings
import com.hermeticvm.linkahest.domain.usecases.InstanceRotation
import com.hermeticvm.linkahest.domain.usecases.TransformLinkUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class TransformationUiState(
    val isLoading: Boolean = false,
    val transformationOptions: List<TransformationOption> = emptyList(),
    val unavailableReason: String? = null,
    val transformedUrl: String? = null,
    val rotation: InstanceRotation? = null,
    val appliedType: String? = null,
    val error: String? = null
)

class TransformationViewModel(
    private val transformLinkUseCase: TransformLinkUseCase,
    private val settings: Flow<UserSettings>
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TransformationUiState())
    val uiState: StateFlow<TransformationUiState> = _uiState.asStateFlow()
    
    fun loadTransformationOptions(url: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                unavailableReason = null,
                transformedUrl = null,
                error = null
            )
            
            try {
                val options = transformLinkUseCase.getAvailableTransformations(url)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    transformationOptions = options,
                    unavailableReason = transformLinkUseCase.getUnavailableReason(url),
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unable to check transformations for this link."
                )
            }
        }
    }
    
    fun transformUrl(originalUrl: String, option: TransformationOption) {
        viewModelScope.launch {
            try {
                val transformedUrl = transformLinkUseCase.transformAndSave(originalUrl, option)
                _uiState.value = if (transformedUrl == originalUrl) {
                    _uiState.value.copy(
                        transformedUrl = null,
                        rotation = null,
                        appliedType = null,
                        error = transformLinkUseCase.getUnavailableReason(originalUrl)
                            ?: "This link could not be transformed. Try another link format or target."
                    )
                } else {
                    val rotation = Frontend.forTransformationType(option.type)?.let { frontend ->
                        InstanceRotation.of(
                            transformedUrl = transformedUrl,
                            usedInstance = frontend.effectiveInstance(settings.first()),
                            alternatives = frontend.instances
                        )
                    }
                    _uiState.value.copy(
                        transformedUrl = transformedUrl,
                        rotation = rotation,
                        appliedType = option.type,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Unable to transform this link."
                )
            }
        }
    }

    fun nextInstance() {
        val rotation = _uiState.value.rotation?.takeIf { it.canRotate }?.next() ?: return
        _uiState.value = _uiState.value.copy(rotation = rotation, transformedUrl = rotation.url)
    }
}
