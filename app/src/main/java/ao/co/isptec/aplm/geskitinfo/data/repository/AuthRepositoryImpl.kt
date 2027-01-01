package ao.co.isptec.aplm.geskitinfo.data.repository

import ao.co.isptec.aplm.geskitinfo.data.local.TokenManager
import ao.co.isptec.aplm.geskitinfo.data.remote.ApiParser
import ao.co.isptec.aplm.geskitinfo.data.remote.HttpClient
import ao.co.isptec.aplm.geskitinfo.data.remote.HttpResponse
import ao.co.isptec.aplm.geskitinfo.domain.model.AuthResult
import ao.co.isptec.aplm.geskitinfo.domain.model.AuthToken
import ao.co.isptec.aplm.geskitinfo.domain.model.User
import ao.co.isptec.aplm.geskitinfo.domain.model.UserRole
import ao.co.isptec.aplm.geskitinfo.domain.model.UserSession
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
    private val httpClient: HttpClient = HttpClient(),
    private val tokenManager: TokenManager? = null
) : AuthRepository {

    private data class IdempotencyEntry(
        val key: String,
        var activeRequests: Int = 0,
        var waveHasUncertainOutcome: Boolean = false
    )

    private val mutex = Mutex()
    private val refreshMutex = Mutex()

    private val idempotencyEntries =
        mutableMapOf<String, IdempotencyEntry>()

    private suspend fun executeAuthenticated(
        endpoint: String,
        method: String,
        headers: Map<String, String> = emptyMap(),
        body: String? = null
    ): Result<HttpResponse> = withContext(Dispatchers.IO) {
        try {
            val activeTokenManager = tokenManager ?: run {
                val context = getContextSafely()
                if (context != null) TokenManager(context) else null
            }

            val accessToken = activeTokenManager?.getAccessToken()
            val requestHeaders = headers.toMutableMap()
            if (!accessToken.isNullOrBlank()) {
                requestHeaders["Authorization"] = "Bearer $accessToken"
            }

            val responseResult = httpClient.execute(endpoint, method, requestHeaders, body)
            if (responseResult.isFailure) {
                return@withContext responseResult
            }

            val response = responseResult.getOrThrow()

            // Se receber 401 e não for endpoint de autenticação pública (/refresh, /login, /register)
            if (response.statusCode == 401 && 
                !endpoint.contains("auth/refresh") && 
                !endpoint.contains("auth/login") && 
                !endpoint.contains("auth/register")
            ) {
                // Tentar refresh token de forma sincronizada com refreshMutex
                val refreshSuccess = refreshMutex.withLock {
                    val currentAccessToken = activeTokenManager?.getAccessToken()
                    if (currentAccessToken != accessToken && !currentAccessToken.isNullOrBlank()) {
                        true
                    } else {
                        val refreshResult = internalRefresh()
                        refreshResult.isSuccess
                    }
                }

                if (refreshSuccess) {
                    val newAccessToken = activeTokenManager?.getAccessToken()
                    val retryHeaders = headers.toMutableMap()
                    if (!newAccessToken.isNullOrBlank()) {
                        retryHeaders["Authorization"] = "Bearer $newAccessToken"
                    }
                    return@withContext httpClient.execute(endpoint, method, retryHeaders, body)
                } else {
                    // Refresh falhou (token inválido/expirado/revogado): limpar credenciais locais
                    activeTokenManager?.clearTokens()
                }
            }

            Result.success(response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun internalRefresh(): Result<AuthToken> {
        try {
            val activeTokenManager = tokenManager ?: run {
                val context = getContextSafely()
                if (context != null) TokenManager(context) else null
            }

            val refreshToken = activeTokenManager?.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                activeTokenManager?.clearTokens()
                return Result.failure(Exception("Refresh Token ausente."))
            }

            val jsonBody = JSONObject().apply {
                put("refresh_token", refreshToken)
            }

            val responseResult = httpClient.execute(
                endpoint = "api/v1/auth/refresh",
                method = "POST",
                body = jsonBody.toString()
            )

            if (responseResult.isFailure) {
                return Result.failure(responseResult.exceptionOrNull() ?: Exception("Falha de rede no refresh."))
            }

            val httpResponse = responseResult.getOrThrow()

            // Se o servidor retornar 401 ou 422 (Refresh Token inválido/expirado/revogado/reutilizado), limpar credenciais
            if (httpResponse.statusCode == 401 || httpResponse.statusCode == 422) {
                activeTokenManager?.clearTokens()
                return Result.failure(Exception("Sessão expirada. Faça login novamente."))
            }

            if (httpResponse.statusCode >= 500) {
                return Result.failure(Exception("Erro temporário no servidor durante a renovação."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                if (rawData is Map<*, *>) {
                    val accessToken = rawData["access_token"]?.toString() 
                        ?: rawData["accessToken"]?.toString() 
                        ?: ""
                    val newRefreshToken = rawData["refresh_token"]?.toString() 
                        ?: rawData["refreshToken"]?.toString() 
                        ?: refreshToken
                    val tokenType = rawData["token_type"]?.toString() 
                        ?: rawData["tokenType"]?.toString() 
                        ?: "Bearer"

                    if (accessToken.isBlank() || newRefreshToken.isBlank()) {
                        return@parse null
                    }

                    AuthToken(
                        accessToken = accessToken,
                        refreshToken = newRefreshToken,
                        tokenType = tokenType
                    )
                } else {
                    null
                }
            }

            if (parseResult.isFailure) {
                return Result.failure(parseResult.exceptionOrNull() ?: Exception("Erro ao processar resposta de refresh."))
            }

            val apiResponse = parseResult.getOrThrow()
            if (!apiResponse.success) {
                activeTokenManager?.clearTokens()
                return Result.failure(Exception(apiResponse.message ?: "Falha na renovação do token."))
            }

            val authToken = apiResponse.data
            if (authToken == null) {
                activeTokenManager?.clearTokens()
                return Result.failure(Exception("Dados de autenticação ausentes na resposta de refresh."))
            }

            // Guardar novos tokens (respeitando a rotação de refresh tokens)
            activeTokenManager?.saveTokens(
                accessToken = authToken.accessToken,
                refreshToken = authToken.refreshToken
            )

            return Result.success(authToken)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.failure(Exception("Erro inesperado no refresh: ${e.localizedMessage}", e))
        }
    }

    override suspend fun refresh(
        refreshToken: String
    ): Result<AuthToken> = withContext(Dispatchers.IO) {
        refreshMutex.withLock {
            internalRefresh()
        }
    }

    override suspend fun login(
        email: String,
        password: String,
        deviceId: String
    ): Result<AuthResult> = withContext(Dispatchers.IO) {
        try {
            if (email.isBlank() || password.isBlank()) {
                return@withContext Result.failure(Exception("Email e palavra-passe são obrigatórios."))
            }

            val jsonBody = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
                put("device_id", deviceId)
            }

            val responseResult = httpClient.execute(
                endpoint = "api/v1/auth/login",
                method = "POST",
                body = jsonBody.toString()
            )

            if (responseResult.isFailure) {
                return@withContext Result.failure(
                    Exception("Falha de comunicação ao efetuar o login.")
                )
            }

            val httpResponse = responseResult.getOrThrow()

            // Tratamento específico de erros HTTP sem expor credenciais ou tokens
            if (httpResponse.statusCode == 401) {
                return@withContext Result.failure(Exception("Credenciais inválidas. Verifique o email e a palavra-passe."))
            }
            if (httpResponse.statusCode == 422) {
                return@withContext Result.failure(Exception("Dados de login inválidos."))
            }
            if (httpResponse.statusCode == 429) {
                return@withContext Result.failure(Exception("Demasiadas tentativas de login. Tente novamente mais tarde."))
            }
            if (httpResponse.statusCode >= 500) {
                return@withContext Result.failure(Exception("Erro no servidor. Tente novamente mais tarde."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                if (rawData is Map<*, *>) {
                    val accessToken = rawData["access_token"]?.toString() 
                        ?: rawData["accessToken"]?.toString() 
                        ?: rawData["token"]?.toString() 
                        ?: ""

                    if (accessToken.isBlank()) {
                        return@parse null
                    }

                    val refreshToken = rawData["refresh_token"]?.toString() 
                        ?: rawData["refreshToken"]?.toString() 
                        ?: accessToken

                    val tokenType = rawData["token_type"]?.toString() 
                        ?: rawData["tokenType"]?.toString() 
                        ?: "Bearer"

                    // Obter user map (pode estar aninhado em "user" ou diretamente na raiz de rawData)
                    val userMap = (rawData["user"] as? Map<*, *>) ?: rawData

                    val userId = parsePositiveInt(userMap["id"]) ?: 1
                    val fullName = userMap["full_name"]?.toString()?.trim() 
                        ?: userMap["fullName"]?.toString()?.trim() 
                        ?: userMap["name"]?.toString()?.trim() 
                        ?: email.substringBefore("@")

                    val emailVal = userMap["email"]?.toString()?.trim() ?: email
                    val departmentId = parsePositiveInt(userMap["department_id"] ?: userMap["departmentId"])
                    val departmentName = userMap["department_name"]?.toString()?.trim() 
                        ?: userMap["departmentName"]?.toString()?.trim() 
                        ?: userMap["department"]?.toString()?.trim() 
                        ?: "Não definido"

                    val roleStr = userMap["role"]?.toString()?.trim() ?: "SOLICITANTE"
                    val userRole = when (roleStr.uppercase()) {
                        "SOLICITANTE", "REQUESTER" -> UserRole.REQUESTER
                        "TECNICO", "TÉCNICO", "TECHNICIAN" -> UserRole.TECHNICIAN
                        else -> UserRole.REQUESTER
                    }

                    val user = User(
                        id = if (userId > 0) userId else 1,
                        fullName = fullName,
                        email = emailVal,
                        departmentId = departmentId,
                        role = roleStr
                    )

                    val session = UserSession(
                        userId = emailVal,
                        name = fullName,
                        email = emailVal,
                        department = departmentName,
                        role = userRole
                    )

                    val token = AuthToken(
                        accessToken = accessToken,
                        refreshToken = refreshToken,
                        tokenType = tokenType
                    )

                    AuthResult(
                        token = token,
                        user = user,
                        session = session
                    )
                } else {
                    null
                }
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(
                    parseResult.exceptionOrNull() ?: Exception("Erro ao processar resposta do login.")
                )
            }

            val apiResponse = parseResult.getOrThrow()

            if (!apiResponse.success) {
                val errorMsg = apiResponse.errors?.code?.let { "[$it] ${apiResponse.message}" }
                    ?: apiResponse.message
                    ?: "Erro funcional no login"
                return@withContext Result.failure(Exception(errorMsg))
            }

            val authResult = apiResponse.data
            if (authResult == null) {
                return@withContext Result.failure(Exception("Login efetuado mas dados de autenticação incompletos ou inválidos na resposta."))
            }

            // Guardar Access Token e Refresh Token através do TokenManager APÓS validação integral bem-sucedida
            val activeTokenManager = tokenManager ?: run {
                val context = getContextSafely()
                if (context != null) TokenManager(context) else null
            }

            activeTokenManager?.saveTokens(
                accessToken = authResult.token.accessToken,
                refreshToken = authResult.token.refreshToken
            )

            Result.success(authResult)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.failure(Exception("Ocorreu um erro inesperado durante o processo de login."))
        }
    }

    private fun getContextSafely(): android.content.Context? {
        return try {
            val activityThreadClass = Class.forName("android.app.ActivityThread")
            val currentApplicationMethod = activityThreadClass.getMethod("currentApplication")
            currentApplicationMethod.invoke(null) as? android.content.Context
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun me(): Result<User> = withContext(Dispatchers.IO) {
        try {
            val responseResult = executeAuthenticated(
                endpoint = "api/v1/auth/me",
                method = "GET"
            )

            if (responseResult.isFailure) {
                return@withContext Result.failure(
                    responseResult.exceptionOrNull() ?: Exception("Falha de comunicação ao obter dados do perfil.")
                )
            }

            val httpResponse = responseResult.getOrThrow()
            if (httpResponse.statusCode == 401) {
                return@withContext Result.failure(Exception("Sessão expirada. Por favor, faça login novamente."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                if (rawData is Map<*, *>) {
                    val userMap = (rawData["user"] as? Map<*, *>) ?: rawData
                    val userId = parsePositiveInt(userMap["id"]) ?: 1
                    val fullName = userMap["full_name"]?.toString()?.trim() 
                        ?: userMap["fullName"]?.toString()?.trim() 
                        ?: userMap["name"]?.toString()?.trim() 
                        ?: "Utilizador"
                    val emailVal = userMap["email"]?.toString()?.trim() ?: ""
                    val departmentId = parsePositiveInt(userMap["department_id"] ?: userMap["departmentId"])
                    val roleStr = userMap["role"]?.toString()?.trim() ?: "SOLICITANTE"

                    User(
                        id = userId,
                        fullName = fullName,
                        email = emailVal,
                        departmentId = departmentId,
                        role = roleStr
                    )
                } else {
                    null
                }
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(
                    parseResult.exceptionOrNull() ?: Exception("Erro ao processar resposta do perfil.")
                )
            }

            val apiResponse = parseResult.getOrThrow()
            if (!apiResponse.success) {
                val errorMsg = apiResponse.errors?.code?.let { "[$it] ${apiResponse.message}" }
                    ?: apiResponse.message
                    ?: "Erro ao obter perfil"
                return@withContext Result.failure(Exception(errorMsg))
            }

            val user = apiResponse.data
            if (user == null) {
                return@withContext Result.failure(Exception("Dados de perfil ausentes na resposta."))
            }

            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.failure(Exception("Ocorreu um erro inesperado ao obter o perfil."))
        }
    }

    override suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val activeTokenManager = tokenManager ?: run {
                val context = getContextSafely()
                if (context != null) TokenManager(context) else null
            }

            val responseResult = executeAuthenticated(
                endpoint = "api/v1/auth/logout",
                method = "POST"
            )

            activeTokenManager?.clearTokens()

            if (responseResult.isFailure) {
                return@withContext Result.success(Unit)
            }

            val httpResponse = responseResult.getOrThrow()
            if (httpResponse.statusCode == 401 || httpResponse.statusCode in 200..299) {
                return@withContext Result.success(Unit)
            } else {
                return@withContext Result.success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            val activeTokenManager = tokenManager ?: getContextSafely()?.let { TokenManager(it) }
            activeTokenManager?.clearTokens()
            Result.success(Unit)
        }
    }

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
                fullName,
                email,
                departmentId,
                password
            )

            val idempotencyKey =
                mutex.withLock {
                    val existing =
                        idempotencyEntries[signature]

                    if (existing != null) {
                        existing.activeRequests++
                        entry = existing
                        existing.key
                    } else {
                        val newKey = UUID.randomUUID().toString()
                        val newEntry =
                            IdempotencyEntry(
                                key = newKey,
                                activeRequests = 1
                            )
                        idempotencyEntries[signature] = newEntry
                        entry = newEntry
                        newKey
                    }
                }

            val jsonBody =
                JSONObject().apply {
                    put("full_name", fullName)
                    put("email", email)
                    put("department_id", departmentId)
                    put("password", password)
                }

            val headers =
                mapOf(
                    "Idempotency-Key" to idempotencyKey
                )

            val responseResult =
                httpClient.execute(
                    endpoint = "api/v1/auth/register",
                    method = "POST",
                    headers = headers,
                    body = jsonBody.toString()
                )

            if (responseResult.isFailure) {
                return@withContext Result.failure(
                    Exception(
                        "Não foi possível concluir o pedido de registo."
                    )
                )
            }

            val httpResponse = responseResult.getOrThrow()

            val parseResult =
                ApiParser.parse(httpResponse) { rawData ->
                    if (rawData is Map<*, *>) {
                        val id =
                            parsePositiveInt(
                                rawData["id"]
                            ) ?: return@parse null

                        val name =
                            rawData["full_name"]
                                ?.toString()
                                ?.trim() ?: ""

                        val userEmail =
                            rawData["email"]
                                ?.toString()
                                ?.trim() ?: ""

                        val depId =
                            parsePositiveInt(
                                rawData["department_id"]
                            )

                        val role =
                            rawData["role"]?.toString()

                        if (
                            id > 0 &&
                            name.isNotBlank() &&
                            userEmail.isNotBlank()
                        ) {
                            User(
                                id = id,
                                fullName = name,
                                email = userEmail,
                                departmentId = depId,
                                role = role
                            )
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                }

            if (parseResult.isFailure) {
                return@withContext Result.failure(
                    Exception(
                        "Não foi possível interpretar a resposta do registo."
                    )
                )
            }

            val apiResponse = parseResult.getOrThrow()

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

            val user = apiResponse.data

            if (user == null) {
                return@withContext Result.failure(
                    Exception(
                        "O registo foi processado, mas os dados do utilizador não foram recebidos correctamente."
                    )
                )
            }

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

                        if (storedEntry === currentEntry) {

                            if (!defeatedCheck(definitiveOutcome)) {
                                currentEntry.waveHasUncertainOutcome = true
                            }

                            currentEntry.activeRequests--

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

    private fun defeatedCheck(outcome: Boolean): Boolean = outcome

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

            digest.update(
                ByteBuffer.allocate(Int.SIZE_BYTES)
                    .putInt(bytes.size)
                    .array()
            )

            digest.update(bytes)
        }

        updateString(fullName)
        updateString(email)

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
                (if (raw > 0) raw else null)

            is Long ->
                if (raw in 1..Int.MAX_VALUE.toLong()) {
                    raw.toInt()
                } else null

            is Short ->
                (if (raw > 0) raw.toInt() else null)

            is Byte ->
                (if (raw > 0) raw.toInt() else null)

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
                    noMissingValues(parsed)
                }
            }

            else -> null
        }
    }

    private fun noMissingValues(parsed: Int?): Int? {
        return if (parsed != null && parsed > 0) parsed else null
    }
}
