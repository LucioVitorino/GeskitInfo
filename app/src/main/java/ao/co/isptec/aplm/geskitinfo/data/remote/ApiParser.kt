package ao.co.isptec.aplm.geskitinfo.data.remote

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

object ApiParser {

    /**
     * Faz o parsing de uma resposta HTTP bruta baseada no contrato de envelope do Backend Laravel,
     * utilizando exclusivamente org.json e validando rigorosamente o contrato.
     *
     * @param response A resposta obtida através do HttpClient.
     * @param parseData Lambda para transformar o campo "data" bruto num objeto de domínio ou DTO específico.
     */
    fun <T> parse(
        response: HttpResponse,
        parseData: (Any?) -> T?
    ): Result<ApiResponse<T>> {
        return try {
            val body = response.body

            // 4. Respostas vazias: não interpretar automaticamente 2xx vazio como operação bem-sucedida
            if (body.isNullOrBlank()) {
                return Result.failure(
                    Exception("Resposta vazia ou em branco recebida do servidor (HTTP ${response.statusCode}). Envelope ausente.")
                )
            }

            // 3. Validação do envelope: verificar se é um objeto JSON válido
            val jsonObject = try {
                JSONObject(body)
            } catch (e: JSONException) {
                return Result.failure(
                    Exception("Formato JSON malformado na resposta (HTTP ${response.statusCode}): ${e.localizedMessage}", e)
                )
            }

            // 1. Validação estrita do campo "success":
            // - Exigir que o campo exista.
            // - Exigir que seja um Boolean JSON.
            if (!jsonObject.has("success")) {
                return Result.failure(
                    Exception("Envelope da API inválido: campo obrigatório 'success' ausente.")
                )
            }

            val successVal = jsonObject.get("success")
            if (successVal !is Boolean) {
                return Result.failure(
                    Exception("Envelope da API inválido: o campo 'success' não é do tipo Boolean (tipo encontrado: ${successVal.javaClass.simpleName}).")
                )
            }
            val success = successVal

            val message = if (jsonObject.has("message") && !jsonObject.isNull("message")) {
                val msgVal = jsonObject.get("message")
                if (msgVal is String) msgVal else msgVal.toString()
            } else {
                null
            }

            val rawData = if (jsonObject.has("data") && !jsonObject.isNull("data")) {
                unwrapJsonValue(jsonObject.get("data"))
            } else {
                null
            }

            val errorsObj = if (jsonObject.has("errors") && !jsonObject.isNull("errors")) {
                val errVal = jsonObject.get("errors")
                if (errVal is JSONObject) {
                    val code = if (errVal.has("code") && !errVal.isNull("code")) {
                        val codeVal = errVal.get("code")
                        if (codeVal is String) codeVal else codeVal.toString()
                    } else {
                        null
                    }
                    val details = if (errVal.has("details") && !errVal.isNull("details")) {
                        unwrapJsonValue(errVal.get("details"))
                    } else {
                        null
                    }
                    ApiError(code = code, details = details)
                } else {
                    ApiError(code = "UNKNOWN_ERROR", details = errVal.toString())
                }
            } else {
                null
            }

            // 2. Tratamento de parseData: se falhar a conversão, devolver Result.failure com mensagem descritiva e causa original
            val parsedData = try {
                parseData(rawData)
            } catch (e: Exception) {
                return Result.failure(
                    Exception("Falha ao processar os dados (data) da resposta da API: ${e.localizedMessage}", e)
                )
            }

            val requestId = extractRequestId(response.headers)

            Result.success(
                ApiResponse(
                    success = success,
                    message = message,
                    data = parsedData,
                    errors = errorsObj,
                    statusCode = response.statusCode,
                    headers = response.headers,
                    requestId = requestId
                )
            )
        } catch (e: JSONException) {
            Result.failure(
                Exception("Erro de processamento JSON na resposta (HTTP ${response.statusCode}): ${e.localizedMessage}", e)
            )
        } catch (e: Exception) {
            Result.failure(
                Exception("Erro inesperado ao parsear resposta da API: ${e.localizedMessage}", e)
            )
        }
    }

    /**
     * Converte recursivamente estruturas org.json (JSONObject e JSONArray) em tipos primitivos do Kotlin (Map e List),
     * preservando flexibilidade para diferentes estruturas em "data" e "details".
     */
    private fun unwrapJsonValue(value: Any?): Any? {
        return when (value) {
            is JSONObject -> jsonObjectToMap(value)
            is JSONArray -> jsonArrayToList(value)
            JSONObject.NULL -> null
            else -> value
        }
    }

    private fun jsonObjectToMap(jsonObject: JSONObject): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        val keys = jsonObject.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            map[key] = unwrapJsonValue(jsonObject.get(key))
        }
        return map
    }

    private fun jsonArrayToList(jsonArray: JSONArray): List<Any?> {
        val list = mutableListOf<Any?>()
        for (i in 0 until jsonArray.length()) {
            list.add(unwrapJsonValue(jsonArray.get(i)))
        }
        return list
    }

    /**
     * Extrai o cabeçalho X-Request-ID (case-insensitive) dos metadados HTTP.
     */
    private fun extractRequestId(headers: Map<String, List<String>>): String? {
        for ((key, values) in headers) {
            if (key.equals("X-Request-ID", ignoreCase = true) && values.isNotEmpty()) {
                return values[0]
            }
        }
        return null
    }
}
