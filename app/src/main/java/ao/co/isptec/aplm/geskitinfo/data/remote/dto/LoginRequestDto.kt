package ao.co.isptec.aplm.geskitinfo.data.remote.dto

data class LoginRequestDto(
    val email: String,
    val password: String,
    val deviceId: String
)
