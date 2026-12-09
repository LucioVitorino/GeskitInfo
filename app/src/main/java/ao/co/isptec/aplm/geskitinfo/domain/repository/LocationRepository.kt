package ao.co.isptec.aplm.geskitinfo.domain.repository

import ao.co.isptec.aplm.geskitinfo.domain.model.Location
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun getAllLocations(): Flow<List<Location>>
    fun getLocationById(id: String): Location?
    fun getDtiLocation(): Location?
    fun addLocation(location: Location)
    fun deleteLocation(id: String)
    fun isWithinDtiRadius(latitude: Double, longitude: Double): Boolean
}
