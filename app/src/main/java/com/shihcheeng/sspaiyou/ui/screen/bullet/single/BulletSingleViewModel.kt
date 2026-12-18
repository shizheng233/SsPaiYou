package com.shihcheeng.sspaiyou.ui.screen.bullet.single

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.shihcheeng.sspaiyou.api.data.bullet.BulletData
import com.shihcheeng.sspaiyou.api.data.bullet.comment.BulletComment
import com.shihcheeng.sspaiyou.repository.BulletRepository
import com.shihcheeng.sspaiyou.ui.screen.detail.DetailContent
import com.shihcheeng.sspaiyou.ui.screen.detail.DetailMarkDownParser
import com.shihcheeng.sspaiyou.utils.LocalTokenManager
import com.shihcheeng.sspaiyou.utils.NetState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class BulletSingleContent(
    val topic: BulletData,
    val blocks: List<DetailContent>
)

data class BulletLikeState(
    val liked: Map<String, Boolean> = emptyMap(),
    val pending: Set<String> = emptySet(),
    val error: LikeError? = null,
) {
    enum class LikeError { NOT_LOGGED_IN, REQUEST_FAILED }

    fun applyTo(comment: BulletComment): BulletComment {
        val updated = liked[comment.idHash] ?: return comment
        if (updated == comment.liked) return comment
        val delta = if (updated) 1 else -1
        return comment.copy(
            likeStatus = if (updated) BulletComment.LIKED else BulletComment.NOT_LIKED,
            likesCount = (comment.likesCount + delta).coerceAtLeast(minimumValue = 0),
        )
    }
}

@HiltViewModel
class BulletSingleViewModel internal constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BulletRepository,
    private val parser: DetailMarkDownParser,
    private val readToken: suspend () -> String?,
) : ViewModel() {
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        repository: BulletRepository,
        parser: DetailMarkDownParser,
        tokenManager: LocalTokenManager,
    ) : this(
        savedStateHandle = savedStateHandle,
        repository = repository,
        parser = parser,
        readToken = { withContext(context = Dispatchers.IO) { tokenManager.getToken() } },
    )

    private val createdAt = savedStateHandle.get<String>("createdAt")?.toLongOrNull()
        ?.takeIf { it > 0L }
    private val _data = MutableStateFlow<NetState<BulletSingleContent>>(NetState.Loading)
    val data = _data.asStateFlow()
    private val _likeState = MutableStateFlow(BulletLikeState())
    val likeState = _likeState.asStateFlow()
    val comments = (createdAt?.let { repository.comments(createdAt = it) }
        ?: flowOf(PagingData.empty()))
        .cachedIn(scope = viewModelScope)
    private var loadJob: Job? = null

    init {
        load()
    }

    fun replies(threadIdHash: String) = repository.replies(threadIdHash = threadIdHash)

    fun onCommentsRefreshed(previousLikes: Map<String, Boolean>) {
        // 保留刷新过程中刚完成的点赞，旧的本地状态交给新一页数据替代。
        val current = _likeState.value
        _likeState.value = current.copy(
            liked = current.liked.filter { (id, liked) -> previousLikes[id] != liked },
        )
    }

    fun toggleLike(comment: BulletComment) {
        val id = comment.idHash
        val state = _likeState.value
        if (id.isBlank() || comment.blocked || id in state.pending) return
        val liked = !(state.liked[id] ?: comment.liked)
        _likeState.value = state.copy(
            pending = state.pending + id,
            error = null,
        )
        viewModelScope.launch {
            try {
                val token = readToken()
                if (token.isNullOrBlank()) {
                    _likeState.value = _likeState.value.copy(
                        error = BulletLikeState.LikeError.NOT_LOGGED_IN,
                    )
                    return@launch
                }
                repository.setCommentLiked(
                    idHash = id,
                    liked = liked,
                )
                if (readToken() == token) {
                    _likeState.value = _likeState.value.copy(
                        liked = _likeState.value.liked + (id to liked),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _likeState.value = _likeState.value.copy(
                    error = BulletLikeState.LikeError.REQUEST_FAILED,
                )
            } finally {
                _likeState.value = _likeState.value.copy(pending = _likeState.value.pending - id)
            }
        }
    }

    fun clearLikeError() {
        _likeState.value = _likeState.value.copy(error = null)
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _data.value = NetState.Loading
            try {
                val topic =
                    repository.getBullet(requireNotNull(createdAt) { "Invalid discussion timestamp" })
                val blocks = withContext(Dispatchers.Default) { parser.parse(topic.body) }
                _data.value = NetState.Success(BulletSingleContent(topic, blocks))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _data.value = NetState.Error(e)
            }
        }
    }
}
