package com.example.data

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// --- 1. ENTITIES ---

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val author: String,
    val genre: String,
    val tags: String, // comma separated. E.g. "Học đường, Ngọt ngào"
    val status: String, // "đang viết", "hoàn thành"
    val coverUrl: String, // index of placeholder layout or colored gradient representation
    val isPublished: Boolean,
    val isFollowed: Boolean,
    val isBookmarked: Boolean,
    val reads: Int,
    val followers: Int,
    val lastUpdated: Long
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey val id: String,
    val storyId: String,
    val chapterNumber: Int,
    val title: String,
    val content: String,
    val isPublished: Boolean,
    val lastSaved: Long
)

@Entity(tableName = "reading_history")
data class ReadingHistoryEntity(
    @PrimaryKey val storyId: String,
    val lastReadChapterId: String,
    val lastReadChapterTitle: String,
    val lastReadChapterNumber: Int,
    val lastReadTime: Long
)

// --- 2. DAO DEFINITION ---

@Dao
interface VietMoDao {
    @Query("SELECT * FROM stories ORDER BY lastUpdated DESC")
    fun getAllStories(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE isFollowed = 1 ORDER BY lastUpdated DESC")
    fun getFollowedStories(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE isBookmarked = 1 ORDER BY lastUpdated DESC")
    fun getBookmarkedStories(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE id = :id LIMIT 1")
    suspend fun getStoryById(id: String): StoryEntity?

    @Query("SELECT * FROM stories WHERE id = :id LIMIT 1")
    fun getStoryByIdFlow(id: String): Flow<StoryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStories(stories: List<StoryEntity>)

    @Update
    suspend fun updateStory(story: StoryEntity)

    @Query("SELECT * FROM chapters WHERE storyId = :storyId ORDER BY chapterNumber ASC")
    fun getChaptersForStory(storyId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE storyId = :storyId AND isPublished = 1 ORDER BY chapterNumber ASC")
    fun getPublishedChaptersForStory(storyId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :id LIMIT 1")
    suspend fun getChapterById(id: String): ChapterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity)

    @Query("SELECT COUNT(*) FROM chapters WHERE storyId = :storyId")
    suspend fun getChapterCount(storyId: String): Int

    @Query("SELECT * FROM reading_history ORDER BY lastReadTime DESC")
    fun getReadingHistory(): Flow<List<ReadingHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingHistory(history: ReadingHistoryEntity)

    @Query("DELETE FROM reading_history WHERE storyId = :storyId")
    suspend fun deleteReadingHistory(storyId: String)
}

// --- 3. DATABASE SETUP ---

@Database(
    entities = [StoryEntity::class, ChapterEntity::class, ReadingHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class VietMoDatabase : RoomDatabase() {
    abstract val dao: VietMoDao

    companion object {
        @Volatile
        private var INSTANCE: VietMoDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): VietMoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VietMoDatabase::class.java,
                    "vietmo_database"
                )
                    .addCallback(DatabasePrepCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabasePrepCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDefaultData(database.dao)
                }
            }
        }
    }
}

// --- 4. PREPOPULATING WITH RICH MOCK DATA ---

suspend fun populateDefaultData(dao: VietMoDao) {
    val stories = listOf(
        StoryEntity(
            id = "story_1",
            title = "Mộng Hoa Xuân",
            description = "Một chiều mưa Hà Nội bỗng nở hoa, kéo theo mối lương duyên ngọt ngào đầy hoài niệm giữa lòng phố cổ. Chuyện kể về Vy - cô chủ tiệm may áo dài truyền thống và Tuấn - chàng thiết kế trẻ từ phương xa đến tìm nguồn cảm hứng Việt.",
            author = "Tuệ Lâm",
            genre = "Romance",
            tags = "Hà Nội, Phố cổ, Ngọt ngào, Áo dài",
            status = "hoàn thành",
            coverUrl = "purple",
            isPublished = true,
            isFollowed = true,
            isBookmarked = true,
            reads = 7420,
            followers = 380,
            lastUpdated = System.currentTimeMillis() - 3600000 * 2 // 2 hours ago
        ),
        StoryEntity(
            id = "story_2",
            title = "Kẻ Tìm Giấc Mơ",
            description = "Khi những giấc mơ của người Sài Gòn bỗng hóa thành kẹo ngọt có phép màu, có một cậu bé phải tiến hành cuộc phiêu lưu qua những tầng mây chín để cứu lấy nụ cười và trí tưởng tượng của thành phố đang dần cạn kiệt.",
            author = "Quốc Nam",
            genre = "Fantasy",
            tags = "Sài Gòn, Kỳ ảo, Phiêu lưu, Ấm áp",
            status = "đang viết",
            coverUrl = "rose",
            isPublished = true,
            isFollowed = false,
            isBookmarked = false,
            reads = 12504,
            followers = 890,
            lastUpdated = System.currentTimeMillis() - 3600000 * 12 // 12 hours ago
        ),
        StoryEntity(
            id = "story_3",
            title = "Thư Viết Cho Mây",
            description = "Những lá thư viết tay không bao giờ gửi, nằm im lìm dưới ngăn bàn học sinh thuở nào bỗng một ngày tung bay khắp sân trường khi mùa gió heo may về. Liệu những bí mật ngây ngô tuổi học trò có được hé lộ?",
            author = "Minh Vy",
            genre = "Slice of life",
            tags = "Học đường, Thanh xuân, Nhẹ nhàng",
            status = "đang viết",
            coverUrl = "sage",
            isPublished = true,
            isFollowed = true,
            isBookmarked = false,
            reads = 3218,
            followers = 150,
            lastUpdated = System.currentTimeMillis() - 3600000 * 24 // 1 day ago
        ),
        StoryEntity(
            id = "story_4",
            title = "Học Viện Thần Thoại",
            description = "Nơi những truyền thuyết ngàn năm như Lạc Long Quân, Âu Cơ, Sơn Tinh Thủy Tinh biến chuyển thành một thế giới hiện đại đầy huyền thoại bí ẩn. Nam - một học sinh bình thường tình cờ thức tỉnh huyết mạch Thần thú và bước chân vào học viện.",
            author = "Khải Đăng",
            genre = "Fantasy",
            tags = "Cổ trang, Thần thoại, Giả tưởng, Kịch tính",
            status = "đang viết",
            coverUrl = "gold",
            isPublished = true,
            isFollowed = false,
            isBookmarked = false,
            reads = 8910,
            followers = 620,
            lastUpdated = System.currentTimeMillis() - 3600000 * 48 // 2 days ago
        ),
        StoryEntity(
            id = "story_5",
            title = "Tiệm Cà Phê Sepia",
            description = "Một góc nhỏ thời gian giao thoa ẩn hiện cuối một con hẻm rêu phong, nơi thực khách có thể uống một tách trà ấm nóng để đổi lấy cơ hội tìm lại kỷ niệm hạnh phúc nhất đã vô tình đánh mất từ thời ấu thơ.",
            author = "Nguyệt Cầm",
            genre = "Slice of life",
            tags = "Hồi tưởng, Trà, Chữa lành, Chiêm nghiệm",
            status = "hoàn thành",
            coverUrl = "sepia",
            isPublished = true,
            isFollowed = true,
            isBookmarked = true,
            reads = 4510,
            followers = 310,
            lastUpdated = System.currentTimeMillis() - 3600000 * 72 // 3 days ago
        )
    )

    val chapters = listOf(
        // Story 1 chapters
        ChapterEntity(
            id = "chapter_1_1",
            storyId = "story_1",
            chapterNumber = 1,
            title = "Chương 1: Mưa Hà Nội nảy mầm",
            content = "Cơn mưa rào mùa hạ bất chợt ập xuống kéo theo mùi đất xông lên ngào ngạt phủ kín mặt đường rêu phong của phố cổ Hà Nội. Vy tất tả kéo chiếc rèm vải linen màu mộc che chắn cho hàng áo dài trưng bày trước hiên tiệm may nhỏ.\n\nTừng giọt nước đọng trên mái ngói cũ nát rơi lõm bõm xuống chiếc xô nhôm đặt cạnh góc tường ấm cúng. Tiếng lách tách ấy đối với Vy là điệu nhạc quen thuộc nhất suốt mười năm cô sống tại đây. Thế nhưng hôm nay, nhịp điệu quen thuộc ấy bỗng gãy một nhịp khi một chàng trai trẻ gầy gầy, ôm khư khư tập phác thảo màu nước đã ướt sũng một góc chạy ào vào trú mưa dưới mái hiên nhà cô.\n\n\"Xin lỗi, tôi có thể đứng trú nhờ một lát được không?\" - Giọng nói nhẹ nhàng mang chuẩn âm miền Nam khiến Vy thoáng ngơ ngác.\n\nVy khẽ mỉm cười gật đầu, đưa cho anh chiếc khăn lau sợi bông mềm. Đó chính là Tuấn, người sau này vẽ nên những đóa hoa xuân diệu kỳ trên từng tấm tơ tơ lụa thướt tha nhất của đời cô.",
            isPublished = true,
            lastSaved = System.currentTimeMillis()
        ),
        ChapterEntity(
            id = "chapter_1_2",
            storyId = "story_1",
            chapterNumber = 2,
            title = "Chương 2: Hương tơ mộc mạc",
            content = "Khi mây bắt đầu tản ra, ánh nắng vàng nhạt xiên qua những vòm cây cổ thụ, chiếu hắt lên sàn gỗ sậm màu của cửa tiệm. Tuấn nhìn ngắm những chiếc áo dài phơi hờ hững trên giá với ánh mắt mê đắm hoàn toàn.\n\n\"Màu tơ lụa tự nhiên ở đây mộc mạc thật đấy!\" - Tuấn đưa tay khẽ sờ mặt lụa đũi mỡ gà thô ráp nhưng rực rỡ dưới nắng chiều. Vy mỉm cười giải thích: \"Đây là lụa được dệt từ vùng Hà Đông truyền thống, nhuộm hoàn toàn bằng vỏ cây và quả nưa phơi khô nên luôn thoảng mùi đất ruộng rất đặc trưng.\"\n\nTuấn say mê phác họa lại dáng điệu thanh tú của Vy khi cô cúi đầu tỉ mẩn luồn từng sợi chỉ nhỏ. Có cái gì đó thật mọc mạc, mộng mơ và hoài xưa đang tìm đến bên cuộc sống dồn dập của anh giữa phố cổ trầm mặc này.",
            isPublished = true,
            lastSaved = System.currentTimeMillis()
        ),
        // Story 2 chapters
        ChapterEntity(
            id = "chapter_2_1",
            storyId = "story_2",
            chapterNumber = 1,
            title = "Chương 1: Thành phố không mơ",
            content = "Sài Gòn những năm 2050 không còn bóng đêm thật sự. Những bảng quảng cáo Hologram lập loè phản chiếu qua lớp kính mắt thông minh của dòng người hối hả ngược xuôi. Người ta mải miết gõ ngón tay trên màn hình laser ảo, mắt mờ loạng choạng bước đi không thèm nhìn ngắm vầng trăng khuyết phía trên cao.\n\nTùng, mười hai tuổi, là một trong số ít những đứa trẻ còn thích nằm bò ra lan can ban công ngắm sao trời. Cậu bé nhận thấy dạo gần đây, bầu không khí của thành phố bỗng trở nên thật ngột ngạt và nghèo nàn cảm xúc. Người lớn không cười nữa, trẻ em cũng chẳng thèm vẽ tranh.\n\nĐêm hôm ấy, Tùng tỉnh giấc vì tiếng gõ lộc cộc ngoài ban công. Một ông lão lùn tịt tóc bạc phơ như mây trời đang ngồi đung đưa đôi chân ngắn củn đón gió. Trên tay ông là chiếc vợt lụa óng ánh, bắt lấy những hạt sáng tím bay lập lờ từ những ô cửa sổ sáng đèn.\n\n\"Đó là giấc mơ đấy cháu nhỏ\" - Ông lão cười khà khà - \"Nhưng dạo này người ta ít nằm mơ quá, ta sắp hết kẹo ngọt phép thuật để ban phát niềm vui rồi...\"",
            isPublished = true,
            lastSaved = System.currentTimeMillis()
        ),
        // Story 3 chapters
        ChapterEntity(
            id = "chapter_3_1",
            storyId = "story_3",
            chapterNumber = 1,
            title = "Chương 1: Chiếc hộp gỗ sồi dưới ngăn bàn",
            content = "Lớp học 12A3 đã vắng tanh sau hồi trống tan trường giòn giã cuối tuần. Chỉ còn tiếng ve kêu râm ran ngoài rặng phượng vĩ rậm rạp nắng vàng. Vy quay trở lại lớp tìm chiếc bút mực đánh rơi thì bỗng phát hiện dưới khe hở của ngăn bàn giáo viên cũ kỹ bị nứt góc có một phong thư nhỏ ám màu thời gian.\n\nBên ngoài phong thư chỉ ghi vỏn vẹn hai chữ viết nghiêng rụt rè: \"Cho Mây\". Vy khẽ lật mặt sau, con dấu sáp màu hồng phấn mang hình đóa hoa cúc dại vẫn còn nguyên vẹn.\n\nMây là tên thân mật của cô mà hồi học lớp 10 chỉ có một người duy nhất hay gọi thầm... Vy hồi hộp dùng ngón tay tháo nắp sáp, hương thơm thảo mộc dịu nhẹ phảng phất bay ra đưa cô ngược dòng thời gian về ba năm về trước, những ngày thu trong vắt đầy ngốc nghếch gieo mầm thương mến.",
            isPublished = true,
            lastSaved = System.currentTimeMillis()
        ),
        // Story 4 chapters
        ChapterEntity(
            id = "chapter_4_1",
            storyId = "story_4",
            chapterNumber = 1,
            title = "Chương 1: Huyết mạch ngàn năm",
            content = "Tại đền Thượng Ba Vì đầy sương mù quanh năm mây phủ, Nam trượt chân ngã vào một hố sâu chứa đầy mảnh gốm cổ hoa văn Đông Sơn óng ánh kì lạ. Khi tay Nam chạm vào mặt trống đồng hoen rỉ nằm sâu dưới lòng đất, một làn sóng thần quang màu lam cuộn trào xâm nhập mạch máu khiến cơ thể anh nóng rực như thiêu đốt.\n\nNam nghe thấy tiếng gầm bí ẩn dội về từ thuở khai hoang mở cõi và khi mở mắt ra, xung quanh anh là một rặng rừng trúc cổ thụ khổng lồ lấp lánh ánh kim sa. Một cô gái cưỡi trên mình con Bạch Hổ vĩ đại nhìn anh chăm chú đầy dò xét: \n\n\"Chào mừng đến với Học viện Thần thoại Đại Việt, kẻ kế thừa huyết mạch Thần Long cuối cùng!\"",
            isPublished = true,
            lastSaved = System.currentTimeMillis()
        ),
        // Story 5 chapters
        ChapterEntity(
            id = "chapter_5_1",
            storyId = "story_5",
            chapterNumber = 1,
            title = "Chương 1: Hương Sepia thoảng bay",
            content = "Thời tiết hôm nay mốc thếch và uể oải. Trí bước đi vô định trong tâm thế trĩu nặng của sự thất bại sự nghiệp tuột dốc rã rời. Không biết từ lúc nào cậu rẽ vào một con hẻm hẹp chỉ vừa hai người đi lá rụng đầy.\n\nCuối hẻm là cánh cửa gỗ thông cũ kỹ tỏa mùi sáp ong ngào ngạt với tấm biển gỗ m khắc thô sơ: \"Separator & Vintage Sepia - Tìm lại ngày hôm qua\". Đẩy cửa bước vào, tiếng chuông đồng vang lên trong trẻo lạ lùng đưa Trí lọt vào không gian lộng gió thoảng hương quế thơm nhè nhẹ và hàng trăm chiếc lọ thuỷ tinh lấp lánh cát rạng rỡ đầy sắc màu kỳ lạ.",
            isPublished = true,
            lastSaved = System.currentTimeMillis()
        )
    )

    dao.insertStories(stories)
    for (ch in chapters) {
        dao.insertChapter(ch)
    }

    // Insert 1 reading history
    dao.insertReadingHistory(
        ReadingHistoryEntity(
            storyId = "story_1",
            lastReadChapterId = "chapter_1_1",
            lastReadChapterTitle = "Chương 1: Mưa Hà Nội nảy mầm",
            lastReadChapterNumber = 1,
            lastReadTime = System.currentTimeMillis() - 15 * 60 * 1000 // 15 mins ago
        )
    )
}

// --- 5. REPOSITORY ABSTRACT PATTERN ---

class VietMoRepository(private val dao: VietMoDao) {
    val allStories: Flow<List<StoryEntity>> = dao.getAllStories()
    val followedStories: Flow<List<StoryEntity>> = dao.getFollowedStories()
    val bookmarkedStories: Flow<List<StoryEntity>> = dao.getBookmarkedStories()
    val readingHistory: Flow<List<ReadingHistoryEntity>> = dao.getReadingHistory()

    fun getStoryByIdFlow(id: String): Flow<StoryEntity?> = dao.getStoryByIdFlow(id)
    suspend fun getStoryById(id: String): StoryEntity? = dao.getStoryById(id)

    fun getChapters(storyId: String): Flow<List<ChapterEntity>> = dao.getChaptersForStory(storyId)
    fun getPublishedChapters(storyId: String): Flow<List<ChapterEntity>> = dao.getPublishedChaptersForStory(storyId)
    suspend fun getChapter(id: String): ChapterEntity? = dao.getChapterById(id)

    suspend fun createStory(story: StoryEntity) = dao.insertStory(story)
    suspend fun updateStory(story: StoryEntity) = dao.updateStory(story)
    
    suspend fun createChapter(chapter: ChapterEntity) = dao.insertChapter(chapter)
    suspend fun getChapterCount(storyId: String): Int = dao.getChapterCount(storyId)

    suspend fun saveReadingHistory(storyId: String, chapterId: String, title: String, number: Int) {
        dao.insertReadingHistory(
            ReadingHistoryEntity(
                storyId = storyId,
                lastReadChapterId = chapterId,
                lastReadChapterTitle = title,
                lastReadChapterNumber = number,
                lastReadTime = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteHistory(storyId: String) = dao.deleteReadingHistory(storyId)
}
