
package ao.co.isptec.aplm.geskitinfo.data.repository

import ao.co.isptec.aplm.geskitinfo.data.remote.ApiParser
import ao.co.isptec.aplm.geskitinfo.data.remote.HttpClient
import ao.co.isptec.aplm.geskitinfo.domain.model.User
import ao.co.isptec.aplm.geskitinfo.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.UUID

class AuthRepositoryImpl(
    private val httpClient: HttpClient = HttpClient()
) : AuthRepository {

    private data class IdempotencyEntry(
        val key: String,
        var activeRequests: Int = 0,
        var waveHasUncertainOutcome: Boolean = false
    )

    private val mutex = Mutex()

    private val idempotencyEntries =
        mutableMapOf<String, IdempotencyEntry>()

    override suspend fun register(
        fullName: String,
        email: String,
        departmentId: Int,
        password: String
    ): Result<User> = withContext(Dispatchers.IO) {

        if (departmentId <= 0) {
            return@withContext Result.failure(
                IllegalArgumentException(
                    "Identificador de departamento inválido."
                )
            )
        }

        var signature: String? = null
        var entry: IdempotencyEntry? = null
        var definitiveOutcome = false

        try {
            signature = computeRequestSignature(
                fullName = fullName,
                email = email,
                departmentId = departmentId,
                password = password
            )

            // Obter ou criar uma chave independente para esta tentativa lógica.
            entry = mutex.withLock {
                val currentEntry = idempotencyEntries.getOrPut(signature!!) {
                    IdempotencyEntry(
                        key = UUID.randomUUID().toString()
                    )
                }

                // Uma nova sequência de tentativas começa quando
                // já não existem pedidos anteriores em execução.
                if (currentEntry.activeRequests == 0) {
                    currentEntry.waveHasUncertainOutcome = false
                }

                currentEntry.activeRequests++

                currentEntry
            }

            val jsonBody = JSONObject().apply {
                put("full_name", fullName)
                put("email", email)
                put("department_id", departmentId)
                put("password", password)
            }

            val headers = mapOf(
                "Idempotency-Key" to entry!!.key
            )

            val responseResult = httpClient.execute(
                endpoint = "api/v1/auth/register",
                method = "POST",
                headers = headers,
                body = jsonBody.toString()
            )

            // Falha de transporte: resultado incerto.
            // A chave será preservada.
            if (responseResult.isFailure) {
                return@withContext Result.failure(
                    Exception(
                        "Falha de comunicação ao efectuar o registo."
                    )
                )
            }

            val httpResponse = responseResult.getOrThrow()

            val parseResult = ApiParser.parse(httpResponse) { rawData ->

                if (rawData !is Map<*, *>) {
                    return@parse null
                }

                val id = parsePositiveInt(rawData["id"])
                    ?: return@parse null

                val name = rawData["full_name"]
                    ?.toString()
                    ?.trim()
                    ?: ""

                val userEmail = rawData["email"]
                    ?.toString()
                    ?.trim()
                    ?: ""

                val depId = parsePositiveInt(
                    rawData["department_id"]
                )

                val role = rawData["role"]?.toString()

                if (
                    name.isBlank() ||
                    userEmail.isBlank()
                ) {
                    return@parse null
                }

                User(
                    id = id,
                    fullName = name,
                    email = userEmail,
                    departmentId = depId,
                    role = role
                )
            }

            // Resposta inválida ou impossível de interpretar:
            // preservar a chave, pois o registo pode ter sido efectuado.
            if (parseResult.isFailure) {
                return@withContext Result.failure(
                    Exception(
                        "Não foi possível interpretar a resposta do registo."
                    )
                )
            }

            val apiResponse = parseResult.getOrThrow()

            // Erro funcional definitivo do Backend.
            if (!apiResponse.success) {

                definitiveOutcome = true

                val errorMessage =
                    apiResponse.errors?.code?.let {
                        "[$it] ${apiResponse.message}"
                    } ?: apiResponse.message
                    ?: "Não foi possível efectuar o registo."

                return@withContext Result.failure(
                    Exception(errorMessage)
                )
            }

            // Sucesso sem dados válidos: resultado incerto.
            // Não eliminar a chave.
            val user = apiResponse.data

            if (user == null) {
                return@withContext Result.failure(
                    Exception(
                        "O registo foi processado, mas os dados do utilizador não foram recebidos correctamente."
                    )
                )
            }

            // Apenas um sucesso confirmado com dados válidos
            // permite terminar definitivamente esta tentativa.
            definitiveOutcome = true

            Result.success(user)

        } catch (e: CancellationException) {
            throw e

        } catch (_: Exception) {
            Result.failure(
                Exception(
                    "Ocorreu um erro inesperado durante o processo de registo."
                )
            )

        } finally {

            // Garantir a actualização do estado mesmo quando
            // a coroutine é cancelada.
            val currentSignature = signature
            val currentEntry = entry

            if (
                currentSignature != null &&
                currentEntry != null
            ) {
                withContext(NonCancellable) {
                    mutex.withLock {

                        val storedEntry =
                            idempotencyEntries[currentSignature]

                        // Só actualizar a entrada pertencente
                        // a esta tentativa.
                        if (storedEntry === currentEntry) {

                            if (!definitiveOutcome) {
                                currentEntry.waveHasUncertainOutcome = true
                            }

                            currentEntry.activeRequests--

                            // Eliminar apenas quando todas as chamadas
                            // desta sequência terminaram definitivamente.
                            if (
                                currentEntry.activeRequests == 0 &&
                                !currentEntry.waveHasUncertainOutcome
                            ) {
                                idempotencyEntries.remove(
                                    currentSignature
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun computeRequestSignature(
        fullName: String,
        email: String,
        departmentId: Int,
        password: String
    ): String {

        val digest = MessageDigest.getInstance("SHA-256")

        fun updateString(value: String) {
            val bytes = value.toByteArray(
                StandardCharsets.UTF_8
            )

            // Prefixo de comprimento para evitar ambiguidades
            // entre campos concatenados.
            digest.update(
                ByteBuffer.allocate(Int.SIZE_BYTES)
                    .putInt(bytes.size)
                    .array()
            )

            digest.update(bytes)
        }

        updateString(fullName)
        updateString(email)

        // departmentId possui representação fixa de quatro bytes.
        digest.update(
            ByteBuffer.allocate(Int.SIZE_BYTES)
                .putInt(departmentId)
                .array()
        )

        updateString(password)

        return digest.digest().joinToString("") {
            "%02x".format(it.toInt() and 0xff)
        }
    }

    private fun parsePositiveInt(raw: Any?): Int? {

        return when (raw) {

            is Int ->
                if (raw > 0) raw else null

            is Long ->
                if (raw in 1..Int.MAX_VALUE.toLong()) {
                    raw.toInt()
                } else null

            is Short ->
                if (raw > 0) raw.toInt() else null

            is Byte ->
                if (raw > 0) raw.toInt() else null

            is Double ->
                if (
                    raw.isFinite() &&
                    raw > 0.0 &&
                    raw <= Int.MAX_VALUE.toDouble() &&
                    raw % 1.0 == 0.0
                ) {
                    raw.toInt()
                } else null

            is Float ->
                if (
                    raw.isFinite() &&
                    raw > 0f &&
                    raw < 2147483648f &&
                    raw % 1f == 0f
                ) {
                    raw.toInt()
                } else null

            is String -> {
                val value = raw.trim()
                val parsed = value.toIntOrNull()

                if (parsed != null && parsed > 0) {
                    parsed
                } else {
                    null
                }
            }

            else -> null
        }
    }
}
