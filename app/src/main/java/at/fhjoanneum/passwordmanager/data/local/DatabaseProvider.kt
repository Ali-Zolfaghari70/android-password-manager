
package at.fhjoanneum.passwordmanager.data.local

import android.content.Context
import androidx.room.Room

/**
 * Provides access to the application's Room database.
 *
 * The database is created only once and reused whenever it is needed.
 */
object DatabaseProvider {

    @Volatile
    private var INSTANCE: PasswordDatabase? = null

    /**
     * Returns the existing database instance or creates a new one.
     *
     * @param context Application context used to create the database.
     * @return The application's Room database instance.
     */
    fun getDatabase(context: Context): PasswordDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                PasswordDatabase::class.java,
                "password_manager_database"
            ).build().also { database ->
                INSTANCE = database
            }
        }
    }
}
