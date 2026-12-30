package ao.co.isptec.aplm.geskitinfo.data.remote

data class HttpResponse(
    val statusCode: Int,
    val body: String?,
    val headers: Map<String, List<String>>,
    val isSuccessful: Boolean
)
