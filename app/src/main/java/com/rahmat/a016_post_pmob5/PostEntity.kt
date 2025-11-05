package com.rahmat.a016_post_pmob5

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts_table")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var authorName: String,
    var text: String,
    var imageUri: String? = null,
    var imageRes: Int? = null
)
