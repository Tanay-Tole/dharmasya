package com.yadha.dharmasya.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scripture_editions",
    foreignKeys = [
        ForeignKey(
            entity = ScriptureWorkEntity::class,
            parentColumns = ["workId"],
            childColumns = ["workId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workId")]
)
data class ScriptureEditionEntity(
    @PrimaryKey
    val editionId: String,
    val workId: String,
    val editionName: String,
    val language: String,
    val sourceAttribution: String,
    val licenseMetadata: String
)
