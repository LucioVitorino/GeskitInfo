package ao.co.isptec.aplm.geskitinfo.domain.model

enum class LocationType {
    GPS,
    WIFI_BEACON
}

data class Location(
    val id: String,
    val name: String,
    val type: LocationType,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val radiusMeters: Double? = null,
    val wifiBeaconIds: List<String> = emptyList(),
    val isDti: Boolean = false,
    val creatorId: String = ""
)
