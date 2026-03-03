package uz.mrkhayrullo.demo.bio

// shared/src/iosMain/kotlin/com/loyalty/domain/biometric/BiometricAuthenticator.ios.kt

import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import platform.Foundation.NSError
import kotlinx.cinterop.ExperimentalForeignApi
import uz.mrkhayrullo.demo.domain.models.BiometricResult

@OptIn(ExperimentalForeignApi::class)
actual class BiometricAuthenticator {

    private val context = LAContext()

    actual fun isAvailable(): Boolean {
        val error: NSError? = null
        return context.canEvaluatePolicy(
            LAPolicyDeviceOwnerAuthenticationWithBiometrics,
            error = null
        )
    }

    actual fun authenticate(
        title: String,
        subtitle: String,
        onResult: (BiometricResult) -> Unit
    ) {
        if (!isAvailable()) {
            onResult(BiometricResult.NotAvailable)
            return
        }

        // `localizedReason` is what iOS shows in the FaceID/TouchID system dialog
        val localizedReason = "$title\n$subtitle"

        context.evaluatePolicy(
            LAPolicyDeviceOwnerAuthenticationWithBiometrics,
            localizedReason = localizedReason
        ) { success, error ->
            when {
                success -> onResult(BiometricResult.Success)
                error != null -> {
                    // LAError codes: userCancel = -2, systemCancel = -4
                    val cancelled = error.code == -2L || error.code == -4L
                    if (cancelled) {
                        onResult(BiometricResult.Cancelled)
                    } else {
                        onResult(
                            BiometricResult.Error(
                                error.localizedDescription ?: "Biometric error"
                            )
                        )
                    }
                }
                else -> onResult(BiometricResult.Error("Unknown biometric error"))
            }
        }
    }
}