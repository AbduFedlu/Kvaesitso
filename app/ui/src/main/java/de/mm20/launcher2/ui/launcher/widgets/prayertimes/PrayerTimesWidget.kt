package de.mm20.launcher2.ui.launcher.widgets.prayertimes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.CalculationParameters
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.HighLatitudeRule
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import de.mm20.launcher2.ui.R
import de.mm20.launcher2.ui.theme.transparency.transparency
import de.mm20.launcher2.widgets.PrayerTimesWidget
import de.mm20.launcher2.widgets.PrayerTimesWidgetConfig
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class PrayerCalcMethod(
    val id: String,
    val displayName: String,
    val shortName: String,
) {
    MWL("mwl", "Muslim World League (MWL)", "MWL"),
    EGYPTIAN("egyptian", "Egyptian General Authority", "Egypt"),
    ISNA("isna", "ISNA (North America)", "ISNA"),
    UMM_AL_QURA("umm_al_qura", "Umm al-Qura (Makkah)", "Umm al-Qura"),
    KARACHI("karachi", "Univ. of Islamic Sciences, Karachi", "Karachi"),
    TURKEY("turkey", "Diyanet (Turkey)", "Diyanet"),
    TEHRAN("tehran", "Institute of Geophysics, Tehran", "Tehran"),
    DUBAI("dubai", "Dubai", "Dubai"),
    KUWAIT("kuwait", "Kuwait", "Kuwait"),
    QATAR("qatar", "Qatar", "Qatar"),
    SINGAPORE("singapore", "Singapore", "Singapore"),
    MOONSIGHTING("moonsighting", "Moonsighting Committee", "Moonsighting"),
    ;

    fun toParameters(): CalculationParameters = when (this) {
        MWL -> CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
        EGYPTIAN -> CalculationMethod.EGYPTIAN.parameters
        ISNA -> CalculationMethod.NORTH_AMERICA.parameters
        UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA.parameters
        KARACHI -> CalculationMethod.KARACHI.parameters
        TURKEY -> CalculationParameters(18.0, 17.0, CalculationMethod.OTHER).apply {
            adjustments.sunrise = -7
            adjustments.dhuhr = 5
            adjustments.asr = 4
            adjustments.maghrib = 7
        }
        TEHRAN -> CalculationParameters(17.7, 14.0, CalculationMethod.OTHER)
        DUBAI -> CalculationMethod.DUBAI.parameters
        KUWAIT -> CalculationMethod.KUWAIT.parameters
        QATAR -> CalculationMethod.QATAR.parameters
        SINGAPORE -> CalculationMethod.SINGAPORE.parameters
        MOONSIGHTING -> CalculationMethod.MOON_SIGHTING_COMMITTEE.parameters
    }

    companion object {
        fun fromId(id: String?): PrayerCalcMethod =
            entries.firstOrNull { it.id == id } ?: MWL
    }
}

data class PrayerCityPreset(
    val name: String,
    val shortName: String,
    val latitude: Double,
    val longitude: Double,
    val methodId: String,
)

