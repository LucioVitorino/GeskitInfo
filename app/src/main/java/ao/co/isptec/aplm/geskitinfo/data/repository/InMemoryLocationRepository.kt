package ao.co.isptec.aplm.geskitinfo.data.repository

import ao.co.isptec.aplm.geskitinfo.data.mock.MockDataProvider
import ao.co.isptec.aplm.geskitinfo.domain.model.Location
import ao.co.isptec.aplm.geskitinfo.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class InMemoryLocationRepository : LocationRepository {

    private val _locations = MutableStateFlow(MockDataProvider.sampleLocations)

    override fun getAllLocations(): Flow<List<Location>> = _locations.asStateFlow()

    override fun getLocationById(id: String): Location? {
        return _locations.value.find { it.id == id }
    }

    override fun getDtiLocation(): Location? {
        return _locations.value.find { it.isDti }
    }

    override fun addLocation(location: Location) {
        val current = _locations.value.toMutableList()
        current.add(location)
        _locations.value = current
    }

    override fun deleteLocation(id: String) {
        val current = _locations.value.toMutableList()
        current.removeAll { it.id == id }
        _locations.value = current
    }

    override fun isWithinDtiRadius(latitude: Double, longitude: Double): Boolean {
        val dti = getDtiLocation() ?: return false
        val dtiLat = dti.latitude ?: return false
        val dtiLon = dti.longitude ?: return false
        val radius = dti.radiusMeters ?: 50.0

        val distance = calculateDistanceInMeters(latitude, longitude, dtiLat, dtiLon)
        return distance <= radius
    }

    private fun calculateDistanceInMeters(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val earthRadius = 6371000.0 // meters
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }
}
