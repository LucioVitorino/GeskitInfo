package ao.co.isptec.aplm.geskitinfo.data.repository

import ao.co.isptec.aplm.geskitinfo.data.local.TokenManager
import ao.co.isptec.aplm.geskitinfo.data.remote.ApiParser
import ao.co.isptec.aplm.geskitinfo.data.remote.HttpClient
import ao.co.isptec.aplm.geskitinfo.data.remote.HttpResponse
import ao.co.isptec.aplm.geskitinfo.data.remote.dto.*
import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentPhoto
import ao.co.isptec.aplm.geskitinfo.domain.repository.EquipmentInventoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

class EquipmentInventoryRepositoryImpl(
    private val httpClient: HttpClient = HttpClient(),
    private val tokenManager: TokenManager? = null
) : EquipmentInventoryRepository {

    private fun getActiveTokenManager(): TokenManager? {
        return tokenManager ?: try {
            val activityThreadClass = Class.forName("android.app.ActivityThread")
            val currentApplicationMethod = activityThreadClass.getMethod("currentApplication")
            val app = currentApplicationMethod.invoke(null) as? android.content.Context
            if (app != null) TokenManager(app) else null
        } catch (_: Exception) {
            null
        }
    }

    private fun getAuthHeaders(): Map<String, String> {
        val tm = getActiveTokenManager()
        val token = tm?.getAccessToken()
        return if (!token.isNullOrBlank()) {
            mapOf("Authorization" to "Bearer $token")
        } else {
            emptyMap()
        }
    }

    override suspend fun getEquipments(
        page: Int,
        perPage: Int,
        categoryId: Int?,
        status: String?,
        search: String?
    ): Result<PaginatedResponse<Equipment>> = withContext(Dispatchers.IO) {
        try {
            val queryParams = mutableListOf<String>()
            queryParams.add("page=$page")
            queryParams.add("per_page=$perPage")
            if (categoryId != null && categoryId > 0) queryParams.add("category_id=$categoryId")
            if (!status.isNullOrBlank()) queryParams.add("status=$status")
            if (!search.isNullOrBlank()) queryParams.add("search=$search")

            val endpoint = "api/v1/equipments" + if (queryParams.isNotEmpty()) "?" + queryParams.joinToString("&") else ""
            val headers = getAuthHeaders()

            val responseResult = httpClient.execute(endpoint, "GET", headers)
            if (responseResult.isFailure) {
                return@withContext Result.failure(responseResult.exceptionOrNull() ?: Exception("Falha ao carregar equipamentos."))
            }

            val httpResponse = responseResult.getOrThrow()
            if (httpResponse.statusCode == 401) {
                getActiveTokenManager()?.clearTokens()
                return@withContext Result.failure(Exception("Sessão expirada. Faça login novamente."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                val map = rawData as? Map<*, *> ?: return@parse null
                val dataList = (map["data"] as? List<*>) ?: listOf(map)
                val equipments = dataList.mapNotNull { EquipmentMapper.parseEquipment(it) }

                val metaMap = map["meta"] as? Map<*, *> ?: map
                val currentPage = (metaMap["current_page"] as? Number)?.toInt() ?: 1
                val lastPage = (metaMap["last_page"] as? Number)?.toInt() ?: 1
                val perPageVal = (metaMap["per_page"] as? Number)?.toInt() ?: perPage
                val total = (metaMap["total"] as? Number)?.toInt() ?: equipments.size

                PaginatedResponse(
                    data = equipments,
                    meta = PaginationMeta(currentPage, lastPage, perPageVal, total)
                )
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(parseResult.exceptionOrNull() ?: Exception("Erro ao processar lista de equipamentos."))
            }

            val apiResponse = parseResult.getOrThrow()
            if (!apiResponse.success) {
                return@withContext Result.failure(Exception(apiResponse.message ?: "Erro ao obter equipamentos."))
            }

            Result.success(apiResponse.data ?: PaginatedResponse(emptyList(), PaginationMeta(1, 1, perPage, 0)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro inesperado ao listar equipamentos: ${e.localizedMessage}", e))
        }
    }

    override suspend fun getEquipmentById(id: Int): Result<Equipment> = withContext(Dispatchers.IO) {
        try {
            val responseResult = httpClient.execute("api/v1/equipments/$id", "GET", getAuthHeaders())
            if (responseResult.isFailure) {
                return@withContext Result.failure(responseResult.exceptionOrNull() ?: Exception("Falha ao obter detalhes do equipamento."))
            }

            val httpResponse = responseResult.getOrThrow()
            if (httpResponse.statusCode == 401) {
                getActiveTokenManager()?.clearTokens()
                return@withContext Result.failure(Exception("Sessão expirada. Faça login novamente."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                EquipmentMapper.parseEquipment(rawData)
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(parseResult.exceptionOrNull() ?: Exception("Erro ao processar detalhes do equipamento."))
            }

            val apiResponse = parseResult.getOrThrow()
            if (!apiResponse.success || apiResponse.data == null) {
                return@withContext Result.failure(Exception(apiResponse.message ?: "Equipamento não encontrado."))
            }

            Result.success(apiResponse.data)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro inesperado ao obter equipamento: ${e.localizedMessage}", e))
        }
    }

    override suspend fun createEquipment(request: EquipmentCreateRequest): Result<Equipment> = withContext(Dispatchers.IO) {
        try {
            val responseResult = httpClient.execute("api/v1/equipments", "POST", getAuthHeaders(), request.toJson())
            if (responseResult.isFailure) {
                return@withContext Result.failure(responseResult.exceptionOrNull() ?: Exception("Falha ao criar equipamento."))
            }

            val httpResponse = responseResult.getOrThrow()
            if (httpResponse.statusCode == 422) {
                return@withContext Result.failure(Exception("Dados de cadastro inválidos ou incompletos."))
            }
            if (httpResponse.statusCode == 401) {
                getActiveTokenManager()?.clearTokens()
                return@withContext Result.failure(Exception("Sessão expirada."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                EquipmentMapper.parseEquipment(rawData)
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(parseResult.exceptionOrNull() ?: Exception("Erro ao processar resposta de cadastro."))
            }

            val apiResponse = parseResult.getOrThrow()
            if (!apiResponse.success || apiResponse.data == null) {
                return@withContext Result.failure(Exception(apiResponse.message ?: "Erro ao registar equipamento."))
            }

            Result.success(apiResponse.data)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro inesperado ao criar equipamento: ${e.localizedMessage}", e))
        }
    }

    override suspend fun updateEquipment(id: Int, request: EquipmentUpdateRequest): Result<Equipment> = withContext(Dispatchers.IO) {
        try {
            val responseResult = httpClient.execute("api/v1/equipments/$id", "PATCH", getAuthHeaders(), request.toJson())
            if (responseResult.isFailure) {
                return@withContext Result.failure(responseResult.exceptionOrNull() ?: Exception("Falha ao atualizar equipamento."))
            }

            val httpResponse = responseResult.getOrThrow()
            if (httpResponse.statusCode == 422) {
                return@withContext Result.failure(Exception("Dados de atualização inválidos."))
            }
            if (httpResponse.statusCode == 401) {
                getActiveTokenManager()?.clearTokens()
                return@withContext Result.failure(Exception("Sessão expirada."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                EquipmentMapper.parseEquipment(rawData)
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(parseResult.exceptionOrNull() ?: Exception("Erro ao processar atualização."))
            }

            val apiResponse = parseResult.getOrThrow()
            if (!apiResponse.success || apiResponse.data == null) {
                return@withContext Result.failure(Exception(apiResponse.message ?: "Erro ao atualizar equipamento."))
            }

            Result.success(apiResponse.data)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro inesperado ao atualizar equipamento: ${e.localizedMessage}", e))
        }
    }

    override suspend fun updateEquipmentStatus(id: Int, status: String): Result<Equipment> = withContext(Dispatchers.IO) {
        try {
            val req = EquipmentStatusUpdateRequest(status)
            val responseResult = httpClient.execute("api/v1/equipments/$id/status", "PATCH", getAuthHeaders(), req.toJson())
            if (responseResult.isFailure) {
                return@withContext Result.failure(responseResult.exceptionOrNull() ?: Exception("Falha ao alterar estado do equipamento."))
            }

            val httpResponse = responseResult.getOrThrow()
            if (httpResponse.statusCode == 422) {
                return@withContext Result.failure(Exception("Estado inválido."))
            }
            if (httpResponse.statusCode == 401) {
                getActiveTokenManager()?.clearTokens()
                return@withContext Result.failure(Exception("Sessão expirada."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                EquipmentMapper.parseEquipment(rawData)
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(parseResult.exceptionOrNull() ?: Exception("Erro ao processar alteração de estado."))
            }

            val apiResponse = parseResult.getOrThrow()
            if (!apiResponse.success || apiResponse.data == null) {
                return@withContext Result.failure(Exception(apiResponse.message ?: "Erro ao alterar estado."))
            }

            Result.success(apiResponse.data)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro inesperado ao alterar estado: ${e.localizedMessage}", e))
        }
    }

    override suspend fun getPhotos(equipmentId: Int): Result<List<EquipmentPhoto>> = withContext(Dispatchers.IO) {
        try {
            val responseResult = httpClient.execute("api/v1/equipments/$equipmentId/photos", "GET", getAuthHeaders())
            if (responseResult.isFailure) {
                return@withContext Result.failure(responseResult.exceptionOrNull() ?: Exception("Falha ao obter fotografias."))
            }

            val httpResponse = responseResult.getOrThrow()
            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                when (rawData) {
                    is List<*> -> rawData.mapNotNull { EquipmentMapper.parsePhoto(it) }
                    is Map<*, *> -> {
                        val list = (rawData["data"] as? List<*>) ?: listOf(rawData)
                        list.mapNotNull { EquipmentMapper.parsePhoto(it) }
                    }
                    else -> emptyList()
                }
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(parseResult.exceptionOrNull() ?: Exception("Erro ao processar fotografias."))
            }

            val apiResponse = parseResult.getOrThrow()
            Result.success(apiResponse.data ?: emptyList())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro ao carregar fotografias: ${e.localizedMessage}", e))
        }
    }

    override suspend fun uploadPhoto(
        equipmentId: Int,
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String
    ): Result<EquipmentPhoto> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val boundary = "Boundary-" + System.currentTimeMillis()
            val baseUrl = ao.co.isptec.aplm.geskitinfo.data.remote.ApiConfig.baseUrl.removeSuffix("/")
            val url = URL("$baseUrl/api/v1/equipments/$equipmentId/photos")

            connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 15_000
                doInput = true
                doOutput = true
                requestMethod = "POST"
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
                setRequestProperty("Accept", "application/json")
                
                val token = getActiveTokenManager()?.getAccessToken()
                if (!token.isNullOrBlank()) {
                    setRequestProperty("Authorization", "Bearer $token")
                }
            }

            val outputStream: OutputStream = connection.outputStream
            outputStream.write("--$boundary\r\n".toByteArray(StandardCharsets.UTF_8))
            outputStream.write("Content-Disposition: form-data; name=\"photo\"; filename=\"$fileName\"\r\n".toByteArray(StandardCharsets.UTF_8))
            outputStream.write("Content-Type: $mimeType\r\n\r\n".toByteArray(StandardCharsets.UTF_8))
            outputStream.write(fileBytes)
            outputStream.write("\r\n--$boundary--\r\n".toByteArray(StandardCharsets.UTF_8))
            outputStream.flush()
            outputStream.close()

            val responseCode = connection.responseCode
            val isSuccess = responseCode in 200..299
            val stream = if (isSuccess) connection.inputStream else connection.errorStream
            val responseBody = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() } ?: ""

            val httpResponse = HttpResponse(
                statusCode = responseCode,
                body = responseBody,
                headers = connection.headerFields ?: emptyMap(),
                isSuccessful = isSuccess
            )

            if (responseCode == 422) {
                return@withContext Result.failure(Exception("Ficheiro inválido (excede 5MB ou formato não suportado)."))
            }
            if (responseCode == 401) {
                getActiveTokenManager()?.clearTokens()
                return@withContext Result.failure(Exception("Sessão expirada."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                EquipmentMapper.parsePhoto(rawData)
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(parseResult.exceptionOrNull() ?: Exception("Erro ao processar resposta do upload."))
            }

            val apiResponse = parseResult.getOrThrow()
            if (!apiResponse.success || apiResponse.data == null) {
                return@withContext Result.failure(Exception(apiResponse.message ?: "Falha ao carregar fotografia."))
            }

            Result.success(apiResponse.data)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro no upload da fotografia: ${e.localizedMessage}", e))
        } finally {
            connection?.disconnect()
        }
    }

    override suspend fun deletePhoto(equipmentId: Int, photoId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val responseResult = httpClient.execute("api/v1/equipments/$equipmentId/photos/$photoId", "DELETE", getAuthHeaders())
            if (responseResult.isFailure) {
                return@withContext Result.failure(responseResult.exceptionOrNull() ?: Exception("Falha ao eliminar fotografia."))
            }

            val httpResponse = responseResult.getOrThrow()
            if (httpResponse.statusCode == 401) {
                getActiveTokenManager()?.clearTokens()
                return@withContext Result.failure(Exception("Sessão expirada."))
            }
            if (httpResponse.statusCode in 200..299) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Erro ao eliminar fotografia (HTTP ${httpResponse.statusCode})."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro ao eliminar fotografia: ${e.localizedMessage}", e))
        }
    }
}
