package com.yadha.dharmasya.data.db.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.yadha.dharmasya.data.db.entities.BookmarkEntity
import com.yadha.dharmasya.data.db.entities.ScriptureCommentaryEntity
import com.yadha.dharmasya.data.db.entities.ScriptureEditionEntity
import com.yadha.dharmasya.data.db.entities.ScripturePassageEntity
import com.yadha.dharmasya.data.db.entities.ScriptureTranslationEntity

data class PassageWithDetails(
    @Embedded
    val passage: ScripturePassageEntity,

    @Relation(
        parentColumn = "editionId",
        entityColumn = "editionId"
    )
    val edition: ScriptureEditionEntity?,

    @Relation(
        parentColumn = "passageId",
        entityColumn = "passageId"
    )
    val translations: List<ScriptureTranslationEntity>,

    @Relation(
        parentColumn = "passageId",
        entityColumn = "passageId"
    )
    val commentaries: List<ScriptureCommentaryEntity>,

    @Relation(
        parentColumn = "passageId",
        entityColumn = "passageId"
    )
    val bookmark: BookmarkEntity?
)
