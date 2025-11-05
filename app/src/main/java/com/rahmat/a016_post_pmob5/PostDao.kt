package com.rahmat.a016_post_pmob5

import androidx.room.*

@Dao
interface PostDao {

    @Query("SELECT * FROM posts_table ORDER BY id DESC")
    suspend fun fetchAllPosts(): List<PostEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Update
    suspend fun updatePost(post: PostEntity)

    @Delete
    suspend fun removePost(post: PostEntity)

    @Query("DELETE FROM posts_table")
    suspend fun removeAll()
}
