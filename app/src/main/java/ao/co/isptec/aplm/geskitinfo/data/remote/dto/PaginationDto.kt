package ao.co.isptec.aplm.geskitinfo.data.remote.dto

data class PaginationMeta(
    val currentPage: Int,
    val lastPage: Int,
    val perPage: Int,
    val total: Int
)

data class PaginatedResponse<T>(
    val data: List<T>,
    val meta: PaginationMeta
)
