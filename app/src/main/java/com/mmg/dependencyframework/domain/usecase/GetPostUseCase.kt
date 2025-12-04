package com.mmg.dependencyframework.domain.usecase

import com.mmg.dependencyframework.domain.model.Post
import com.mmg.dependencyframework.domain.repository.PostServiceRepository

class GetPostUseCase(private val repository: PostServiceRepository) {
    suspend operator fun invoke() : List<Post> {
        return repository.getPost().filter {
            it.id %2 == 0
        }
    }

}