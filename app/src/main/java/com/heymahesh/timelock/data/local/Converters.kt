package com.heymahesh.timelock.data.local

import androidx.room.TypeConverter
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeParseException

class Converters {
    @TypeConverter
    fun fromDayOfWeekSet(days: Set<DayOfWeek>?): String {
        return days?.joinToString(",") { it.name } ?: ""
    }

    @TypeConverter
    fun toDayOfWeekSet(data: String?): Set<DayOfWeek> {
        if (data.isNullOrEmpty()) return DayOfWeek.entries.toSet()
        return data.split(",")
            .filter { it.isNotBlank() }
            .mapNotNull {
                try {
                    DayOfWeek.valueOf(it)
                } catch (_: IllegalArgumentException) {
                    null
                }
            }
            .toSet()
    }

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String {
        return date?.toString() ?: ""
    }

    @TypeConverter
    fun toLocalDate(data: String?): LocalDate {
        if (data.isNullOrEmpty()) return LocalDate.now()
        return try {
            LocalDate.parse(data)
        } catch (_: DateTimeParseException) {
            LocalDate.now()
        }
    }
}
