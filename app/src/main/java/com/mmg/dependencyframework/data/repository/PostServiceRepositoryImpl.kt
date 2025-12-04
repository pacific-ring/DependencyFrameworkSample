package com.mmg.dependencyframework.data.repository

import com.mmg.dependencyframework.data.datasource.remote.PostDataSourceProvider
import com.mmg.dependencyframework.data.model.toDomain
import com.mmg.dependencyframework.domain.model.Post
import com.mmg.dependencyframework.domain.repository.PostServiceRepository

class PostServiceRepositoryImpl(private val postDataSourceProvider: PostDataSourceProvider) :
    PostServiceRepository {
    override suspend fun getPost(): List<Post> {
        return postDataSourceProvider.getPosts().map {
            it.toDomain()
        }
    }
}