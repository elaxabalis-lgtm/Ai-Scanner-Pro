package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.database.DocumentEntity
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ScannerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.InputStream
import kotlin.random.Random

// Get Compose ColorFilter for real-time GPU-accelerated filter previews
fun getComposeColorFilter(filterName: String): ColorFilter? {
    return when (filterName) {
        "Grayscale" -> {
            val matrix = ColorMatrix().apply { setToSaturation(0f) }
            ColorFilter.colorMatrix(matrix)
        }
        "Black & White" -> {
            val contrast = 2.0f
            val translate = -128f * contrast + 128f
            val r = 0.299f * contrast
            val g = 0.587f * contrast
            val b = 0.114f * contrast
            val combo = floatArrayOf(
                r, g, b, 0f, translate,
                r, g, b, 0f, translate,
                r, g, b, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
            ColorFilter.colorMatrix(ColorMatrix(combo))
        }
        "High Contrast" -> {
            val contrast = 1.6f
            val translate = -128f * contrast + 128f
            val combo = floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
            ColorFilter.colorMatrix(ColorMatrix(combo))
        }
        "Magic Color" -> {
            val c = 1.2f
            val s = 1.4f
            val t = -128f * c + 128f + 25f
            val rSat = (1f - s) * 0.299f
            val gSat = (1f - s) * 0.587f
            val bSat = (1f - s) * 0.114f
            val combo = floatArrayOf(
                (rSat + s) * c, gSat * c, bSat * c, 0f, t,
                rSat * c, (gSat + s) * c, bSat * c, 0f, t,
                rSat * c, gSat * c, (bSat + s) * c, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
            ColorFilter.colorMatrix(ColorMatrix(combo))
        }
        "HD Scan" -> {
            val c = 1.8f
            val s = 0.2f
            val t = -128f * c + 128f + 40f
            val rSat = (1f - s) * 0.299f
            val gSat = (1f - s) * 0.587f
            val bSat = (1f - s) * 0.114f
            val combo = floatArrayOf(
                (rSat + s) * c, gSat * c, bSat * c, 0f, t,
                rSat * c, (gSat + s) * c, bSat * c, 0f, t,
                rSat * c, gSat * c, (bSat + s) * c, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
            ColorFilter.colorMatrix(ColorMatrix(combo))
        }
        "Auto Enhance" -> {
            val contrast = 1.3f
            val translate = -128f * contrast + 128f + 15f
            val combo = floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
            ColorFilter.colorMatrix(ColorMatrix(combo))
        }
        else -> null
    }
}

// Useful Premium UI Components
@Composable
fun BlueGradientBg(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val isLight = MaterialTheme.colorScheme.background == ScannerBackgroundLight
    val gradient = if (isLight) {
        Brush.linearGradient(
            colors = listOf(Color(0xFFF1F5F9), Color(0xFFF8FAFC), Color(0xFFE2E8F0)),
            start = Offset(0f, 0f),
            end = Offset(1000f, 2000f)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(ScannerDarkBackground, Color(0xFF0C1B3A), ScannerDarkBackground),
            start = Offset(0f, 0f),
            end = Offset(1000f, 2000f)
        )
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(gradient)
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isLight = MaterialTheme.colorScheme.background == ScannerBackgroundLight
    val containerCol = if (isLight) Color.White else Color(0x15FFFFFF)
    val borderCol = if (isLight) Color(0xFFE2E8F0) else Color(0x1AFFFFFF)
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerCol
        ),
        border = BorderStroke(1.dp, borderCol)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            content()
        }
    }
}

// 1. Splash Screen
@Composable
fun SplashScreen(viewModel: ScannerViewModel) {
    BlueGradientBg(modifier = Modifier.testTag("splash_screen")) {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val scale by infiniteTransition.animateFloat(
            initialValue = 0.9f,
            targetValue = 1.1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_scale"
        )
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(ScannerTealAccent, Color.Transparent)
                        )
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.DocumentScanner,
                    contentDescription = "App Logo",
                    tint = Color.White,
                    modifier = Modifier
                        .size(80.dp)
                        .align(Alignment.Center)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "AI Scanner Pro",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "AI-POWERED DOCUMENT COMPANION",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = ScannerTealAccent,
                    letterSpacing = 1.sp
                )
            )
        }
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp),
            color = ScannerTealAccent
        )
    }
}

