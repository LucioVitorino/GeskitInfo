package ao.co.isptec.aplm.geskitinfo.data.remote.dto

import ao.co.isptec.aplm.geskitinfo.domain.model.Equipment
import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentCategory
import ao.co.isptec.aplm.geskitinfo.domain.model.EquipmentPhoto
import org.json.JSONObject

data class EquipmentCreateRequest(
    val name: String,
    val categoryId: Int,
    val brand: String?,
    val model: String?,
    val description: String?
) {
    fun toJson(): String {
        return JSONObject().apply {
            put("name", name)
            put("category_id", categoryId)
            if (!brand.isNullOrBlank()) put("brand", brand)
            if (!model.isNullOrBlank()) put("model", model)
            if (!description.isNullOrBlank()) put("description", description)
        }.toString()
    }
}

data class EquipmentUpdateRequest(
    val name: String?,
    val categoryId: Int?,
    val brand: String?,
    val model: String?,
    val description: String?
) {
    fun toJson(): String {
        return JSONObject().apply {
            if (!name.isNullOrBlank()) put("name", name)
            if (categoryId != null && categoryId > 0) put("category_id", categoryId)
            if (!brand.isNullOrBlank()) put("brand", brand)
            if (!model.isNullOrBlank()) put("model", model)
            if (!description.isNullOrBlank()) put("description", description)
        }.toString()
    }
}

data class EquipmentStatusUpdateRequest(
    val status: String
) {
    fun toJson(): String {
        return JSONObject().apply {
            put("status", status.uppercase())
        }.toString()
    }
}

object EquipmentMapper {
    fun parseCategory(rawData: Any?): EquipmentCategory? {
        val map = rawData as? Map<*, *> ?: return null
        val id = parsePositiveInt(map["id"]) ?: return null
        val name = map["name"]?.toString()?.trim() ?: return null
        val description = map["description"]?.toString()?.trim()
        return EquipmentCategory(id = id, name = name, description = description)
    }

    fun parsePhoto(rawData: Any?): EquipmentPhoto? {
        val map = rawData as? Map<*, *> ?: return null
        val id = parsePositiveInt(map["id"]) ?: return null
        val equipmentId = parsePositiveInt(map["equipment_id"] ?: map["equipmentId"]) ?: 0
        val url = map["url"]?.toString()?.trim() ?: map["path"]?.toString()?.trim() ?: return null
        val mimeType = map["mime_type"]?.toString()?.trim() ?: map["mimeType"]?.toString()?.trim()
        val size = when (val s = map["size"]) {
            is Number -> s.toLong()
            is String -> s.toLongOrNull()
            else -> null
        }
        return EquipmentPhoto(id = id, equipmentId = equipmentId, url = url, mimeType = mimeType, size = size)
    }

    fun parseEquipment(rawData: Any?): Equipment? {
        val map = rawData as? Map<*, *> ?: return null
        val id = parsePositiveInt(map["id"])
        val code = map["code"]?.toString()?.trim() ?: "EQ-${id ?: 0}"
        val name = map["name"]?.toString()?.trim() ?: "Equipamento sem nome"
        val categoryId = parsePositiveInt(map["category_id"] ?: map["categoryId"])
        
        val categoryObj = map["category"]
        val categoryName = when (categoryObj) {
            is Map<*, *> -> categoryObj["name"]?.toString()?.trim()
            else -> map["category_name"]?.toString()?.trim() ?: map["categoryName"]?.toString()?.trim() ?: "Geral"
        }

        val brand = map["brand"]?.toString()?.trim()
        val model = modelStr(map["model"])
        val description = map["description"]?.toString()?.trim() ?: ""
        val status = map["status"]?.toString()?.trim()?.uppercase() ?: "DISPONIVEL"

        val photosRaw = map["photos"] as? List<*>
        val photos = photosRaw?.mapNotNull { parsePhoto(it) } ?: emptyList()

        return Equipment(
            code = code,
            name = name,
            type = categoryName ?: "Geral",
            description = description,
            status = status,
            id = id,
            categoryId = categoryId,
            categoryName = categoryName,
            brand = brand,
            model = model,
            photos = photos
        )
    }

    private fun modelStr(raw: Any?): String? = raw?.toString()?.trim()

    private fun parsePositiveInt(raw: Any?): Int? {
        return when (raw) {
            is Int -> if (raw > 0) raw else null
            is Long -> if (raw in 1..Int.MAX_VALUE.toLong()) raw.toInt() else null
            is String -> raw.trim().toIntOrNull()?.let { if (it > 0) it else null }
            else -> null
        }
    }
}
