# Resumo da Implementação — GesKitInfo

## 1. Arquitetura de Domínio & Repositórios (Etapa 1) — Concluído
- **Modelos de Domínio (`domain/model/`)**: `LoanRequest`, `Equipment`, `Location`, `RequestStatus`, `DeadlineStatus`, `IssueReport`, `RequestEvent`.
- **Interfaces de Repositório (`domain/repository/`)**: `LoanRequestRepository`, `EquipmentRepository`, `LocationRepository`.
- **Implementação Mock em Memória (`data/`)**: `MockDataProvider` (dados realistas), `InMemoryLoanRequestRepository`, `InMemoryEquipmentRepository`, `InMemoryLocationRepository` (com cálculo de raio GPS DTI).

## 2. Fluxo F3a: Empréstimo em duas fases — Concluído
- **E06 Compor pedido (Técnico)**: [`ComposeRequestScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/compose/ComposeRequestScreen.kt)
- **E07 Detalhe do equipamento**: [`EquipmentDetailScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/equipment/EquipmentDetailScreen.kt)
- **E08 Relatar problema**: [`ReportIssueScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/issue/ReportIssueScreen.kt)
- **E09 Código do pedido / QR (Técnico)**: [`RequestCodeScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/code/RequestCodeScreen.kt)
- **E11 Ler código do pedido (QR + Manual)**: [`ScanCodeScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/scan/ScanCodeScreen.kt)
- **E12 Detalhe do pedido (Bento)**: [`RequestDetailScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/detail/RequestDetailScreen.kt)
- **E30 Confirmação de levantamento**: [`ConfirmPickupDialog.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/detail/components/ConfirmPickupDialog.kt)
- **E13 Pedido confirmado (Solicitante)**: [`PickupConfirmedRequesterScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/confirm/PickupConfirmedRequesterScreen.kt)
- **E10 Comprovativo do técnico**: [`PickupReceiptTechnicianScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/receipt/PickupReceiptTechnicianScreen.kt)

## 3. Fluxo F3b: Devolução presencial — Concluído
- **E14 Lista de pedidos**: [`RequestListScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/list/RequestListScreen.kt) (pesquisa, chips de filtro e indicador de prazo).
- **E16 Devolver (QR)**: [`ReturnQrScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/return_qr/ReturnQrScreen.kt) (exibe QR de devolução; sem botão de conclusão).
- **E17 Receber devolução (Técnico)**: [`ReceiveReturnScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/receive/ReceiveReturnScreen.kt) (conferência, modal de avarias e recepção no raio DTI).
- **E18 Recepção realizada**: [`ReturnReceiptSuccessScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/receive/ReturnReceiptSuccessScreen.kt) (mensagem literal *"Recepção realizada com sucesso."*).

## 4. Fluxo F5: Repasse de equipamentos — Concluído
- **E19 Repassar: modo**: [`TransferModeScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/transfer/TransferModeScreen.kt) (seleção entre repasse online e repasse offline via Wi-Fi Direct).
- **E20 Rede Wi-Fi Direct**: [`WifiDirectScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/transfer/WifiDirectScreen.kt) (status P2P-DTI, ligar a dispositivos próximos e varrimento).
- **E21 Código de repasse (passante)**: [`TransferCodeScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/transfer/TransferCodeScreen.kt) (exibição de QR "A aguardar recebedor" com modal de cancelamento).
- **E22 Validar repasse (recebedor)**: [`ValidateTransferScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/transfer/ValidateTransferScreen.kt) (cartões do passante/local, lista de conferência por checklist e confirmação/cancelamento).

## 5. Fluxo F-Ajuda: Retransmissão — Concluído
- **E23 Pedir ajuda**: [`RequestHelpScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/help/RequestHelpScreen.kt) (resumo do pedido, aviso de responsabilidade mantida e campo de email do ajudador).
- **E33 Pedido de ajuda código / QR**: [`HelpRequestCodeScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/help/HelpRequestCodeScreen.kt) (cartão bento amarelo com QR "A aguardar aceitação", dados do responsável/convidado e modal de cancelamento).
- **E24 Pedidos que ajudo**: [`SharedRequestsScreen.kt`](file:///C:/AndroidSDK/GeskitInfo/app/src/main/java/ao/co/isptec/aplm/geskitinfo/presentation/request/help/SharedRequestsScreen.kt) (mosaico bento primário para ler código de ajuda e lista de pedidos assistidos).
