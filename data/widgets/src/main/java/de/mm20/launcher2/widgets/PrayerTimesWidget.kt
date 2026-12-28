package de.mm20.launcher2.widgets

import android.content.Context
import de.mm20.launcher2.database.entities.PartialWidgetEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID

@Serializable
data class PrayerTimesWidgetConfig(
    val showAllPrayers: Boolean = true,
    val showSunrise: Boolean = false,
    val locationLabel: String = "Addis Ababa",
    val latitude: Double = 9.0320,
    val longitude: Double = 38.7469,
    val methodId: String = "mwl",
    val hanafiAsr: Boolean = false,
)

data class PrayerTimesWidget(
    override val id: UUID,
    val config: PrayerTimesWidgetConfig = PrayerTimesWidgetConfig(),
) : Widget() {

    override fun toDatabaseEntity(): PartialWidgetEntity {
        return PartialWidgetEntity(
            id = id,
            type = Type,
            config = Json.encodeToString(config),
        )
    }

    override fun getLabel(context: Context): String {
        return context.getString(R.string.widget_name_prayer_times)
    }

    companion object {
        const val Type = "prayer_times"
    }
}
