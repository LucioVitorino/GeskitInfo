package ao.co.isptec.aplm.geskitinfo.domain.model

data class EquipmentPhoto(
    val id: Int,
    val equipmentId: Int,
    val url: String,
    val mimeType: String? = null,
    val size: Long? = null
)
