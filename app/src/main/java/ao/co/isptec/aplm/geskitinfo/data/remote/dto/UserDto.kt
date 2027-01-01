package ao.co.isptec.aplm.geskitinfo.data.remote.dto

data class UserDto(
    val id: Int,
    val fullName: String,
    val email: String,
    val departmentId: Int?,
    val departmentName: String?,
    val role: String?
)
