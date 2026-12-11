
package at.fhjoanneum.passwordmanager.security.biometric

import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import javax.crypto.Cipher
import androidx.biometric.BiometricManager

/**
 * Manages biometric authentication using Android BiometricPrompt.
 *
 * The Cipher is passed through a CryptoObject to connect
 * biometric authentication with encryption or decryption.
 */
class BiometricPromptManager {

    /**
     * Shows the biometric authentication dialog.
     *
     * Authentication must succeed before the returned Cipher
     * can be used for encryption or decryption.
     *
     * @param activity Activity used to display the biometric dialog.
     * @param cipher Initialized Cipher for encryption or decryption.
     * @param onSuccess Called with the authenticated Cipher.
     * @param onError Called when authentication cannot be completed.
     * @param onFailed Called when biometric verification fails.
     */
    fun authenticate(
        activity: FragmentActivity,
        cipher: Cipher,
        onSuccess: (Cipher) -> Unit,
        onError: (String) -> Unit,
        onFailed: () -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)

        val callback = object : BiometricPrompt.AuthenticationCallback() {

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

            override fun onAuthenticationError(
                errorCode: Int,
                errString: CharSequence
            ) {
                super.onAuthenticationError(errorCode, errString)

                onError(errString.toString())
            }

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

        biometricPrompt.authenticate(
            promptInfo,
            BiometricPrompt.CryptoObject(cipher)
        )
    }
}
