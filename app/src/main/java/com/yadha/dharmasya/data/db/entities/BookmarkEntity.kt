package com.yadha.dharmasya.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = ScripturePassageEntity::class,
            parentColumns = ["passageId"],
            childColumns = ["passageId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("passageId")]
)
data class BookmarkEntity(
    @PrimaryKey
    val passageId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val personalNote: String? = null
)
