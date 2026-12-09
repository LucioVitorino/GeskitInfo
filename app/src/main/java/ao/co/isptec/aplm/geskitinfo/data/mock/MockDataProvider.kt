package ao.co.isptec.aplm.geskitinfo.data.mock

import ao.co.isptec.aplm.geskitinfo.domain.model.DeadlineStatus
import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.model.Location
import ao.co.isptec.aplm.geskitinfo.domain.model.LocationType
import ao.co.isptec.aplm.geskitinfo.domain.model.LoanRequest
import ao.co.isptec.aplm.geskitinfo.domain.model.RequestEvent
import ao.co.isptec.aplm.geskitinfo.domain.model.RequestStatus

object MockDataProvider {

    val sampleLocations = listOf(
        Location(
            id = "LOC-001",
            name = "DTI Central (Edifício B)",
            type = LocationType.GPS,
            latitude = -8.9180,
            longitude = 13.1810,
            radiusMeters = 50.0,
            isDti = true,
            creatorId = "TECH-001"
        ),
        Location(
            id = "LOC-002",
            name = "Departamento de Engenharia",
            type = LocationType.GPS,
            latitude = -8.9185,
            longitude = 13.1815,
            radiusMeters = 30.0,
            isDti = false,
            creatorId = "TECH-001"
        ),
        Location(
            id = "LOC-003",
            name = "Auditório ISPTEC",
            type = LocationType.WIFI_BEACON,
            wifiBeaconIds = listOf("WIFI-AUD-01", "WIFI-AUD-02"),
            isDti = false,
            creatorId = "TECH-002"
        )
    )

    val sampleEquipment = listOf(
        Equipment(
            code = "EQ-001",
            name = "Portátil Dell XPS 15",
            type = "Computadores",
            description = "Intel i7, 16GB RAM, SSD 512GB",
            status = "Disponível"
        ),
        Equipment(
            code = "EQ-002",
            name = "Projector Epson EB-2250U",
            type = "Audiovisual",
            description = "5000 Lumens Full HD",
            status = "Disponível"
        ),
        Equipment(
            code = "EQ-003",
            name = "Adaptador HDMI-VGA",
            type = "Acessórios",
            description = "Adaptador de vídeo com áudio",
            status = "Disponível"
        ),
        Equipment(
            code = "EQ-004",
            name = "Switch Cisco 24 Portas",
            type = "Redes",
            description = "Gigabit Ethernet Managed",
            status = "Emprestado"
        ),
        Equipment(
            code = "EQ-005",
            name = "Tablet Samsung Galaxy Tab S8",
            type = "Dispositivos Móveis",
            description = "11 polegadas, 128GB",
            status = "Disponível"
        )
    )

    val sampleRequests = listOf(
        LoanRequest(
            code = "GKI-2026-0042",
            createdAt = "2026-03-01 09:30",
            technicianId = "TECH-001",
            technicianName = "Carlos Técnico",
            requesterId = "REQ-001",
            requesterName = "João Silva",
            department = "Engenharia Informática",
            items = listOf(sampleEquipment[0], sampleEquipment[2]),
            dueDate = "2026-03-10 17:00",
            location = sampleLocations[0],
            status = RequestStatus.PENDENTE,
            deadlineIndicator = DeadlineStatus.NORMAL,
            events = listOf(
                RequestEvent(
                    id = "EVT-001",
                    timestamp = "2026-03-01 09:30",
                    actorName = "Carlos Técnico",
                    contextRole = "TÉCNICO",
                    eventType = "Criação de Pedido",
                    notes = "Pedido composto e código QR gerado"
                ),
                RequestEvent(
                    id = "EVT-002",
                    timestamp = "2026-03-01 10:15",
                    actorName = "João Silva",
                    contextRole = "SOLICITANTE",
                    eventType = "Levantamento Confirmado",
                    notes = "Responsabilidade pelos equipamentos assumida"
                )
            )
        ),
        LoanRequest(
            code = "GKI-2026-0043",
            createdAt = "2026-03-02 14:00",
            technicianId = "TECH-001",
            technicianName = "Carlos Técnico",
            requesterId = "",
            requesterName = "",
            department = "",
            items = listOf(sampleEquipment[1]),
            dueDate = "2026-03-05 18:00",
            location = sampleLocations[0],
            status = RequestStatus.AGUARDA_LEVANTAMENTO,
            deadlineIndicator = DeadlineStatus.NORMAL,
            events = listOf(
                RequestEvent(
                    id = "EVT-003",
                    timestamp = "2026-03-02 14:00",
                    actorName = "Carlos Técnico",
                    contextRole = "TÉCNICO",
                    eventType = "Criação de Pedido",
                    notes = "Aguardando leitura do código pelo solicitante"
                )
            )
        ),
        LoanRequest(
            code = "GKI-2026-0044",
            createdAt = "2026-02-20 11:00",
            technicianId = "TECH-002",
            technicianName = "Maria Técnica",
            requesterId = "REQ-001",
            requesterName = "João Silva",
            department = "Engenharia Informática",
            items = listOf(sampleEquipment[3]),
            dueDate = "2026-02-27 17:00",
            location = sampleLocations[0],
            status = RequestStatus.PENDENTE,
            deadlineIndicator = DeadlineStatus.ATRASADA,
            events = listOf(
                RequestEvent(
                    id = "EVT-004",
                    timestamp = "2026-02-20 11:00",
                    actorName = "Maria Técnica",
                    contextRole = "TÉCNICO",
                    eventType = "Criação de Pedido"
                ),
                RequestEvent(
                    id = "EVT-005",
                    timestamp = "2026-02-20 11:30",
                    actorName = "João Silva",
                    contextRole = "SOLICITANTE",
                    eventType = "Levantamento Confirmado"
                )
            )
        )
    )
}
