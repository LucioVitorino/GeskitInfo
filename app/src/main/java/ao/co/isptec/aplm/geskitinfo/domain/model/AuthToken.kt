package ao.co.isptec.aplm.geskitinfo.domain.model

data class AuthToken(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer"
)
