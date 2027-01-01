package ao.co.isptec.aplm.geskitinfo.data.remote.dto

data class LoginResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String?,
    val user: UserDto?
)
