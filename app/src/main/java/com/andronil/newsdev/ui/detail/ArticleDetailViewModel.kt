package com.andronil.newsdev.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andronil.newsdev.domain.model.NewsArticle
import com.andronil.newsdev.domain.repository.NewsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ArticleDetailViewModel @Inject constructor(
    private val repository: NewsRepository
) : ViewModel() {

    private val _article = MutableStateFlow<NewsArticle?>(null)
    val article = _article.asStateFlow()

    fun loadArticle(url: String) {
        viewModelScope.launch {
            val dbArticle = repository.getArticleByUrl(url)
            _article.value = dbArticle
        }
    }

    fun toggleBookmark() {
        _article.value?.let { currentArticle ->
            viewModelScope.launch {
                repository.toggleBookmark(currentArticle)
                _article.value = repository.getArticleByUrl(currentArticle.url) ?: currentArticle.copy(isBookmarked = !currentArticle.isBookmarked)
            }
        }
    }
}
