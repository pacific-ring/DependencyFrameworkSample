package com.mmg.dependencyframework.data.network

import com.mmg.dependencyframework.data.model.PostDto
import retrofit2.http.GET

interface PostService {

    @GET("posts")
    suspend fun getPost(): List<PostDto>

}