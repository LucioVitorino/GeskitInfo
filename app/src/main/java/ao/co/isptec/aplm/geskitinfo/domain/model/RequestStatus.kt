package ao.co.isptec.aplm.geskitinfo.domain.model

enum class RequestStatus(val label: String) {
    EM_COMPOSICAO("Em composição"),
    AGUARDA_LEVANTAMENTO("Aguarda levantamento"),
    PENDENTE("Pendente"),
    REPASSADO("Repassado"),
    DEVOLVIDO("Devolvido"),
    ARQUIVADO("Arquivado"),
    CANCELADO("Cancelado")
}
