package uz.mrkhayrullo.demo.bio

import android.content.Context
import androidx.biometric.BiometricManager                   // androidx ✅
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt                    // androidx ✅
import androidx.biometric.BiometricPrompt.PromptInfo         // androidx ✅
import androidx.core.content.ContextCompat                   // androidx ✅
import androidx.fragment.app.FragmentActivity                // androidx ✅
import uz.mrkhayrullo.demo.ActivityProvider

import uz.mrkhayrullo.demo.domain.models.BiometricResult

actual class BiometricAuthenticator(private val context: Context) {

    private val biometricManager = BiometricManager.from(ActivityProvider.currentActivity!!.baseContext)

    actual fun isAvailable(): Boolean =
        biometricManager.canAuthenticate(BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS

    actual fun authenticate(
        title: String,
        subtitle: String,
        onResult: (BiometricResult) -> Unit
    ) {
        val activity = ActivityProvider.currentActivity ?: run {
            onResult(BiometricResult.Error("Context must be a FragmentActivity ${ActivityProvider.currentActivity?.baseContext}"))
            return
        }

        if (!isAvailable()) {
            onResult(BiometricResult.NotAvailable)
            return
        }

        val executor = ContextCompat.getMainExecutor(ActivityProvider.currentActivity!!.baseContext)

        val callback = object : BiometricPrompt.AuthenticationCallback() {

            override fun onAuthenticationSucceeded(
                result: BiometricPrompt.AuthenticationResult
            ) = onResult(BiometricResult.Success)

            override fun onAuthenticationError(
                errorCode: Int,
                errString: CharSequence
            ) {
                when (errorCode) {
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON ->
                        onResult(BiometricResult.Cancelled)
                    else ->
                        onResult(BiometricResult.Error(errString.toString()))
                }
            }

            override fun onAuthenticationFailed() {}
        }

        val promptInfo = PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("Use Password")
            .setAllowedAuthenticators(BIOMETRIC_STRONG)
            .build()

        BiometricPrompt(activity, executor, callback).authenticate(promptInfo)
    }
}