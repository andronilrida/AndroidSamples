package com.andronil.newsdev.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.andronil.newsdev.domain.model.NewsArticle
import com.andronil.newsdev.domain.repository.NewsRepository
import com.andronil.newsdev.domain.util.ErrorHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsFeedViewModel @Inject constructor(
    private val repository: NewsRepository,
    private val errorHandler: ErrorHandler
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents: SharedFlow<String> = _errorEvents.asSharedFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val newsFeed: Flow<PagingData<NewsArticle>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isEmpty()) {
                repository.getNewsFeed()
            } else {
                repository.searchNews(query)
            }
        }
        .cachedIn(viewModelScope)

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onError(throwable: Throwable) {
        viewModelScope.launch {
            val error = errorHandler.getError(throwable)
            _errorEvents.emit(error.toString()) // In a real app, map ErrorEntity to a string resource
        }
    }
}
