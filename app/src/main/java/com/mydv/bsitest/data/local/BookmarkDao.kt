package com.mydv.bsitest.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY id")
    fun getAll(): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun save(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    fun delete(id: Int)
}
