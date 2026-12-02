package com.caretrack.app.domain.model

enum class DateRange(val days: Int?, val label: String) {
    SEVEN_DAYS(7, "7D"),
    THIRTY_DAYS(30, "30D"),
    NINETY_DAYS(90, "90D"),
    ALL(null, "All")
}