object PrayerCityPresets {
    val ALL: List<PrayerCityPreset> = listOf(
        PrayerCityPreset("Addis Ababa, Ethiopia", "Addis Ababa", 9.0320, 38.7469, "mwl"),
        PrayerCityPreset("Dire Dawa, Ethiopia", "Dire Dawa", 9.5931, 41.8661, "mwl"),
        PrayerCityPreset("Bahir Dar, Ethiopia", "Bahir Dar", 11.5742, 37.3614, "mwl"),
        PrayerCityPreset("Mekelle, Ethiopia", "Mekelle", 13.4967, 39.4753, "mwl"),
        PrayerCityPreset("Hawassa, Ethiopia", "Hawassa", 7.0621, 38.4763, "mwl"),
        PrayerCityPreset("Harar, Ethiopia", "Harar", 9.3139, 42.1182, "mwl"),
        PrayerCityPreset("Jimma, Ethiopia", "Jimma", 7.6734, 36.8344, "mwl"),
        PrayerCityPreset("Makkah, Saudi Arabia", "Makkah", 21.4225, 39.8262, "umm_al_qura"),
        PrayerCityPreset("Madinah, Saudi Arabia", "Madinah", 24.4672, 39.6111, "umm_al_qura"),
        PrayerCityPreset("Cairo, Egypt", "Cairo", 30.0444, 31.2357, "egyptian"),
        PrayerCityPreset("Istanbul, Turkey", "Istanbul", 41.0082, 28.9784, "turkey"),
        PrayerCityPreset("Dubai, UAE", "Dubai", 25.2048, 55.2708, "dubai"),
        PrayerCityPreset("Nairobi, Kenya", "Nairobi", -1.2921, 36.8219, "mwl"),
        PrayerCityPreset("Mogadishu, Somalia", "Mogadishu", 2.0469, 45.3182, "mwl"),
        PrayerCityPreset("Khartoum, Sudan", "Khartoum", 15.5007, 32.5599, "egyptian"),
        PrayerCityPreset("London, UK", "London", 51.5074, -0.1278, "mwl"),
        PrayerCityPreset("New York, USA", "New York", 40.7128, -74.0060, "isna"),
        PrayerCityPreset("Toronto, Canada", "Toronto", 43.6532, -79.3832, "isna"),
        PrayerCityPreset("Karachi, Pakistan", "Karachi", 24.8607, 67.0011, "karachi"),
        PrayerCityPreset("Kuala Lumpur, Malaysia", "Kuala Lumpur", 3.1390, 101.6869, "singapore"),
        PrayerCityPreset("Jakarta, Indonesia", "Jakarta", -6.2088, 106.8456, "singapore"),
    )
}

private enum class PrayerSlot(val shortLabel: String, val isFard: Boolean) {
    FAJR("Fajr", true),
    SUNRISE("Sunrise", false),
    DHUHR("Dhuhr", true),
    ASR("Asr", true),
    MAGHRIB("Maghrib", true),
    ISHA("Isha", true),
}

private data class PrayerTimeItem(
    val slot: PrayerSlot,
    val label: String,
    val epochMillis: Long,
    val isTomorrow: Boolean,
)

private data class PrayerScheduleSnapshot(
    val nextPrayer: PrayerTimeItem,
    val followingPrayer: PrayerTimeItem?,
    val displayList: List<PrayerTimeItem>,
    val methodShortName: String,
    val madhabLabel: String,
    val countdownLabel: String,
)

private val FORMAT_12H: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.US)

private fun formatTime12h(epochMillis: Long, zoneId: ZoneId): String =
    Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalTime().format(FORMAT_12H)

private fun formatCountdown(remainingMillis: Long): String {
    val totalMinutes = (remainingMillis / 60_000L).coerceAtLeast(0L)
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
        totalMinutes == 0L -> "now"
        hours == 0L -> "in ${minutes}m"
        minutes == 0L -> "in ${hours}h"
        else -> "in ${hours}h ${minutes}m"
    }
}

private fun calculateDay(
    date: LocalDate,
    config: PrayerTimesWidgetConfig,
    isTomorrow: Boolean,
): List<PrayerTimeItem> {
    val method = PrayerCalcMethod.fromId(config.methodId)
    val params = method.toParameters().apply {
        madhab = if (config.hanafiAsr) Madhab.HANAFI else Madhab.SHAFI
        highLatitudeRule = HighLatitudeRule.MIDDLE_OF_THE_NIGHT
    }
    val coordinates = Coordinates(config.latitude, config.longitude)
    val components = DateComponents(date.year, date.monthValue, date.dayOfMonth)
    val times = PrayerTimes(coordinates, components, params)
    val isFriday = date.dayOfWeek == DayOfWeek.FRIDAY

    val items = mutableListOf<PrayerTimeItem>()
    times.fajr?.let { items.add(PrayerTimeItem(PrayerSlot.FAJR, "Fajr", it.time, isTomorrow)) }
    if (config.showSunrise) {
        times.sunrise?.let { items.add(PrayerTimeItem(PrayerSlot.SUNRISE, "Sunrise", it.time, isTomorrow)) }
    }
    times.dhuhr?.let {
        items.add(
            PrayerTimeItem(
                PrayerSlot.DHUHR,
                if (isFriday) "Jumu'ah" else "Dhuhr",
                it.time,
                isTomorrow,
            )
        )
    }
    times.asr?.let { items.add(PrayerTimeItem(PrayerSlot.ASR, "Asr", it.time, isTomorrow)) }
    times.maghrib?.let { items.add(PrayerTimeItem(PrayerSlot.MAGHRIB, "Maghrib", it.time, isTomorrow)) }
    times.isha?.let { items.add(PrayerTimeItem(PrayerSlot.ISHA, "Isha", it.time, isTomorrow)) }
    return items
}

