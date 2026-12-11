
package at.fhjoanneum.passwordmanager.data.model

data class PasswordEntry(
    val id: String,
    val title: String,
    val username: String,
    val encryptedPassword: ByteArray,
    val initializationVector: ByteArray,
    val createdAt: Long,
    val updatedAt: Long
)
