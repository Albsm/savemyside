package com.savemyside.data.backup

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.Strictness
import com.savemyside.domain.model.Record
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal object RecordBackup {
    private const val VERSION = 2
    private val gson = GsonBuilder().setStrictness(Strictness.LEGACY_STRICT).create()

    fun encode(records: List<Record>, exportedAt: Long = System.currentTimeMillis()): String {
        val entries = JsonArray().apply {
            records.forEach { record ->
                add(JsonObject().apply {
                    addProperty("uuid", record.uuid)
                    addProperty("timestamp", record.timestamp)
                    addProperty("date", record.date)
                    record.note?.let { addProperty("note", it) }
                    addProperty("createdAt", record.createdAt)
                    addProperty("updatedAt", record.updatedAt)
                    record.details?.let { add("details", RecordDetailsJson.encode(it)) }
                })
            }
        }
        return gson.toJson(JsonObject().apply {
            addProperty("version", VERSION)
            addProperty("exportedAt", exportedAt)
            add("records", entries)
        })
    }

    fun decode(json: String, zone: ZoneId = ZoneId.systemDefault()): List<Record> {
        val payload = requireNotNull(gson.fromJson(json.trim().trimStart('\uFEFF'), JsonObject::class.java))
        val version = payload.get("version").asRequiredLong()
        require(version == 1L || version == VERSION.toLong())
        val entries = requireNotNull(payload.get("records"))
        require(entries.isJsonArray)
        val uuids = mutableSetOf<String>()

        return entries.asJsonArray.map { entry ->
            require(entry.isJsonObject)
            val fields = entry.asJsonObject
            val uuid = requireNotNull(fields.optionalString("uuid"))
            require(uuid.isNotBlank() && uuids.add(uuid))
            val timestamp = fields.get("timestamp").asRequiredLong().also { require(it > 0) }
            val createdAt = fields.get("createdAt").asRequiredLong().also { require(it > 0) }
            val updatedAt = fields.get("updatedAt").asRequiredLong().also { require(it >= createdAt) }
            val date = if (version == 1L) {
                Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
            } else {
                LocalDate.parse(requireNotNull(fields.optionalString("date")))
            }
            Record(
                uuid = uuid,
                timestamp = timestamp,
                date = date.toString(),
                note = fields.optionalString("note"),
                createdAt = createdAt,
                updatedAt = updatedAt,
                details = if (version == 1L) null else RecordDetailsJson.decode(fields.get("details"))
            )
        }
    }

    private fun JsonElement?.asRequiredLong(): Long {
        require(this != null && isJsonPrimitive)
        return requireNotNull(asString.toLongOrNull())
    }
}