// 2. Onboarding Screens
@Composable
fun OnboardingScreen(viewModel: ScannerViewModel) {
    var currentPage by remember { mutableStateOf(0) }
    val pages = listOf(
        Triple(
            Icons.Default.AutoAwesome,
            "Advanced AI Scanning",
            "Scan contracts, receipts, and invoices with automatic edge detection, perspective correction, and Magic HD filtering."
        ),
        Triple(
            Icons.Default.Translate,
            "AI OCR & Document Translation",
            "Extract handwriting instantly. Translate scanned physical texts into 50+ languages powered by Google Gemini AI."
        ),
        Triple(
            Icons.Default.PictureAsPdf,
            "Electronic Signatures & PDF Tools",
            "Add secure digital signature stamps, watermark sheets, and compress, merge, or lock PDFs in one dashboard."
        )
    )

    BlueGradientBg(modifier = Modifier.testTag("onboarding_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .systemBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Row Top (Skip)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { viewModel.navigateTo(AppScreen.Login) },
                    modifier = Modifier.testTag("skip_button")
                ) {
                    Text("Skip", color = ScannerSlateGray)
                }
            }

            // Core Page Visual Asset
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0x2200D2FF), Color.Transparent)
                                )
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = pages[currentPage].first,
                        contentDescription = "Onboarding Image",
                        tint = ScannerTealAccent,
                        modifier = Modifier.size(100.dp)
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = pages[currentPage].second,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = pages[currentPage].third,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = ScannerSlateGray,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            // Controls
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    pages.forEachIndexed { index, _ ->
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(width = if (index == currentPage) 24.dp else 8.dp, height = 8.dp)
                                .clip(CircleShape)
                                .background(if (index == currentPage) ScannerTealAccent else Color.White.copy(alpha = 0.3f))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        if (currentPage < pages.lastIndex) {
                            currentPage++
                        } else {
                            viewModel.navigateTo(AppScreen.Login)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("next_onboarding_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ScannerBluePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (currentPage == pages.lastIndex) "Get Started" else "Continue",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

// 3. Login Screen
@Composable
fun LoginScreen(viewModel: ScannerViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    BlueGradientBg(modifier = Modifier.testTag("login_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Spacer(modifier = Modifier.height(32.dp))
                Icon(
                    imageVector = Icons.Default.DocumentScanner,
                    contentDescription = "Logo",
                    tint = ScannerTealAccent,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Welcome Back",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Text(
                    text = "Sign in to compile cloud folders securely",
                    style = MaterialTheme.typography.bodyMedium.copy(color = ScannerSlateGray)
                )

                Spacer(modifier = Modifier.height(40.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    textStyle = TextStyle(color = Color.White),
                    leadingIcon = { Icon(Icons.Default.Email, "Email", tint = ScannerSlateGray) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    textStyle = TextStyle(color = Color.White),
                    leadingIcon = { Icon(Icons.Default.Lock, "Lock", tint = ScannerSlateGray) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { /* Simulated recovery */ }) {
                        Text("Forgot Password?", color = ScannerTealAccent)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        viewModel.userEmail.value = if (email.isBlank()) "guest@aistudio.com" else email
                        viewModel.isLoggedIn.value = true
                        viewModel.isGuestMode.value = false
                        viewModel.navigateTo(AppScreen.Dashboard)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("login_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ScannerBluePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Login", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Sign in with Google / Guest triggers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.isLoggedIn.value = true
                            viewModel.isGuestMode.value = true
                            viewModel.navigateTo(AppScreen.Dashboard)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("guest_login_button"),
                        border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text("Guest Login")
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.userEmail.value = "google.scanner@gmail.com"
                            viewModel.isLoggedIn.value = true
                            viewModel.navigateTo(AppScreen.Dashboard)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("google_login_button"),
                        border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(imageVector = Icons.Default.Cloud, contentDescription = "Google", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Google")
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Don't have an account? ", color = ScannerSlateGray)
                Text(
                    text = "Register",
                    color = ScannerTealAccent,
                    modifier = Modifier
                        .clickable { viewModel.navigateTo(AppScreen.Register) }
                        .testTag("goto_register_link"),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// 4. Register Screen
@Composable
fun RegisterScreen(viewModel: ScannerViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }

    BlueGradientBg(modifier = Modifier.testTag("register_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Spacer(modifier = Modifier.height(32.dp))
                Icon(
                    imageVector = Icons.Default.GroupAdd,
                    contentDescription = "Register",
                    tint = ScannerTealAccent,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Create Account",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Text(
                    text = "Unlock Premium AI OCR and PDF features",
                    style = MaterialTheme.typography.bodyMedium.copy(color = ScannerSlateGray)
                )

                Spacer(modifier = Modifier.height(32.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    textStyle = TextStyle(color = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    textStyle = TextStyle(color = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    textStyle = TextStyle(color = Color.White),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        viewModel.userEmail.value = if (email.isBlank()) "newuser@aistudio.com" else email
                        viewModel.isLoggedIn.value = true
                        viewModel.navigateTo(AppScreen.Dashboard)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("register_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ScannerBluePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Create Profile", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Already registered? ", color = ScannerSlateGray)
                Text(
                    text = "Sign In",
                    color = ScannerTealAccent,
                    modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.Login) },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Global Bottom Navigation Bar Wrapper
@Composable
fun AppBottomNav(activeScreen: AppScreen, onNavigate: (AppScreen) -> Unit) {
    val isLight = MaterialTheme.colorScheme.background == ScannerBackgroundLight
    NavigationBar(
        containerColor = if (isLight) Color.White else ScannerDarkSurface,
        tonalElevation = 8.dp,
        modifier = Modifier.navigationBarsPadding()
    ) {
        val navItems = listOf(
            Triple(AppScreen.Dashboard, Icons.Default.Dashboard, "Dashboard"),
            Triple(AppScreen.PdfTools, Icons.Default.FolderZip, "PDF Tools"),
            Triple(AppScreen.AiAssistant, Icons.Default.AutoAwesome, "AI Assistant"),
            Triple(AppScreen.Signature, Icons.Default.Gesture, "Signature"),
            Triple(AppScreen.Profile, Icons.Default.AccountCircle, "Profile")
        )

        navItems.forEach { (screen, icon, label) ->
            NavigationBarItem(
                selected = activeScreen == screen,
                onClick = { onNavigate(screen) },
                icon = { Icon(imageVector = icon, contentDescription = label) },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    unselectedIconColor = ScannerSlateGray,
                    selectedTextColor = if (isLight) ScannerBluePrimary else ScannerTealAccent,
                    unselectedTextColor = ScannerSlateGray,
                    indicatorColor = ScannerBluePrimary
                )
            )
        }
    }
}

// 5. Home Dashboard
@Composable
fun DashboardScreen(viewModel: ScannerViewModel) {
    val context = LocalContext.current
    val docs by viewModel.filteredDocuments.collectAsStateWithLifecycle()
    val folders by viewModel.allFolders.collectAsStateWithLifecycle()
    val isPremiumUser by viewModel.isPremium.collectAsStateWithLifecycle()
    var showFolderDialog by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf("") }
    val searchQueryVal by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeFolderId by viewModel.selectedFolderId.collectAsStateWithLifecycle()

    // Activity picker launcher for gallery import
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                if (bitmap != null) {
                    viewModel.tempScanBitmap.value = bitmap
                    viewModel.navigateTo(AppScreen.Scanner)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error decoding image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        bottomBar = { AppBottomNav(AppScreen.Dashboard) { viewModel.navigateTo(it) } },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                // Floating Action Item 1: Counter Blue Scanner
                FloatingActionButton(
                    onClick = { viewModel.navigateTo(AppScreen.ObjectCounter) },
                    containerColor = ScannerTealAccent,
                    contentColor = ScannerDarkBackground,
                    modifier = Modifier.padding(bottom = 8.dp).testTag("object_counter_fab")
                ) {
                    Icon(imageVector = Icons.Default.FilterCenterFocus, contentDescription = "Object Counter")
                }
                
                // Floating Action Item 2: Camera Primary Scanner
                FloatingActionButton(
                    onClick = {
                        // Load a mock invoice first so user gets interactive dummy if camera is null
                        val mockInvoice = Bitmap.createBitmap(500, 700, Bitmap.Config.ARGB_8888)
                        viewModel.tempScanBitmap.value = mockInvoice
                        viewModel.navigateTo(AppScreen.Scanner)
                    },
                    containerColor = ScannerBluePrimary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("camera_scan_fab")
                ) {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Scan Document")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        val isLight = MaterialTheme.colorScheme.background == ScannerBackgroundLight
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .systemBarsPadding()
        ) {
            // Upper Top Bar Blue Brand Title & Upshelf Upgrade Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AI Scanner Pro",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            letterSpacing = 1.sp
                        )
                    )
                    Text(
                        text = "June 2026 Edition",
                        style = MaterialTheme.typography.labelSmall.copy(color = if (isLight) ScannerBluePrimary else ScannerTealAccent)
                    )
                }
                IconButton(
                    onClick = { viewModel.navigateTo(AppScreen.Settings) },
                    modifier = Modifier.testTag("dashboard_settings_button")
                ) {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onBackground)
                }
            }

            // Search Filter Panel
            OutlinedTextField(
                value = searchQueryVal,
                onValueChange = { viewModel.searchQuery.value = it },
                placeholder = { Text("Search scanned details, text, NDAs...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)) },
                leadingIcon = { Icon(Icons.Default.Search, "Search", tint = ScannerSlateGray) },
                textStyle = TextStyle(color = MaterialTheme.colorScheme.onBackground),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("dashboard_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                    focusedBorderColor = ScannerBluePrimary
                )
            )

            // Premium Sub CTA Banner
            if (!isPremiumUser) {
                GlassCard(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .testTag("upgrade_promo_card"),
                    onClick = { viewModel.navigateTo(AppScreen.Subscription) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.WorkspacePremium, contentDescription = "Prem", tint = if (isLight) ScannerBluePrimary else ScannerTealAccent, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Upgrade to AI Scanner Premium", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Unlock handwriting recognition and Gemini translation. Zero ads.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Folder Categories Tabs Row Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Scan Folders", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = { showFolderDialog = true }) {
                    Icon(imageVector = Icons.Default.CreateNewFolder, contentDescription = "Add Folder", tint = if (isLight) ScannerBluePrimary else ScannerTealAccent)
                }
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                item {
                    AssistChip(
                        onClick = { viewModel.selectedFolderId.value = null },
                        label = { Text("All Scans") },
                        colors = AssistChipDefaults.assistChipColors(
                            labelColor = if (activeFolderId == null) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            containerColor = if (activeFolderId == null) ScannerBluePrimary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                items(folders) { folder ->
                    AssistChip(
                        onClick = { viewModel.selectedFolderId.value = folder.id },
                        label = { Text(folder.name) },
                        colors = AssistChipDefaults.assistChipColors(
                            labelColor = if (activeFolderId == folder.id) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            containerColor = if (activeFolderId == folder.id) ScannerBluePrimary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            // Documents Core Grid List
            if (docs.isEmpty()) {
                // Friendly Empty State Placeholder Graphic
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = Icons.Default.DocumentScanner, contentDescription = "Empty", tint = ScannerSlateGray.copy(alpha = 0.4f), modifier = Modifier.size(72.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No scans found in this category", fontWeight = FontWeight.Bold, color = ScannerSlateGray)
                    Text("Capture your first invoice or contract with the floating blue lens trigger.", fontSize = 12.sp, color = ScannerSlateGray, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { galleryLauncher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLight) ScannerBluePrimary.copy(alpha = 0.15f) else ScannerTealAccent.copy(alpha = 0.2f),
                            contentColor = if (isLight) ScannerBluePrimary else ScannerTealAccent
                        )
                    ) {
                        Text("Import Image from Devices")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 20.dp)
                ) {
                    items(docs) { doc ->
                        GlassCard(
                            modifier = Modifier
                                .padding(vertical = 6.dp)
                                .testTag("document_card_${doc.id}"),
                            onClick = {
                                // Navigate to OCR details display of this document
                                viewModel.ocrResultText.value = doc.ocrText ?: "Empty Text."
                                viewModel.navigateTo(AppScreen.Ocr)
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "PDF type", tint = if (isLight) ScannerBluePrimary else ScannerTealAccent, modifier = Modifier.size(36.dp))
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(doc.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "Filter: ${doc.scanFilter} • Pages: ${doc.pageCount}",
                                            fontSize = 11.sp,
                                            color = ScannerSlateGray
                                        )
                                    }
                                }

                                Row {
                                    IconButton(onClick = { viewModel.toggleFavorite(doc) }) {
                                        Icon(
                                            imageVector = if (doc.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Fav",
                                            tint = if (doc.isFavorite) Color.Red else (if (isLight) ScannerDeepNavy else Color.White)
                                        )
                                    }
                                    IconButton(onClick = { viewModel.moveToTrash(doc) }) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Trash", tint = ScannerSlateGray)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Mock Banner Ads Section
            if (viewModel.showBannerAds.collectAsStateWithLifecycle().value) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isLight) Color(0xFFF1F5F9) else Color(0xFF1E293B))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .border(1.dp, if (isLight) ScannerBluePrimary else ScannerTealAccent, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text("AD", fontSize = 10.sp, color = if (isLight) ScannerBluePrimary else ScannerTealAccent, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Get AI Scanner Premium to remove banner advertisements.",
                            fontSize = 11.sp,
                            color = ScannerSlateGray
                        )
                    }
                }
            }
        }

        // Add Folder popup
        if (showFolderDialog) {
            AlertDialog(
                onDismissRequest = { showFolderDialog = false },
                title = { Text("Create New Folder", color = Color.White) },
                text = {
                    OutlinedTextField(
                        value = folderName,
                        onValueChange = { folderName = it },
                        label = { Text("Folder Name") },
                        textStyle = TextStyle(color = Color.White),
                        modifier = Modifier.testTag("new_folder_input")
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.addNewFolder(folderName)
                        folderName = ""
                        showFolderDialog = false
                    }) {
                        Text("Save")
                    }
                },
                containerColor = ScannerDarkSurface
            )
        }
    }
}

// 6. Camera Scanner Screen (Auto Edge Detection bounding visual mockup)
@Composable
fun ScannerScreen(viewModel: ScannerViewModel) {
    val context = LocalContext.current
    val tempBmp by viewModel.tempScanBitmap.collectAsStateWithLifecycle()
    val activeFilter by viewModel.activeScanFilter.collectAsStateWithLifecycle()
    var scanName by remember { mutableStateOf("") }
    val filters = listOf("Original", "Magic Color", "HD Scan", "Black & White", "Grayscale", "High Contrast", "Auto Enhance")

    BlueGradientBg(modifier = Modifier.testTag("scanner_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .systemBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.Dashboard) }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Live Crop & AI Filters", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color.White)
                TextButton(
                    onClick = {
                        // Automatically run OCR analysis on this image to demonstrate premium ML capability!
                        tempBmp?.let { viewModel.runGeminiOcr(it) }
                        viewModel.saveScannedDocument(scanName)
                    },
                    modifier = Modifier.testTag("save_scan_button")
                ) {
                    Text("Save HD", color = ScannerTealAccent)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Document Name Input Box
            OutlinedTextField(
                value = scanName,
                onValueChange = { scanName = it },
                label = { Text("Document Title") },
                textStyle = TextStyle(color = Color.White),
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("AI Scan Document", color = ScannerSlateGray) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            // Visual Perspective Area Sandbox with Auto Crop Handles representation
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black)
            ) {
                // Render custom snapshot or blank placeholder
                if (tempBmp != null) {
                    Image(
                        bitmap = tempBmp!!.asImageBitmap(),
                        contentDescription = "Document snapshot",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        colorFilter = getComposeColorFilter(activeFilter)
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("[Camera Frame Init: Auto Bounding Active]", color = ScannerSlateGray)
                    }
                }

                // Decorative Laser Horizontal Scanner Bar Overlay Animating Loop
                val transition = rememberInfiniteTransition(label = "laser")
                val laserY by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2500, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "laser_pos"
                )

                // Draw bounding overlay lines & laser on canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Highlight boundary green glow line
                    drawRect(
                        color = Color(0xFF00FFCC),
                        topLeft = Offset(w * 0.15f, h * 0.2f),
                        size = Size(w * 0.7f, h * 0.6f),
                        style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f)))
                    )

                    // Moving laser scanning line
                    drawLine(
                        color = ScannerTealAccent.copy(alpha = 0.8f),
                        start = Offset(w * 0.15f, h * (0.2f + 0.6f * laserY)),
                        end = Offset(w * 0.85f, h * (0.2f + 0.6f * laserY)),
                        strokeWidth = 6f
                    )
                }

                // Interactive Corner Handles (Representing Perspective Correction)
                Box(modifier = Modifier.align(Alignment.TopStart).offset(32.dp, 80.dp).size(24.dp).background(ScannerTealAccent, CircleShape))
                Box(modifier = Modifier.align(Alignment.TopEnd).offset((-32).dp, 80.dp).size(24.dp).background(ScannerTealAccent, CircleShape))
                Box(modifier = Modifier.align(Alignment.BottomStart).offset(32.dp, (-80).dp).size(24.dp).background(ScannerTealAccent, CircleShape))
                Box(modifier = Modifier.align(Alignment.BottomEnd).offset((-32).dp, (-80).dp).size(24.dp).background(ScannerTealAccent, CircleShape))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Horizon list of filters
            Text("Document enhancement filters:", fontSize = 12.sp, color = ScannerSlateGray)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                items(filters) { f ->
                    Button(
                        onClick = { viewModel.activeScanFilter.value = f },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeFilter == f) ScannerBluePrimary else Color(0x33FFFFFF),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Text(f, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// 7. OCR Results & Handwritings Extractions Screen
@Composable
fun OcrScreen(viewModel: ScannerViewModel) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val isOcrActing by viewModel.isOcrRunning.collectAsStateWithLifecycle()
    val textResult by viewModel.ocrResultText.collectAsStateWithLifecycle()
    val targetLang by viewModel.ocrTranslateLanguage.collectAsStateWithLifecycle()

    BlueGradientBg(modifier = Modifier.testTag("ocr_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .systemBarsPadding()
        ) {
            // Header title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.Dashboard) }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("AI OCR Text Engine", fontWeight = FontWeight.Bold, color = Color.White)
                Row {
                    IconButton(onClick = {
                        clipboardManager.setText(AnnotatedString(textResult))
                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White)
                    }
                    IconButton(onClick = {
                        // Direct sharing
                    }) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Language translate toolbar dropdown selector panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x22FFFFFF), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Target Language:", fontSize = 12.sp, color = Color.White)
                Row {
                    listOf("Spanish", "French", "German").forEach { lang ->
                        Button(
                            onClick = {
                                viewModel.ocrTranslateLanguage.value = lang
                                viewModel.translateOcrText(textResult, lang)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (targetLang == lang) ScannerTealAccent else Color.Transparent,
                                contentColor = if (targetLang == lang) ScannerDarkBackground else Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            modifier = Modifier.padding(horizontal = 2.dp)
                        ) {
                            Text(lang, fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Text result container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                if (isOcrActing) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = ScannerTealAccent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(textResult, color = ScannerSlateGray, textAlign = TextAlign.Center)
                    }
                } else {
                    OutlinedTextField(
                        value = textResult,
                        onValueChange = { viewModel.ocrResultText.value = it },
                        modifier = Modifier.fillMaxSize(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent
                        ),
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Assistant Helper
            Button(
                onClick = {
                    viewModel.aiAssistantQuery.value = textResult
                    viewModel.navigateTo(AppScreen.AiAssistant)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ScannerBluePrimary)
            ) {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Helper")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Query with Gemini AI Assistant")
            }
        }
    }
}

// 8. AI Assistant with Gemini Screen
@Composable
fun AiAssistantScreen(viewModel: ScannerViewModel) {
    val textResult by viewModel.ocrResultText.collectAsStateWithLifecycle()
    val assistantResponse by viewModel.aiAssistantResponse.collectAsStateWithLifecycle()
    val isWorking by viewModel.isAiWorking.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var customPrompt by remember { mutableStateOf("") }

    Scaffold(
        bottomBar = { AppBottomNav(AppScreen.AiAssistant) { viewModel.navigateTo(it) } },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .systemBarsPadding()
        ) {
            Text(
                "Gemini AI Document Assistant",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground
                )
            )
            Text(
                "Process contracts, letters, or handwritten pages using AI intelligence models.",
                fontSize = 11.sp,
                color = ScannerSlateGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Scanned text source metadata header preview
            GlassCard {
                Text(
                    text = "Current Segment Under Audit: ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = ScannerTealAccent
                )
                Text(
                    text = if (textResult.isBlank()) "[No active document selected. Run OCR on scans first!]" else textResult,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Direct interactive quick AI chips action tools panel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Summarize", "Rewrite", "Grammar").forEach { task ->
                    Button(
                        onClick = { viewModel.runAiAssistant(textResult, task) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(task, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Output Terminal screen
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                if (isWorking) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = ScannerTealAccent)
                    }
                } else {
                    LazyColumn {
                        item {
                            Text(
                                text = assistantResponse.ifBlank { "Ask Gemini to Summarize or proofread correct errors." },
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Direct custom prompt manual query entry
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = customPrompt,
                    onValueChange = { customPrompt = it },
                    placeholder = { Text("Ask custom details ...", color = ScannerSlateGray) },
                    textStyle = TextStyle(color = Color.White),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        viewModel.runAiAssistant(textResult + "\n" + customPrompt, "Explain")
                        customPrompt = ""
                    },
                    modifier = Modifier.background(ScannerTealAccent, CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = ScannerDarkBackground)
                }
            }
        }
    }
}

// 9. PDF tools Screen
@Composable
fun PdfToolsScreen(viewModel: ScannerViewModel) {
    val docs by viewModel.filteredDocuments.collectAsStateWithLifecycle()
    val assistantResponse by viewModel.aiAssistantResponse.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val tools = listOf(
        Pair("Image to PDF", Icons.Default.PictureAsPdf),
        Pair("Compress PDF", Icons.Default.Compress),
        Pair("Protect PDF", Icons.Default.Lock),
        Pair("Add Watermark", Icons.Default.WaterDrop),
        Pair("Merge PDF", Icons.Default.AltRoute)
    )

    Scaffold(
        bottomBar = { AppBottomNav(AppScreen.PdfTools) { viewModel.navigateTo(it) } },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .systemBarsPadding()
        ) {
            Text(
                "Document PDF Utilities",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground
                )
            )
            Text(
                "Build electronic documents, compress indexes, watermarks, or password protect layouts.",
                fontSize = 11.sp,
                color = ScannerSlateGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            // PDF Utilities action triggers grid
            LazyRow(modifier = Modifier.fillMaxWidth()) {
                items(tools) { (name, icon) ->
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .size(100.dp)
                            .background(Color(0x1AFFFFFF), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
                            .clickable {
                                if (docs.isEmpty()) {
                                    Toast.makeText(context, "No documents available. Scan a document first!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.triggerPdfAction(name, docs)
                                }
                            }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = icon, contentDescription = name, tint = ScannerTealAccent, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(name, fontSize = 10.sp, color = Color.White, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("PDF Process Status Terminal Log", fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = assistantResponse.ifBlank { "Select an operation above to execute offline assembly..." },
                    color = ScannerTealAccent,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

// 10. Digital Signatures signature Canvas Pad Drawing Screen
@Composable
fun SignatureThumbnail(points: List<Pair<Float, Float>>, strokeColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (points.isNotEmpty()) {
            var minX = Float.MAX_VALUE
            var maxX = Float.MIN_VALUE
            var minY = Float.MAX_VALUE
            var maxY = Float.MIN_VALUE
            points.forEach { (x, y) ->
                if (x < minX) minX = x
                if (x > maxX) maxX = x
                if (y < minY) minY = y
                if (y > maxY) maxY = y
            }
            val widthSig = maxX - minX
            val heightSig = maxY - minY
            
            val scaleX = if (widthSig > 0) size.width * 0.8f / widthSig else 1f
            val scaleY = if (heightSig > 0) size.height * 0.8f / heightSig else 1f
            val scale = minOf(scaleX, scaleY)
            
            val offsetX = size.width * 0.1f - minX * scale
            val offsetY = size.height * 0.1f - minY * scale
            
            for (i in 0 until points.size - 1) {
                val start = Offset(points[i].first * scale + offsetX, points[i].second * scale + offsetY)
                val end = Offset(points[i + 1].first * scale + offsetX, points[i + 1].second * scale + offsetY)
                drawLine(
                    color = strokeColor,
                    start = start,
                    end = end,
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun SignatureScreen(viewModel: ScannerViewModel) {
    val pathPoints = remember { mutableStateListOf<Offset>() }
    val savedSignatures by viewModel.savedSignatures.collectAsStateWithLifecycle()
    val activeDocuments by viewModel.activeDocuments.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    // States for custom positioning and scaling
    var selectedDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    var selectedStamp by remember { mutableStateOf<List<Pair<Float, Float>>?>(null) }
    var signatureScale by remember { mutableStateOf(1.0f) }
    var selectedStrokeColor by remember { mutableStateOf("Classic Black") }
    var stampOffset by remember { mutableStateOf(Offset(0.5f, 0.7f)) }
    
    val isLight = MaterialTheme.colorScheme.background == ScannerBackgroundLight
    
    // Set default document if available
    LaunchedEffect(activeDocuments) {
        if (selectedDoc == null && activeDocuments.isNotEmpty()) {
            selectedDoc = activeDocuments.first()
        }
    }
    
    // Set default active stamp if available
    LaunchedEffect(savedSignatures) {
        if (selectedStamp == null && savedSignatures.isNotEmpty()) {
            selectedStamp = savedSignatures.first()
        }
    }

    Scaffold(
        bottomBar = { AppBottomNav(AppScreen.Signature) { viewModel.navigateTo(it) } },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
                .systemBarsPadding()
        ) {
            // Header
            Text(
                "Electronic Signature Pad",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground
                )
            )
            Text(
                "Draw unique ink signatures and permanently burn them onto your scanned NDA, invoice, or receipt.",
                fontSize = 11.sp,
                color = ScannerSlateGray
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Bento row/grid arrangement for captures
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isLight) Color(0xFFF8FAFC) else Color(0xFF1E293B),
                        RoundedCornerShape(16.dp)
                    )
                    .border(
                        1.dp,
                        if (isLight) Color(0xFFE2E8F0) else Color(0xFF334155),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp)
            ) {
                Text(
                    "DRAW INTUITIVE SIGNATURE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isLight) ScannerBluePrimary else ScannerTealAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // Canvas box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isLight) Color(0xFFF1F5F9) else Color(0xFF0F172A))
                        .border(
                            1.dp,
                            if (isLight) Color(0xFFCBD5E1) else Color(0xFF334155),
                            RoundedCornerShape(12.dp)
                        )
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    pathPoints.add(offset)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    pathPoints.add(change.position)
                                },
                                onDragEnd = {}
                            )
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (pathPoints.size > 1) {
                            for (i in 0 until pathPoints.size - 1) {
                                drawLine(
                                    color = if (isLight) ScannerBluePrimary else ScannerTealAccent,
                                    start = pathPoints[i],
                                    end = pathPoints[i + 1],
                                    strokeWidth = 6f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    if (pathPoints.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "DRAW AND HANDWRITE WITH FINGER/STYLUS",
                                color = ScannerSlateGray.copy(alpha = 0.5f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { pathPoints.clear() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Red.copy(alpha = 0.1f),
                            contentColor = Color.Red
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Clear", fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (pathPoints.isNotEmpty()) {
                                val stroke = pathPoints.toList().map { it.x to it.y }
                                viewModel.savedSignatures.value = savedSignatures + listOf(stroke)
                                selectedStamp = stroke
                                Toast.makeText(context, "New signature stamp captured!", Toast.LENGTH_SHORT).show()
                                pathPoints.clear()
                            } else {
                                Toast.makeText(context, "Please write signature first!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLight) ScannerBluePrimary else ScannerTealAccent,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save Ink Stamp", fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Captures multiple signatures list bento section
            if (savedSignatures.isNotEmpty()) {
                Text(
                    "SAVED HANDWRITING STAMPS:",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(savedSignatures) { sig ->
                        val isSelected = selectedStamp == sig
                        Box(
                            modifier = Modifier
                                .size(width = 110.dp, height = 70.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isLight) Color(0xFFF1F5F9) else Color(0xFF1E293B))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) (if (isLight) ScannerBluePrimary else ScannerTealAccent) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedStamp = sig }
                                .padding(8.dp)
                        ) {
                            SignatureThumbnail(
                                points = sig,
                                strokeColor = if (isLight) ScannerBluePrimary else ScannerTealAccent,
                                modifier = Modifier.fillMaxSize()
                            )
                            
                            // Delete button
                            IconButton(
                                onClick = {
                                    if (savedSignatures.size > 1) {
                                        viewModel.savedSignatures.value = savedSignatures.filter { it != sig }
                                        if (selectedStamp == sig) {
                                            selectedStamp = savedSignatures.firstOrNull { it != sig }
                                        }
                                        Toast.makeText(context, "Stamp deleted", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Must keep at least one signature", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(18.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Stamp",
                                    tint = Color.Red.copy(alpha = 0.7f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Select Target Document Section
            Text(
                "CHOOSE SCANNED DOCUMENT TO STAMP:",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (activeDocuments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .background(
                            if (isLight) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                            RoundedCornerShape(8.dp)
                        )
                        .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No documents scanned yet. Preloaded sandbox will be signed.", color = ScannerSlateGray, fontSize = 11.sp)
                }
            } else {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(activeDocuments) { doc ->
                        val isSelected = selectedDoc?.id == doc.id
                        Box(
                            modifier = Modifier
                                .width(150.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) (if (isLight) ScannerBluePrimary.copy(alpha = 0.12f) else ScannerTealAccent.copy(alpha = 0.15f)) else (if (isLight) Color(0xFFF8FAFC) else Color(0xFF1E293B)))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) (if (isLight) ScannerBluePrimary else ScannerTealAccent) else (if (isLight) Color(0xFFE2E8F0) else Color(0xFF334155)),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedDoc = doc }
                                .padding(10.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = "doc",
                                        tint = if (isLight) ScannerBluePrimary else ScannerTealAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        doc.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Pages: ${doc.pageCount}", fontSize = 9.sp, color = ScannerSlateGray)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Signature PDF Stamp Placement Sandbox
            Text(
                "TAP OR DRAG TO PLACE SIGNATURE OVERLAY:",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        1.dp,
                        if (isLight) Color(0xFFCBD5E1) else Color(0xFF334155),
                        RoundedCornerShape(12.dp)
                    )
                    .background(Color.White)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val relX = (offset.x / size.width).coerceIn(0.01f, 0.99f)
                            val relY = (offset.y / size.height).coerceIn(0.01f, 0.99f)
                            stampOffset = Offset(relX, relY)
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val relX = (change.position.x / size.width).coerceIn(0.01f, 0.99f)
                            val relY = (change.position.y / size.height).coerceIn(0.01f, 0.99f)
                            stampOffset = Offset(relX, relY)
                        }
                    }
            ) {
                // Background Document Render
                if (selectedDoc?.imagePath != null) {
                    val bitmap = remember(selectedDoc) {
                        try {
                            BitmapFactory.decodeFile(selectedDoc!!.imagePath)
                        } catch (e: Exception) {
                            null
                        }
                    }
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Document preview to sign",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFFAFAFA)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("STANDARD NDA AGREEMENT CONTRACT", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // preloaded document visual simulation
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("MUTUAL NDA AGREEMENT FOR OUTSOURCING", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "This mutual proprietary representation agreement establishes a collaborative, fully encrypted digital audit workflow on local offline database nodes. Both representative parties agree to authorize instant vector-drawn handwriting stamps.",
                                fontSize = 8.sp,
                                color = Color.DarkGray,
                                lineHeight = 11.sp
                            )
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFE2E8F0), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text("OFFLINE AUDIT", fontSize = 7.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("AI Scanner Corporate Guest Client", fontSize = 7.sp, color = Color.Gray)
                            }
                            
                            Box(
                                modifier = Modifier
                                    .size(width = 90.dp, height = 35.dp)
                                    .border(1.dp, Color.Red, RoundedCornerShape(4.dp))
                                    .background(Color(0x11FF0000)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("STAMP FIELD", fontSize = 8.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Selected Signature Overlay Preview
                val activeStamp = selectedStamp ?: (if (savedSignatures.isNotEmpty()) savedSignatures.first() else null)
                if (activeStamp != null) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        var minX = Float.MAX_VALUE
                        var maxX = Float.MIN_VALUE
                        var minY = Float.MAX_VALUE
                        var maxY = Float.MIN_VALUE
                        activeStamp.forEach { (x, y) ->
                            if (x < minX) minX = x
                            if (x > maxX) maxX = x
                            if (y < minY) minY = y
                            if (y > maxY) maxY = y
                        }
                        val wSig = maxX - minX
                        val hSig = maxY - minY
                        val cSigX = minX + wSig / 2f
                        val cSigY = minY + hSig / 2f
                        
                        val absX = stampOffset.x * size.width
                        val absY = stampOffset.y * size.height
                        
                        val paintColor = when (selectedStrokeColor) {
                            "Classic Black" -> Color.Black
                            "Ink Blue" -> Color(0xFF0F4C81)
                            "Crimson Red" -> Color(0xFFD9383A)
                            else -> ScannerTealAccent
                        }
                        
                        for (i in 0 until activeStamp.size - 1) {
                            val start = Offset(
                                (activeStamp[i].first - cSigX) * signatureScale + absX,
                                (activeStamp[i].second - cSigY) * signatureScale + absY
                            )
                            val end = Offset(
                                (activeStamp[i + 1].first - cSigX) * signatureScale + absX,
                                (activeStamp[i + 1].second - cSigY) * signatureScale + absY
                            )
                            drawLine(
                                color = paintColor,
                                start = start,
                                end = end,
                                strokeWidth = 5f * signatureScale,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Controls Column
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isLight) Color(0xFFF8FAFC) else Color(0xFF1E293B),
                        RoundedCornerShape(16.dp)
                    )
                    .border(
                        1.dp,
                        if (isLight) Color(0xFFE2E8F0) else Color(0xFF334155),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(14.dp)
            ) {
                // Stroke Color Selection
                Text("STROKE INK COLOR:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ScannerSlateGray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Classic Black", "Ink Blue", "Crimson Red").forEach { col ->
                        val isSel = selectedStrokeColor == col
                        Button(
                            onClick = { selectedStrokeColor = col },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSel) (if (isLight) ScannerBluePrimary else ScannerTealAccent) else (if (isLight) Color(0xFFE2E8F0) else Color(0xFF334155)),
                                contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(col, fontSize = 10.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scale slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SIGNATURE SCALE SIZING:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ScannerSlateGray)
                    Text(String.format("%.1fx", signatureScale), fontSize = 11.sp, color = if (isLight) ScannerBluePrimary else ScannerTealAccent, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = signatureScale,
                    onValueChange = { signatureScale = it },
                    valueRange = 0.5f..2.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = if (isLight) ScannerBluePrimary else ScannerTealAccent,
                        activeTrackColor = if (isLight) ScannerBluePrimary else ScannerTealAccent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main execution button
            Button(
                onClick = {
                    val activeStamp = selectedStamp ?: (if (savedSignatures.isNotEmpty()) savedSignatures.first() else null)
                    if (activeStamp == null) {
                        Toast.makeText(context, "Please capture or select an ink stamp signature above!", Toast.LENGTH_SHORT).show()
                    } else {
                        val finalDoc = selectedDoc ?: (if (activeDocuments.isNotEmpty()) activeDocuments.first() else null)
                        val colorInt = when (selectedStrokeColor) {
                            "Classic Black" -> android.graphics.Color.BLACK
                            "Ink Blue" -> android.graphics.Color.parseColor("#0F4C81")
                            "Crimson Red" -> android.graphics.Color.parseColor("#D9383A")
                            else -> android.graphics.Color.BLACK
                        }
                        
                        if (finalDoc != null) {
                            viewModel.burnSignatureToDocument(
                                doc = finalDoc,
                                strokePoints = activeStamp,
                                relativeX = stampOffset.x,
                                relativeY = stampOffset.y,
                                scaleFactor = signatureScale,
                                strokeColor = colorInt
                            )
                            Toast.makeText(context, "Document signed and published securely!", Toast.LENGTH_LONG).show()
                            viewModel.navigateTo(AppScreen.Dashboard)
                        } else {
                            // Demo simulation message
                            Toast.makeText(context, "Preview Template Signed! Scan documents to apply to real files.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF10B981),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("apply_signature_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Publish", modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SIGN & MERGE INTO DOCUMENT", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// 11. Object Counter Screen
@Composable
fun ObjectCounterScreen(viewModel: ScannerViewModel) {
    val isRunning by viewModel.isCounterRunning.collectAsStateWithLifecycle()
    val outputText by viewModel.counterOutputText.collectAsStateWithLifecycle()
    val hotspots by viewModel.countedObjectsHighlights.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Activity picker launcher for gallery counting
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                if (bitmap != null) {
                    viewModel.detectAndCountObjects(bitmap)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error decoding image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    BlueGradientBg(modifier = Modifier.testTag("object_counter_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .systemBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.Dashboard) }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("AI Object Counter Scanner", fontWeight = FontWeight.Bold, color = Color.White)
                IconButton(onClick = {
                    val mockImg = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
                    viewModel.detectAndCountObjects(mockImg)
                }) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset Demo", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Highlight View Container Box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF070E1B), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(12.dp))
            ) {
                // Interactive circles overlaid on hotspots
                if (isRunning) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = ScannerTealAccent)
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Background template canvas
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Circular radar bounds scanning line loops representation
                            drawCircle(
                                color = ScannerTealAccent.copy(alpha = 0.1f),
                                radius = size.minDimension / 3f,
                                style = Stroke(width = 2f)
                            )
                        }

                        // Interactive numbered overlays
                        hotspots.forEach { (point, index) ->
                            val left = point.first
                            val top = point.second
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .offset(x = 100.dp * (left - 0.5f) * 2f, y = 140.dp * (top - 0.5f) * 2f)
                                    .size(34.dp)
                                    .background(ScannerTealAccent.copy(alpha = 0.8f), CircleShape)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(index, fontSize = 11.sp, color = ScannerDarkBackground, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (hotspots.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(imageVector = Icons.Default.FilterCenterFocus, contentDescription = "Counter logo", tint = ScannerSlateGray, modifier = Modifier.size(56.dp))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Analyze document objects", color = ScannerSlateGray)
                                    Text("Upload an image of tools, items, or rows of signatures.", fontSize = 11.sp, color = ScannerSlateGray)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Core Log Box
            Box(
                modifier = Modifier
                    .height(140.dp)
                    .fillMaxWidth()
                    .background(Color(0x11FFFFFF), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                LazyColumn {
                    item {
                        Text(
                            text = if (isRunning) "Wait AI computation analysis..." else outputText.ifBlank { "Count output terminal highlights ready." },
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { galleryLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ScannerTealAccent, contentColor = ScannerDarkBackground)
            ) {
                Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = "Import image")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Upload Image to Count Pages/Objects")
            }
        }
    }
}

// 12. Profile Screen
@Composable
fun ProfileScreen(viewModel: ScannerViewModel) {
    val email by viewModel.userEmail.collectAsStateWithLifecycle()
    val isPremiumUser by viewModel.isPremium.collectAsStateWithLifecycle()
    val cloudLogs by viewModel.cloudSyncLog.collectAsStateWithLifecycle()
    val selectedCloud by viewModel.selectedCloudProvider.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = { AppBottomNav(AppScreen.Profile) { viewModel.navigateTo(it) } },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            val isLight = MaterialTheme.colorScheme.background == ScannerBackgroundLight
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .background(if (isLight) ScannerBluePrimary else ScannerTealAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(email.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("AI Scanner Corporate Guest", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, fontSize = 18.sp)
                    Text(email, color = ScannerSlateGray, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Subscription active status card
            GlassCard(
                onClick = { viewModel.navigateTo(AppScreen.Subscription) }
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Active License State:", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 11.sp)
                        Text(if (isPremiumUser) "PREMIUM PRO MAX UNLOCKED" else "FREE GUEST LICENSE", fontWeight = FontWeight.Bold, color = if (isLight) ScannerBluePrimary else ScannerTealAccent, fontSize = 14.sp)
                    }
                    if (!isPremiumUser) {
                        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Upgrade", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Cloud Directory Backups Integrations", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            // Google Drive, Dropbox, OneDrive Tabs
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Google Drive", "Dropbox", "OneDrive").forEach { p ->
                    Button(
                        onClick = {
                            viewModel.selectedCloudProvider.value = p
                            viewModel.runCloudBackup()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedCloud == p) (if (isLight) ScannerBluePrimary else ScannerTealAccent) else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (selectedCloud == p) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(p, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cloud Synchronization log console
            Text("Sync History Logs:", fontSize = 12.sp, color = ScannerSlateGray)
            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                cloudLogs.forEach { log ->
                    Text("• $log", fontSize = 11.sp, color = if (isLight) ScannerBluePrimary else ScannerTealAccent, modifier = Modifier.padding(vertical = 2.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    viewModel.isLoggedIn.value = false
                    viewModel.navigateTo(AppScreen.Login)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.2f), contentColor = Color.Red),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Logout Account")
            }
        }
    }
}

// 13. Subscription Screen
@Composable
fun SubscriptionScreen(viewModel: ScannerViewModel) {
    Scaffold(
        containerColor = ScannerDarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.Dashboard) }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .background(ScannerTealAccent.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .align(Alignment.CenterHorizontally)
                ) {
                    Icon(imageVector = Icons.Default.WorkspacePremium, contentDescription = "Prem", tint = ScannerTealAccent, modifier = Modifier.size(56.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "AI Scanner Pro Premium",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Unlock elite features and intelligence models.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = ScannerSlateGray,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(32.dp))

                val perks = listOf(
                    "UNLIMITED AI Handwriting Scanning OCR",
                    "Full PDF compilation, watermarking and protective locks",
                    "Google Drive, OneDrive & Dropbox Auto Synchronization",
                    "Remove all advertisement banners in Dashboard completely",
                    "Gemini powered AI translation and summaries"
                )

                perks.forEach { perk ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Check", tint = ScannerTealAccent, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(perk, color = Color.White, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Subscription Plan Boxes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0x11FFFFFF))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Monthly Plan", fontWeight = FontWeight.Bold, color = Color.White)
                            Text("$4.99 / m", color = ScannerTealAccent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Cancel anytime", fontSize = 10.sp, color = ScannerSlateGray)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(2.dp, ScannerTealAccent, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0x2200D2FF))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Yearly Plan", fontWeight = FontWeight.Bold, color = Color.White)
                            Text("$29.99 / y", color = ScannerTealAccent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Save 50% Best Value", fontSize = 10.sp, color = ScannerSlateGray)
                        }
                    }
                }
            }

            Column {
                Button(
                    onClick = {
                        viewModel.isPremium.value = true
                        viewModel.showBannerAds.value = false // Remove ADS globally
                        Toast.makeText(viewModel.getApplication(), "Premium Access Activated!", Toast.LENGTH_LONG).show()
                        viewModel.navigateTo(AppScreen.Dashboard)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("subscribe_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ScannerBluePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Unlock Core Premium License", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Usage terms apply. Charges processed through standard Google Play Billing systems.",
                    fontSize = 10.sp,
                    color = ScannerSlateGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// 14. Settings Screen
@Composable
fun SettingsScreen(viewModel: ScannerViewModel) {
    val pinValue by viewModel.appLockPin.collectAsStateWithLifecycle()
    val isDarkState by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BlueGradientBg(modifier = Modifier.testTag("settings_screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .systemBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.Dashboard) }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text("App Preferences & Configuration", fontWeight = FontWeight.Bold, color = Color.White, style = MaterialTheme.typography.titleLarge)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Theme Controls", color = ScannerTealAccent, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x11FFFFFF), RoundedCornerShape(8.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Force Premium Obsidian Dark Mode Theme", color = Color.White)
                Switch(
                    checked = isDarkState,
                    onCheckedChange = { viewModel.setDarkMode(it) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Encrypted Application Security Lock", color = ScannerTealAccent, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x11FFFFFF), RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Text("PIN Lock Authentication", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Secure scanner index cache logs with biometric locks.", fontSize = 11.sp, color = ScannerSlateGray)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pinValue,
                    onValueChange = {
                        if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                            viewModel.appLockPin.value = it
                        }
                    },
                    label = { Text("4-Digit PIN Lock Code") },
                    textStyle = TextStyle(color = Color.White),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("Enter digital key", color = ScannerSlateGray) },
                    modifier = Modifier.fillMaxWidth().testTag("app_pin_input")
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text("Gemini Credentials System Info", color = ScannerTealAccent, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x22FFFFFF), RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Text("Server-Side AI API Node Configuration:", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    Text("Workspace variables configured safely through BuildConfig metadata fields.", color = ScannerSlateGray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("ACTIVE ENGINE: GEMINI 3.5 FLASH", color = ScannerTealAccent, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                }
            }
        }
    }
}
