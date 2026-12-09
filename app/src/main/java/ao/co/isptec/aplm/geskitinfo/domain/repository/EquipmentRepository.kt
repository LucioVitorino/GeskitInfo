package ao.co.isptec.aplm.geskitinfo.domain.repository

import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import kotlinx.coroutines.flow.Flow

interface EquipmentRepository {
    fun getAllEquipment(): Flow<List<Equipment>>
    fun getEquipmentByCode(code: String): Equipment?
    fun searchEquipment(query: String): Flow<List<Equipment>>
}
