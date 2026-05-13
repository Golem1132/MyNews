package pl.golem.mynews.screen.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pl.golem.mynews.SavedArticle
import pl.golem.mynews.data.Article

class UserViewModel(private val repository: UserRepository): ViewModel() {

    private val _savedArticles = MutableStateFlow<List<Article>>(emptyList())
    val savedArticles = _savedArticles.asStateFlow()

    fun remove(article: Article) {
        repository.remove(article)
    }

    fun add(article: Article) {
        repository.add(article)
    }

    fun isSaved(article: Article) = repository.isSaved(article).executeAsOne() > 0



    init {
        viewModelScope.launch {
            _savedArticles.emit(
                repository.getSavedPaged()
            )
        }
    }

}