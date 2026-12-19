package com.ignitescience.academy.data.security

import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

enum class BiometricCapability {
    AVAILABLE,
    NONE_ENROLLED,
    NO_HARDWARE,
    UNAVAILABLE
}

object BiometricAuthHelper {

    private fun supportedAuthenticators(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        } else {
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        }
    }

    fun checkCapability(context: Context): BiometricCapability {
        val manager = BiometricManager.from(context)
        return when (manager.canAuthenticate(supportedAuthenticators())) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricCapability.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricCapability.NONE_ENROLLED
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED -> BiometricCapability.NO_HARDWARE
            else -> BiometricCapability.UNAVAILABLE
        }
    }

    fun statusDescription(capability: BiometricCapability): String = when (capability) {
        BiometricCapability.AVAILABLE -> "Fingerprint / biometric sensor ready on this device"
        BiometricCapability.NONE_ENROLLED -> "Biometric hardware available, but no fingerprint is enrolled in Android Settings"
        BiometricCapability.NO_HARDWARE -> "This device does not have biometric authentication hardware"
        BiometricCapability.UNAVAILABLE -> "Biometric authentication is currently unavailable"
    }

    fun authenticate(
        activity: FragmentActivity,
        title: String = "Unlock EMS",
        subtitle: String = "Verify your fingerprint to access Education Management System",
        negativeButtonText: String = "Use App PIN",
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onCancel: () -> Unit
    ) {
        if (checkCapability(activity) != BiometricCapability.AVAILABLE) {
            onError(statusDescription(checkCapability(activity)))
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                when (errorCode) {
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                    BiometricPrompt.ERROR_CANCELED -> onCancel()
                    else -> onError(errString.toString().ifBlank { "Biometric authentication failed" })
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
            }
        }

        val prompt = BiometricPrompt(activity, executor, callback)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(supportedAuthenticators())
            .setNegativeButtonText(negativeButtonText)
            .setConfirmationRequired(false)
            .build()

        runCatching { prompt.authenticate(promptInfo) }
            .onFailure { onError(it.message ?: "Unable to launch fingerprint prompt") }
    }
}
