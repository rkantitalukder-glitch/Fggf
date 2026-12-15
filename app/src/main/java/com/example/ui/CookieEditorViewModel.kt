package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BridgeResult
import com.example.data.CookiePreferencesStore
import com.example.data.InstagramCookieBridge
import com.example.data.ProfileChangeResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class SessionStatus {
    READY,
    LIVE,
    SYNCING,
    EXPIRED
}

data class LiveCheckSnapshot(
    val firstName: String,
    val username: String,
    val hasProfilePhoto: Boolean,
    val checkedAt: String,
    val matchesUpdatedValues: Boolean?
)

data class CookieEditorUiState(
    val cookieInput: String = "",
    val newFirstNameInput: String = "",
    val newUsernameInput: String = "",
    val currentFirstName: String = "",
    val currentUsername: String = "",
    val profilePicUrl: String = "",
    val hasProfilePhoto: Boolean = false,
    val photoRemovedBadge: Boolean = false,
    val isCookieLoaded: Boolean = false,
    val isLoadingCookie: Boolean = false,
    val isConfirmingChanges: Boolean = false,
    val isRemovingPhoto: Boolean = false,
    val isLiveChecking: Boolean = false,
    val changeResult: ProfileChangeResult? = null,
    val liveCheckSnapshot: LiveCheckSnapshot? = null,
    val errorMessage: String? = null,
    val sessionStatus: SessionStatus = SessionStatus.READY
) {
    val isAnyOperationRunning: Boolean
        get() = isLoadingCookie || isConfirmingChanges || isRemovingPhoto || isLiveChecking
}

