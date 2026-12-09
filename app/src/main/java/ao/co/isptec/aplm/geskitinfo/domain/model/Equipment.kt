package ao.co.isptec.aplm.geskitinfo.domain.model

data class Equipment(
    val code: String,
    val name: String,
    val type: String,
    val description: String = "",
    val status: String = "Disponível"
)
