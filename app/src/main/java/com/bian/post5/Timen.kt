package com.bian.post5

import android.net.Uri

data class Timen(
    val username: String,
    val profileImage: Int,
    val postImage: Int,
    val caption: String,
    val postImageUri: Uri? = null
)
