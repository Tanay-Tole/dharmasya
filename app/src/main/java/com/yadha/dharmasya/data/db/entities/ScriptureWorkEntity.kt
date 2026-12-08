package com.yadha.dharmasya.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scripture_works")
data class ScriptureWorkEntity(
    @PrimaryKey
    val workId: String,
    val titleEnglish: String,
    val titleDevanagari: String,
    val tradition: String,
    val description: String
)
