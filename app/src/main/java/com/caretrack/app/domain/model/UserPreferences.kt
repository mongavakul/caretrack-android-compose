package com.caretrack.app.domain.model

enum class AppThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

data class UserProfile(
    val name: String = "Alex Morgan",
    val email: String = "alex.morgan@caretrack.demo",
    val age: Int = 34
) {
    val initials: String
        get() = name.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "CT" }

    val firstName: String
        get() = name.trim().substringBefore(" ").ifEmpty { "there" }
}

data class NotificationPreferences(
    val remindersEnabled: Boolean = true,
    val dailyCheckInEnabled: Boolean = true
)

data class UserPreferences(
    val profile: UserProfile = UserProfile(),
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val notifications: NotificationPreferences = NotificationPreferences()
)
