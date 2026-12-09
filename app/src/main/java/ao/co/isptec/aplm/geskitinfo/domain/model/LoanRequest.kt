package ao.co.isptec.aplm.geskitinfo.domain.model

data class LoanRequest(
    val code: String,
    val createdAt: String,
    val technicianId: String,
    val technicianName: String,
    val requesterId: String = "",
    val requesterName: String = "",
    val department: String = "",
    val items: List<Equipment> = emptyList(),
    val dueDate: String = "",
    val location: Location? = null,
    val status: RequestStatus = RequestStatus.EM_COMPOSICAO,
    val deadlineIndicator: DeadlineStatus = DeadlineStatus.NORMAL,
    val returnedOrTransferredAt: String? = null,
    val receivedBy: String? = null,
    val parentRequestId: String? = null,
    val childRequestId: String? = null,
    val helperId: String? = null,
    val helperName: String? = null,
    val events: List<RequestEvent> = emptyList(),
    val issues: List<IssueReport> = emptyList()
)
