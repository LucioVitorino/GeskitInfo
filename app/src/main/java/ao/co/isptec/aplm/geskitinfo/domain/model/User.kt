package ao.co.isptec.aplm.geskitinfo.domain.model

data class User(
    val id: Int,
    val fullName: String,
    val email: String,
    val departmentId: Int?,
    val role: String?
)
