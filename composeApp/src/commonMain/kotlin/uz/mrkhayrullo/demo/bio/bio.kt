package uz.mrkhayrullo.demo.bio

import uz.mrkhayrullo.demo.domain.models.BiometricResult

// shared/src/commonMain/kotlin/com/loyalty/domain/biometric/BiometricAuthenticator.kt


/**
 * Platform-agnostic biometric authenticator.
 *
 * Android → Fingerprint via BiometricPrompt
 * iOS     → FaceID / TouchID via LocalAuthentication
 */
expect class BiometricAuthenticator {

    /**
     * Returns true if the device supports biometric authentication
     * and the user has enrolled at least one biometric credential.
     */
    fun isAvailable(): Boolean

    /**
     * Triggers the platform biometric prompt.
     * Result is delivered via the [onResult] callback on the main thread.
     */
    fun authenticate(
        title: String,
        subtitle: String,
        onResult: (BiometricResult) -> Unit
    )
}