package com.caretrack.app.core.database

import androidx.room.TypeConverter
import com.caretrack.app.domain.model.MetricType

class Converters {
    @TypeConverter
    fun fromMetricType(value: MetricType): String = value.name

    @TypeConverter
    fun toMetricType(value: String): MetricType = MetricType.valueOf(value)
}
