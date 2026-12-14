
package at.fhjoanneum.passwordmanager.security

/**
 * Indicates that the encryption key has been permanently invalidated.
 *
 * This can happen when the biometric enrollment changes.
 * Existing passwords encrypted with this key cannot be decrypted.
 */
class InvalidatedEncryptionKeyException(
    cause: Throwable? = null
) : Exception(
    "Your biometric credentials have changed. " +
            "Your previous encryption key is no longer valid.",
    cause
)
