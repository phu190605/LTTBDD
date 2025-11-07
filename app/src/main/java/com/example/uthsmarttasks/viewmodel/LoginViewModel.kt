package com.example.uthsmarttasks.viewmodel

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthsmarttasks.data.FirebaseAuthManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import com.facebook.AccessToken
import com.google.firebase.FirebaseException // ✅ 1. THÊM IMPORT NÀY
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

data class LoginUiState(
    val isSuccess: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isCodeSent: Boolean = false
)

class LoginViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    private val auth = FirebaseAuth.getInstance()
    private var storedVerificationId: String? = null

    // --- (Code Google và Facebook) ---
    fun handleSignInResult(activity: Activity, data: Intent?) {
        viewModelScope.launch {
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

    fun handleFacebookAccessToken(token: AccessToken) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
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

    // --- (Code Đăng nhập SĐT) ---
    fun sendVerificationCode(phoneNumber: String, activity: Activity) {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Log.d("PhoneAuth", "onVerificationCompleted")
                signInWithPhoneCredential(credential)
            }

            // ✅ 2. SỬA LỖI Ở ĐÂY
            override fun onVerificationFailed(e: FirebaseException) { // Đổi "Exception" thành "FirebaseException"
                Log.e("PhoneAuth", "onVerificationFailed", e)
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.localizedMessage)
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                Log.d("PhoneAuth", "onCodeSent: $verificationId")
                storedVerificationId = verificationId
                _uiState.value = _uiState.value.copy(isLoading = false, isCodeSent = true)
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun signInWithSmsCode(smsCode: String) {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        val verificationId = storedVerificationId
        if (verificationId == null) {
            _uiState.value = _uiState.value.copy(isLoading = false, error = "Verification ID bị mất. Thử lại.")
            return
        }

        try {
            val credential = PhoneAuthProvider.getCredential(verificationId, smsCode)
            signInWithPhoneCredential(credential)
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(isLoading = false, error = e.localizedMessage)
        }
    }

    private fun signInWithPhoneCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.value = LoginUiState(isSuccess = true)
                } else {
                    _uiState.value = _uiState.value.copy(isCodeSent = true, error = task.exception?.message)
                }
            }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}