package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.IndianLanguage
import com.example.data.remote.UserProfile
import com.example.data.remote.UserProfileRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Ready(val profile: UserProfile?) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class UserProfileViewModel(
    private val repository: UserProfileRepository,
    private val currentUserId: String
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    val profileState: StateFlow<ProfileUiState> = retryTrigger
        .flatMapLatest {
            repository.observeUserProfile(currentUserId)
                .map<UserProfile?, ProfileUiState> { profile -> ProfileUiState.Ready(profile) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing user profile", rootError)
                    emit(ProfileUiState.Error(rootError.localizedMessage ?: "Failed to load account profile."))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ProfileUiState.Loading
        )

    fun retryLoadProfile() {
        retryTrigger.value += 1
    }

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _saveError = MutableStateFlow<String?>(null)
    val saveError: StateFlow<String?> = _saveError.asStateFlow()

    fun saveSelectedLanguage(
        language: IndianLanguage,
        displayName: String?,
        onSaved: () -> Unit = {}
    ) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            _saveError.value = null
            val result = repository.saveLanguageProfile(
                languageCode = language.code,
                displayName = displayName
            )
            _isSaving.value = false
            result.fold(
                onSuccess = { onSaved() },
                onFailure = { err ->
                    _saveError.value = err.localizedMessage ?: "Could not save language preference."
                }
            )
        }
    }

    fun clearSaveError() {
        _saveError.value = null
    }

    private companion object {
        const val TAG = "UserProfileVM"
    }
}
