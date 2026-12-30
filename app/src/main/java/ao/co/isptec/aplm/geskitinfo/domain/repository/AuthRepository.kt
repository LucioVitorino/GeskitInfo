package ao.co.isptec.aplm.geskitinfo.domain.repository

import ao.co.isptec.aplm.geskitinfo.domain.model.User

interface AuthRepository {
    suspend fun register(
        fullName: String,
        email: String,
        departmentId: Int,
        password: String
    ): Result<User>
}
