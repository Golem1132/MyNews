package pl.golem.mynews.screen.topheadlines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import pl.golem.mynews.api.Request
import pl.golem.mynews.data.Article
import pl.golem.mynews.data.Source
import pl.golem.mynews.helpers.ScreenUiState

class TopHeadlinesViewModel(private val repository: TopHeadlinesRepository) : ViewModel() {

    var searchJob: Job? = null


    private val _screenUiState = MutableStateFlow<ScreenUiState>(ScreenUiState.INIT)
    val screenUiState = _screenUiState.asStateFlow()

    private val _page = MutableStateFlow(1)
    val page = _page.asStateFlow()

    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    private val _from = MutableStateFlow<String?>(null)
    val from = _from.asStateFlow()
    private val _to = MutableStateFlow<String?>(null)
    val to = _to.asStateFlow()

    private val _data = MutableStateFlow<List<Article>>(emptyList())
    val data = _data.asStateFlow()

    val categories = listOf(
        "General",
        "World",
        "Nation",
        "Business",
        "Technology",
        "Entertainment",
        "Sports",
        "Science",
        "Health"
    )

    private val _selectedCategory = MutableStateFlow(categories.first())
    val selectedCategory = _selectedCategory.asStateFlow()


    init {
        viewModelScope.launch {
            tryFetchingData(ScreenUiState.INIT)
        }

        /*        viewModelScope.launch {
                    repository.getHistory().mapToList(coroutineContext)
                        .collectLatest {
                            _searchHistory.value = it
                        }
                }*/
    }

    suspend fun tryFetchingData(state: ScreenUiState) {
        if (_screenUiState.value == ScreenUiState.IDLE || _screenUiState.value == ScreenUiState.INIT) {
            _screenUiState.emit(state)
            when (state) {
                ScreenUiState.INIT, ScreenUiState.REFRESH -> {
                    _page.value = 1
                    when (val request = repository.getTopHeadlines(
                        from = _from.value,
                        to = _to.value,
                        q = _query.value,
                        category = _selectedCategory.value,
                        lang = "pl", //TODO("GET USER LANG AND LOCATION")
                        page = _page.value,
                        country = "pl",
                    )) {
                        is Request.Success -> {
                            repository.removeKeys(_selectedCategory.value)
                            request.data.articles.forEach {
                                repository.addArticle(
                                    it,
                                    _selectedCategory.value,
                                    _page.value.toLong()
                                )
                            }
                        }

                        is Request.Failure -> {
                            println("QUERY IS ${_query.value}")
                            println(request.description)
                        }
                    }
                    val result = repository.getDataForCategory(
                        _selectedCategory.value,
                        _page.value.toLong()
                    )
                        .map { (id, title, description, content, url, image, publishedAt, lang, source, id_, category, page) ->
                            Article(
                                id,
                                title ?: "",
                                description ?: "",
                                content ?: "",
                                url ?: "",
                                image ?: "",
                                publishedAt ?: "",
                                lang ?: "",
                                Json.decodeFromString<Source>(source ?: "")
                            )
                        }
                    _screenUiState.value = ScreenUiState.IDLE
                    _data.emit(result)
                }

                ScreenUiState.LOADING_PAGE -> {
                    _page.emit(_page.value + 1)
                    when (val request = repository.getTopHeadlines(
                        from = _from.value,
                        to = _to.value,
                        q = _query.value,
                        category = _selectedCategory.value,
                        lang = "pl",
                        page = _page.value,
                        country = "pl",
                    )) {
                        is Request.Success -> {
                            request.data.articles.forEach {
                                repository.addArticle(
                                    it,
                                    _selectedCategory.value,
                                    _page.value.toLong()
                                )
                            }
                        }

                        is Request.Failure -> {
                            println(request.description)
                        }
                    }
                    val result = repository.getDataForCategory(
                        _selectedCategory.value,
                        _page.value.toLong()
                    )
                        .map { (id, title, description, content, url, image, publishedAt, lang, source, id_, category, page) ->
                            Article(
                                id,
                                title ?: "",
                                description ?: "",
                                content ?: "",
                                url ?: "",
                                image ?: "",
                                publishedAt ?: "",
                                lang ?: "",
                                Json.decodeFromString<Source>(source ?: "")
                            )
                        }
                    _screenUiState.value = ScreenUiState.IDLE
                    _data.emit(result)
                }

                else -> {
                    //DO NOTHING CUZ IT IS IN IDLE STATE
                }
            }
        }
    }

    fun setCategory(category: String) {
        viewModelScope.launch {
            _selectedCategory.emit(category)
            tryFetchingData(ScreenUiState.REFRESH)
        }
    }

    fun updateQuery(input: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _query.emit(input)
            delay(750L)
            ensureActive()
            tryFetchingData(ScreenUiState.REFRESH)
        }
    }

    suspend fun saved(id: String) = repository.saved(id)

    suspend fun remove(id: String) = repository.remove(id)

    suspend fun save(article: Article) = repository.save(article)

}