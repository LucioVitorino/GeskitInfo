package ao.co.isptec.aplm.geskitinfo.data.remote

object ApiConfig {
    /**
     * URL base do Backend Laravel.
     * - "http://10.0.2.2:8000/" aponta para o localhost da máquina anfitriã a partir do Emulador Android.
     * - Para dispositivo físico ou máquina real na mesma rede, substituir pelo IP local (ex: "http://192.168.1.100:8000/").
     */
    var baseUrl: String = "http://10.0.2.2:8000/"

    const val CONNECT_TIMEOUT_MS = 10_000
    const val READ_TIMEOUT_MS = 10_000
}
