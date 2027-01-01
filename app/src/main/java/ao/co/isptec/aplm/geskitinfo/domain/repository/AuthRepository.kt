package ao.co.isptec.aplm.geskitinfo.domain.repository

import ao.co.isptec.aplm.geskitinfo.domain.model.AuthResult
import ao.co.isptec.aplm.geskitinfo.domain.model.AuthToken
import ao.co.isptec.aplm.geskitinfo.domain.model.User

interface AuthRepository {
    suspend fun register(
        fullName: String,
        email: String,
        departmentId: Int,
        password: String
    ): Result<User>

    suspend fun login(
        email: String,
        password: String,
        deviceId: String
    ): Result<AuthResult>

    suspend fun refresh(
        refreshToken: String
    ): Result<AuthToken>

    suspend fun me(): Result<User>

    suspend fun logout(): Result<Unit>
}
