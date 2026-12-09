package ao.co.isptec.aplm.geskitinfo.data.repository

import ao.co.isptec.aplm.geskitinfo.data.mock.MockDataProvider
import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.repository.EquipmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class InMemoryEquipmentRepository : EquipmentRepository {

    private val _equipmentList = MutableStateFlow(MockDataProvider.sampleEquipment)

    override fun getAllEquipment(): Flow<List<Equipment>> = _equipmentList.asStateFlow()

    override fun getEquipmentByCode(code: String): Equipment? {
        return _equipmentList.value.find { it.code.equals(code, ignoreCase = true) }
    }

    override fun searchEquipment(query: String): Flow<List<Equipment>> {
        return _equipmentList.map { list ->
            if (query.isBlank()) list
            else list.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.code.contains(query, ignoreCase = true) ||
                it.type.contains(query, ignoreCase = true)
            }
        }
    }
}
