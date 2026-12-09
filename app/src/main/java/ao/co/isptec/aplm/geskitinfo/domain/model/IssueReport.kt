package ao.co.isptec.aplm.geskitinfo.domain.model

data class IssueReport(
    val id: String,
    val equipmentCode: String,
    val issueType: String,
    val description: String,
    val reportedBy: String,
    val timestamp: String
)