private fun buildSnapshot(
    config: PrayerTimesWidgetConfig,
    nowMillis: Long,
    zoneId: ZoneId,
): PrayerScheduleSnapshot? {
    val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
    val todayList = calculateDay(today, config, isTomorrow = false)
    val tomorrowList = calculateDay(today.plusDays(1), config, isTomorrow = true)

    val combinedFard = (todayList + tomorrowList).filter { it.slot.isFard }
    val nextIdx = combinedFard.indexOfFirst { it.epochMillis > nowMillis }
    if (nextIdx < 0) return null

    val next = combinedFard[nextIdx]
    val following = combinedFard.getOrNull(nextIdx + 1)
    val displayList = if (next.isTomorrow) tomorrowList else todayList
    val method = PrayerCalcMethod.fromId(config.methodId)

    return PrayerScheduleSnapshot(
        nextPrayer = next,
        followingPrayer = following,
        displayList = displayList,
        methodShortName = method.shortName,
        madhabLabel = if (config.hanafiAsr) "Hanafi" else "Standard",
        countdownLabel = formatCountdown(next.epochMillis - nowMillis),
    )
}

@Composable
fun PrayerTimesWidget(widget: PrayerTimesWidget) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val zoneId = remember { ZoneId.systemDefault() }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var expandedOverride by remember(widget.id, widget.config.showAllPrayers) {
        mutableStateOf(widget.config.showAllPrayers)
    }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                nowMillis = System.currentTimeMillis()
                delay(30_000L)
            }
        }
    }

    val snapshot = remember(widget.config, nowMillis / 30_000L, zoneId) {
        buildSnapshot(widget.config, nowMillis, zoneId)
    } ?: return

    val next = snapshot.nextPrayer
    val nextTimeText = formatTime12h(next.epochMillis, zoneId)

    val iconRes = when (next.slot) {
        PrayerSlot.FAJR, PrayerSlot.ISHA -> R.drawable.dark_mode_24px
        PrayerSlot.DHUHR, PrayerSlot.ASR, PrayerSlot.SUNRISE -> R.drawable.light_mode_24px
        PrayerSlot.MAGHRIB -> R.drawable.schedule_24px
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
                .clickable { expandedOverride = !expandedOverride },
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(
                        top = 16.dp,
                        end = 16.dp,
                        start = 16.dp,
                        bottom = if (expandedOverride) 8.dp else 16.dp,
                    )
            ) {
                Text(
                    text = widget.config.locationLabel.ifBlank { "Prayer Times" },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    modifier = Modifier.padding(vertical = 2.dp),
                    text = nextTimeText,
                    style = MaterialTheme.typography.headlineLarge,
                )

                Text(
                    text = "${next.label} · ${snapshot.countdownLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${snapshot.methodShortName} · ${snapshot.madhabLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(
                modifier = Modifier
                    .padding(
                        top = 16.dp,
                        end = 16.dp,
                        bottom = if (expandedOverride) 8.dp else 16.dp,
                    ),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = next.label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
                snapshot.followingPrayer?.let { after ->
                    Text(
                        modifier = Modifier.padding(top = 6.dp),
                        text = "${after.label} ${formatTime12h(after.epochMillis, zoneId)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        AnimatedVisibility(visible = expandedOverride) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer.copy(
                    alpha = MaterialTheme.transparency.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, bottom = 8.dp, end = 8.dp),
                shape = MaterialTheme.shapes.small,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    for (item in snapshot.displayList) {
                        val isNext = item.slot == next.slot && item.isTomorrow == next.isTomorrow
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .then(
                                    if (isNext) {
                                        Modifier.background(
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = item.slot.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isNext) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                            )
                            Text(
                                modifier = Modifier.padding(top = 2.dp),
                                text = formatTime12h(item.epochMillis, zoneId),
                                fontSize = 10.sp,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                color = if (isNext) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                            )
                        }
                    }
                }
            }
        }
    }
}
