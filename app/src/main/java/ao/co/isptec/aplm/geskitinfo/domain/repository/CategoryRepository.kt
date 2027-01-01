package ao.co.isptec.aplm.geskitinfo.domain.repository

import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentCategory

interface CategoryRepository {
    suspend fun getCategories(): Result<List<EquipmentCategory>>
    suspend fun createCategory(name: String, description: String?): Result<EquipmentCategory>
    suspend fun updateCategory(id: Int, name: String, description: String?): Result<EquipmentCategory>
}
