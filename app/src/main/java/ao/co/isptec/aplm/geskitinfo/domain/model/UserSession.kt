package ao.co.isptec.aplm.geskitinfo.domain.model

data class UserSession(
    val userId: String,
    val name: String,
    val email: String,
    val department: String,
    val role: UserRole
)
