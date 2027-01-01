package ao.co.isptec.aplm.geskitinfo.domain.model

data class AuthResult(
    val token: AuthToken,
    val user: User,
    val session: UserSession
)
