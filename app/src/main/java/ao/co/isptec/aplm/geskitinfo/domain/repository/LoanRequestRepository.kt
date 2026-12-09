package ao.co.isptec.aplm.geskitinfo.domain.repository

import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.model.IssueReport
import ao.co.isptec.aplm.geskitinfo.domain.model.LoanRequest
import ao.co.isptec.aplm.geskitinfo.domain.model.RequestStatus
import kotlinx.coroutines.flow.Flow

interface LoanRequestRepository {
    fun getAllRequests(): Flow<List<LoanRequest>>
    fun getRequestsByRequester(requesterId: String): Flow<List<LoanRequest>>
    fun getRequestsByTechnician(technicianId: String): Flow<List<LoanRequest>>
    fun getRequestsAssistedBy(helperId: String): Flow<List<LoanRequest>>
    fun getRequestByCode(code: String): LoanRequest?
    fun createRequest(technicianId: String, technicianName: String, items: List<Equipment>): LoanRequest
    fun updateRequestStatus(code: String, status: RequestStatus): Boolean
    fun confirmPickup(code: String, requesterId: String, requesterName: String, department: String): Boolean
    fun reportIssue(issue: IssueReport): Boolean
    fun transferRequest(code: String, newRequesterId: String, newRequesterName: String): LoanRequest?
    fun assignHelper(code: String, helperEmail: String): Boolean
    fun cancelRequest(code: String): Boolean
}
