package com.heymahesh.timelock

import android.app.Application
import androidx.room.Room
import com.heymahesh.timelock.data.local.TimeLockDatabase
import com.heymahesh.timelock.data.preferences.PersonalizationDataStore
import com.heymahesh.timelock.data.preferences.SettingsDataStore
import com.heymahesh.timelock.data.repository.AppLimitRepository
import com.heymahesh.timelock.data.repository.DailyUsageRepository
import com.heymahesh.timelock.data.repository.FriendRepository
import com.heymahesh.timelock.data.repository.SettingsRepository
import com.heymahesh.timelock.data.repository.TimeRequestRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TimeLockApplication : Application() {

    lateinit var database: TimeLockDatabase
        private set

    lateinit var settingsDataStore: SettingsDataStore
        private set

    lateinit var personalizationDataStore: PersonalizationDataStore
        private set

    lateinit var appLimitRepository: AppLimitRepository
        private set

    lateinit var dailyUsageRepository: DailyUsageRepository
        private set

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var friendRepository: FriendRepository
        private set

    lateinit var timeRequestRepository: TimeRequestRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        database = Room.databaseBuilder(
            this,
            TimeLockDatabase::class.java,
            "timelock_db"
        )
            .addMigrations(TimeLockDatabase.MIGRATION_1_2, TimeLockDatabase.MIGRATION_2_3)
            .build()

        settingsDataStore = SettingsDataStore(this)
        personalizationDataStore = PersonalizationDataStore(this)

        appLimitRepository = AppLimitRepository(database.appLimitDao())
        dailyUsageRepository = DailyUsageRepository(database.dailyUsageDao())
        settingsRepository = SettingsRepository(settingsDataStore)
        friendRepository = FriendRepository(database.friendDao())
        timeRequestRepository = TimeRequestRepository(database.timeRequestDao())

        // Background housekeeping: prune usages older than 30 days
        CoroutineScope(Dispatchers.IO).launch {
            try {
                dailyUsageRepository.pruneOldUsages()
            } catch (_: Exception) {
            }
        }
    }

    companion object {
        lateinit var instance: TimeLockApplication
            private set
    }
}
