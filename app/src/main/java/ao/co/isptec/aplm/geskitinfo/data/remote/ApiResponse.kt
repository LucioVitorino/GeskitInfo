package ao.co.isptec.aplm.geskitinfo.data.remote

data class ApiError(
    val code: String?,
    val details: Any?
)

data class ApiResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?,
    val errors: ApiError?,
    val statusCode: Int,
    val headers: Map<String, List<String>>,
    val requestId: String?
)
