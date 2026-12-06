package com.savemyside.data.repository

import com.google.gson.JsonParser
import com.savemyside.data.backup.RecordDetailsJson
import com.savemyside.data.encryption.EncryptionManager
import com.savemyside.data.local.dao.RecordDao
import com.savemyside.data.local.entity.RecordEntity
import com.savemyside.domain.model.Record
import com.savemyside.domain.model.RecordDetails
import com.savemyside.domain.repository.RecordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

class RecordRepositoryImpl @Inject constructor(
    private val dao: RecordDao,
    private val encryptionManager: EncryptionManager
) : RecordRepository {

    override suspend fun getTodayRecords(): List<Record> {
        val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
        return dao.getRecordsBetween(today, today).map { it.toDomain() }
    }

    override suspend fun getRecordsBetween(startDate: String, endDate: String): List<Record> {
        return dao.getRecordsBetween(startDate, endDate).map { it.toDomain() }
    }

    override suspend fun getRecordsByDate(date: String): List<Record> {
        return dao.getRecordsByDate(date).map { it.toDomain() }
    }

    override suspend fun getDailyCountsBetween(startDate: String, endDate: String): Map<String, Int> {
        return dao.getDailyCountsBetween(startDate, endDate).associate { it.date to it.count }
    }

    override fun observeRecordsBetween(startDate: String, endDate: String): Flow<List<Record>> {
        return dao.observeRecordsBetween(startDate, endDate)
            .map { records -> records.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }

    override fun observeRecordsByDate(date: String): Flow<List<Record>> {
        return dao.observeRecordsByDate(date)
            .map { records -> records.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }

    override fun observeDailyCountsBetween(startDate: String, endDate: String): Flow<Map<String, Int>> {
        return dao.observeDailyCountsBetween(startDate, endDate)
            .map { counts -> counts.associate { it.date to it.count } }
            .flowOn(Dispatchers.IO)
    }

    override fun observeTotalCount(): Flow<Int> {
        return dao.observeTotalCount()
            .flowOn(Dispatchers.IO)
    }

    override fun observeRecordDates(): Flow<List<String>> {
        return dao.observeRecordDates()
            .flowOn(Dispatchers.IO)
    }

    override suspend fun addRecord(note: String?): Long {
        val timestamp = System.currentTimeMillis()
        return addRecord(Record(timestamp = timestamp, date = timestamp.toDateString(), note = note))
    }

    override suspend fun addRecord(record: Record): Long {
        val now = System.currentTimeMillis()

        val entity = RecordEntity(
            uuid = UUID.randomUUID().toString(),
            timestamp = record.timestamp,
            date = record.date,
            note = record.note?.let(encryptionManager::encryptData),
            encryptedDetails = encryptDetails(record.details),
            createdAt = now,
            updatedAt = now
        )
        return dao.insertRecord(entity)
    }

    override suspend fun updateRecord(record: Record) {
        val encryptedNote = record.note?.let { encryptionManager.encryptData(it) }
        val updated = dao.updateRecord(
            id = record.id,
            timestamp = record.timestamp,
            date = record.date,
            note = encryptedNote,
            encryptedDetails = encryptDetails(record.details),
            updatedAt = maxOf(record.createdAt, System.currentTimeMillis())
        )
        check(updated == 1) { "Record no longer exists" }
    }

    override suspend fun deleteRecord(id: Long) {
        dao.deleteRecord(id)
    }

    override suspend fun clearAll() {
        dao.clearAll()
    }

    override suspend fun getAllRecords(): List<Record> {
        return dao.getAllRecords().map { it.toDomain() }
    }

    override fun observeAllRecords(): Flow<List<Record>> {
        return dao.observeAllRecords()
            .map { records -> records.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }

    override suspend fun replaceAllRecords(records: List<Record>) {
        val entities = records.map { record ->
            val encryptedNote = record.note?.let { encryptionManager.encryptData(it) }
            RecordEntity(
                id = 0, // Reset ID to avoid conflicts and auto-generate
                uuid = record.uuid.ifBlank { UUID.randomUUID().toString() },
                timestamp = record.timestamp,
                date = record.date,
                note = encryptedNote,
                encryptedDetails = encryptDetails(record.details),
                createdAt = record.createdAt.takeIf { it > 0 } ?: System.currentTimeMillis(),
                updatedAt = record.updatedAt.takeIf { it > 0 } ?: System.currentTimeMillis()
            )
        }
        dao.replaceAll(entities)
    }

    private fun RecordEntity.toDomain(): Record {
        val decryptedNote = this.note?.let { encryptionManager.decryptData(it) }
        return Record(
            id = this.id,
            uuid = this.uuid,
            timestamp = this.timestamp,
            date = this.date,
            note = decryptedNote,
            createdAt = this.createdAt,
            updatedAt = this.updatedAt,
            details = encryptedDetails?.let {
                RecordDetailsJson.decode(JsonParser.parseString(encryptionManager.decryptData(it)))
            }
        )
    }

    private fun encryptDetails(details: RecordDetails?): String? = details?.takeUnlessEmpty()?.let {
        encryptionManager.encryptData(RecordDetailsJson.encode(it).toString())
    }

    private fun Long.toDateString(): String {
        return Instant.ofEpochMilli(this)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(DateTimeFormatter.ISO_DATE)
    }
}
