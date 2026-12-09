package ao.co.isptec.aplm.geskitinfo.data.repository

import ao.co.isptec.aplm.geskitinfo.data.mock.MockDataProvider
import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.model.IssueReport
import ao.co.isptec.aplm.geskitinfo.domain.model.LoanRequest
import ao.co.isptec.aplm.geskitinfo.domain.model.RequestEvent
import ao.co.isptec.aplm.geskitinfo.domain.model.RequestStatus
import ao.co.isptec.aplm.geskitinfo.domain.repository.LoanRequestRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InMemoryLoanRequestRepository : LoanRequestRepository {

    private val _requests = MutableStateFlow(MockDataProvider.sampleRequests)

    override fun getAllRequests(): Flow<List<LoanRequest>> = _requests.asStateFlow()

    override fun getRequestsByRequester(requesterId: String): Flow<List<LoanRequest>> {
        return _requests.map { list -> list.filter { it.requesterId == requesterId } }
    }

    override fun getRequestsByTechnician(technicianId: String): Flow<List<LoanRequest>> {
        return _requests.map { list -> list.filter { it.technicianId == technicianId } }
    }

    override fun getRequestsAssistedBy(helperId: String): Flow<List<LoanRequest>> {
        return _requests.map { list -> list.filter { it.helperId == helperId } }
    }

    override fun getRequestByCode(code: String): LoanRequest? {
        return _requests.value.find { it.code.equals(code, ignoreCase = true) }
    }

    override fun createRequest(
        technicianId: String,
        technicianName: String,
        items: List<Equipment>
    ): LoanRequest {
        val newCode = "GKI-2026-${String.format(Locale.US, "%04d", _requests.value.size + 42)}"
        val now = getCurrentTimestamp()
        val newRequest = LoanRequest(
            code = newCode,
            createdAt = now,
            technicianId = technicianId,
            technicianName = technicianName,
            items = items,
            status = RequestStatus.AGUARDA_LEVANTAMENTO,
            events = listOf(
                RequestEvent(
                    id = "EVT-${System.currentTimeMillis()}",
                    timestamp = now,
                    actorName = technicianName,
                    contextRole = "TÉCNICO",
                    eventType = "Criação de Pedido",
                    notes = "Pedido composto com ${items.size} equipamento(s)"
                )
            )
        )
        val current = _requests.value.toMutableList()
        current.add(0, newRequest)
        _requests.value = current
        return newRequest
    }

    override fun updateRequestStatus(code: String, status: RequestStatus): Boolean {
        val current = _requests.value.toMutableList()
        val index = current.indexOfFirst { it.code.equals(code, ignoreCase = true) }
        if (index != -1) {
            val old = current[index]
            val updatedEvents = old.events.toMutableList().apply {
                add(
                    RequestEvent(
                        id = "EVT-${System.currentTimeMillis()}",
                        timestamp = getCurrentTimestamp(),
                        actorName = "Sistema",
                        contextRole = "SISTEMA",
                        eventType = "Mudança de Estado",
                        notes = "Estado alterado para ${status.label}"
                    )
                )
            }
            current[index] = old.copy(status = status, events = updatedEvents)
            _requests.value = current
            return true
        }
        return false
    }

    override fun confirmPickup(
        code: String,
        requesterId: String,
        requesterName: String,
        department: String
    ): Boolean {
        val current = _requests.value.toMutableList()
        val index = current.indexOfFirst { it.code.equals(code, ignoreCase = true) }
        if (index != -1) {
            val old = current[index]
            val now = getCurrentTimestamp()
            val updatedEvents = old.events.toMutableList().apply {
                add(
                    RequestEvent(
                        id = "EVT-${System.currentTimeMillis()}",
                        timestamp = now,
                        actorName = requesterName,
                        contextRole = "SOLICITANTE",
                        eventType = "Levantamento Confirmado",
                        notes = "Responsabilidade assumida pelo solicitante"
                    )
                )
            }
            current[index] = old.copy(
                requesterId = requesterId,
                requesterName = requesterName,
                department = department,
                status = RequestStatus.PENDENTE,
                events = updatedEvents
            )
            _requests.value = current
            return true
        }
        return false
    }

    override fun reportIssue(issue: IssueReport): Boolean {
        val current = _requests.value.toMutableList()
        val index = current.indexOfFirst { req -> req.items.any { it.code == issue.equipmentCode } }
        if (index != -1) {
            val old = current[index]
            val updatedIssues = old.issues.toMutableList().apply { add(issue) }
            val updatedEvents = old.events.toMutableList().apply {
                add(
                    RequestEvent(
                        id = "EVT-${System.currentTimeMillis()}",
                        timestamp = issue.timestamp,
                        actorName = issue.reportedBy,
                        contextRole = "UTILIZADOR",
                        eventType = "Problema Relatado",
                        notes = "Equipamento ${issue.equipmentCode}: ${issue.issueType} - ${issue.description}"
                    )
                )
            }
            current[index] = old.copy(issues = updatedIssues, events = updatedEvents)
            _requests.value = current
            return true
        }
        return false
    }

    override fun transferRequest(
        code: String,
        newRequesterId: String,
        newRequesterName: String
    ): LoanRequest? {
        val current = _requests.value.toMutableList()
        val index = current.indexOfFirst { it.code.equals(code, ignoreCase = true) }
        if (index != -1) {
            val parent = current[index]
            val now = getCurrentTimestamp()
            val childCode = "${parent.code}-REP"

            val childRequest = parent.copy(
                code = childCode,
                createdAt = now,
                requesterId = newRequesterId,
                requesterName = newRequesterName,
                status = RequestStatus.PENDENTE,
                parentRequestId = parent.code,
                events = listOf(
                    RequestEvent(
                        id = "EVT-${System.currentTimeMillis()}",
                        timestamp = now,
                        actorName = newRequesterName,
                        contextRole = "RECEBEDOR",
                        eventType = "Repasse Aceite",
                        notes = "Repasse aceite de ${parent.requesterName}"
                    )
                )
            )

            val updatedParentEvents = parent.events.toMutableList().apply {
                add(
                    RequestEvent(
                        id = "EVT-${System.currentTimeMillis()}",
                        timestamp = now,
                        actorName = parent.requesterName,
                        contextRole = "PASSANTE",
                        eventType = "Repasse Efetuado",
                        notes = "Responsabilidade transferida para $newRequesterName"
                    )
                )
            }

            current[index] = parent.copy(
                status = RequestStatus.REPASSADO,
                childRequestId = childCode,
                events = updatedParentEvents
            )
            current.add(0, childRequest)
            _requests.value = current
            return childRequest
        }
        return null
    }

    override fun assignHelper(code: String, helperEmail: String): Boolean {
        val current = _requests.value.toMutableList()
        val index = current.indexOfFirst { it.code.equals(code, ignoreCase = true) }
        if (index != -1) {
            val old = current[index]
            val now = getCurrentTimestamp()
            val updatedEvents = old.events.toMutableList().apply {
                add(
                    RequestEvent(
                        id = "EVT-${System.currentTimeMillis()}",
                        timestamp = now,
                        actorName = old.requesterName,
                        contextRole = "SOLICITANTE",
                        eventType = "Ajuda Solicitada",
                        notes = "Ajudador atribuído: $helperEmail"
                    )
                )
            }
            current[index] = old.copy(
                helperId = helperEmail,
                helperName = helperEmail.substringBefore("@"),
                events = updatedEvents
            )
            _requests.value = current
            return true
        }
        return false
    }

    override fun cancelRequest(code: String): Boolean {
        return updateRequestStatus(code, RequestStatus.CANCELADO)
    }

    private fun getCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
}
