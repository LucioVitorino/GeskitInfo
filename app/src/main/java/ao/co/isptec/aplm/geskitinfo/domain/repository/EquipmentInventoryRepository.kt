package ao.co.isptec.aplm.geskitinfo.domain.repository

import ao.co.isptec.aplm.geskitinfo.data.remote.dto.EquipmentCreateRequest
import ao.co.isptec.aplm.geskitinfo.data.remote.dto.EquipmentUpdateRequest
import ao.co.isptec.aplm.geskitinfo.data.remote.dto.PaginatedResponse
import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentPhoto

interface EquipmentInventoryRepository {
    suspend fun getEquipments(
        page: Int = 1,
        perPage: Int = 15,
        categoryId: Int? = null,
        status: String? = null,
        search: String? = null
    ): Result<PaginatedResponse<Equipment>>

    suspend fun getEquipmentById(id: Int): Result<Equipment>
    suspend fun createEquipment(request: EquipmentCreateRequest): Result<Equipment>
    suspend fun updateEquipment(id: Int, request: EquipmentUpdateRequest): Result<Equipment>
    suspend fun updateEquipmentStatus(id: Int, status: String): Result<Equipment>
    suspend fun getPhotos(equipmentId: Int): Result<List<EquipmentPhoto>>
    suspend fun uploadPhoto(equipmentId: Int, fileBytes: ByteArray, fileName: String, mimeType: String): Result<EquipmentPhoto>
    suspend fun deletePhoto(equipmentId: Int, photoId: Int): Result<Unit>
}
