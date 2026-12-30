
package ao.co.isptec.aplm.geskitinfo.data.remote

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.SocketTimeoutException
import java.nio.charset.StandardCharsets

class HttpClient {

    suspend fun execute(
        endpoint: String,
        method: String,
        headers: Map<String, String> = emptyMap(),
        body: String? = null
    ): Result<HttpResponse> = withContext(Dispatchers.IO) {

        var connection: HttpURLConnection? = null

        try {
            // 1. Validar e normalizar o método HTTP.
            val normalizedMethod = method.uppercase()

            val allowedMethods = setOf(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE"
            )

            require(normalizedMethod in allowedMethods) {
                "Método HTTP não suportado: $method"
            }

            // 2. Construir e validar a URL.
            val url = buildUrl(endpoint)

            connection = url.openConnection() as HttpURLConnection

            // 3. Configurar a ligação.
            connection.apply {

                connectTimeout = ApiConfig.CONNECT_TIMEOUT_MS
                readTimeout = ApiConfig.READ_TIMEOUT_MS
                doInput = true

                // HttpURLConnection não suporta PATCH directamente
                // em todas as implementações Android.
                requestMethod = if (normalizedMethod == "PATCH") {
                    "POST"
                } else {
                    normalizedMethod
                }

                setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                )

                setRequestProperty(
                    "Accept",
                    "application/json"
                )

                // Cabeçalhos personalizados.
                headers.forEach { (key, value) ->
                    setRequestProperty(key, value)
                }

                // 4. Implementação de PATCH através de method override.
                // A compatibilidade deste mecanismo depende do Backend.
                if (normalizedMethod == "PATCH") {
                    setRequestProperty(
                        "X-HTTP-Method-Override",
                        "PATCH"
                    )
                }

                // 5. Enviar corpo quando disponibilizado.
                // DELETE também pode receber corpo quando necessário.
                if (body != null &&
                    normalizedMethod in setOf(
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE"
                    )
                ) {
                    doOutput = true

                    OutputStreamWriter(
                        outputStream,
                        StandardCharsets.UTF_8
                    ).use { writer ->
                        writer.write(body)
                        writer.flush()
                    }
                }
            }

            // 6. Obter código HTTP.
            val responseCode = connection.responseCode
            val isSuccessful = responseCode in 200..299

            // 7. Ler o fluxo adequado.
            val responseStream: InputStream? =
                if (isSuccessful) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val responseBody = readStream(responseStream)

            // 8. Obter cabeçalhos da resposta.
            val responseHeaders =
                connection.headerFields ?: emptyMap()

            // 9. Construir resposta HTTP.
            val response = HttpResponse(
                statusCode = responseCode,
                body = responseBody,
                headers = responseHeaders,
                isSuccessful = isSuccessful
            )

            Result.success(response)

        } catch (e: CancellationException) {
            // Preservar o cancelamento da coroutine.
            throw e

        } catch (e: SocketTimeoutException) {
            Result.failure(
                IOException(
                    "Tempo limite excedido na comunicação com o servidor.",
                    e
                )
            )

        } catch (e: IOException) {
            Result.failure(
                IOException(
                    "Falha na comunicação com o servidor: ${e.localizedMessage}",
                    e
                )
            )

        } catch (e: Exception) {
            Result.failure(
                Exception(
                    "Erro inesperado na comunicação HTTP: ${e.localizedMessage}",
                    e
                )
            )

        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Constrói e valida a URL do pedido.
     *
     * Aceita:
     * - Caminhos relativos, utilizando ApiConfig.baseUrl.
     * - URLs absolutas HTTP ou HTTPS.
     */
    private fun buildUrl(endpoint: String): URL {

        require(endpoint.isNotBlank()) {
            "O endpoint não pode estar vazio."
        }

        val endpointUri = try {
            URI(endpoint)
        } catch (e: Exception) {
            throw IllegalArgumentException(
                "Endpoint inválido: $endpoint",
                e
            )
        }

        val isAbsoluteUrl = endpointUri.isAbsolute

        val finalUri = if (isAbsoluteUrl) {

            require(
                endpointUri.scheme.equals("http", ignoreCase = true) ||
                        endpointUri.scheme.equals("https", ignoreCase = true)
            ) {
                "Apenas URLs HTTP e HTTPS são permitidas."
            }

            require(!endpointUri.host.isNullOrBlank()) {
                "A URL absoluta não contém um host válido."
            }

            endpointUri

        } else {

            val baseUri = try {
                URI(ApiConfig.baseUrl)
            } catch (e: Exception) {
                throw IllegalArgumentException(
                    "URL base da API inválida.",
                    e
                )
            }

            require(
                baseUri.scheme.equals("http", ignoreCase = true) ||
                        baseUri.scheme.equals("https", ignoreCase = true)
            ) {
                "A URL base deve utilizar HTTP ou HTTPS."
            }

            require(!baseUri.host.isNullOrBlank()) {
                "A URL base não contém um host válido."
            }

            val cleanBaseUrl = ApiConfig.baseUrl.removeSuffix("/")
            val cleanEndpoint = endpoint.removePrefix("/")

            URI("$cleanBaseUrl/$cleanEndpoint")
        }

        return finalUri.toURL()
    }

    /**
     * Lê o conteúdo de um fluxo de resposta.
     * Retorna uma String vazia quando não existe conteúdo.
     */
    private fun readStream(inputStream: InputStream?): String {

        if (inputStream == null) {
            return ""
        }

        return BufferedReader(
            InputStreamReader(
                inputStream,
                StandardCharsets.UTF_8
            )
        ).use { reader ->

            val stringBuilder = StringBuilder()

            var line = reader.readLine()

            while (line != null) {
                stringBuilder.append(line)
                line = reader.readLine()
            }

            stringBuilder.toString()
        }
    }
}
