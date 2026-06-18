package com.khnure.pzpi232.socialdb.ui.posts

import androidx.lifecycle.*
import com.khnure.pzpi232.socialdb.data.relations.PostWithAuthor
import com.khnure.pzpi232.socialdb.repository.SocialRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SearchFilter(
    val query: String = "",
    val tag: String = "",
    val author: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class PostsViewModel(private val repo: SocialRepository) : ViewModel() {

    // Поточний залогінений користувач (у реальному додатку — з SessionManager)
    val currentUserId = 1L

    private val _filter = MutableStateFlow(SearchFilter())
    val filter: StateFlow<SearchFilter> = _filter

    // Пости реактивно оновлюються при зміні фільтру
    val posts: LiveData<List<PostWithAuthor>> = _filter
        .flatMapLatest { f ->
            repo.searchPosts(query = f.query, tag = f.tag, author = f.author)
        }
        .asLiveData()

    val topPosts: LiveData<List<PostWithAuthor>> = repo.getTopPosts().asLiveData()

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    fun setQuery(q: String) { _filter.value = _filter.value.copy(query = q) }
    fun setTag(t: String)   { _filter.value = _filter.value.copy(tag = t) }
    fun setAuthor(a: String){ _filter.value = _filter.value.copy(author = a) }
    fun clearFilter()       { _filter.value = SearchFilter() }

    fun createPost(content: String, tags: String) {
        if (content.isBlank()) { _message.value = "Текст поста не може бути порожнім"; return }
        viewModelScope.launch {
            repo.createPost(authorId = currentUserId, content = content.trim(), tags = tags.trim())
            _message.value = "Пост опубліковано!"
        }
    }

    fun deletePost(post: com.khnure.pzpi232.socialdb.data.entities.Post) = viewModelScope.launch {
        repo.deletePost(post)
        _message.value = "Пост видалено"
    }

    fun toggleLike(postId: Long) = viewModelScope.launch {
        val liked = repo.toggleLike(currentUserId, postId)
        _message.value = if (liked) "❤️ Вподобано" else "Лайк знято"
    }

    fun addComment(postId: Long, content: String, parentId: Long? = null) {
        if (content.isBlank()) { _message.value = "Коментар не може бути порожнім"; return }
        viewModelScope.launch {
            repo.addComment(postId, currentUserId, content.trim(), parentId)
            _message.value = "Коментар додано"
        }
    }
}

class PostsViewModelFactory(private val repo: SocialRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>) =
        PostsViewModel(repo) as T
}
