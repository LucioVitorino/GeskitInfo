package ao.co.isptec.aplm.geskitinfo.domain.model

data class RequestEvent(
    val id: String,
    val timestamp: String,
    val actorName: String,
    val contextRole: String,
    val eventType: String,
    val originDestination: String = "",
    val notes: String = ""
)
