package com.yadha.dharmasya.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.yadha.dharmasya.data.db.dao.BookmarkDao
import com.yadha.dharmasya.data.db.dao.ScriptureDao
import com.yadha.dharmasya.data.db.entities.BookmarkEntity
import com.yadha.dharmasya.data.db.entities.ScriptureBookEntity
import com.yadha.dharmasya.data.db.entities.ScriptureCommentaryEntity
import com.yadha.dharmasya.data.db.entities.ScriptureEditionEntity
import com.yadha.dharmasya.data.db.entities.ScripturePassageEntity
import com.yadha.dharmasya.data.db.entities.ScriptureTranslationEntity
import com.yadha.dharmasya.data.db.entities.ScriptureWorkEntity

@Database(
    entities = [
        ScriptureWorkEntity::class,
        ScriptureEditionEntity::class,
        ScriptureBookEntity::class,
        ScripturePassageEntity::class,
        ScriptureTranslationEntity::class,
        ScriptureCommentaryEntity::class,
        BookmarkEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DharmasyaDatabase : RoomDatabase() {

    abstract fun scriptureDao(): ScriptureDao
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        @Volatile
        private var INSTANCE: DharmasyaDatabase? = null

        fun getInstance(context: Context): DharmasyaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DharmasyaDatabase::class.java,
                    "dharmasya_scriptures.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
