package com.caretrack.app.core.designsystem.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.caretrack.app.core.designsystem.theme.BloodPressureAccent
import com.caretrack.app.core.designsystem.theme.CareTrackTheme
import com.caretrack.app.core.designsystem.theme.HeartRateAccent
import com.caretrack.app.core.designsystem.theme.Spo2Accent
import com.caretrack.app.core.designsystem.theme.WeightAccent
import com.caretrack.app.domain.model.HealthStatus
import com.caretrack.app.domain.model.MetricType

fun MetricType.icon(): ImageVector = when (this) {
    MetricType.HEART_RATE -> Icons.Rounded.Favorite
    MetricType.BLOOD_PRESSURE -> Icons.Rounded.Speed
    MetricType.OXYGEN_SATURATION -> Icons.Rounded.Air
    MetricType.WEIGHT -> Icons.Rounded.MonitorWeight
}

fun MetricType.accentColor(): Color = when (this) {
    MetricType.HEART_RATE -> HeartRateAccent
    MetricType.BLOOD_PRESSURE -> BloodPressureAccent
    MetricType.OXYGEN_SATURATION -> Spo2Accent
    MetricType.WEIGHT -> WeightAccent
}

@Composable
fun MetricType.containerColor(): Color {
    val extended = CareTrackTheme.extendedColors
    return when (this) {
        MetricType.HEART_RATE -> extended.heartRateContainer
        MetricType.BLOOD_PRESSURE -> extended.bloodPressureContainer
        MetricType.OXYGEN_SATURATION -> extended.spo2Container
        MetricType.WEIGHT -> extended.weightContainer
    }
}

fun HealthStatus.toStatusTone(): StatusTone = when (this) {
    HealthStatus.OPTIMAL, HealthStatus.NORMAL -> StatusTone.NORMAL
    HealthStatus.ELEVATED -> StatusTone.ELEVATED
    HealthStatus.ATTENTION -> StatusTone.ALERT
}
