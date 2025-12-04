package com.mmg.dependencyframework.domain.repository

import com.mmg.dependencyframework.domain.model.Post

interface PostServiceRepository {

    suspend fun getPost() : List<Post>
}