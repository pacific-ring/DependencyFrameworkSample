package com.mmg.dependencyframework.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mmg.dependencyframework.domain.model.Post
import com.mmg.dependencyframework.domain.usecase.GetPostUseCase
import com.mmg.dependencyframework.presentation.UIState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

class PostInfoViewModel(
    private val getPostUseCase: GetPostUseCase
) : ViewModel() {


    private val _postInfo = MutableSharedFlow<UIState<List<Post>>>()
    val postInfo: SharedFlow<UIState<List<Post>>> = _postInfo


    fun getPostInformation() {
        viewModelScope.launch(Dispatchers.IO) {
            _postInfo.emit(UIState.Loading)
            runCatching {
              getPostUseCase.invoke()
            }.onSuccess {
                _postInfo.emit(UIState.Success(it))
            }.onFailure {
                _postInfo.emit(UIState.Error(it.message.toString()))
            }
        }
    }
}