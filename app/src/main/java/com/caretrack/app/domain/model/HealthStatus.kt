package com.caretrack.app.domain.model

enum class HealthStatus(val label: String) {
    OPTIMAL("Optimal"),
    NORMAL("Normal"),
    ELEVATED("Elevated"),
    ATTENTION("Needs Review")
}
