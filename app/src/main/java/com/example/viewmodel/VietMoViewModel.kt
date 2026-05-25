package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ChapterEntity
import com.example.data.ReadingHistoryEntity
import com.example.data.StoryEntity
import com.example.data.VietMoRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

// --- VIEWMODEL FOR VIẾT MƠ ---

class VietMoViewModel(private val repository: VietMoRepository) : ViewModel() {

    // --- Core states ---
    val allStories: StateFlow<List<StoryEntity>> = repository.allStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val followedStories: StateFlow<List<StoryEntity>> = repository.followedStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedStories: StateFlow<List<StoryEntity>> = repository.bookmarkedStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingHistory: StateFlow<List<ReadingHistoryEntity>> = repository.readingHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getChapters(storyId: String): Flow<List<ChapterEntity>> =
        repository.getChapters(storyId)

    // --- Onboarding & Preferences state ---
    private val _selectedGenresForOnboarding = MutableStateFlow<Set<String>>(emptySet())
    val selectedGenresForOnboarding = _selectedGenresForOnboarding.asStateFlow()

    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn = _isUserLoggedIn.asStateFlow()

    // --- Active Reader Preferences ---
    private val _readerTheme = MutableStateFlow("sepia") // "sepia", "light", "dark"
    val readerTheme = _readerTheme.asStateFlow()

    private val _readerFontSize = MutableStateFlow(18f) // Dp/Sp sizing
    val readerFontSize = _readerFontSize.asStateFlow()

    private val _readerLineHeight = MutableStateFlow(1.6f)
    val readerLineHeight = _readerLineHeight.asStateFlow()

    private val _readerScrollMode = MutableStateFlow(true) // true = Vertical scroll, false = Page swipe
    val readerScrollMode = _readerScrollMode.asStateFlow()

    // --- Discover & Search filters ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedGenreFilter = MutableStateFlow<String?>(null)
    val selectedGenreFilter = _selectedGenreFilter.asStateFlow()

    private val _selectedSortTab = MutableStateFlow("Hot") // "Hot", "Mới", "Hoàn thành"
    val selectedSortTab = _selectedSortTab.asStateFlow()

    // --- Chapter Editor & Drafting status ---
    private val _editorSavedTimeMessage = MutableStateFlow("Đã đồng bộ cục bộ")
    val editorSavedTimeMessage = _editorSavedTimeMessage.asStateFlow()

    private val _editorBackupStatus = MutableStateFlow("Sẵn sàng") // "Sẵn sàng", "Đang lưu...", "Đã lưu 14:32"
    val editorBackupStatus = _editorBackupStatus.asStateFlow()

    private val _activeEditorTitle = MutableStateFlow("")
    val activeEditorTitle = _activeEditorTitle.asStateFlow()

    private val _activeEditorContent = MutableStateFlow("")
    val activeEditorContent = _activeEditorContent.asStateFlow()

    // --- Active Selected Story/Chapter details ---
    private val _currentReadingChapter = MutableStateFlow<ChapterEntity?>(null)
    val currentReadingChapter = _currentReadingChapter.asStateFlow()

    // --- Notifications Feed ---
    private val _notifications = MutableStateFlow(getInitialNotifications())
    val notifications = _notifications.asStateFlow()

    // App Loading Indicator for realistic feel
    private val _isLoadingFeed = MutableStateFlow(false)
    val isLoadingFeed = _isLoadingFeed.asStateFlow()

    // Success SnackBar messages
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    init {
        // Run simulated fetch on launch for visual feedback
        viewModelScope.launch {
            _isLoadingFeed.value = true
            delay(1200)
            _isLoadingFeed.value = false
        }
    }

    // --- ONBOARDING ACTIONS ---
    fun toggleGenrePreference(genre: String) {
        val current = _selectedGenresForOnboarding.value
        if (current.contains(genre)) {
            _selectedGenresForOnboarding.value = current - genre
        } else {
            _selectedGenresForOnboarding.value = current + genre
        }
    }

    fun completeOnboarding() {
        _isUserLoggedIn.value = true
        showToast("Chào mừng đến với Viết Mơ!")
    }

    // --- READER PREFERENCES ---
    fun setReaderTheme(theme: String) {
        _readerTheme.value = theme
    }

