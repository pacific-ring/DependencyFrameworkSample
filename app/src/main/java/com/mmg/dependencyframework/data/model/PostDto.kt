package com.mmg.dependencyframework.data.model

import com.mmg.dependencyframework.domain.model.Post

data class PostDto(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)

fun PostDto.toDomain() : Post = Post(
    userId = this.userId,
    id = this.id,
    title = this.title,
    body = this.body
)

