
package at.fhjoanneum.passwordmanager.security.biometric

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import javax.crypto.Cipher

/**
 * Manages biometric authentication using Android BiometricPrompt.
 *
 * Strong biometric authentication is required for every
 * encryption and decryption operation.
 *
 * A Cipher is passed through CryptoObject so that cryptographic
 * operations can only continue after successful authentication.
 */
class BiometricPromptManager {

    /**
     * Checks whether strong biometric authentication is available.
     *
     * @param activity Activity used to access biometric services.
     * @return Error message if authentication is unavailable, otherwise null.
     */
    private fun checkBiometricAvailability(
        activity: FragmentActivity
    ): String? {

        val biometricManager = BiometricManager.from(activity)

        return when (
            biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
            )
        ) {

            BiometricManager.BIOMETRIC_SUCCESS -> {
                null
            }

            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                "This device does not support biometric authentication."
            }

            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                "Biometric hardware is currently unavailable. Please try again later."
            }

            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                "No fingerprint is enrolled. Please register a fingerprint in device settings."
            }

            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> {
                "A security update is required before biometric authentication can be used."
            }

            BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED -> {
                "Strong biometric authentication is not supported on this device."
            }

            BiometricManager.BIOMETRIC_STATUS_UNKNOWN -> {
                "The biometric authentication status is unknown."
            }

            else -> {
                "Biometric authentication is currently unavailable."
            }
        }
    }

    /**
     * Starts biometric authentication with a cryptographic operation.
     *
     * Authentication is checked before the prompt is displayed.
     * The Cipher is passed through CryptoObject.
     *
     * @param activity Activity used to display the biometric prompt.
     * @param cipher Initialized encryption or decryption Cipher.
     * @param onSuccess Called with the authenticated Cipher.
     * @param onError Called when authentication cannot continue.
     * @param onFailed Called when biometric recognition fails.
     */
    fun authenticate(
        activity: FragmentActivity,
        cipher: Cipher,
        onSuccess: (Cipher) -> Unit,
        onError: (String) -> Unit,
        onFailed: () -> Unit
    ) {

        // Check biometric availability before showing the prompt.
        val availabilityError = checkBiometricAvailability(activity)

        if (availabilityError != null) {
            onError(availabilityError)
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)

        val callback = object : BiometricPrompt.AuthenticationCallback() {

            /**
             * Called after successful biometric authentication.
             *
             * The authenticated Cipher is retrieved from CryptoObject.
             */
            override fun onAuthenticationSucceeded(
                result: BiometricPrompt.AuthenticationResult
            ) {
                super.onAuthenticationSucceeded(result)

                val authenticatedCipher = result.cryptoObject?.cipher

                if (authenticatedCipher != null) {
                    onSuccess(authenticatedCipher)
                } else {
                    onError("Authenticated Cipher is not available.")
                }
            }

            /**
             * Called when authentication is cancelled or an error occurs.
             *
             * Lockout errors are handled separately.
             */
            override fun onAuthenticationError(
                errorCode: Int,
                errString: CharSequence
            ) {
                super.onAuthenticationError(errorCode, errString)

                val message = when (errorCode) {

                    BiometricPrompt.ERROR_LOCKOUT -> {
                        "Too many unsuccessful attempts. " +
                                "Biometric authentication is temporarily locked."
                    }

                    BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> {
                        "Biometric authentication is permanently locked. " +
                                "Please unlock your device using your device credentials."
                    }

                    BiometricPrompt.ERROR_USER_CANCELED -> {
                        "Biometric authentication was cancelled by the user."
                    }

                    BiometricPrompt.ERROR_NEGATIVE_BUTTON -> {
                        "Biometric authentication was cancelled."
                    }

                    BiometricPrompt.ERROR_CANCELED -> {
                        "Biometric authentication was cancelled."
                    }

                    BiometricPrompt.ERROR_HW_UNAVAILABLE -> {
                        "Biometric hardware is currently unavailable."
                    }

                    else -> {
                        errString.toString()
                    }
                }

                onError(message)
            }

            /**
             * Called when biometric recognition fails.
             *
             * The prompt remains open so the user can try again.
             */
            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                onFailed()
            }
        }

        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            callback
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric Authentication")
            .setSubtitle("Verify your identity to access your password.")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
            )
            .setNegativeButtonText("Cancel")
            .build()

        // CryptoObject is required for secure cryptographic authentication.
        biometricPrompt.authenticate(
            promptInfo,
            BiometricPrompt.CryptoObject(cipher)
        )
    }
}
