package io.debugdeck.db

import androidx.room.TypeConverter
import org.json.JSONObject

internal class Converters {

    @TypeConverter
    fun fromHeaderMap(headers: Map<String, String>): String {
        val json = JSONObject()
        headers.forEach { (key, value) -> json.put(key, value) }
        return json.toString()
    }

    @TypeConverter
    fun toHeaderMap(raw: String): Map<String, String> {
        if (raw.isBlank()) return emptyMap()
        val json = JSONObject(raw)
        return json.keys().asSequence().associateWith { json.getString(it) }
    }
}
