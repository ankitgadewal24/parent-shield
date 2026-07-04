package com.parentingcontrol.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.parentingcontrol.data.dao.AppLockConfigDao
import com.parentingcontrol.data.dao.ParentSettingDao
import com.parentingcontrol.data.model.AppLockConfig
import com.parentingcontrol.data.model.ParentSetting
import com.parentingcontrol.data.model.TimeRange

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromTimeRangeList(value: List<TimeRange>?): String {
        return gson.toJson(value ?: emptyList<TimeRange>())
    }

    @TypeConverter
    fun toTimeRangeList(value: String?): List<TimeRange> {
        if (value.isNullOrEmpty()) return emptyList()
        val listType = object : TypeToken<List<TimeRange>>() {}.type
        return gson.fromJson(value, listType)
    }
}

@Database(entities = [ParentSetting::class, AppLockConfig::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun parentSettingDao(): ParentSettingDao
    abstract fun appLockConfigDao(): AppLockConfigDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "parentshield_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
