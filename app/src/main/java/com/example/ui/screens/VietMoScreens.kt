@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.ui.screens

import android.widget.Space
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.data.ChapterEntity
import com.example.data.ReadingHistoryEntity
import com.example.data.StoryEntity
import com.example.ui.theme.*
import com.example.viewmodel.NotificationItem
import com.example.viewmodel.VietMoViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

@Composable
fun <T> Flow<T>.collectAsStateWithLifecycle(initialValue: T): androidx.compose.runtime.State<T> {
    return this.collectAsState(initial = initialValue)
}

@Composable
fun <T> StateFlow<T>.collectAsStateWithLifecycle(): androidx.compose.runtime.State<T> {
    return this.collectAsState()
}


// --- REUSABLE COMPONENT KIT ---

@Composable
fun StoryCoverGradient(
    coverType: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
    titleText: String? = null
) {
    val gradientBrush = when (coverType) {
        "purple" -> Brush.verticalGradient(listOf(PrimaryPurple, AccentPink))
        "rose" -> Brush.verticalGradient(listOf(AccentPink, GoldWarm))
        "sage" -> Brush.verticalGradient(listOf(AccentSage, BorderWarm))
        "gold" -> Brush.verticalGradient(listOf(GoldWarm, PrimaryPurple))
        "sepia" -> Brush.verticalGradient(listOf(BorderWarm, TextPrimaryWarm))
        else -> Brush.verticalGradient(listOf(PrimaryPurple, SurfaceWarm))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(gradientBrush)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        // Draw decorative subtle lines reminiscent of books
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 1.dp.toPx()
            drawLine(
                color = Color.White.copy(alpha = 0.2f),
                start = androidx.compose.ui.geometry.Offset(x = size.width * 0.08f, y = 0f),
                end = androidx.compose.ui.geometry.Offset(x = size.width * 0.08f, y = size.height),
                strokeWidth = strokeW * 3
            )
            drawLine(
                color = Color.White.copy(alpha = 0.1f),
                start = androidx.compose.ui.geometry.Offset(x = size.width * 0.12f, y = 0f),
                end = androidx.compose.ui.geometry.Offset(x = size.width * 0.12f, y = size.height),
                strokeWidth = strokeW
            )
        }

        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.3f),
            modifier = Modifier
                .size(40.dp)
                .align(Alignment.BottomEnd)
                .padding(4.dp)
        )

        if (titleText != null) {
            Text(
                text = titleText,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 14.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
fun GenreChip(
    genre: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = if (isSelected) PrimaryPurple else SurfaceWarm,
        border = BorderStroke(1.dp, if (isSelected) PrimaryPurple else BorderWarm),
        tonalElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Text(
            text = genre,
            color = if (isSelected) Color.White else TextPrimaryWarm,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun StoryCardHorizontal(
    story: StoryEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
        border = BorderStroke(1.dp, BorderWarm),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            StoryCoverGradient(
                coverType = story.coverUrl,
                titleText = story.title,
                modifier = Modifier
                    .width(80.dp)
                    .fillMaxHeight()
            )

            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = story.genre,
                            color = AccentPink,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(BgWarm, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = TextSecondaryWarm,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${story.reads}",
                                fontSize = 10.sp,
                                color = TextSecondaryWarm
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = story.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimaryWarm,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "bởi t/g ${story.author}",
                        fontSize = 11.sp,
                        color = TextSecondaryWarm,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = story.status.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (story.status == "hoàn thành") AccentSage else PrimaryPurple
                    )

                    Row {
                        if (story.isFollowed) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Theo dõi",
                                tint = AccentPink,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        if (story.isBookmarked) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "Đã bookmark",
                                tint = GoldWarm,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoryCardVertical(
    story: StoryEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(130.dp)
            .clickable { onClick() }
    ) {
        StoryCoverGradient(
            coverType = story.coverUrl,
            titleText = story.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .shadow(2.dp, RoundedCornerShape(8.dp))
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = story.title,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            fontSize = 14.sp,
            color = TextPrimaryWarm,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = story.author,
            fontSize = 12.sp,
            color = TextSecondaryWarm,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(SurfaceWarm, CircleShape)
                .border(1.dp, BorderWarm, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondaryWarm,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimaryWarm,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = subtitle,
            fontSize = 13.sp,
            color = TextSecondaryWarm,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        if (actionText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onActionClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text(text = actionText, color = Color.White)
            }
        }
    }
}

// --- SCREEN 1: SPLASH ---

@Composable
fun SplashScreen(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgWarm),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.animateContentSize()
        ) {
            // Elegant brand mark with custom design
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(PrimaryPurple, RoundedCornerShape(24.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoStories,
                    contentDescription = null,
                    tint = BgWarm,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Viết Mơ",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = TextPrimaryWarm,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Đọc, viết và nuôi câu chuyện Việt",
                fontSize = 13.sp,
                color = TextSecondaryWarm,
                fontStyle = FontStyle.Italic
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = PrimaryPurple,
                strokeWidth = 3.dp,
                modifier = Modifier.size(24.dp)
            )
        }

        Text(
            text = "v1.0.0 • Bản Thử Nghiệm",
            color = TextSecondaryWarm.copy(alpha = 0.6f),
            fontSize = 11.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        )
    }

    LaunchedEffect(Unit) {
        delay(1500) // Beautiful splash hold time
        navController.navigate("onboarding") {
            popUpTo("splash") { inclusive = true }
        }
    }
}

// --- SCREEN 2: WELCOME / ONBOARDING ---

@Composable
fun WelcomeOnboardingScreen(navController: NavController) {
    var activePage by remember { mutableStateOf(0) }
    val onboardSlides = listOf(
        Triple(
            Icons.Default.Explore,
            "Khám Phá Truyện Việt",
            "Mở cửa tâm hồn tìm đến những trang văn thuần Việt ấm áp, đậm bản sắc quê hương từ những tác giả trẻ ưu tú."
        ),
        Triple(
            Icons.Default.DriveFileRenameOutline,
            "Sáng Tác & Lưu Nháp Mọi Nơi",
            "Công cụ soạn thảo thông minh lưu nháp đồng bộ cục bộ để bạn không bỏ lỡ một tia cảm hứng mộng mơ nào."
        ),
        Triple(
            Icons.Default.FavoriteBorder,
            "Kết Nối Nhà Văn",
            "Theo dõi tác phẩm yêu thích, cập nhật chương mới tức thì qua hệ thống thông báo đẩy trực quan."
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgWarm)
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        // Page slides
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 120.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = activePage,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "SlideTransition"
            ) { page ->
                val slide = onboardSlides[page]
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .background(SurfaceWarm, RoundedCornerShape(32.dp))
                            .border(1.dp, BorderWarm, RoundedCornerShape(32.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = slide.first,
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(72.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    Text(
                        text = slide.second,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimaryWarm,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = slide.third,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondaryWarm,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Carousel Indicators
            Row {
                onboardSlides.forEachIndexed { idx, _ ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (idx == activePage) 24.dp else 8.dp, 8.dp)
                            .clip(CircleShape)
                            .background(if (idx == activePage) PrimaryPurple else BorderWarm)
                    )
                }
            }
        }

        // Action controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Button(
                onClick = {
                    if (activePage < onboardSlides.size - 1) {
                        activePage++
                    } else {
                        navController.navigate("login")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (activePage == onboardSlides.size - 1) "Bắt đầu ngay" else "Tiếp tục",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = { navController.navigate("login") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Đăng nhập",
                    color = TextPrimaryWarm,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// --- SCREEN 3: LOGIN / SIGN UP ---

@Composable
fun LoginSignupScreen(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgWarm)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Chào mừng bạn",
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimaryWarm
            )

            Text(
                text = "Đăng nhập để lưu hành trình viết và đọc mơ",
                color = TextSecondaryWarm,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
            )

            // Input Column
            TextField(
                value = email,
                onValueChange = { email = it; isError = false },
                label = { Text("Địa chỉ Email") },
                placeholder = { Text("ten@viếtmơ.vn") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = isError,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWarm,
                    unfocusedContainerColor = SurfaceWarm,
                    focusedIndicatorColor = PrimaryPurple,
                    unfocusedIndicatorColor = BorderWarm,
                    errorContainerColor = SurfaceWarm
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = password,
                onValueChange = { password = it; isError = false },
                label = { Text("Mật khẩu") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = isError,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWarm,
                    unfocusedContainerColor = SurfaceWarm,
                    focusedIndicatorColor = PrimaryPurple,
                    unfocusedIndicatorColor = BorderWarm,
                    errorContainerColor = SurfaceWarm
                )
            )

            if (isError) {
                Text(
                    text = "Email hoặc mật khẩu không hợp lệ",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Primary login CTA
            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        isError = true
                    } else {
                        navController.navigate("genre_choice")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Đăng nhập", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Hoặc đăng nhập thông qua",
                fontSize = 12.sp,
                color = TextSecondaryWarm
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Social logins
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { navController.navigate("genre_choice") },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimaryWarm),
                    border = BorderStroke(1.dp, BorderWarm),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AlternateEmail,
                        contentDescription = null,
                        tint = PrimaryPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Google", fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = { navController.navigate("genre_choice") },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimaryWarm),
                    border = BorderStroke(1.dp, BorderWarm),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = TextPrimaryWarm,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Apple ID", fontSize = 13.sp)
                }
            }
        }

        // Guest route
        TextButton(
            onClick = { navController.navigate("genre_choice") },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        ) {
            Text(
                text = "Tiếp tục với tư cách Khách",
                color = PrimaryPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

// --- SCREEN 4: CHỌN SỞ THÍCH THỂ LOẠI (GENRE PREFERENCES) ---

@Composable
fun GenrePreferenceScreen(navController: NavController, viewModel: VietMoViewModel) {
    val selectedGenres by viewModel.selectedGenresForOnboarding.collectAsStateWithLifecycle()
    val genresList = listOf(
        "Romance", "Fantasy", "Đô thị", "Học đường", "Cổ trang",
        "Hài", "Kinh dị", "Đam mỹ", "Bách hợp", "Slice of life"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgWarm)
            .padding(24.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Bạn thích đọc gì?",
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimaryWarm
            )

            Text(
                text = "Chọn ít nhất 3 thể loại để Viết Mơ gợi ý những câu chuyện hợp gu với riêng bạn.",
                color = TextSecondaryWarm,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
            )

            // Flow grid representation using basic Compose Layout Wrap Row
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // To keep styling clean, organize chips in double/triple rows
                val rowSize = 2
                genresList.chunked(rowSize).forEach { rowGenres ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (genre in rowGenres) {
                            val isSelected = selectedGenres.contains(genre)
                            GenreChip(
                                genre = genre,
                                isSelected = isSelected,
                                onClick = { viewModel.toggleGenrePreference(genre) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Multi-select status banner indicator
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                    border = BorderStroke(1.dp, BorderWarm),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = if (selectedGenres.size >= 3) AccentSage else GoldWarm
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (selectedGenres.size >= 3)
                                "Tuyệt vời! Bạn chọn ${selectedGenres.size} thể loại."
                            else
                                "Cần chọn thêm ít nhất ${3 - selectedGenres.size} thể loại nữa.",
                            fontSize = 13.sp,
                            color = TextPrimaryWarm
                        )
                    }
                }
            }

            // Bottom CTA
            Button(
                onClick = {
                    viewModel.completeOnboarding()
                    navController.navigate("main") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                },
                enabled = selectedGenres.size >= 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryPurple,
                    disabledContainerColor = BorderWarm
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Tiếp tục",
                    color = if (selectedGenres.size >= 3) Color.White else TextSecondaryWarm,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// --- MAIN NAV CONTAINER (5 BOTTOM TABS SHELL) ---

@Composable
fun MainShellScreen(viewModel: VietMoViewModel, rootNavController: NavController) {
    var activeTab by remember { mutableStateOf("home") }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceWarm,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val tabs = listOf(
                    Triple("home", "Trang chủ", Icons.Default.Home),
                    Triple("discover", "Khám phá", Icons.Default.Search),
                    Triple("write", "Viết lách", Icons.Default.DriveFileRenameOutline),
                    Triple("library", "Thủ thư", Icons.Default.AutoStories),
                    Triple("profile", "Cá nhân", Icons.Default.Person)
                )

                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = activeTab == tab.first,
                        onClick = { activeTab = tab.first },
                        icon = { Icon(imageVector = tab.third, contentDescription = tab.second) },
                        label = { Text(text = tab.second, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryPurple,
                            selectedTextColor = PrimaryPurple,
                            unselectedIconColor = TextSecondaryWarm,
                            unselectedTextColor = TextSecondaryWarm,
                            indicatorColor = AccentPink.copy(alpha = 0.3f)
                        )
                    )
                }
            }
        },
        containerColor = BgWarm
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (activeTab) {
                "home" -> HomeFeedTab(rootNavController, viewModel) { activeTab = it }
                "discover" -> DiscoverTab(rootNavController, viewModel)
                "write" -> WriterHubTab(rootNavController, viewModel)
                "library" -> LibraryTab(rootNavController, viewModel)
                "profile" -> ProfileTab(rootNavController, viewModel)
            }
        }
    }
}

// --- SUBTAB 1: HOME FEED ---

@Composable
fun HomeFeedTab(
    navController: NavController,
    viewModel: VietMoViewModel,
    onSwitchTab: (String) -> Unit = {}
) {
    val stories by viewModel.allStories.collectAsStateWithLifecycle()
    val readingHistory by viewModel.readingHistory.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingFeed.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // "V" brand logo icon + "Viết Mơ"
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryPurple),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "V",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Viết Mơ",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = TextPrimaryWarm,
                    letterSpacing = (-0.5).sp
                )
            }

            // Top Buttons: Discover and Notifications
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Discover Button (matches bg-[#E7DDD0] w-10 h-10 rounded-full)
                IconButton(
                    onClick = { onSwitchTab("discover") },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BorderWarm)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Tìm kiếm",
                        tint = TextPrimaryWarm,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Notification Button (matches bg-[#E7DDD0] relative badge)
                IconButton(
                    onClick = { navController.navigate("notifications") },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BorderWarm)
                ) {
                    val notes by viewModel.notifications.collectAsStateWithLifecycle()
                    val unreadCount = notes.count { it.isUnread }
                    
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = TextPrimaryWarm,
                            modifier = Modifier.size(20.dp)
                        )
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .align(Alignment.TopEnd)
                                    .background(AccentPink, CircleShape)
                                    .border(1.5.dp, BorderWarm, CircleShape)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Greeting
        Column {
            Text(
                text = "CHÀO BUỔI SÁNG",
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                color = TextSecondaryWarm,
                modifier = Modifier.padding(bottom = 2.dp)
            )
            Text(
                text = "Bạn muốn đọc gì hôm nay?",
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp,
                color = TextPrimaryWarm
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryPurple)
            }
        } else {
            // Continue Reading
            if (readingHistory.isNotEmpty()) {
                val latestHistory = readingHistory.first()
                val story = stories.find { it.id == latestHistory.storyId }
                if (story != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "Đọc tiếp",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = TextPrimaryWarm
                        )
                        Text(
                            text = "Tất cả",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = PrimaryPurple,
                            modifier = Modifier.clickable { onSwitchTab("library") }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        onClick = {
                            viewModel.selectChapterForReading(
                                story.id,
                                ChapterEntity(
                                    id = latestHistory.lastReadChapterId,
                                    storyId = story.id,
                                    chapterNumber = latestHistory.lastReadChapterNumber,
                                    title = latestHistory.lastReadChapterTitle,
                                    content = "",
                                    isPublished = true,
                                    lastSaved = 0L
                                )
                            )
                            navController.navigate("chapter_reader/${story.id}/${latestHistory.lastReadChapterId}")
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                        border = BorderStroke(1.dp, BorderWarm),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StoryCoverGradient(
                                coverType = story.coverUrl,
                                titleText = story.title,
                                modifier = Modifier
                                    .size(64.dp, 96.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(96.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = story.title,
                                        fontFamily = FontFamily.Serif,
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = TextPrimaryWarm,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Chương ${latestHistory.lastReadChapterNumber} • 5 phút trước",
                                        fontSize = 13.sp,
                                        color = TextSecondaryWarm,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "65%",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextSecondaryWarm
                                        )
                                        Text(
                                            text = "8 chương còn lại",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextSecondaryWarm
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { 0.65f },
                                        color = PrimaryPurple,
                                        trackColor = BorderWarm,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Trending / Categories section (matches Design HTML header & categories)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Thịnh hành",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = TextPrimaryWarm
                )
                // Filter pill badges from design HTML
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .background(AccentSage, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "CỔ TRANG",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(BorderWarm, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "HUYỀN HUYỄN",
                            color = TextSecondaryWarm,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Beautiful Grid style or list layout for trending stories
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // We show Top 2 trending side-by-side like the card layout in Design HTML
                val trendingList = stories.take(2)
                trendingList.forEachIndexed { index, story ->
                    val gradientBg = if (index == 0) AccentSage else AccentPink
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { navController.navigate("story_detail/${story.id}") }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.75f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(gradientBg)
                                .border(1.dp, BorderWarm, RoundedCornerShape(20.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Text(
                                text = "TOP #${index + 1}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = story.title,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = TextPrimaryWarm,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${story.author} • ${story.reads} lượt đọc",
                                fontSize = 11.sp,
                                color = TextSecondaryWarm,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Write CTA Banner (matches bg-[#8B5D8E] rounded-3xl p-5 relative design)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(PrimaryPurple)
                    .clickable { navController.navigate("create_story") }
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BẠN CÓ Ý TƯỞNG?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = "Bắt đầu viết chương đầu tiên",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Sáng tác",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // New Updates section
            Text(
                text = "Mới Cập Nhật",
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = TextPrimaryWarm,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            for (story in stories) {
                StoryCardHorizontal(
                    story = story,
                    onClick = { navController.navigate("story_detail/${story.id}") },
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
        }
    }
}

// --- SUBTAB 2: DISCOVER / SEARCH ---

@Composable
fun DiscoverTab(navController: NavController, viewModel: VietMoViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val stories by viewModel.allStories.collectAsStateWithLifecycle()
    val selectedGenreFilter by viewModel.selectedGenreFilter.collectAsStateWithLifecycle()
    val selectedSortTab by viewModel.selectedSortTab.collectAsStateWithLifecycle()

    val genres = listOf("Romance", "Fantasy", "Đô thị", "Học đường", "Cổ trang", "Slice of life")

    // Filter logic
    val filteredStories = stories.filter { story ->
        val matchSearch = story.title.contains(searchQuery, ignoreCase = true) ||
                story.author.contains(searchQuery, ignoreCase = true) ||
                story.description.contains(searchQuery, ignoreCase = true)

        val matchGenre = selectedGenreFilter == null || story.genre == selectedGenreFilter

        matchSearch && matchGenre
    }.let { unsorted ->
        when (selectedSortTab) {
            "Mới" -> unsorted.sortedByDescending { it.lastUpdated }
            "Hoàn thành" -> unsorted.filter { it.status == "hoàn thành" }
            else -> unsorted.sortedByDescending { it.reads } // Default Hot
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Sticky Search bar
        TextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Tìm tên truyện, tác giả, nội dung...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "S") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = null)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SurfaceWarm,
                unfocusedContainerColor = SurfaceWarm,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Genre Filters
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            item {
                GenreChip(
                    genre = "Tất cả",
                    isSelected = selectedGenreFilter == null,
                    onClick = { viewModel.selectGenreFilter(null) }
                )
            }
            items(genres) { gen ->
                GenreChip(
                    genre = gen,
                    isSelected = selectedGenreFilter == gen,
                    onClick = { viewModel.selectGenreFilter(gen) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Ranking Tabs: Hot, Mới, Hoàn thành
        TabRow(
            selectedTabIndex = when (selectedSortTab) {
                "Mới" -> 1
                "Hoàn thành" -> 2
                else -> 0
            },
            containerColor = Color.Transparent,
            contentColor = PrimaryPurple
        ) {
            listOf("Hot", "Mới", "Hoàn thành").forEach { tabName ->
                Tab(
                    selected = selectedSortTab == tabName,
                    onClick = { viewModel.selectSortTab(tabName) },
                    text = { Text(tabName, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Results listing
        if (filteredStories.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.SearchOff,
                title = "Không tìm thấy kết quả",
                subtitle = "Thử thay đổi từ khóa hoặc tìm bộ lọc thể loại khác nhé."
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredStories) { story ->
                    StoryCardHorizontal(
                        story = story,
                        onClick = { navController.navigate("story_detail/${story.id}") }
                    )
                }
            }
        }
    }
}

// --- SUBTAB 3: WRITER HUB ---

@Composable
fun WriterHubTab(navController: NavController, viewModel: VietMoViewModel) {
    val stories by viewModel.allStories.collectAsStateWithLifecycle()
    // Filter stories authored by "Tác Giả Bạn"
    val myStories = stories.filter { it.author == "Tác Giả Bạn" }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Hộp Sáng Tác",
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimaryWarm
            )
            Text(
                text = "Nơi dệt ước mơ viết lách của riêng bạn",
                color = TextSecondaryWarm,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Statistics dashboard
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val stats = listOf(
                    Triple("${myStories.size}", "Tác phẩm", Icons.Default.Book),
                    Triple("${myStories.sumOf { it.reads }}", "Lượt đọc", Icons.Default.MenuBook),
                    Triple("${myStories.sumOf { it.followers }}", "Theo dõi", Icons.Default.Favorite)
                )

                for (stat in stats) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(90.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                        border = BorderStroke(1.dp, BorderWarm)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = stat.third,
                                contentDescription = null,
                                tint = PrimaryPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stat.first,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryWarm
                            )
                            Text(
                                text = stat.second,
                                fontSize = 11.sp,
                                color = TextSecondaryWarm
                            )
                        }
                    }
                }
            }

            Text(
                text = "Bản Thảo Đang Viết",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (myStories.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.HistoryEdu,
                    title = "Bạn chưa viết truyện nào kìa",
                    subtitle = "Bấm chiếc bút lông thần kì bên dưới để tạo ngay tuyệt tác đầu tay nhé!",
                    actionText = "Bắt đầu sáng tác",
                    onActionClick = { navController.navigate("create_story") }
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(myStories) { story ->
                        // Custom Writer story tile representation
                        Card(
                            onClick = { navController.navigate("story_workspace/${story.id}") },
                            colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                            border = BorderStroke(1.dp, BorderWarm),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                StoryCoverGradient(
                                    coverType = story.coverUrl,
                                    titleText = story.title,
                                    modifier = Modifier.size(50.dp, 66.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1.0f)) {
                                    Text(
                                        text = story.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TextPrimaryWarm
                                    )
                                    Text(
                                        text = "${story.genre} • ${if (story.isPublished) "Đã phát hành" else "Bản nháp"}",
                                        fontSize = 12.sp,
                                        color = TextSecondaryWarm
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Workspace options",
                                    tint = TextSecondaryWarm
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { navController.navigate("create_story") },
            containerColor = PrimaryPurple,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Tạo truyện mới")
        }
    }
}

// --- SUBTAB 4: LIBRARY ---

@Composable
fun LibraryTab(navController: NavController, viewModel: VietMoViewModel) {
    var selectedSubTab by remember { mutableStateOf("following") } // "following", "bookmarks", "history"
    val followedStories by viewModel.followedStories.collectAsStateWithLifecycle()
    val bookmarkedStories by viewModel.bookmarkedStories.collectAsStateWithLifecycle()
    val readingHistory by viewModel.readingHistory.collectAsStateWithLifecycle()
    val allStories by viewModel.allStories.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Khu Thư Viện",
            style = MaterialTheme.typography.displayMedium,
            color = TextPrimaryWarm
        )
        Text(
            text = "Lưu giữ thế giới câu chữ mơ mộng của bạn",
            color = TextSecondaryWarm,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Custom segment filter tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                Pair("following", "Đang Theo Dõi"),
                Pair("bookmarks", "Đánh Dấu"),
                Pair("history", "Lịch Sử Đọc")
            )

            for (tab in tabs) {
                val isSel = selectedSubTab == tab.first
                Button(
                    onClick = { selectedSubTab = tab.first },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSel) PrimaryPurple else SurfaceWarm,
                        contentColor = if (isSel) Color.White else TextPrimaryWarm
                    ),
                    border = BorderStroke(1.dp, if (isSel) PrimaryPurple else BorderWarm),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = tab.second,
                        fontSize = 11.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }

        // List body depending on tab
        when (selectedSubTab) {
            "following" -> {
                if (followedStories.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Default.FavoriteBorder,
                        title = "Bạn chưa theo dõi truyện nào",
                        subtitle = "Nhấn nút 'Theo dõi' ở trang thông tin chi tiết truyện để cập nhật nhanh nhất nhé.",
                        actionText = "Đi khám phá ngay",
                        onActionClick = { /* Can simulate switching tab in real UI, here we just show */ }
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(followedStories) { story ->
                            StoryCardHorizontal(
                                story = story,
                                onClick = { navController.navigate("story_detail/${story.id}") }
                            )
                        }
                    }
                }
            }

            "bookmarks" -> {
                if (bookmarkedStories.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Default.BookmarkBorder,
                        title = "Trang đánh dấu trống",
                        subtitle = "Bookmark giúp lưu trữ những mẩu chuyện nhỏ bạn yêu thích nhất.",
                        actionText = "Tìm truyện đọc"
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(bookmarkedStories) { story ->
                            StoryCardHorizontal(
                                story = story,
                                onClick = { navController.navigate("story_detail/${story.id}") }
                            )
                        }
                    }
                }
            }

            "history" -> {
                if (readingHistory.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Default.History,
                        title = "Lịch sử xem trống rỗng",
                        subtitle = "Bạn chưa bắt đầu đọc chương truyện nào cả."
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(readingHistory) { log ->
                            val linkedStory = allStories.find { it.id == log.storyId }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                                border = BorderStroke(1.dp, BorderWarm)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StoryCoverGradient(
                                        coverType = linkedStory?.coverUrl ?: "sepia",
                                        titleText = linkedStory?.title,
                                        modifier = Modifier.size(44.dp, 58.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1.0f)) {
                                        Text(
                                            text = linkedStory?.title ?: "Tác phẩm mơ",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = TextPrimaryWarm
                                        )
                                        Text(
                                            text = "Đã đọc ${log.lastReadChapterTitle}",
                                            fontSize = 11.sp,
                                            color = TextSecondaryWarm
                                        )
                                    }

                                    IconButton(onClick = { viewModel.clearHistory(log.storyId) }) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete from history",
                                            tint = AccentPink
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SUBTAB 5: PROFILE ---

@Composable
fun ProfileTab(navController: NavController, viewModel: VietMoViewModel) {
    val stories by viewModel.allStories.collectAsStateWithLifecycle()
    val isFollowingNum = stories.count { it.isFollowed }
    val isBookmarkedNum = stories.count { it.isBookmarked }
    val isByMyNum = stories.count { it.author == "Tác Giả Bạn" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // User profile Card info
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
            border = BorderStroke(1.dp, BorderWarm)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar Space
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(AccentPink, CircleShape)
                        .border(2.dp, PrimaryPurple, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VM",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryWarm
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Người Mộng Mơ",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimaryWarm
                )

                Text(
                    text = "tienhuynhn2004@gmail.com",
                    fontSize = 12.sp,
                    color = TextSecondaryWarm
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Mơ về câu chữ thuần Việt mộng mơ, thích sáng tác và phiêu lưu trong những giấc mơ văn chương tự do.",
                    fontSize = 12.sp,
                    color = TextSecondaryWarm,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Counts indicators row
                HorizontalDivider(color = BorderWarm)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$isFollowingNum",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PrimaryPurple
                        )
                        Text(text = "Theo dõi", fontSize = 11.sp, color = TextSecondaryWarm)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$isBookmarkedNum",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PrimaryPurple
                        )
                        Text(text = "Đánh dấu", fontSize = 11.sp, color = TextSecondaryWarm)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$isByMyNum",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PrimaryPurple
                        )
                        Text(text = "Đã viết", fontSize = 11.sp, color = TextSecondaryWarm)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Hành Động Cài Đặt",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Options Actions list
        val options = listOf(
            Triple("notifications", "Hộp thư thông báo", Icons.Default.Notifications),
            Triple("genres", "Chỉnh sửa sở thích thể loại", Icons.Default.BookmarkBorder),
            Triple("theme_contrast", "Cài đặt phong thái đọc sách", Icons.Default.FormatSize),
            Triple("reset_data", "Phục hồi xuất phát điểm", Icons.Default.Restore)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceWarm)
                .border(1.dp, BorderWarm, RoundedCornerShape(12.dp))
        ) {
            options.forEachIndexed { index, opt ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            when (opt.first) {
                                "notifications" -> navController.navigate("notifications")
                                "genres" -> navController.navigate("genre_choice")
                                "theme_contrast" -> {
                                    // Custom visual feedback simulation
                                }

                                "reset_data" -> {
                                    // Will reload or restart
                                    navController.navigate("splash")
                                }
                            }
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = opt.third, contentDescription = null, tint = PrimaryPurple)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = opt.second,
                        fontSize = 14.sp,
                        color = TextPrimaryWarm,
                        modifier = Modifier.weight(1.0f)
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextSecondaryWarm
                    )
                }

                if (index < options.size - 1) {
                    HorizontalDivider(color = BorderWarm, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logout
        OutlinedButton(
            onClick = { navController.navigate("splash") },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentPink),
            border = BorderStroke(1.dp, BorderWarm),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Đăng Xuất Khỏi Tài Khoản", fontSize = 14.sp)
        }
    }
}

// --- SCREEN 7: STORY DETAIL ---

@Composable
fun StoryDetailScreen(storyId: String, navController: NavController, viewModel: VietMoViewModel) {
    val allStories by viewModel.allStories.collectAsStateWithLifecycle()
    val story = allStories.find { it.id == storyId }

    if (story == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Không tìm thấy thông tin tác phẩm.")
        }
        return
    }

    val chapters by viewModel.getChapters(storyId).collectAsStateWithLifecycle(emptyList())
    var isDescExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Chi Tiết", fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Trở về")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleBookmarkStory(story) }) {
                        Icon(
                            imageVector = if (story.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Lưu Bookmark",
                            tint = if (story.isBookmarked) GoldWarm else TextPrimaryWarm
                        )
                    }
                    IconButton(onClick = { viewModel.toggleFollowStory(story) }) {
                        Icon(
                            imageVector = if (story.isFollowed) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Theo dõi",
                            tint = if (story.isFollowed) AccentPink else TextPrimaryWarm
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgWarm)
            )
        },
        containerColor = BgWarm
    ) { pV ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pV)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Main Cover and Quick Info
            Row(modifier = Modifier.fillMaxWidth()) {
                StoryCoverGradient(
                    coverType = story.coverUrl,
                    titleText = story.title,
                    modifier = Modifier
                        .size(110.dp, 150.dp)
                        .clip(RoundedCornerShape(8.dp))
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = story.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimaryWarm
                    )
                    Text(text = "Tác giả: ${story.author}", fontSize = 14.sp, color = TextSecondaryWarm)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Thể loại: ${story.genre}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple,
                        modifier = Modifier
                            .background(AccentPink.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Stats indicators
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Column {
                            Text(text = "${story.reads}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "Lượt đọc", fontSize = 10.sp, color = TextSecondaryWarm)
                        }

                        Column {
                            Text(text = "${story.followers}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "Người theo dõi", fontSize = 10.sp, color = TextSecondaryWarm)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Primary Read CTA
            Button(
                onClick = {
                    if (chapters.isNotEmpty()) {
                        viewModel.selectChapterForReading(storyId, chapters.first())
                        navController.navigate("chapter_reader/$storyId/${chapters.first().id}")
                    } else {
                        // Notify
                    }
                },
                enabled = chapters.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Icon(imageVector = Icons.Default.MenuBook, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Bắt Đầu Đọc", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Short dynamic collapsed description description
            Text(
                text = "Tóm Tắt Tác Phẩm",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .clickable { isDescExpanded = !isDescExpanded }
            ) {
                Text(
                    text = story.description,
                    fontSize = 13.sp,
                    color = TextPrimaryWarm,
                    lineHeight = 20.sp,
                    maxLines = if (isDescExpanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = if (isDescExpanded) "Thu gọn bớt..." else "Xem đầy đủ...",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple,
                modifier = Modifier
                    .clickable { isDescExpanded = !isDescExpanded }
                    .padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Chapters list
            Text(
                text = "Danh Sách Mục Lục (${chapters.size} chương)",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (chapters.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Đang cập nhật các chương mới từ tác giả...", color = TextSecondaryWarm)
                }
            } else {
                chapters.forEach { chapter ->
                    val isLogRead = false // simplified lookup for mark
                    Card(
                        onClick = {
                            viewModel.selectChapterForReading(storyId, chapter)
                            navController.navigate("chapter_reader/$storyId/${chapter.id}")
                        },
                        colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                        border = BorderStroke(1.dp, BorderWarm),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = chapter.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryWarm
                                )
                                Text(
                                    text = "Đã xuất bản • ${chapter.lastSaved.let { "Chương ${chapter.chapterNumber}" }}",
                                    fontSize = 11.sp,
                                    color = TextSecondaryWarm
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.KeyboardArrowRight,
                                contentDescription = "Đọc chương",
                                tint = PrimaryPurple
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 8: CHAPTER READER ---

@Composable
fun ChapterReaderScreen(
    storyId: String,
    chapterId: String,
    navController: NavController,
    viewModel: VietMoViewModel
) {
    val allStories by viewModel.allStories.collectAsStateWithLifecycle()
    val story = allStories.find { it.id == storyId }

    if (story == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Không tìm thấy tác phẩm này.")
        }
        return
    }

    val chapters by viewModel.getChapters(storyId).collectAsStateWithLifecycle(emptyList())
    val selectedChapter by viewModel.currentReadingChapter.collectAsStateWithLifecycle()

    val currentCh = selectedChapter ?: chapters.find { it.id == chapterId } ?: chapters.firstOrNull()

    if (currentCh == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Chương chưa sẵn sàng.")
        }
        return
    }

    // Reader UI Controls
    val readerTheme by viewModel.readerTheme.collectAsStateWithLifecycle()
    val rFontSize by viewModel.readerFontSize.collectAsStateWithLifecycle()
    val rLineHeight by viewModel.readerLineHeight.collectAsStateWithLifecycle()

    var showControls by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }

    // Colors matching reader sheet
    val paperBg = when (readerTheme) {
        "dark" -> Color(0xFF151412)
        "light" -> Color(0xFFFAFAFA)
        else -> BgWarm // Sepia/warm default
    }
    val paperText = when (readerTheme) {
        "dark" -> Color(0xFFC7BCB0)
        "light" -> Color(0xFF1D1B16)
        else -> TextPrimaryWarm
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(paperBg)
    ) {
        // Continuous Content Area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .clickable { showControls = !showControls }
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Story title mini breadcrumb
            Text(
                text = story.title.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = paperText.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = currentCh.title,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                color = paperText
            )

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = paperText.copy(alpha = 0.15f))

            Spacer(modifier = Modifier.height(24.dp))

            // Chapter main text body
            Text(
                text = currentCh.content,
                fontSize = rFontSize.sp,
                lineHeight = (rFontSize * rLineHeight).sp,
                color = paperText,
                fontStyle = FontStyle.Normal,
                textAlign = TextAlign.Justify,
                modifier = Modifier.padding(bottom = 60.dp)
            )

            // Next chapter trigger
            val indexOfCurrent = chapters.indexOfFirst { it.id == currentCh.id }
            if (indexOfCurrent >= 0 && indexOfCurrent < chapters.size - 1) {
                val nextChapter = chapters[indexOfCurrent + 1]
                Button(
                    onClick = {
                        viewModel.selectChapterForReading(storyId, nextChapter)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Đọc Chương Kế Tiếp", color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                }
            } else {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Bạn đã đọc hết chương mới nhất rồi!",
                    fontStyle = FontStyle.Italic,
                    color = paperText.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(60.dp))
            }
        }

        // Tiny indicator progress bar at very top
        LinearProgressIndicator(
            progress = {
                val currentIdx = chapters.indexOfFirst { it.id == currentCh.id }.coerceAtLeast(0) + 1
                val totalCh = chapters.size.coerceAtLeast(1)
                currentIdx.toFloat() / totalCh.toFloat()
            },
            color = PrimaryPurple,
            trackColor = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .align(Alignment.TopCenter)
        )

        // Top Navigation bar overlay (Reveals on toggle click)
        AnimatedVisibility(
            visible = showControls,
            enter = slideInVertically(initialOffsetY = { -it }),
            exit = slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = {
                    Text(
                        text = "Chương ${currentCh.chapterNumber}",
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Serif
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Thoát")
                    }
                },
                actions = {
                    IconButton(onClick = { showFontSheet = true }) {
                        Icon(imageVector = Icons.Default.FormatSize, contentDescription = "Font options")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceWarm.copy(alpha = 0.95f),
                    titleContentColor = TextPrimaryWarm,
                    actionIconContentColor = TextPrimaryWarm
                )
            )
        }

        // Bottom Controls/Settings Overlay (Reveals on click)
        AnimatedVisibility(
            visible = showFontSheet,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Card(
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                border = BorderStroke(1.dp, BorderWarm),
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Phong Thái Trình Bày",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimaryWarm
                        )
                        IconButton(onClick = { showFontSheet = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Đóng")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Text size controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cỡ văn bản (${rFontSize.toInt()}sp)", fontSize = 13.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { viewModel.decreaseFontSize() },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, BorderWarm),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            OutlinedButton(
                                onClick = { viewModel.increaseFontSize() },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, BorderWarm),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Theme selectors
                    Text("Nền giấy đọc truyện", fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val paperThemes = listOf(
                            Triple("sepia", "Ấm Sepia", BgWarm),
                            Triple("light", "Trắng Sáng", Color(0xFFFAFAFA)),
                            Triple("dark", "Đêm Muộn", Color(0xFF282521))
                        )

                        for (thm in paperThemes) {
                            val active = readerTheme == thm.first
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(thm.third)
                                    .border(
                                        2.dp,
                                        if (active) PrimaryPurple else BorderWarm,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.setReaderTheme(thm.first) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = thm.second,
                                    fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    color = if (thm.first == "dark") Color.White else TextPrimaryWarm
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 11: CREATE STORY (MÀN MODAL TẠO TRUYỆN MỚI) ---

@Composable
fun CreateStoryScreen(navController: NavController, viewModel: VietMoViewModel) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Romance") }
    var tags by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("đang viết") }

    var isError by remember { mutableStateOf(false) }

    val genres = listOf("Romance", "Fantasy", "Đô thị", "Học đường", "Cổ trang", "Slice of life")

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Mở Tác Phẩm", fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Hủy bỏ")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgWarm)
            )
        },
        containerColor = BgWarm
    ) { pV ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pV)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Visual book preview mock representation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceWarm, RoundedCornerShape(12.dp))
                    .border(1.dp, BorderWarm, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // cover placeholder box
                StoryCoverGradient(
                    coverType = "purple",
                    titleText = title.ifBlank { "Tên tác phẩm của bạn" },
                    modifier = Modifier.size(60.dp, 80.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(text = "Ảnh bìa tác phẩm", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = "Hệ thống sẽ dệt ảnh màu ngẫu nhiên phù hợp với tâm hồn truyện.", fontSize = 11.sp, color = TextSecondaryWarm)
                }
            }

            // Input Title
            TextField(
                value = title,
                onValueChange = { title = it; isError = false },
                label = { Text("Tên truyện của bạn *") },
                placeholder = { Text("Ví dụ: Gió Mùa Đông Bắc Về") },
                isError = isError,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWarm,
                    unfocusedContainerColor = SurfaceWarm,
                    focusedIndicatorColor = PrimaryPurple,
                    unfocusedIndicatorColor = BorderWarm
                )
            )

            // Input Genre
            Text("Thể loại chính", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(genres) { gen ->
                    GenreChip(
                        genre = gen,
                        isSelected = genre == gen,
                        onClick = { genre = gen }
                    )
                }
            }

            // Description short Input
            TextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Tóm tắt chuyện kể") },
                placeholder = { Text("Một đoạn văn ngắn khơi gợi cảm xúc cuốn hút độc giả...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                maxLines = 4,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWarm,
                    unfocusedContainerColor = SurfaceWarm,
                    focusedIndicatorColor = PrimaryPurple,
                    unfocusedIndicatorColor = BorderWarm
                )
            )

            // Input Tags
            TextField(
                value = tags,
                onValueChange = { tags = it },
                label = { Text("Từ khóa tags gợi nhớ (cách nhau bằng dấu phẩy)") },
                placeholder = { Text("Ví dụ: Hà Nội, thanh xuân, xa quê") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWarm,
                    unfocusedContainerColor = SurfaceWarm,
                    focusedIndicatorColor = PrimaryPurple,
                    unfocusedIndicatorColor = BorderWarm
                )
            )

            // Status pick
            Text("Trạng thái dự kiến", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf("đang viết", "hoàn thành").forEach { st ->
                    val isS = status == st
                    OutlinedButton(
                        onClick = { status = st },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isS) AccentPink.copy(alpha = 0.3f) else Color.Transparent,
                            contentColor = TextPrimaryWarm
                        ),
                        border = BorderStroke(1.dp, if (isS) PrimaryPurple else BorderWarm),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(st.uppercase())
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Create submit button
            Button(
                onClick = {
                    if (title.isBlank()) {
                        isError = true
                    } else {
                        val newStoryId = viewModel.createNewStory(
                            title = title,
                            description = description,
                            genre = genre,
                            tags = tags,
                            status = status
                        )
                        // Transition directly to the newly spawned workspace
                        navController.navigate("story_workspace/$newStoryId") {
                            popUpTo("create_story") { inclusive = true }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text("Tạo Không Gian Truyện", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- SCREEN 12: STORY WORKSPACE ---

@Composable
fun StoryWorkspaceScreen(storyId: String, navController: NavController, viewModel: VietMoViewModel) {
    val allStories by viewModel.allStories.collectAsStateWithLifecycle()
    val story = allStories.find { it.id == storyId }

    if (story == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Không tìm thấy tác phẩm này.")
        }
        return
    }

    val chapters by viewModel.getChapters(storyId).collectAsStateWithLifecycle(emptyList())

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Không Gian Truyện", fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Trở về")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgWarm)
            )
        },
        containerColor = BgWarm
    ) { pV ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pV)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Book overview Header
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                border = BorderStroke(1.dp, BorderWarm),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    StoryCoverGradient(
                        coverType = story.coverUrl,
                        titleText = story.title,
                        modifier = Modifier
                            .size(70.dp, 96.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = story.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimaryWarm
                        )
                        Text(text = "Phát hành: ${if (story.isPublished) "Mọi độc giả" else "Lưu nháp"}", fontSize = 12.sp, color = TextSecondaryWarm)
                        Text(text = "Số chương biên: ${chapters.size} chương", fontSize = 12.sp, color = TextSecondaryWarm)

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = story.status.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (story.status == "hoàn thành") AccentSage else PrimaryPurple,
                            modifier = Modifier
                                .background(BorderWarm, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Quick launch to write chapter button
            Button(
                onClick = {
                    val nextChapterNo = chapters.size + 1
                    // Pre init empty model and open editor
                    viewModel.initChapterEditor(
                        title = "Chương $nextChapterNo: ",
                        content = ""
                    )
                    navController.navigate("chapter_editor/$storyId/new_chapter/$nextChapterNo")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Soạn Thảo Chương Mới", color = Color.White, fontWeight = FontWeight.Bold)
            }

            if (story.isPublished) {
                OutlinedButton(
                    onClick = { navController.navigate("story_detail/${story.id}") },
                    border = BorderStroke(1.dp, BorderWarm),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp)
                ) {
                    Text("Đọc thử tác phẩm ngoài kệ sách", color = TextPrimaryWarm)
                }
            }

            // Chapters list inside workspace
            Text(
                text = "Danh Sách Bản Thảo",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (chapters.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                    border = BorderStroke(1.dp, BorderWarm)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = null,
                            tint = TextSecondaryWarm,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Chưa có phong thư chương nào",
                            fontSize = 13.sp,
                            color = TextSecondaryWarm
                        )
                    }
                }
            } else {
                for (chapter in chapters) {
                    Card(
                        onClick = {
                            viewModel.initChapterEditor(chapter.title, chapter.content)
                            navController.navigate("chapter_editor/$storyId/${chapter.id}/${chapter.chapterNumber}")
                        },
                        colors = CardDefaults.cardColors(containerColor = SurfaceWarm),
                        border = BorderStroke(1.dp, BorderWarm),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = chapter.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryWarm
                                )
                                Text(
                                    text = if (chapter.isPublished) "Đã xuất bản" else "Bản nháp lưu tạm",
                                    fontSize = 11.sp,
                                    color = if (chapter.isPublished) AccentSage else GoldWarm
                                )
                            }
                            Icon(Icons.Default.Edit, contentDescription = "Sửa", tint = PrimaryPurple)
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 13: CHAPTER EDITOR WITH PERIODIC AUTOSAVE ---

@Composable
fun ChapterEditorScreen(
    storyId: String,
    chapterId: String, // "new_chapter" if creating
    chapterNumber: Int,
    navController: NavController,
    viewModel: VietMoViewModel
) {
    val editorTitle by viewModel.activeEditorTitle.collectAsStateWithLifecycle()
    val editorContent by viewModel.activeEditorContent.collectAsStateWithLifecycle()
    val backupStatus by viewModel.editorBackupStatus.collectAsStateWithLifecycle()

    val actualId = if (chapterId == "new_chapter") null else chapterId

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Phòng Viết Thư", fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Thoát")
                    }
                },
                actions = {
                    // Micro Status change text shown at very top right
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = AccentSage,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = backupStatus,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondaryWarm
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgWarm)
            )
        },
        containerColor = BgWarm
    ) { pV ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pV)
                .padding(16.dp)
        ) {
            // Chapter Title Input
            TextField(
                value = editorTitle,
                onValueChange = { viewModel.onEditorTitleChanged(it) },
                placeholder = { Text("Chương ${chapterNumber}: Nhập tiêu đề ngọt ngào...") },
                textStyle = MaterialTheme.typography.titleLarge.copy(color = TextPrimaryWarm),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            HorizontalDivider(color = BorderWarm, modifier = Modifier.padding(vertical = 4.dp))

            // Chapter Body Input
            TextField(
                value = editorContent,
                onValueChange = { viewModel.onEditorContentChanged(it) },
                placeholder = { Text("Dệt nên những câu chữ mơ mộng của bạn tại đây...") },
                textStyle = TextStyle(fontSize = 16.sp, lineHeight = 26.sp, color = TextPrimaryWarm),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            // Submit row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Secondary Draft action
                OutlinedButton(
                    onClick = {
                        viewModel.saveDraftChapterOffline(
                            storyId = storyId,
                            chapterId = actualId,
                            number = chapterNumber
                        ) {
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    border = BorderStroke(1.dp, BorderWarm)
                ) {
                    Text("Lưu nháp", color = TextPrimaryWarm)
                }

                // Primary Publish action
                Button(
                    onClick = {
                        viewModel.publishChapter(
                            storyId = storyId,
                            chapterId = actualId,
                            number = chapterNumber
                        ) {
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Xuất bản", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- SCREEN 14: SUPPORTING NOTIFICATION CENTER ---

@Composable
fun NotificationsCenterScreen(navController: NavController, viewModel: VietMoViewModel) {
    val notes by viewModel.notifications.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Thư báo tin tức", fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Trở về")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.markNotificationsAsRead() }) {
                        Text("Đã đọc hết", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgWarm)
            )
        },
        containerColor = BgWarm
    ) { pV ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(pV)
        ) {
            if (notes.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.MailOutline,
                    title = "Hộp thư vắng lặng",
                    subtitle = "Bạn sẽ nhận được phong sớ tin báo khi có phản hồi độc giả hoặc chương truyện mới."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(notes) { note ->
                        Card(
                            onClick = {
                                // Jump directly back into the connected detail route
                                navController.navigate("story_detail/${note.storyId}")
                            },
                            colors = CardDefaults.cardColors(
                                containerColor = if (note.isUnread) AccentPink.copy(alpha = 0.15f) else SurfaceWarm
                            ),
                            border = BorderStroke(1.dp, BorderWarm)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (note.isUnread) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .background(PrimaryPurple, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }

                                        Text(
                                            text = note.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = TextPrimaryWarm
                                        )
                                    }

                                    Text(text = note.timestamp, fontSize = 11.sp, color = TextSecondaryWarm)
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = note.body,
                                    fontSize = 12.sp,
                                    color = TextSecondaryWarm,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
