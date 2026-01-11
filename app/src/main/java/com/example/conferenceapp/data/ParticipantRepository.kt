package com.example.conferenceapp.data

class ParticipantRepository(private val dao: ParticipantDao) {
    suspend fun register(p: ParticipantEntity) = dao.insert(p)
    suspend fun findById(id: Int) = dao.getById(id)
}