class CookieEditorViewModel(
    private val bridge: InstagramCookieBridge,
    private val preferencesStore: CookiePreferencesStore,
    private val timeProvider: () -> String = {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    }
) : ViewModel() {

    private val _uiState = MutableStateFlow(CookieEditorUiState())
    val uiState: StateFlow<CookieEditorUiState> = _uiState.asStateFlow()

    init {
        restoreSavedPreferences()
    }

    private fun restoreSavedPreferences() {
        viewModelScope.launch {
            val saved = preferencesStore.savedStateFlow.first()
            _uiState.update { state ->
                state.copy(
                    cookieInput = saved.cookieInput,
                    newFirstNameInput = saved.newFirstNameInput,
                    newUsernameInput = saved.newUsernameInput,
                    currentFirstName = saved.currentFirstName,
                    currentUsername = saved.currentUsername,
                    profilePicUrl = saved.profilePicUrl,
                    hasProfilePhoto = saved.hasProfilePhoto,
                    isCookieLoaded = saved.isCookieLoaded,
                    sessionStatus = if (saved.isCookieLoaded) SessionStatus.LIVE else SessionStatus.READY
                )
            }
        }
    }

    fun onCookieInputChanged(value: String) {
        _uiState.update { it.copy(cookieInput = value, errorMessage = null) }
        viewModelScope.launch {
            preferencesStore.saveCookieInput(value)
        }
    }

    fun onNewFirstNameChanged(value: String) {
        _uiState.update { it.copy(newFirstNameInput = value, errorMessage = null) }
        viewModelScope.launch {
            preferencesStore.saveNewFirstNameInput(value)
        }
    }

    fun onNewUsernameChanged(value: String) {
        val sanitized = value.replace(" ", "")
        _uiState.update { it.copy(newUsernameInput = sanitized, errorMessage = null) }
        viewModelScope.launch {
            preferencesStore.saveNewUsernameInput(sanitized)
        }
    }

    fun clearCookie() {
        _uiState.update {
            it.copy(
                cookieInput = "",
                currentFirstName = "",
                currentUsername = "",
                profilePicUrl = "",
                hasProfilePhoto = false,
                photoRemovedBadge = false,
                isCookieLoaded = false,
                changeResult = null,
                liveCheckSnapshot = null,
                errorMessage = null,
                sessionStatus = SessionStatus.READY
            )
        }
        viewModelScope.launch {
            preferencesStore.clearCookieSession()
        }
    }

    fun loadCookie() {
        val rawCookie = _uiState.value.cookieInput.trim()
        if (rawCookie.isEmpty()) {
            _uiState.update {
                it.copy(
                    errorMessage = "Please paste a cookie before loading.",
                    sessionStatus = SessionStatus.READY
                )
            }
            return
        }
        if (_uiState.value.isAnyOperationRunning) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingCookie = true,
                    photoRemovedBadge = false,
                    errorMessage = null,
                    sessionStatus = SessionStatus.SYNCING
                )
            }

            when (val result = bridge.loadCookieInfo(rawCookie)) {
                is BridgeResult.Success -> {
                    val info = result.data
                    preferencesStore.saveLoadedAccountInfo(
                        firstName = info.firstName,
                        username = info.username,
                        profilePicUrl = info.profilePicUrl,
                        hasProfilePhoto = info.hasProfilePhoto,
                        isLoaded = true
                    )
                    _uiState.update { state ->
                        state.copy(
                            isLoadingCookie = false,
                            isCookieLoaded = true,
                            currentFirstName = info.firstName,
                            currentUsername = info.username,
                            profilePicUrl = info.profilePicUrl,
                            hasProfilePhoto = info.hasProfilePhoto,
                            photoRemovedBadge = false,
                            errorMessage = null,
                            sessionStatus = SessionStatus.LIVE
                        )
                    }
                }

                is BridgeResult.Error -> {
                    if (result.isExpiredOrInvalid) {
                        preferencesStore.saveLoadedAccountInfo("", "", "", false, false)
                    }
                    _uiState.update { state ->
                        state.copy(
                            isLoadingCookie = false,
                            isCookieLoaded = if (result.isExpiredOrInvalid) false else state.isCookieLoaded,
                            profilePicUrl = if (result.isExpiredOrInvalid) "" else state.profilePicUrl,
                            hasProfilePhoto = if (result.isExpiredOrInvalid) false else state.hasProfilePhoto,
                            errorMessage = if (result.isExpiredOrInvalid) {
                                "Cookie Invalid or Expired"
                            } else {
                                result.message
                            },
                            sessionStatus = if (result.isExpiredOrInvalid) {
                                SessionStatus.EXPIRED
                            } else {
                                if (state.isCookieLoaded) SessionStatus.LIVE else SessionStatus.READY
                            }
                        )
                    }
                }
            }
        }
    }

    fun removeProfilePhoto() {
        val stateSnapshot = _uiState.value
        val rawCookie = stateSnapshot.cookieInput.trim()
        if (rawCookie.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Cookie Invalid or Expired", sessionStatus = SessionStatus.EXPIRED)
            }
            return
        }
        if (stateSnapshot.isAnyOperationRunning) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRemovingPhoto = true,
                    errorMessage = null,
                    sessionStatus = SessionStatus.SYNCING
                )
            }

            when (val result = bridge.removeProfilePhoto(rawCookie)) {
                is BridgeResult.Success -> {
                    preferencesStore.clearProfilePhoto()
                    _uiState.update { state ->
                        state.copy(
                            isRemovingPhoto = false,
                            profilePicUrl = "",
                            hasProfilePhoto = false,
                            photoRemovedBadge = true,
                            errorMessage = null,
                            sessionStatus = SessionStatus.LIVE
                        )
                    }
                }

                is BridgeResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isRemovingPhoto = false,
                            isCookieLoaded = if (result.isExpiredOrInvalid) false else state.isCookieLoaded,
                            errorMessage = if (result.isExpiredOrInvalid) {
                                "Cookie Invalid or Expired"
                            } else {
                                result.message
                            },
                            sessionStatus = if (result.isExpiredOrInvalid) {
                                SessionStatus.EXPIRED
                            } else {
                                if (state.isCookieLoaded) SessionStatus.LIVE else SessionStatus.READY
                            }
                        )
                    }
                }
            }
        }
    }

    fun confirmChanges() {
        val stateSnapshot = _uiState.value
        val rawCookie = stateSnapshot.cookieInput.trim()
        val targetFirstName = stateSnapshot.newFirstNameInput.trim()
        val targetUsername = stateSnapshot.newUsernameInput.trim().removePrefix("@")

        if (rawCookie.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Cookie Invalid or Expired", sessionStatus = SessionStatus.EXPIRED)
            }
            return
        }
        if (targetFirstName.isEmpty() && targetUsername.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Enter a new First Name or Username to update.")
            }
            return
        }
        if (stateSnapshot.isAnyOperationRunning) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isConfirmingChanges = true,
                    errorMessage = null,
                    sessionStatus = SessionStatus.SYNCING
                )
            }

            when (val result = bridge.confirmProfileChanges(rawCookie, targetFirstName, targetUsername)) {
                is BridgeResult.Success -> {
                    val change = result.data
                    preferencesStore.saveLoadedAccountInfo(
                        firstName = change.newFirstName,
                        username = change.newUsername,
                        profilePicUrl = _uiState.value.profilePicUrl,
                        hasProfilePhoto = _uiState.value.hasProfilePhoto,
                        isLoaded = true
                    )
                    _uiState.update { state ->
                        state.copy(
                            isConfirmingChanges = false,
                            isCookieLoaded = true,
                            currentFirstName = change.newFirstName,
                            currentUsername = change.newUsername,
                            changeResult = change,
                            errorMessage = null,
                            sessionStatus = SessionStatus.LIVE
                        )
                    }
                }

                is BridgeResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isConfirmingChanges = false,
                            isCookieLoaded = if (result.isExpiredOrInvalid) false else state.isCookieLoaded,
                            errorMessage = if (result.isExpiredOrInvalid) {
                                "Cookie Invalid or Expired"
                            } else {
                                result.message
                            },
                            sessionStatus = if (result.isExpiredOrInvalid) {
                                SessionStatus.EXPIRED
                            } else {
                                if (state.isCookieLoaded) SessionStatus.LIVE else SessionStatus.READY
                            }
                        )
                    }
                }
            }
        }
    }

    fun liveCheck() {
        val stateSnapshot = _uiState.value
        val rawCookie = stateSnapshot.cookieInput.trim()
        if (rawCookie.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Cookie Invalid or Expired", sessionStatus = SessionStatus.EXPIRED)
            }
            return
        }
        if (stateSnapshot.isAnyOperationRunning) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLiveChecking = true,
                    errorMessage = null,
                    sessionStatus = SessionStatus.SYNCING
                )
            }

            when (val result = bridge.liveCheck(rawCookie)) {
                is BridgeResult.Success -> {
                    val liveInfo = result.data
                    val lastChange = _uiState.value.changeResult
                    val matchesExpected = lastChange?.let {
                        liveInfo.firstName == it.newFirstName &&
                            liveInfo.username.equals(it.newUsername, ignoreCase = true)
                    }

                    preferencesStore.saveLoadedAccountInfo(
                        firstName = liveInfo.firstName,
                        username = liveInfo.username,
                        profilePicUrl = liveInfo.profilePicUrl,
                        hasProfilePhoto = liveInfo.hasProfilePhoto,
                        isLoaded = true
                    )

                    _uiState.update { state ->
                        state.copy(
                            isLiveChecking = false,
                            isCookieLoaded = true,
                            currentFirstName = liveInfo.firstName,
                            currentUsername = liveInfo.username,
                            profilePicUrl = liveInfo.profilePicUrl,
                            hasProfilePhoto = liveInfo.hasProfilePhoto,
                            photoRemovedBadge = if (!liveInfo.hasProfilePhoto && state.photoRemovedBadge) true else false,
                            liveCheckSnapshot = LiveCheckSnapshot(
                                firstName = liveInfo.firstName,
                                username = liveInfo.username,
                                hasProfilePhoto = liveInfo.hasProfilePhoto,
                                checkedAt = timeProvider(),
                                matchesUpdatedValues = matchesExpected
                            ),
                            errorMessage = null,
                            sessionStatus = SessionStatus.LIVE
                        )
                    }
                }

                is BridgeResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isLiveChecking = false,
                            isCookieLoaded = if (result.isExpiredOrInvalid) false else state.isCookieLoaded,
                            errorMessage = if (result.isExpiredOrInvalid) {
                                "Cookie Invalid or Expired"
                            } else {
                                result.message
                            },
                            sessionStatus = if (result.isExpiredOrInvalid) {
                                SessionStatus.EXPIRED
                            } else {
                                if (state.isCookieLoaded) SessionStatus.LIVE else SessionStatus.READY
                            }
                        )
                    }
                }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    class Factory(
        private val bridge: InstagramCookieBridge,
        private val preferencesStore: CookiePreferencesStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CookieEditorViewModel(bridge, preferencesStore) as T
        }
    }
}
