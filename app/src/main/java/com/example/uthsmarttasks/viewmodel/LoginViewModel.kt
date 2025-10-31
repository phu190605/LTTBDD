package com.example.uthsmarttasks.viewmodel

import android.app.Activity
import android.content.Intent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthsmarttasks.data.FirebaseAuthManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import com.facebook.AccessToken
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth

data class LoginUiState(
    val isSuccess: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

class LoginViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    private val auth = FirebaseAuth.getInstance()

    /**
     * Xử lý kết quả đăng nhập Google
     */
    fun handleSignInResult(activity: Activity, data: Intent?) {
        viewModelScope.launch {
            // ... (Code Google Sign In của bạn giữ nguyên)
            try {
                val task = GoogleSignIn.getSignedInAccountFromIntent(data)
                val account = task.getResult(ApiException::class.java)
                val idToken = account?.idToken

                if (idToken == null) {
                    _uiState.value = LoginUiState(error = "⚠️ ID Token is null. Check google-services.json.")
                    return@launch
                }

                FirebaseAuthManager.firebaseAuthWithGoogle(idToken) { success, error ->
                    _uiState.value = LoginUiState(isSuccess = success, error = error)
                }
            } catch (e: Exception) {
                _uiState.value = LoginUiState(error = e.localizedMessage)
            }
        }
    }

    /**
     * Xử lý AccessToken của Facebook và đăng nhập vào Firebase
     */
    fun handleFacebookAccessToken(token: AccessToken) {
        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true) // Báo đang tải
            try {
                val credential = FacebookAuthProvider.getCredential(token.token)
                auth.signInWithCredential(credential)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            _uiState.value = LoginUiState(isSuccess = true, isLoading = false, error = null)
                        } else {
                            _uiState.value = LoginUiState(isSuccess = false, isLoading = false, error = task.exception?.message)
                        }
                    }
            } catch (e: Exception) {
                _uiState.value = LoginUiState(isSuccess = false, isLoading = false, error = e.localizedMessage)
            }
        }
    }

    /**
     * ✅ HÀM MỚI: Xóa lỗi sau khi đã hiển thị Toast
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}