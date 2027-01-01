package ao.co.isptec.aplm.geskitinfo.domain.model

data class Equipment(
    val code: String,
    val name: String,
    val type: String,
    val description: String = "",
    val status: String = "DISPONIVEL",
    val id: Int? = null,
    val categoryId: Int? = null,
    val categoryName: String? = null,
    val brand: String? = null,
    val model: String? = null,
    val photos: List<EquipmentPhoto> = emptyList()
)
