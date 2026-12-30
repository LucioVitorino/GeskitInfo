package ao.co.isptec.aplm.geskitinfo.data.repository

import ao.co.isptec.aplm.geskitinfo.data.remote.ApiParser
import ao.co.isptec.aplm.geskitinfo.data.remote.HttpClient
import ao.co.isptec.aplm.geskitinfo.domain.model.Department
import ao.co.isptec.aplm.geskitinfo.domain.repository.DepartmentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DepartmentRepositoryImpl(
    private val httpClient: HttpClient = HttpClient()
) : DepartmentRepository {

    override suspend fun getDepartments(): Result<List<Department>> = withContext(Dispatchers.IO) {
        try {
            val responseResult = httpClient.execute("api/v1/departments", "GET")
            if (responseResult.isFailure) {
                return@withContext Result.failure(
                    responseResult.exceptionOrNull() ?: Exception("Falha de comunicação ao obter departamentos")
                )
            }

            val httpResponse = responseResult.getOrThrow()

            // Utiliza o ApiParser para processar o envelope JSON bruto
            val parseResult = ApiParser.parse(httpResponse) { rawData ->
                rawData
            }

            if (parseResult.isFailure) {
                return@withContext Result.failure(
                    parseResult.exceptionOrNull() ?: Exception("Erro ao processar resposta da API de departamentos")
                )
            }

            val apiResponse = parseResult.getOrThrow()

            if (!apiResponse.success) {
                val errorMsg = apiResponse.errors?.code?.let { "[$it] ${apiResponse.message}" }
                    ?: apiResponse.message
                    ?: "Erro funcional ao obter departamentos"
                return@withContext Result.failure(Exception(errorMsg))
            }

            // Validação rigorosa do campo data: deve conter estritamente uma List
            val rawData = apiResponse.data
            if (rawData == null || rawData !is List<*>) {
                return@withContext Result.failure(
                    Exception("O campo 'data' da resposta da API não contém uma lista válida de departamentos.")
                )
            }

            val departments = mutableListOf<Department>()
            for (item in rawData) {
                if (item is Map<*, *>) {
                    val rawId = item["id"]
                    val id = when (rawId) {
                        is Int -> if (rawId > 0) rawId else null
                        is Long -> if (rawId in 1..Int.MAX_VALUE.toLong()) rawId.toInt() else null
                        is Short -> if (rawId > 0) rawId.toInt() else null
                        is Byte -> if (rawId > 0) rawId.toInt() else null
                        is Double -> if (
                            rawId.isFinite() &&
                            rawId > 0.0 &&
                            rawId <= Int.MAX_VALUE.toDouble() &&
                            rawId % 1.0 == 0.0
                        ) rawId.toInt() else null
                        is Float -> if (
                            rawId.isFinite() &&
                            rawId > 0f &&
                            rawId <= Int.MAX_VALUE.toFloat() &&
                            rawId % 1f == 0f
                        ) rawId.toInt() else null
                        is String -> {
                            val trimmed = rawId.trim()
                            val intVal = trimmed.toIntOrNull()
                            if (intVal != null && intVal > 0 && !trimmed.contains(".")) intVal else null
                        }
                        else -> null
                    } ?: return@withContext Result.failure(
                        Exception("Identificador de departamento inválido ou não inteiro positivo: $rawId")
                    )

                    val name = item["name"]?.toString()?.trim() ?: ""
                    if (name.isBlank()) {
                        return@withContext Result.failure(
                            Exception("Nome de departamento inválido ou em branco.")
                        )
                    }

                    departments.add(Department(id = id, name = name))
                } else {
                    return@withContext Result.failure(
                        Exception("Item de departamento com formato estrutural inválido na lista.")
                    )
                }
            }

            // Preservar a ordenação fornecida pelo Backend (sem ordenação alfabética local)
            Result.success(departments)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Erro inesperado no repositório de departamentos: ${e.localizedMessage}", e))
        }
    }
}
