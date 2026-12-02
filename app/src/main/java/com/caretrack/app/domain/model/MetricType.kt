package com.caretrack.app.domain.model

enum class MetricType(
    val displayName: String,
    val shortName: String,
    val unit: String,
    val primaryLabel: String,
    val secondaryLabel: String? = null,
    val minPrimary: Double,
    val maxPrimary: Double,
    val minSecondary: Double? = null,
    val maxSecondary: Double? = null,
    val referenceRangeText: String
) {
    HEART_RATE(
        displayName = "Heart Rate",
        shortName = "Heart Rate",
        unit = "bpm",
        primaryLabel = "Beats per minute",
        minPrimary = 30.0,
        maxPrimary = 240.0,
        referenceRangeText = "Typical resting range: 60–100 bpm"
    ),
    BLOOD_PRESSURE(
        displayName = "Blood Pressure",
        shortName = "BP",
        unit = "mmHg",
        primaryLabel = "Systolic",
        secondaryLabel = "Diastolic",
        minPrimary = 60.0,
        maxPrimary = 260.0,
        minSecondary = 35.0,
        maxSecondary = 160.0,
        referenceRangeText = "Typical normal range: <120 / <80 mmHg"
    ),
    OXYGEN_SATURATION(
        displayName = "Oxygen Saturation",
        shortName = "SpO₂",
        unit = "%",
        primaryLabel = "SpO₂ percentage",
        minPrimary = 50.0,
        maxPrimary = 100.0,
        referenceRangeText = "Typical healthy range: 95–100%"
    ),
    WEIGHT(
        displayName = "Weight",
        shortName = "Weight",
        unit = "kg",
        primaryLabel = "Weight (kg)",
        minPrimary = 20.0,
        maxPrimary = 350.0,
        referenceRangeText = "Track steady long-term trends"
    )
}
