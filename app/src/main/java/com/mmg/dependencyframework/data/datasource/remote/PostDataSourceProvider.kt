package com.mmg.dependencyframework.data.datasource.remote

import com.mmg.dependencyframework.data.model.PostDto
import com.mmg.dependencyframework.data.network.PostService

interface PostDataSourceProvider {
    suspend fun getPosts(): List<PostDto>
}


class PostDataSourceProviderImpl(private val api : PostService) : PostDataSourceProvider {
    override suspend fun getPosts(): List<PostDto> {
       return api.getPost()
    }
}