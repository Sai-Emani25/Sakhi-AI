package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.security.VaultSecurityManager
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(
    entities = [
        CycleLogEntity::class,
        ChatMessageEntity::class,
        CheckupRequestEntity::class,
        ResourceOrderEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(SakhiTypeConverters::class)
abstract class SakhiDatabase : RoomDatabase() {
    abstract fun sakhiDao(): SakhiDao

    companion object {
        @Volatile
        private var instance: SakhiDatabase? = null

        fun getInstance(context: Context, securityManager: VaultSecurityManager): SakhiDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildEncryptedDatabase(context.applicationContext, securityManager)
                    .also { instance = it }
            }
        }

        private fun buildEncryptedDatabase(
            appContext: Context,
            securityManager: VaultSecurityManager
        ): SakhiDatabase {
            System.loadLibrary("sqlcipher")
            val factory = SupportOpenHelperFactory(securityManager.getDatabasePassphrase())
            return Room.databaseBuilder(
                appContext,
                SakhiDatabase::class.java,
                "sakhi_encrypted_vault.db"
            )
                .openHelperFactory(factory)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
    }
}
