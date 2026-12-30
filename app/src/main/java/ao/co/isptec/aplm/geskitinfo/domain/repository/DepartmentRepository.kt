package ao.co.isptec.aplm.geskitinfo.domain.repository

import ao.co.isptec.aplm.geskitinfo.domain.model.Department

interface DepartmentRepository {
    suspend fun getDepartments(): Result<List<Department>>
}
