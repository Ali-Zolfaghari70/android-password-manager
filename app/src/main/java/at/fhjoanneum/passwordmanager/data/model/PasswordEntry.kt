
package at.fhjoanneum.passwordmanager.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "password_entries")
data class PasswordEntry(
    @PrimaryKey
    val id: String,
    val title: String,
    val username: String,
    val encryptedPassword: ByteArray,
    val initializationVector: ByteArray,
    val createdAt: Long,
    val updatedAt: Long
)
