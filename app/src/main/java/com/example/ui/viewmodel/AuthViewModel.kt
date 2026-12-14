package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionSnapshot
import com.example.data.remote.UserProfile
import com.example.data.repository.AuthRepository
import com.example.util.ValidationUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val profile: UserProfile? = null,
    val isOfflineGuestMode: Boolean = false
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    val sessionState: StateFlow<SessionSnapshot> = authRepository.sessionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = SessionSnapshot()
        )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.sessionExpiredEvents.collect {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        profile = null,
                        errorMessage = "Sesi login telah berakhir. Silakan masuk kembali."
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun enterOfflineMode() {
        _uiState.update { it.copy(isOfflineGuestMode = true, errorMessage = null) }
    }

    fun exitOfflineMode() {
        _uiState.update { it.copy(isOfflineGuestMode = false) }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        val emailErr = ValidationUtils.validateEmail(email)
        val passErr = ValidationUtils.validateLoginPassword(password)
        if (emailErr != null || passErr != null) {
            _uiState.update { it.copy(errorMessage = emailErr ?: passErr) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.login(email, password)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            profile = user,
                            isOfflineGuestMode = false,
                            successMessage = "Selamat datang kembali!"
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal masuk.")
                    }
                }
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        bio: String,
        favoriteRoast: String,
        phoneNumber: String,
        onSuccess: (autoLoggedIn: Boolean) -> Unit
    ) {
        val nameErr = ValidationUtils.validateRequiredName(name, "Nama lengkap")
        val emailErr = ValidationUtils.validateEmail(email)
        val passErr = ValidationUtils.validateRegisterPassword(password)
        val phoneErr = ValidationUtils.validateOptionalPhone(phoneNumber)
        val firstErr = nameErr ?: emailErr ?: passErr ?: phoneErr
        if (firstErr != null) {
            _uiState.update { it.copy(errorMessage = firstErr) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.register(name, email, password, bio, favoriteRoast, phoneNumber)
                .onSuccess { msg ->
                    val loggedIn = sessionState.value.isAuthenticated
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOfflineGuestMode = false,
                            successMessage = msg
                        )
                    }
                    onSuccess(loggedIn)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Registrasi gagal.")
                    }
                }
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.getProfile()
                .onSuccess { profile ->
                    _uiState.update { it.copy(isLoading = false, profile = profile) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message)
                    }
                }
        }
    }

    fun updateProfile(
        name: String,
        bio: String,
        favoriteRoast: String,
        phoneNumber: String
    ) {
        val nameErr = ValidationUtils.validateRequiredName(name, "Nama lengkap")
        val phoneErr = ValidationUtils.validateOptionalPhone(phoneNumber)
        val firstErr = nameErr ?: phoneErr
        if (firstErr != null) {
            _uiState.update { it.copy(errorMessage = firstErr) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.updateProfile(name, bio, favoriteRoast, phoneNumber)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            profile = updated,
                            successMessage = "Profil berhasil diperbarui."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memperbarui profil.")
                    }
                }
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.deleteAccount()
                .onSuccess {
                    _uiState.update {
                        AuthUiState(successMessage = "Akun dan seluruh data Anda telah dihapus permanen.")
                    }
                    onDeleted()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal menghapus akun.")
                    }
                }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { AuthUiState() }
            onLoggedOut()
        }
    }

    fun updateServerUrl(url: String) {
        val urlErr = ValidationUtils.validateServerUrl(url)
        if (urlErr != null) {
            _uiState.update { it.copy(errorMessage = urlErr) }
            return
        }
        viewModelScope.launch {
            authRepository.updateServerUrl(url)
            _uiState.update { it.copy(successMessage = "Alamat server diperbarui.") }
        }
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository) as T
        }
    }
}
