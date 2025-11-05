package com.rahmat.a016_post_pmob5

import android.net.Uri

data class Post(
    val authorName: String,
    val drawableImage: Int? = null,
    val localImageUri: Uri? = null,
    val text: String
)
