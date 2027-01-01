package ao.co.isptec.aplm.geskitinfo.data.repository

import ao.co.isptec.aplm.geskitinfo.data.local.TokenManager
import ao.co.isptec.aplm.geskitinfo.data.remote.ApiParser
import ao.co.isptec.aplm.geskitinfo.data.remote.HttpClient
import ao.co.isptec.aplm.geskitinfo.data.remote.dto.EquipmentMapper
import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentCategory
import ao.co.isptec.aplm.geskitinfo.domain.repository.CategoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class CategoryRepositoryImpl(
    private val httpClient: HttpClient = HttpClient(),
    private val tokenManager: TokenManager? = null
) : CategoryRepository {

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

    private suspend fun getAuthHeaders(): Map<String, String> {
        val tm = getActiveTokenManager()
        val token = tm?.getAccessToken()
        return if (!token.isNullOrBlank()) {
            mapOf("Authorization" to "Bearer $token")
        } else {
            emptyMap()
        }
    }

    override suspend fun getCategories(): Result<List<EquipmentCategory>> = withContext(Dispatchers.IO) {
        try {
            val responseResult = httpClient.execute("api/v1/equipment-categories", "GET", getAuthHeaders())
            if (responseResult.isFailure) {
                return@withContext Result.failure(
                    responseResult.exceptionOrNull() ?: Exception("Falha de comunicação ao obter categorias.")
                )
            }

            val httpResponse = responseResult.getOrThrow()
            if (httpResponse.statusCode == 401) {
                getActiveTokenManager()?.clearTokens()
                return@withContext Result.failure(Exception("Sessão expirada. Faça login novamente."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                when (rawData) {
                    is List<*> -> rawData.mapNotNull { EquipmentMapper.parseCategory(it) }
                    is Map<*, *> -> {
                        val list = (rawData["data"] as? List<*>) ?: listOf(rawData)
                        list.mapNotNull { EquipmentMapper.parseCategory(it) }
                    }
                    else -> emptyList()
                }
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(
                    parseResult.exceptionOrNull() ?: Exception("Erro ao processar categorias.")
                )
            }

            val apiResponse = parseResult.getOrThrow()
            if (!apiResponse.success) {
                return@withContext Result.failure(Exception(apiResponse.message ?: "Erro ao obter categorias."))
            }

            Result.success(apiResponse.data ?: emptyList())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro inesperado ao obter categorias: ${e.localizedMessage}", e))
        }
    }

    override suspend fun createCategory(name: String, description: String?): Result<EquipmentCategory> = withContext(Dispatchers.IO) {
        try {
            val jsonBody = JSONObject().apply {
                put("name", name)
                if (!description.isNullOrBlank()) put("description", description)
            }.toString()

            val responseResult = httpClient.execute("api/v1/equipment-categories", "POST", getAuthHeaders(), jsonBody)
            if (responseResult.isFailure) {
                return@withContext Result.failure(responseResult.exceptionOrNull() ?: Exception("Falha ao criar categoria."))
            }

            val httpResponse = responseResult.getOrThrow()
            if (httpResponse.statusCode == 422) {
                return@withContext Result.failure(Exception("Dados de categoria inválidos."))
            }
            if (httpResponse.statusCode == 401) {
                getActiveTokenManager()?.clearTokens()
                return@withContext Result.failure(Exception("Sessão expirada."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                EquipmentMapper.parseCategory(rawData)
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(parseResult.exceptionOrNull() ?: Exception("Erro ao processar categoria criada."))
            }

            val apiResponse = parseResult.getOrThrow()
            if (!apiResponse.success || apiResponse.data == null) {
                return@withContext Result.failure(Exception(apiResponse.message ?: "Erro ao criar categoria."))
            }

            Result.success(apiResponse.data)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro inesperado ao criar categoria: ${e.localizedMessage}", e))
        }
    }

    override suspend fun updateCategory(id: Int, name: String, description: String?): Result<EquipmentCategory> = withContext(Dispatchers.IO) {
        try {
            val jsonBody = JSONObject().apply {
                put("name", name)
                if (!description.isNullOrBlank()) put("description", description)
            }.toString()

            val responseResult = httpClient.execute("api/v1/equipment-categories/$id", "PATCH", getAuthHeaders(), jsonBody)
            if (responseResult.isFailure) {
                return@withContext Result.failure(responseResult.exceptionOrNull() ?: Exception("Falha ao atualizar categoria."))
            }

            val httpResponse = responseResult.getOrThrow()
            if (httpResponse.statusCode == 422) {
                return@withContext Result.failure(Exception("Dados de categoria inválidos."))
            }
            if (httpResponse.statusCode == 401) {
                getActiveTokenManager()?.clearTokens()
                return@withContext Result.failure(Exception("Sessão expirada."))
            }

            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                EquipmentMapper.parseCategory(rawData)
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(parseResult.exceptionOrNull() ?: Exception("Erro ao processar atualização de categoria."))
            }

            val apiResponse = parseResult.getOrThrow()
            if (!apiResponse.success || apiResponse.data == null) {
                return@withContext Result.failure(Exception(apiResponse.message ?: "Erro ao atualizar categoria."))
            }

            Result.success(apiResponse.data)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro inesperado ao atualizar categoria: ${e.localizedMessage}", e))
        }
    }
}