    fun increaseFontSize() {
        if (_readerFontSize.value < 28f) {
            _readerFontSize.value += 2f
        }
    }

    fun decreaseFontSize() {
        if (_readerFontSize.value > 12f) {
            _readerFontSize.value -= 2f
        }
    }

    fun toggleScrollMode() {
        _readerScrollMode.value = !_readerScrollMode.value
    }

    // --- SEARCH / DISCOVER ACTIONS ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectGenreFilter(genre: String?) {
        _selectedGenreFilter.value = if (_selectedGenreFilter.value == genre) null else genre
    }

    fun selectSortTab(tab: String) {
        _selectedSortTab.value = tab
    }

    // --- STORY MANAGEMENT ACTIONS ---
    fun toggleFollowStory(story: StoryEntity) {
        viewModelScope.launch {
            val updated = story.copy(
                isFollowed = !story.isFollowed,
                followers = if (story.isFollowed) story.followers - 1 else story.followers + 1
            )
            repository.updateStory(updated)
            if (updated.isFollowed) {
                showToast("Đã thêm '${story.title}' vào thư viện theo dõi!")
            } else {
                showToast("Đã bỏ theo dõi '${story.title}'")
            }
        }
    }

    fun toggleBookmarkStory(story: StoryEntity) {
        viewModelScope.launch {
            val updated = story.copy(isBookmarked = !story.isBookmarked)
            repository.updateStory(updated)
            if (updated.isBookmarked) {
                showToast("Đã đánh dấu sách '${story.title}'")
            } else {
                showToast("Đã xóa đánh dấu '${story.title}'")
            }
        }
    }

    // --- REACTOR / READING LOGIC ---
    fun selectChapterForReading(storyId: String, chapter: ChapterEntity) {
        _currentReadingChapter.value = chapter
        viewModelScope.launch {
            repository.saveReadingHistory(
                storyId = storyId,
                chapterId = chapter.id,
                title = chapter.title,
                number = chapter.chapterNumber
            )
        }
    }

    // --- WRITING MODULE ACTIONS ---
    fun createNewStory(
        title: String,
        description: String,
        genre: String,
        tags: String,
        status: String
    ): String {
        val newId = "story_custom_${UUID.randomUUID().toString().hashCode()}"
        val coverOptions = listOf("purple", "rose", "sage", "gold", "sepia")
        val selectedCover = coverOptions.random()

        val newStory = StoryEntity(
            id = newId,
            title = title.ifBlank { "Untitled Story" },
            description = description.ifBlank { "Mô tả ngắn đang cập nhật..." },
            author = "Tác Giả Bạn",
            genre = genre,
            tags = tags.ifBlank { "Tự truyện" },
            status = status,
            coverUrl = selectedCover,
            isPublished = false,
            isFollowed = false,
            isBookmarked = false,
            reads = 0,
            followers = 0,
            lastUpdated = System.currentTimeMillis()
        )

        viewModelScope.launch {
            repository.createStory(newStory)
            showToast("Đã tạo mới không gian sáng tác cho '${newStory.title}'")
        }
        return newId
    }

    fun initChapterEditor(title: String, content: String) {
        _activeEditorTitle.value = title
        _activeEditorContent.value = content
        _editorBackupStatus.value = "Sẵn sàng"
    }

    fun onEditorTitleChanged(title: String) {
        _activeEditorTitle.value = title
        triggerAutosave()
    }

    fun onEditorContentChanged(content: String) {
        _activeEditorContent.value = content
        triggerAutosave()
    }

    // Simulated Periodic Autosave
    private var lastAutosaveJob: kotlinx.coroutines.Job? = null
    private fun triggerAutosave() {
        lastAutosaveJob?.cancel()
        lastAutosaveJob = viewModelScope.launch {
            _editorBackupStatus.value = "Đang lưu nháp..."
            delay(1500) // Debounce and save simulation
            val formatter = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            val time = formatter.format(java.util.Date())
            _editorBackupStatus.value = "Đã lưu nháp $time"
        }
    }

    fun saveDraftChapterOffline(storyId: String, chapterId: String?, number: Int, callback: (String) -> Unit) {
        viewModelScope.launch {
            val actualChapterId = chapterId ?: "chapter_custom_${UUID.randomUUID().toString().hashCode()}"
            val chapter = ChapterEntity(
                id = actualChapterId,
                storyId = storyId,
                chapterNumber = number,
                title = _activeEditorTitle.value.ifBlank { "Chương không tiêu đề" },
                content = _activeEditorContent.value,
                isPublished = false,
                lastSaved = System.currentTimeMillis()
            )
            repository.createChapter(chapter)
            // Update story time stamp
            val story = repository.getStoryById(storyId)
            if (story != null) {
                repository.updateStory(story.copy(lastUpdated = System.currentTimeMillis()))
            }
            showToast("Đã lưu nháp thành công!")
            callback(actualChapterId)
        }
    }

    fun publishChapter(storyId: String, chapterId: String?, number: Int, callback: (String) -> Unit) {
        viewModelScope.launch {
            val actualChapterId = chapterId ?:"chapter_custom_${UUID.randomUUID().toString().hashCode()}"
            val chapter = ChapterEntity(
                id = actualChapterId,
                storyId = storyId,
                chapterNumber = number,
                title = _activeEditorTitle.value.ifBlank { "Chương không tiêu đề" },
                content = _activeEditorContent.value,
                isPublished = true,
                lastSaved = System.currentTimeMillis()
            )
            repository.createChapter(chapter)
            // Update story timestamp and publish status
            val story = repository.getStoryById(storyId)
            if (story != null) {
                repository.updateStory(
                    story.copy(
                        isPublished = true,
                        lastUpdated = System.currentTimeMillis()
                    )
                )
            }
            
            // Add automated simulation notification that a new chapter has been published!
            addLocalNotification(
                title = "Tác phẩm mới của bạn!",
                body = "Chương '${chapter.title}' của truyện '${story?.title ?: ""}' đã được đăng tải chính thức.",
                storyId = storyId
            )

            showToast("Chúc mừng! Chương truyện đã xuất bản thành công!")
            callback(actualChapterId)
        }
    }

    fun clearHistory(storyId: String) {
        viewModelScope.launch {
            repository.deleteHistory(storyId)
            showToast("Đã xóa lịch sử đọc")
        }
    }

    // Helper notifications list simulation
    private fun getInitialNotifications(): List<NotificationItem> {
        return listOf(
            NotificationItem(
                id = "n_1",
                title = "Chương mới: Mộng Hoa Xuân",
                body = "Tuệ Lâm vừa đăng tải 'Chương 2: Hương tơ mộc mạc'. Hãy khám phá ngay để không bỏ lỡ!",
                storyId = "story_1",
                timestamp = "10 phút trước",
                isUnread = true
            ),
            NotificationItem(
                id = "n_2",
                title = "Độc giả mới đánh giá",
                body = "Độc giả Hải Đăng vừa thả tim truyện 'Kẻ Tìm Giấc Mơ' của bạn và để lại bình luật đầy mộng mơ.",
                storyId = "story_2",
                timestamp = "2 giờ trước",
                isUnread = true
            ),
            NotificationItem(
                id = "n_3",
                title = "Đợi phản hồi từ bè bạn?",
                body = "Hãy tiếp tục viết chương mới cho 'Thư Viết Cho Mây' để duy trì chuỗi hoạt động hàng tuần.",
                storyId = "story_3",
                timestamp = "1 ngày trước",
                isUnread = false
            )
        )
    }

    private fun addLocalNotification(title: String, body: String, storyId: String) {
        val newNotification = NotificationItem(
            id = "n_${UUID.randomUUID().hashCode()}",
            title = title,
            body = body,
            storyId = storyId,
            timestamp = "Vừa xong",
            isUnread = true
        )
        _notifications.value = listOf(newNotification) + _notifications.value
    }

    fun markNotificationsAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isUnread = false) }
    }

    private fun showToast(msg: String) {
        viewModelScope.launch {
            _toastMessage.emit(msg)
        }
    }
}

data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val storyId: String,
    val timestamp: String,
    val isUnread: Boolean
)

// --- ViewModel Factory ---
class VietMoViewModelFactory(private val repository: VietMoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VietMoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VietMoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
