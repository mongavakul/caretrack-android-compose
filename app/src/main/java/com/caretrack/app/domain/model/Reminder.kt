package com.caretrack.app.domain.model

data class Reminder(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val scheduledAtMillis: Long,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)
