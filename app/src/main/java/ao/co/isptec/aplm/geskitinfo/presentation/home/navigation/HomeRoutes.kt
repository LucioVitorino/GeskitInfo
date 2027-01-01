package ao.co.isptec.aplm.geskitinfo.presentation.home.navigation

object HomeRoutes {

    // Navegação principal
    const val DASHBOARD = "dashboard"
    const val REQUESTS = "requests"
    const val LOCATIONS = "locations"
    const val ACCOUNT = "account"

    // Pedidos
    const val SHARED_REQUESTS = "shared_requests"

    // Alertas
    const val ALERTS = "alerts"

    // Levantamento & Fluxo F3a / F3b / F5 / F-Ajuda / F8 / Conta / Alertas
    const val PICKUP = "pickup"
    const val PICKUP_BY_CODE = "pickup_by_code"
    const val PICKUP_BY_QR = "pickup_by_qr"
    const val COMPOSE_REQUEST = "compose_request"
    const val EQUIPMENT_DETAIL = "equipment_detail"
    const val REPORT_ISSUE = "report_issue"
    const val REQUEST_CODE = "request_code/{code}"
    const val SCAN_CODE = "scan_code"
    const val REQUEST_DETAIL = "request_detail/{code}"
    const val PICKUP_CONFIRMED = "pickup_confirmed/{code}"
    const val PICKUP_RECEIPT_TECHNICIAN = "pickup_receipt_technician/{code}"
    const val RETURN_QR = "return_qr/{code}"
    const val RECEIVE_RETURN = "receive_return/{code}"
    const val RETURN_RECEIPT_SUCCESS = "return_receipt_success/{code}"
    const val TRANSFER_MODE = "transfer_mode/{code}"
    const val WIFI_DIRECT = "wifi_direct"
    const val TRANSFER_CODE = "transfer_code/{code}"
    const val VALIDATE_TRANSFER = "validate_transfer/{code}"
    const val REQUEST_HELP = "request_help/{code}"
    const val HELP_REQUEST_CODE = "help_request_code/{code}"
    const val LOCATION_DETAIL = "location_detail/{id}"
    const val CREATE_LOCATION = "create_location"
    const val EVENT_HISTORY = "event_history/{code}"

    // Ferramentas / Inventário
    const val EQUIPMENT_INVENTORY = "equipment_inventory"
    const val TECHNICIAN_EQUIPMENT = EQUIPMENT_INVENTORY
    const val TECHNICIAN_REQUESTS = "technician_requests"
    const val TECHNICIAN_LOCATIONS = "technician_locations"
    const val TECHNICIAN_REPORTS = "technician_reports"
    const val CATEGORY_MANAGEMENT = "category_management"
    const val INVENTORY_EQUIPMENT_DETAIL = "inventory_equipment_detail/{id}"
    const val EQUIPMENT_CREATE = "equipment_create"
    const val EQUIPMENT_EDIT = "equipment_edit/{id}"
}
