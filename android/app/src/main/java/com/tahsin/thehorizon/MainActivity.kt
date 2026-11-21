package com.tahsin.thehorizon

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.activity.ComponentActivity
import coil.compose.AsyncImage
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

private val Ink = Color(0xFF100B1D)
private val Violet = Color(0xFF9B72FF)
private val Lilac = Color(0xFFD6C4FF)
private val Glass = Color(0xCC211735)
private val Muted = Color(0xFFB8AACD)


private data class HorizonPalette(
    val id: String,
    val name: String,
    val subtitle: String,
    val backdrop: Color,
    val overlayTop: Color,
    val overlayMid: Color,
    val overlayBottom: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentDeep: Color,
    val highlight: Color,
    val muted: Color,
    val panelTop: Color,
    val panelMid: Color,
    val panelBottom: Color,
    val border: Color,
    val nav: Color,
    val selected: Color,
    val danger: Color,
    val glow: Color,
    val cornerRadius: Int
)

private val HorizonThemes = listOf(
    HorizonPalette("cosmic_violet", "Cosmic Glass", "Violet nebula", Color(0xFF100B1D), Color(0xCC10091D), Color(0xAA160D28), Color(0xE6100B1D), Color(0xFF9B72FF), Color(0xFFD6C4FF), Color(0xFF5231A0), Color(0xFFE5D8FF), Color(0xFFB8AACD), Color(0xE62D1D49), Color(0xD91D1433), Color(0xE626193F), Color(0x66D6C4FF), Color(0xE9161028), Color(0x553F2B67), Color(0xFFFF8CBA), Color(0xFF9B72FF), 26),
    HorizonPalette("aurora_blue", "Aurora Blue", "Midnight blue glow", Color(0xFF07111F), Color(0xCC07111F), Color(0xAA0C2140), Color(0xE607101D), Color(0xFF398BFF), Color(0xFFB9DEFF), Color(0xFF174E9B), Color(0xFFE2F2FF), Color(0xFF9DB8D4), Color(0xE6173556), Color(0xD9102946), Color(0xE61C3E63), Color(0x66398BFF), Color(0xE9091B31), Color(0x554078B8), Color(0xFFFF8295), Color(0xFF398BFF), 24),
    HorizonPalette("discord_ember", "Discord Ember", "Red / black / white", Color(0xFF08090D), Color(0xEE08090D), Color(0xDD171015), Color(0xF208090D), Color(0xFFFF454F), Color(0xFFFFD9DC), Color(0xFF8E1825), Color(0xFFFFFFFF), Color(0xFFB8B8C2), Color(0xF02A171D), Color(0xED19151B), Color(0xF021171E), Color(0x66FF454F), Color(0xF00D0D12), Color(0x55A72D3A), Color(0xFFFF626C), Color(0xFFFF303F), 20),
    HorizonPalette("emerald_matrix", "Emerald Matrix", "Deep green glass", Color(0xFF07130F), Color(0xCC07130F), Color(0xAA0D2B20), Color(0xE607120E), Color(0xFF27C98B), Color(0xFFB5FFE0), Color(0xFF126B4A), Color(0xFFE2FFF2), Color(0xFF9EC8B5), Color(0xE6174735), Color(0xD9103327), Color(0xE61B3F30), Color(0x6627C98B), Color(0xE9092119), Color(0x55408D6E), Color(0xFFFF8C8C), Color(0xFF27C98B), 24),
    HorizonPalette("rose_eclipse", "Rose Eclipse", "Soft crimson glow", Color(0xFF180A13), Color(0xCC180A13), Color(0xAA321124), Color(0xE6140810), Color(0xFFEF5C9B), Color(0xFFFFC6DD), Color(0xFF8E2858), Color(0xFFFFEAF3), Color(0xFFD0AABD), Color(0xE63E1C32), Color(0xD9271425), Color(0xE6341930), Color(0x66EF5C9B), Color(0xE91D0D18), Color(0x555E2B48), Color(0xFFFF8998), Color(0xFFEF5C9B), 28),
    HorizonPalette("solar_gold", "Solar Gold", "Warm obsidian", Color(0xFF151008), Color(0xCC151008), Color(0xAA30220C), Color(0xE6120D07), Color(0xFFE5A83B), Color(0xFFFFE8B1), Color(0xFF85591B), Color(0xFFFFF4D9), Color(0xFFC9B98F), Color(0xE63B2D16), Color(0xD9272012), Color(0xE6342916), Color(0x66E5A83B), Color(0xE91C160B), Color(0x555A451D), Color(0xFFFF9878), Color(0xFFE5A83B), 22),
    HorizonPalette("arctic_cyan", "Arctic Cyan", "Ice cyan glass", Color(0xFF071316), Color(0xCC071316), Color(0xAA0C2A31), Color(0xE6061114), Color(0xFF38D6D6), Color(0xFFBDFBFF), Color(0xFF176B78), Color(0xFFE5FFFF), Color(0xFF9FC9CB), Color(0xE6173F47), Color(0xD9103037), Color(0xE61B3940), Color(0x6638D6D6), Color(0xE9082025), Color(0x55407E85), Color(0xFFFF8998), Color(0xFF38D6D6), 24),
    HorizonPalette("mono_stealth", "Mono Stealth", "Black and silver", Color(0xFF090A0D), Color(0xEE090A0D), Color(0xDD20232A), Color(0xF208090B), Color(0xFFBFC5D0), Color(0xFFFFFFFF), Color(0xFF5C6472), Color(0xFFFFFFFF), Color(0xFF9DA4B0), Color(0xF02A2E37), Color(0xED191C23), Color(0xF021242C), Color(0x66D3D9E4), Color(0xF00D0F14), Color(0x55616B7E), Color(0xFFFF8790), Color(0xFFBFC5D0), 18)
)

private val LocalHorizonPalette = compositionLocalOf { HorizonThemes.first() }


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HorizonRoot() }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }
    }
}


@Composable
private fun HorizonRoot() {
    var showSplash by remember { mutableStateOf(true) }
    var showSplashContent by remember { mutableStateOf(false) }
    val splashTransition = rememberInfiniteTransition(label = "horizon-splash-glow")
    val splashGlow by splashTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.68f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "horizon-splash-glow-alpha"
    )

    LaunchedEffect(Unit) {
        showSplashContent = true
        delay(3200)
        showSplash = false
    }

    if (showSplash) {
        Box(modifier = Modifier.fillMaxSize()) {

            Image(
                painter = painterResource(R.drawable.horizon_splash),
                contentDescription = "Horizon cosmic background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xCC080511),
                                Color(0x55200F3A),
                                Color(0xEE080511)
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visible = showSplashContent,
                    enter = fadeIn(animationSpec = tween(1100)) +
                        slideInVertically(
                            initialOffsetY = { it / 3 },
                            animationSpec = tween(1100)
                        )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.the_horizon),
                            contentDescription = "The Horizon logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(154.dp)
                                .shadow(
                                    30.dp,
                                    CircleShape,
                                    ambientColor = Violet.copy(alpha = splashGlow),
                                    spotColor = Lilac.copy(alpha = splashGlow)
                                )
                                .background(Color(0xFF100B1D), CircleShape)
                                .graphicsLayer {
                                    val pulse = 0.985f + splashGlow * 0.025f
                                    scaleX = pulse
                                    scaleY = pulse
                                }
                                .border(
                                    2.dp,
                                    Brush.linearGradient(
                                        listOf(Lilac, Violet, Color.White)
                                    ),
                                    CircleShape
                                )
                        )

                        Spacer(Modifier.height(28.dp))

                        Text(
                            "THE HORIZON",
                            color = Color.White,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 4.sp
                        )

                        Spacer(Modifier.height(14.dp))

                        Text(
                            "XENIOS IS WELCOMING YOU",
                            color = Lilac,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }
        }
    } else {
        HorizonApp()
    }
}

@Composable
private fun HorizonApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val api = remember { HorizonApi(context) }
    val scope = rememberCoroutineScope()
    var profile by remember { mutableStateOf<Profile?>(null) }
    var people by remember { mutableStateOf<List<Profile>>(emptyList()) }
    var requests by remember { mutableStateOf<List<FriendRequest>>(emptyList()) }
    var friends by remember { mutableStateOf<List<Profile>>(emptyList()) }
    var selectedChat by remember { mutableStateOf<Profile?>(null) }
    var conversationId by remember { mutableStateOf<String?>(null) }
    var chatMessages by remember { mutableStateOf<List<HorizonApi.ChatMessage>>(emptyList()) }
    var orinConversationId by remember { mutableStateOf<String?>(null) }
    var draft by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(0) }
    var editingProfile by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("A calmer place to connect.") }
    var viewingProfile by remember { mutableStateOf<Profile?>(null) }
    var bioDraft by remember { mutableStateOf("") }
    var displayNameDraft by remember { mutableStateOf("") }
    var nicknameDraft by remember { mutableStateOf("") }
    var locationDraft by remember { mutableStateOf("") }
    var relationshipDraft by remember { mutableStateOf("") }
    var contactDraft by remember { mutableStateOf("") }
    var imageUploadTarget by remember { mutableStateOf("avatar") }
    var compactUi by remember { mutableStateOf(context.getSharedPreferences("horizon_appearance", 0).getBoolean("compact_ui", false)) }
    var wallpaperStyle by remember { mutableIntStateOf(context.getSharedPreferences("horizon_appearance", 0).getInt("wallpaper_style", 0)) }
    val appearancePrefs = remember { context.getSharedPreferences("horizon_appearance", 0) }
    var selectedThemeId by remember { mutableStateOf(appearancePrefs.getString("theme_id", "cosmic_violet") ?: "cosmic_violet") }
    var themeTransitionStage by remember { mutableIntStateOf(0) }
    val palette = HorizonThemes.firstOrNull { it.id == selectedThemeId } ?: HorizonThemes.first()
    val infiniteGlow = rememberInfiniteTransition(label = "horizon-glow")
    val glowDrift by infiniteGlow.animateFloat(
        initialValue = -34f,
        targetValue = 34f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow-drift"
    )
    val glowOpacity by infiniteGlow.animateFloat(
        initialValue = 0.10f,
        targetValue = 0.24f,
        animationSpec = infiniteRepeatable(tween(7000), RepeatMode.Reverse),
        label = "glow-opacity"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (themeTransitionStage == 1) 0.12f else 1f,
        animationSpec = tween(420),
        label = "theme-content-alpha"
    )

    fun chooseTheme(next: HorizonPalette) {
        if (next.id == selectedThemeId || themeTransitionStage != 0) return
        scope.launch {
            themeTransitionStage = 1
            delay(620)
            selectedThemeId = next.id
            appearancePrefs.edit().putString("theme_id", next.id).apply()
            themeTransitionStage = 2
            delay(1050)
            themeTransitionStage = 0
        }
    }
    LaunchedEffect(profile?.id) {
        val current = profile ?: return@LaunchedEffect
        bioDraft = current.bio
        displayNameDraft = current.displayName
        nicknameDraft = current.nickname
        locationDraft = current.location
        relationshipDraft = current.relationshipStatus
        contactDraft = try { api.getPrivateContact(current.id) } catch (_: Exception) { "" }
    }

    fun uploadProfileMedia(uri: Uri) {
        val current = profile ?: return
        val target = imageUploadTarget
        scope.launch {
            busy = true
            try {
                api.uploadProfileImage(current.id, uri, target)
                profile = api.getProfile(current.id)
                message = if (target == "avatar") "Profile photo updated." else "Cover photo updated."
            } catch (e: Exception) {
                message = e.message ?: "Could not upload image."
            } finally {
                busy = false
            }
        }
    }

    // Upload the gallery URI directly for stability. Cropping will be reintroduced
    // with an in-app crop UI that does not launch a third-party crop activity.
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) uploadProfileMedia(uri)
    }

    fun refreshHome(current: Profile) {
        scope.launch {
            try {
                people = api.getPeople().filter { it.id != current.id }
                requests = api.getIncomingRequests(current.id)
                friends = api.getAcceptedFriends()
            } catch (e: Exception) {
                message = e.message ?: "Could not refresh. Check your connection."
            }
        }
    }

    LaunchedEffect(Unit) {
        busy = true
        try {
            val saved = api.restoreProfile()
            if (saved != null) {
                profile = saved
                refreshHome(saved)
            }
        } catch (_: Exception) {
            api.signOut()
        } finally {
            busy = false
        }
    }

    LaunchedEffect(profile?.userId) {
        val currentProfile = profile ?: return@LaunchedEffect

        com.google.firebase.messaging.FirebaseMessaging
            .getInstance()
            .token
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val fcmToken = task.result
                    scope.launch {
                        try {
                            api.registerPushToken(currentProfile.userId, fcmToken)
                        } catch (_: Exception) {
                            // Push registration must not interrupt sign-in.
                        }
                    }
                }
            }
    }

    // Keep the active conversation fresh while the chat screen is open.
    // Leaving the chat cancels this polling loop automatically.
    LaunchedEffect(conversationId) {
        val activeConversation = conversationId ?: return@LaunchedEffect
        while (true) {
            delay(2500)
            try {
                val latestMessages = api.getMessages(activeConversation)
                if (conversationId == activeConversation) {
                    chatMessages = latestMessages
                }
            } catch (_: Exception) {
                // Temporary network failures should not interrupt the chat.
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            secondary = palette.highlight,
            background = palette.backdrop,
            surface = palette.panelMid,
            onSurface = Color.White,
            error = palette.danger
        )
    ) {
        CompositionLocalProvider(LocalHorizonPalette provides palette) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(if (wallpaperStyle == 0) R.drawable.cosmic_nebula else R.drawable.horizon_splash),
                contentDescription = "Cosmic Horizon wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(palette.overlayTop, palette.overlayMid, palette.overlayBottom)
                        )
                    )
            )

            Box(
                modifier = Modifier.align(Alignment.TopStart).offset(x = glowDrift.dp, y = 72.dp).size(330.dp)
                    .background(Brush.radialGradient(listOf(palette.glow.copy(alpha = glowOpacity), Color.Transparent)), CircleShape)
            )
            Box(
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-glowDrift).dp, y = (-42).dp).size(270.dp)
                    .background(Brush.radialGradient(listOf(palette.glow.copy(alpha = glowOpacity * 0.72f), Color.Transparent)), CircleShape)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = contentAlpha }
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = if (compactUi) 12.dp else 18.dp, vertical = if (compactUi) 8.dp else 12.dp)
                    .then(
                        if (profile == null) {
                            Modifier
                                .verticalScroll(rememberScrollState())
                                .imePadding()
                        } else Modifier
                    )
            ) {
                if (profile != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(18.dp, CircleShape)
                            .background(Brush.linearGradient(listOf(palette.accent, palette.accentDeep)), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.the_horizon),
                            contentDescription = "The Horizon logo",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("THE HORIZON", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                        Text("your world, a little closer", color = palette.muted, fontSize = 11.sp)
                    }
                    }
                }

                Spacer(Modifier.height(22.dp))

                if (profile == null) {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(850)) + slideInVertically(
                            initialOffsetY = { it / 4 },
                            animationSpec = tween(850)
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(94.dp)
                                    .shadow(
                                        28.dp,
                                        CircleShape,
                                        ambientColor = palette.accent.copy(alpha = 0.55f),
                                        spotColor = palette.highlight.copy(alpha = 0.65f)
                                    )
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0xFFB99AFF),
                                                Color(0xFF7043C5),
                                                Color(0xFF281747)
                                            )
                                        ),
                                        CircleShape
                                    )
                                    .border(
                                        1.5.dp,
                                        Brush.linearGradient(
                                            listOf(Color.White, palette.highlight, palette.accent)
                                        ),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.the_horizon),
                                    contentDescription = "The Horizon",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(78.dp)
                                        .clip(CircleShape)
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "THE HORIZON",
                                color = Color.White,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 3.sp
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "Connect  •  Chat  •  Belong",
                                color = palette.highlight,
                                fontSize = 12.sp,
                                letterSpacing = 1.sp
                            )
                            Spacer(Modifier.height(22.dp))
                        }
                    }

                    val createTabColor by animateColorAsState(
                        targetValue = if (isRegister) palette.accent else Color(0x44251A3D),
                        animationSpec = tween(250),
                        label = "createTabColor"
                    )
                    val signInTabColor by animateColorAsState(
                        targetValue = if (!isRegister) palette.accent else Color(0x44251A3D),
                        animationSpec = tween(250),
                        label = "signInTabColor"
                    )

                    GlassPanel {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    isRegister = true
                                    message = "A calmer place to connect."
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(13.dp),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = createTabColor,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Create account", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    isRegister = false
                                    message = "Welcome back to Horizon."
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(13.dp),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = signInTabColor,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Sign in", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            if (isRegister) "Find your people." else "Welcome back.",
                            fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (isRegister) "Create your Horizon account to get started."
                            else "Sign in and pick up where you left off.",
                            color = palette.muted, fontSize = 14.sp
                        )
                        Spacer(Modifier.height(20.dp))
                        AnimatedVisibility(
                            visible = isRegister,
                            enter = fadeIn(tween(350)) +
                                slideInVertically(
                                    initialOffsetY = { it / 5 },
                                    animationSpec = tween(350)
                                ),
                            exit = fadeOut(tween(220)) +
                                slideOutVertically(
                                    targetOffsetY = { it / 6 },
                                    animationSpec = tween(220)
                                )
                        ) {
                            Column {
                                HorizonField(username, { username = it }, "Username", false)
                                Spacer(Modifier.height(10.dp))
                                HorizonField(displayName, { displayName = it }, "Display name (optional)", false)
                                Spacer(Modifier.height(10.dp))
                            }
                        }
                        HorizonField(email, { email = it }, "Email", false, KeyboardType.Email)
                        Spacer(Modifier.height(10.dp))
                        HorizonField(password, { password = it }, "Password", true)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    busy = true
                                    message = ""
                                    try {
                                        val result = if (isRegister) {
                                            api.signUp(email.trim(), password, username.trim(), displayName.trim())
                                        } else {
                                            api.signIn(email.trim(), password)
                                        }
                                        if (result == null) {
                                            message = "Account created. Check your email to confirm, then sign in."
                                            isRegister = false
                                        } else {
                                            profile = result
                                            refreshHome(result)
                                            message = "Welcome to The Horizon, @${result.username}."
                                        }
                                    } catch (e: Exception) {
                                        message = e.message ?: "Something went wrong."
                                    } finally {
                                        busy = false
                                    }
                                }
                            },
                            enabled = !busy && email.contains("@") && password.length >= 6 &&
                                (!isRegister || username.matches(Regex("[A-Za-z0-9_]{3,20}"))),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .shadow(14.dp, RoundedCornerShape(16.dp), ambientColor = palette.accent.copy(alpha = 0.35f), spotColor = palette.accent.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = Color.White,
                                disabledContainerColor = palette.panelBottom,
                                disabledContentColor = palette.muted
                            )
                            ) {
                            if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            else Text(if (isRegister) "Create account" else "Sign in", fontWeight = FontWeight.Bold)
                        }
                        AnimatedVisibility(
                            visible = message.isNotBlank(),
                            enter = fadeIn(tween(250)) + slideInVertically(
                                initialOffsetY = { it / 3 },
                                animationSpec = tween(250)
                            ),
                            exit = fadeOut(tween(180)) + slideOutVertically(
                                targetOffsetY = { it / 4 },
                                animationSpec = tween(180)
                            )
                        ) {
                            Text(
                                message,
                                color = when {
                                    message.contains("error", true) ||
                                        message.contains("invalid", true) ||
                                        message.contains("failed", true) -> Color(0xFFFF9ABD)
                                    message.startsWith("Account created") ||
                                        message.startsWith("Welcome to") -> Color(0xFF9FE8C5)
                                    else -> palette.muted
                                },
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(650)) + slideInVertically(
                            initialOffsetY = { it / 3 },
                            animationSpec = tween(650)
                        )
                    ) {
                        Text(
                            "PRIVATE BY DESIGN  •  BUILT FOR REAL CONNECTIONS",
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFFAA98C5),
                            fontSize = 9.sp,
                            letterSpacing = 1.1.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val me = profile!!
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                when (tab) {
                                    0 -> "Discover"
                                    1 -> "Friend requests"
                                    2 -> if (selectedChat == null) "Messages" else "Conversation"
                                    3 -> "Your profile"
                                    else -> "ORIN AI"
                                },
                                color = Color.White,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                when (tab) {
                                    0 -> "Find people in your Horizon."
                                    1 -> "${requests.size} pending requests"
                                    2 -> "Your conversations, all in one place."
                                    3 -> "Your identity across Horizon."
                                    else -> "Your personal AI inside The Horizon."
                                },
                                color = palette.muted,
                                fontSize = 12.sp
                            )
                        }
                        TextButton(onClick = { refreshHome(me) }) {
                            Text("↻", color = palette.highlight, fontSize = 22.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (viewingProfile != null) {
                        val viewed = viewingProfile!!
                        GlassPanel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { viewingProfile = null }) { Text("← Back", color = palette.highlight) }
                                Spacer(Modifier.weight(1f))
                                Text("HORIZON PROFILE", color = palette.highlight, fontSize = 10.sp, letterSpacing = 1.4.sp)
                            }
                            Spacer(Modifier.height(12.dp))
                            if (viewed.coverUrl.isNotBlank()) {
                                AsyncImage(model = viewed.coverUrl, contentDescription = "Cover photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)))
                                Spacer(Modifier.height(12.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GlowAvatar(viewed.username, 76, viewed.avatarUrl)
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(viewed.displayName.ifBlank { viewed.username }, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                    Text("@${viewed.username}", color = palette.highlight, fontSize = 13.sp)
                                    if (viewed.nickname.isNotBlank()) Text("“${viewed.nickname}”", color = palette.muted, fontSize = 12.sp)
                                }
                            }
                            Spacer(Modifier.height(20.dp))
                            Text("ABOUT", color = palette.highlight, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(7.dp))
                            Text(viewed.bio.ifBlank { "This user has not added a bio yet." }, color = if (viewed.bio.isBlank()) palette.muted else Color.White, fontSize = 14.sp)
                            if (viewed.location.isNotBlank() || viewed.relationshipStatus.isNotBlank()) {
                                Spacer(Modifier.height(14.dp))
                                if (viewed.location.isNotBlank()) Text("LOCATION  ·  ${viewed.location}", color = palette.muted, fontSize = 12.sp)
                                if (viewed.relationshipStatus.isNotBlank()) Text("STATUS  ·  ${viewed.relationshipStatus}", color = palette.muted, fontSize = 12.sp)
                            }
                            Spacer(Modifier.height(18.dp))
                            Text("HORIZON ID", color = palette.muted, fontSize = 10.sp, letterSpacing = 1.4.sp)
                            Text(viewed.userId, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else if (tab == 0) {
                        GlassPanel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("YOUR HORIZON", color = palette.highlight, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                                    Spacer(Modifier.height(5.dp))
                                    Text("Welcome back, ${me.displayName.ifBlank { me.username }}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Find your people. Start a conversation.", color = palette.muted, fontSize = 11.sp)
                                }
                                GlowAvatar(me.username, 54, me.avatarUrl)
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(color = Color(0x553F2B67), shape = RoundedCornerShape(12.dp)) {
                                    Text("${friends.size} friends", color = palette.highlight, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
                                }
                                Surface(color = Color(0x553F2B67), shape = RoundedCornerShape(12.dp)) {
                                    Text("${requests.size} requests", color = palette.highlight, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
                                }
                            }
                        }
                        if (friends.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("YOUR CIRCLE", color = palette.highlight, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { tab = 2 }) { Text("Open chats", color = palette.muted, fontSize = 11.sp) }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                                items(friends, key = { it.id }) { friend ->
                                    Column(modifier = Modifier.width(76.dp).clickable { viewingProfile = friend }, horizontalAlignment = Alignment.CenterHorizontally) {
                                        GlowAvatar(friend.username, 52, friend.avatarUrl)
                                        Spacer(Modifier.height(6.dp))
                                        Text(friend.displayName.ifBlank { friend.username }, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("DISCOVER PEOPLE", color = palette.highlight, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Spacer(Modifier.height(8.dp))
                        HorizonField(search, { search = it }, "Search by username or 14-digit Horizon ID", false)
                        Spacer(Modifier.height(8.dp))
                        val filtered = people.filter {
                            it.username.contains(search.trim(), true) ||
                                it.userId.contains(search.trim())
                        }
                        if (filtered.isEmpty()) {
                            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                Text("No people found yet.", color = palette.muted)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                items(filtered, key = { it.id }) { person ->
                                    PersonRow(person, "Add friend", onOpen = { viewingProfile = person }) {
                                        scope.launch {
                                            try {
                                                api.sendFriendRequest(me.id, person.id)
                                                message = "Friend request sent to @${person.username}."
                                                people = people.filterNot { it.id == person.id }
                                            } catch (e: Exception) {
                                                message = e.message ?: "Could not send request."
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (tab == 1) {
                        if (requests.isEmpty()) {
                            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                Text("No incoming requests.", color = palette.muted)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                items(requests, key = { it.id }) { request ->
                                    val sender = people.firstOrNull { it.id == request.requesterId }
                                    PersonRow(sender, "Accept", onOpen = { if (sender != null) viewingProfile = sender }) {
                                        scope.launch {
                                            try {
                                                api.acceptRequest(request.id, me.id)
                                                requests = requests.filterNot { it.id == request.id }
                                                message = "Friend request accepted."
                                            } catch (e: Exception) {
                                                message = e.message ?: "Could not accept request."
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (tab == 2) {
                        if (selectedChat == null) {
                            Text("Your conversations", color = palette.highlight, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            if (friends.isEmpty()) {
                                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                    Text("Accept a friend request to start chatting.", color = palette.muted)
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                    items(friends, key = { it.id }) { friend ->
                                        PersonRow(friend, "Chat", onOpen = { viewingProfile = friend }) {
                                            scope.launch {
                                                busy = true
                                                try {
                                                    val id = api.openConversation(friend.id)
                                                    conversationId = id
                                                    selectedChat = friend
                                                    chatMessages = api.getMessages(id)
                                                    message = "Chat opened with @${friend.username}."
                                                } catch (e: Exception) {
                                                    message = e.message ?: "Could not open chat."
                                                } finally { busy = false }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            GlassPanel {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { viewingProfile = selectedChat }) {
                                        GlowAvatar(selectedChat!!.username, 42, selectedChat!!.avatarUrl)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(selectedChat!!.displayName.ifBlank { selectedChat!!.username }, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("@${selectedChat!!.username} · View profile", color = palette.muted, fontSize = 10.sp)
                                    }
                                    TextButton(onClick = {
                                        scope.launch {
                                            try { conversationId?.let { chatMessages = api.getMessages(it) } }
                                            catch (e: Exception) { message = e.message ?: "Could not load messages." }
                                        }
                                    }) { Text("↻", color = palette.highlight, fontSize = 20.sp) }
                                    TextButton(onClick = {
                                        selectedChat = null
                                        conversationId = null
                                        chatMessages = emptyList()
                                    }) { Text("Back", color = palette.highlight, fontSize = 11.sp) }
                                }
                            }
                            if (chatMessages.isEmpty()) {
                                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        GlowAvatar(selectedChat!!.username, 58, selectedChat!!.avatarUrl)
                                        Spacer(Modifier.height(12.dp))
                                        Text("A new conversation starts here.", color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text("Send a message to say hello.", color = palette.muted, fontSize = 12.sp)
                                    }
                                }
                            } else {
                                LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(chatMessages, key = { it.id }) { chat ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = if (chat.senderId == me.id) Arrangement.End else Arrangement.Start
                                        ) {
                                            val isMine = chat.senderId == me.id
                                            val bubbleShape = RoundedCornerShape(
                                                topStart = 18.dp, topEnd = 18.dp,
                                                bottomEnd = if (isMine) 5.dp else 18.dp,
                                                bottomStart = if (isMine) 18.dp else 5.dp
                                            )
                                            Text(
                                                chat.body,
                                                color = Color.White,
                                                modifier = Modifier
                                                    .widthIn(max = 280.dp)
                                                    .shadow(10.dp, bubbleShape, ambientColor = palette.accent.copy(alpha = 0.18f), spotColor = palette.accent.copy(alpha = 0.25f))
                                                    .background(
                                                        brush = if (isMine) Brush.linearGradient(listOf(palette.accent, palette.accentDeep))
                                                        else Brush.linearGradient(listOf(palette.panelMid, palette.panelBottom)),
                                                        shape = bubbleShape
                                                    )
                                                    .border(1.dp, if (isMine) palette.highlight.copy(alpha = 0.45f) else palette.accent.copy(alpha = 0.28f), bubbleShape)
                                                    .padding(horizontal = 14.dp, vertical = 11.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = draft,
                                    onValueChange = { draft = it },
                                    modifier = Modifier.weight(1f),
                                    placeholder = { Text("Write a message…", color = palette.muted) },
                                    shape = RoundedCornerShape(16.dp),
                                    maxLines = 3,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = palette.highlight, unfocusedBorderColor = palette.accent.copy(alpha = 0.38f),
                                        focusedContainerColor = palette.panelTop.copy(alpha = 0.72f), unfocusedContainerColor = palette.panelMid.copy(alpha = 0.55f),
                                        focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = palette.highlight
                                    )
                                )
                                Spacer(Modifier.width(8.dp))
                                Button(enabled = draft.isNotBlank() && !busy, onClick = {
                                    val textToSend = draft.trim()
                                    val cid = conversationId
                                    if (cid != null && textToSend.isNotEmpty()) {
                                        scope.launch {
                                            busy = true
                                            try {
                                                api.sendMessage(cid, me.id, textToSend)
                                                draft = ""
                                                chatMessages = api.getMessages(cid)
                                                message = "Message sent."
                                            } catch (e: Exception) { message = e.message ?: "Could not send message." }
                                            finally { busy = false }
                                        }
                                    }
                                }, modifier = Modifier.height(50.dp), shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White, disabledContainerColor = palette.panelBottom, disabledContentColor = palette.muted)
                                ) { Text("Send", fontWeight = FontWeight.Bold) }
                            }
                        }
                    } else if (tab == 4) {
                        OrinChatPanel(api = api, palette = palette, conversationId = orinConversationId, onConversationChange = { orinConversationId = it }, onBack = { tab = 0 }, modifier = Modifier.weight(1f))
                    } else if (tab == 5) {
                        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            GlassPanel {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("NOTIFICATIONS", color = palette.highlight, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                        Text("Your Horizon activity", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(requests.size.toString(), color = palette.highlight, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Spacer(Modifier.height(8.dp))
                                if (requests.isEmpty()) {
                                    Text("You're all caught up. New friend activity will appear here.", color = palette.muted, fontSize = 13.sp)
                                } else {
                                    requests.forEach { request ->
                                        val sender = people.firstOrNull { it.id == request.requesterId }
                                        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                            GlowAvatar(sender?.username ?: "H", 42, sender?.avatarUrl ?: "")
                                            Spacer(Modifier.width(10.dp))
                                            Column(Modifier.weight(1f)) {
                                                val senderName = sender?.let { it.displayName.ifBlank { it.username } } ?: "New friend request"
                                                Text(senderName, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                                Text("Sent you a friend request", color = palette.muted, fontSize = 11.sp)
                                            }
                                            Text("NEW", color = palette.highlight, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    OutlinedButton(onClick = { tab = 1 }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                        Text("Open requests")
                                    }
                                }
                            }
                            GlassPanel {
                                Text("YOUR CHATS", color = palette.highlight, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                Spacer(Modifier.height(8.dp))
                                if (friends.isEmpty()) {
                                    Text("When you connect with friends, their conversations will be easy to reach here.", color = palette.muted, fontSize = 12.sp)
                                } else {
                                    friends.take(6).forEach { friend ->
                                        Row(Modifier.fillMaxWidth().clickable {
                                            scope.launch {
                                                busy = true
                                                try {
                                                    val id = api.openConversation(friend.id)
                                                    conversationId = id
                                                    selectedChat = friend
                                                    chatMessages = api.getMessages(id)
                                                    tab = 2
                                                } catch (e: Exception) { message = e.message ?: "Could not open chat." }
                                                finally { busy = false }
                                            }
                                        }.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                            GlowAvatar(friend.username, 38, friend.avatarUrl)
                                            Spacer(Modifier.width(10.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(friend.displayName.ifBlank { friend.username }, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                Text("Open conversation", color = palette.muted, fontSize = 10.sp)
                                            }
                                            Text("›", color = palette.highlight, fontSize = 22.sp)
                                        }
                                    }
                                }
                            }
                        }
                    } else if (tab == 3) {
                        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        GlassPanel {
                            if (editingProfile) {
                                Text("EDIT PROFILE", color = palette.highlight, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(onClick = { imageUploadTarget = "avatar"; imagePicker.launch("image/*") }, modifier = Modifier.weight(1f), enabled = !busy, shape = RoundedCornerShape(12.dp)) {
                                        Text("Change photo", fontSize = 11.sp)
                                    }
                                    OutlinedButton(onClick = { imageUploadTarget = "cover"; imagePicker.launch("image/*") }, modifier = Modifier.weight(1f), enabled = !busy, shape = RoundedCornerShape(12.dp)) {
                                        Text("Change cover", fontSize = 11.sp)
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(value = displayNameDraft, onValueChange = { displayNameDraft = it.take(40) }, modifier = Modifier.fillMaxWidth(), label = { Text("Display name") }, singleLine = true)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = nicknameDraft, onValueChange = { nicknameDraft = it.take(32) }, modifier = Modifier.fillMaxWidth(), label = { Text("Nickname") }, singleLine = true)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = bioDraft, onValueChange = { bioDraft = it.take(160) }, modifier = Modifier.fillMaxWidth(), label = { Text("Bio · up to 160 characters") }, minLines = 3, maxLines = 4)
                                Text("${bioDraft.length}/160", color = palette.muted, fontSize = 10.sp, modifier = Modifier.align(Alignment.End))
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = locationDraft, onValueChange = { locationDraft = it.take(80) }, modifier = Modifier.fillMaxWidth(), label = { Text("Location (optional)") }, singleLine = true)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = relationshipDraft, onValueChange = { relationshipDraft = it.take(40) }, modifier = Modifier.fillMaxWidth(), label = { Text("Relationship status (optional)") }, singleLine = true)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = contactDraft, onValueChange = { contactDraft = it.take(120) }, modifier = Modifier.fillMaxWidth(), label = { Text("Personal contact · private") }, supportingText = { Text("Only you can view this contact detail.") }, singleLine = true)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = {
                                    scope.launch {
                                        busy = true
                                        try {
                                            api.updateProfile(me.id, displayNameDraft, bioDraft, nicknameDraft, locationDraft, relationshipDraft)
                                            api.updatePrivateContact(me.id, contactDraft)
                                            profile = api.getProfile(me.id)
                                            editingProfile = false
                                            message = "Profile updated and saved."
                                        } catch (e: Exception) { message = e.message ?: "Could not update profile." }
                                        finally { busy = false }
                                    }
                                }, enabled = !busy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = palette.accent), shape = RoundedCornerShape(14.dp)) {
                                    if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Save changes")
                                }
                                TextButton(onClick = {
                                    displayNameDraft = me.displayName
                                    nicknameDraft = me.nickname
                                    bioDraft = me.bio
                                    locationDraft = me.location
                                    relationshipDraft = me.relationshipStatus
                                    scope.launch { contactDraft = try { api.getPrivateContact(me.id) } catch (_: Exception) { "" } }
                                    editingProfile = false
                                }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Cancel", color = palette.muted) }
                            } else {
                                Text("YOUR PROFILE", color = palette.highlight, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(10.dp))
                                if (me.coverUrl.isNotBlank()) {
                                    AsyncImage(model = me.coverUrl, contentDescription = "Profile cover photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(148.dp).clip(RoundedCornerShape(18.dp)))
                                } else {
                                    Box(Modifier.fillMaxWidth().height(148.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(palette.panelTop, palette.accentDeep, palette.panelBottom))), contentAlignment = Alignment.Center) {
                                        Text("YOUR HORIZON COVER", color = palette.highlight, fontSize = 10.sp, letterSpacing = 2.sp)
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    GlowAvatar(me.username, 76, me.avatarUrl)
                                    Spacer(Modifier.width(14.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(me.displayName.ifBlank { me.username }, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                        Text("@${me.username}", color = palette.highlight, fontSize = 13.sp)
                                        if (me.nickname.isNotBlank()) Text("“${me.nickname}”", color = palette.muted, fontSize = 12.sp)
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                Text("HORIZON ID", color = palette.muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                Text(me.userId, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(12.dp))
                                Text("ABOUT", color = palette.highlight, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                                Text(me.bio.ifBlank { "No bio added yet." }, color = Color.White, fontSize = 13.sp)
                                Spacer(Modifier.height(12.dp))
                                listOf("Nickname" to me.nickname, "Location" to me.location, "Relationship" to me.relationshipStatus).forEach { (label, value) ->
                                    if (value.isNotBlank()) {
                                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(label, color = palette.muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                            Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                Button(onClick = {
                                    displayNameDraft = me.displayName
                                    nicknameDraft = me.nickname
                                    bioDraft = me.bio
                                    locationDraft = me.location
                                    relationshipDraft = me.relationshipStatus
                                    scope.launch { contactDraft = try { api.getPrivateContact(me.id) } catch (_: Exception) { "" } }
                                    editingProfile = true
                                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = palette.accent), shape = RoundedCornerShape(14.dp)) {
                                    Text("✎  Edit profile")
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        GlassPanel {
                            Text("CUSTOMIZE YOUR HORIZON", color = palette.highlight, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("VISUAL WORLDS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                            Text("Choose a complete interface style. Your choice stays saved on this device.", color = palette.muted, fontSize = 11.sp)
                            Spacer(Modifier.height(12.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(end = 4.dp)) {
                                items(HorizonThemes, key = { it.id }) { option ->
                                    val isSelected = selectedThemeId == option.id
                                    Column(
                                        modifier = Modifier
                                            .width(148.dp)
                                            .background(Brush.linearGradient(listOf(option.panelTop, option.panelMid, option.panelBottom)), RoundedCornerShape(option.cornerRadius.dp))
                                            .border(if (isSelected) 2.dp else 1.dp, if (isSelected) option.highlight else option.border, RoundedCornerShape(option.cornerRadius.dp))
                                            .clickable { chooseTheme(option) }
                                            .padding(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            listOf(option.accent, option.highlight, option.accentDeep).forEach { swatch ->
                                                Box(Modifier.size(13.dp).background(swatch, CircleShape))
                                            }
                                            Spacer(Modifier.weight(1f))
                                            if (isSelected) Text("ACTIVE", color = option.highlight, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Spacer(Modifier.height(15.dp))
                                        Text(option.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Spacer(Modifier.height(3.dp))
                                        Text(option.subtitle, color = option.muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("Background", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Cosmic Nebula", "Deep Space").forEachIndexed { index, label ->
                                    FilterChip(selected = wallpaperStyle == index, onClick = { wallpaperStyle = index; appearancePrefs.edit().putInt("wallpaper_style", index).apply() }, label = { Text(label, fontSize = 11.sp) })
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Compact layout", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text("Reduce spacing across screens", color = palette.muted, fontSize = 11.sp)
                                }
                                Switch(checked = compactUi, onCheckedChange = { compactUi = it; appearancePrefs.edit().putBoolean("compact_ui", it).apply() })
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        GlassPanel {
                            Text("ACCOUNT", color = palette.highlight, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Friends", color = palette.muted, modifier = Modifier.weight(1f))
                                Text(friends.size.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Pending requests", color = palette.muted, modifier = Modifier.weight(1f))
                                Text(requests.size.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                api.signOut()
                                profile = null
                                people = emptyList()
                                requests = emptyList()
                                friends = emptyList()
                                selectedChat = null
                                conversationId = null
                                message = "You have signed out."
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.danger)
                        ) {
                            Text("Sign out")
                        }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(message, color = palette.muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    NavigationBar(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        containerColor = palette.nav,
                        contentColor = palette.highlight,
                        tonalElevation = 0.dp
                    ) {
                        NavigationBarItem(
                            selected = tab == 0,
                            onClick = { tab = 0; selectedChat = null; conversationId = null },
                            icon = { Text("⌂", fontSize = 20.sp) },
                            label = { Text("Home", fontSize = 10.sp) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = palette.highlight,
                                selectedTextColor = palette.highlight,
                                indicatorColor = palette.selected,
                                unselectedIconColor = palette.muted,
                                unselectedTextColor = palette.muted
                            )
                        )
                        NavigationBarItem(
                            selected = tab == 1,
                            onClick = { tab = 1; selectedChat = null; conversationId = null },
                            icon = { Text("◇", fontSize = 20.sp) },
                            label = { Text("Requests", fontSize = 10.sp) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = palette.highlight,
                                selectedTextColor = palette.highlight,
                                indicatorColor = palette.selected,
                                unselectedIconColor = palette.muted,
                                unselectedTextColor = palette.muted
                            )
                        )
                        NavigationBarItem(
                            selected = tab == 2,
                            onClick = { tab = 2; selectedChat = null; conversationId = null },
                            icon = { Text("✉", fontSize = 19.sp) },
                            label = { Text("Chats", fontSize = 10.sp) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = palette.highlight,
                                selectedTextColor = palette.highlight,
                                indicatorColor = palette.selected,
                                unselectedIconColor = palette.muted,
                                unselectedTextColor = palette.muted
                            )
                        )
                        NavigationBarItem(
                            selected = tab == 4,
                            onClick = { tab = 4; selectedChat = null; conversationId = null },
                            icon = { Text("✦", fontSize = 20.sp) },
                            label = { Text("ORIN", fontSize = 10.sp) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = palette.highlight, selectedTextColor = palette.highlight, indicatorColor = palette.selected, unselectedIconColor = palette.muted, unselectedTextColor = palette.muted)
                        )
                        NavigationBarItem(
                            selected = tab == 5,
                            onClick = { tab = 5; selectedChat = null; conversationId = null },
                            icon = { Text(if (requests.isEmpty()) "♧" else "♧${requests.size}", fontSize = 18.sp) },
                            label = { Text("Alerts", fontSize = 9.sp) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = palette.highlight, selectedTextColor = palette.highlight, indicatorColor = palette.selected, unselectedIconColor = palette.muted, unselectedTextColor = palette.muted)
                        )
                        NavigationBarItem(
                            selected = tab == 3,
                            onClick = { tab = 3; editingProfile = false; selectedChat = null; conversationId = null },
                            icon = { Text("◎", fontSize = 20.sp) },
                            label = { Text("Profile", fontSize = 10.sp) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = palette.highlight,
                                selectedTextColor = palette.highlight,
                                indicatorColor = palette.selected,
                                unselectedIconColor = palette.muted,
                                unselectedTextColor = palette.muted
                            )
                        )
                    }
                }
            }
            ThemeTransitionOverlay(stage = themeTransitionStage, palette = palette)
        }
        }
    }
}


@Composable
private fun ThemeTransitionOverlay(stage: Int, palette: HorizonPalette) {
    val leftX by animateFloatAsState(if (stage > 0) -520f else 0f, tween(620), label = "theme-card-left")
    val rightX by animateFloatAsState(if (stage > 0) 520f else 0f, tween(620), label = "theme-card-right")
    val topY by animateFloatAsState(if (stage > 0) -760f else 0f, tween(620), label = "theme-card-top")
    val bottomY by animateFloatAsState(if (stage > 0) 760f else 0f, tween(620), label = "theme-card-bottom")
    val cardAlpha by animateFloatAsState(if (stage == 1) 0.82f else 0f, tween(420), label = "theme-card-alpha")
    val overlayAlpha by animateFloatAsState(if (stage > 0) 1f else 0f, tween(260), label = "theme-overlay-alpha")

    if (stage > 0) {
        Box(Modifier.fillMaxSize().background(Color(0xF207060B)).graphicsLayer { alpha = overlayAlpha }) {
            Box(
                Modifier.align(Alignment.CenterStart).offset(x = leftX.dp).size(190.dp, 112.dp)
                    .graphicsLayer { alpha = cardAlpha }
                    .background(Brush.linearGradient(listOf(palette.panelTop, palette.panelBottom)), RoundedCornerShape(palette.cornerRadius.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(palette.cornerRadius.dp))
            )
            Box(
                Modifier.align(Alignment.CenterEnd).offset(x = rightX.dp).size(172.dp, 122.dp)
                    .graphicsLayer { alpha = cardAlpha }
                    .background(Brush.linearGradient(listOf(palette.panelMid, palette.panelTop)), RoundedCornerShape(palette.cornerRadius.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(palette.cornerRadius.dp))
            )
            Box(
                Modifier.align(Alignment.TopCenter).offset(y = topY.dp).size(230.dp, 88.dp)
                    .graphicsLayer { alpha = cardAlpha }
                    .background(Brush.linearGradient(listOf(palette.accentDeep, palette.panelMid)), RoundedCornerShape(palette.cornerRadius.dp))
            )
            Box(
                Modifier.align(Alignment.BottomCenter).offset(y = bottomY.dp).size(210.dp, 96.dp)
                    .graphicsLayer { alpha = cardAlpha }
                    .background(Brush.linearGradient(listOf(palette.panelTop, palette.accentDeep)), RoundedCornerShape(palette.cornerRadius.dp))
            )
            AnimatedVisibility(
                visible = stage == 2,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 112.dp),
                enter = fadeIn(tween(420)) + slideInVertically(initialOffsetY = { it / 2 }, animationSpec = tween(620)),
                exit = fadeOut(tween(220))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("MONSTER LOADING", color = palette.highlight, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                    Spacer(Modifier.height(7.dp))
                    Text("Entering a new Horizon", color = palette.muted, fontSize = 11.sp, letterSpacing = 1.sp)
                }
            }
        }
    }
}

@Composable
private fun GlassPanel(content: @Composable ColumnScope.() -> Unit) {
    val palette = LocalHorizonPalette.current
    val shape = RoundedCornerShape(palette.cornerRadius.dp)

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(700)) +
            slideInVertically(
                initialOffsetY = { fullHeight -> fullHeight / 5 },
                animationSpec = tween(700)
            )
    ) {
        Column(
            modifier = Modifier
                .animateContentSize(animationSpec = tween(300))
                .fillMaxWidth()
                .shadow(
                    elevation = 22.dp,
                    shape = shape,
                    ambientColor = palette.accent.copy(alpha = 0.22f),
                    spotColor = palette.accent.copy(alpha = 0.32f)
                )
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.panelTop,
                            palette.panelMid,
                            palette.panelBottom
                        )
                    ),
                    shape = shape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.highlight.copy(alpha = 0.48f),
                            palette.accent.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.07f)
                        )
                    ),
                    shape = shape
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            content = content
        )
    }
}
@Composable
private fun HorizonField(
    value: String,
    onValue: (String) -> Unit,
    label: String,
    secret: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val palette = LocalHorizonPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = palette.accent.copy(alpha = 0.10f),
                spotColor = palette.accent.copy(alpha = 0.14f)
            ),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (secret) PasswordVisualTransformation()
            else androidx.compose.ui.text.input.VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.highlight,
            unfocusedBorderColor = palette.accent.copy(alpha = 0.38f),
            focusedContainerColor = Color(0x442F2050),
            unfocusedContainerColor = Color(0x33251A3D),
            focusedLabelColor = palette.highlight,
            unfocusedLabelColor = palette.muted,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = palette.highlight
        )
    )
}
@Composable
private fun GlowAvatar(seed: String, size: Int, avatarUrl: String = "") {
    val palette = LocalHorizonPalette.current
    val initials = seed.trim().take(1).uppercase().ifBlank { "H" }

    Box(
        modifier = Modifier
            .size(size.dp)
            .shadow(
                elevation = 20.dp,
                shape = CircleShape,
                ambientColor = palette.accent.copy(alpha = 0.55f),
                spotColor = palette.accent.copy(alpha = 0.7f)
            )
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFCAA9FF),
                        Color(0xFF8150D9),
                        Color(0xFF382064)
                    )
                ),
                shape = CircleShape
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.8f),
                        palette.highlight.copy(alpha = 0.45f),
                        palette.accent.copy(alpha = 0.65f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (avatarUrl.isNotBlank()) {
            AsyncImage(model = avatarUrl, contentDescription = "Profile photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
        } else if (seed.isBlank() || seed == "?") {
            Image(
                painter = painterResource(R.drawable.the_horizon),
                contentDescription = "The Horizon logo",
                modifier = Modifier.fillMaxSize().padding((size / 5).dp)
            )
        } else {
            Text(
                initials,
                color = Color.White,
                fontSize = (size / 2.5).sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
@Composable
private fun PersonRow(person: Profile?, actionLabel: String, onOpen: () -> Unit = {}, onAction: () -> Unit) {
    val palette = LocalHorizonPalette.current
    val shape = RoundedCornerShape(20.dp)

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(550)) +
            slideInVertically(
                initialOffsetY = { it / 6 },
                animationSpec = tween(550)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = person != null, onClick = onOpen)
                .shadow(
                    14.dp,
                    shape,
                    ambientColor = palette.accent.copy(alpha = 0.16f),
                    spotColor = palette.accent.copy(alpha = 0.24f)
                )
                .background(
                    Brush.linearGradient(
                        listOf(
                            palette.panelTop,
                            palette.panelMid,
                            palette.panelBottom
                        )
                    ),
                    shape
                )
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            palette.highlight.copy(alpha = 0.35f),
                            palette.accent.copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.06f)
                        )
                    ),
                    shape
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlowAvatar(person?.username ?: "?", 44, person?.avatarUrl.orEmpty())
            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    person?.displayName?.ifBlank { person.username } ?: "Horizon user",
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("@${person?.username ?: "unknown"}", color = palette.highlight, fontSize = 12.sp)
                Text(person?.userId ?: "Profile not loaded", color = palette.muted, fontSize = 10.sp)
            }

            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.75f))
            ) {
                Text(actionLabel, fontSize = 11.sp, color = palette.highlight)
            }
        }
    }
}

@Composable
private fun OrinChatPanel(
    api: HorizonApi,
    palette: HorizonPalette,
    conversationId: String?,
    onConversationChange: (String?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var draft by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Your private AI conversation") }
    var messages by remember { mutableStateOf(listOf<Pair<Boolean, String>>()) }
    Column(modifier.fillMaxWidth().fillMaxHeight()) {
        GlassPanel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("← Back", color = palette.highlight, fontSize = 12.sp) }
                Text("✦", color = palette.highlight, fontSize = 30.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("ORIN", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(status, color = palette.muted, fontSize = 10.sp)
                }
                TextButton(onClick = { messages = emptyList(); onConversationChange(null); status = "New conversation" }) { Text("Clear", color = palette.highlight) }
            }
        }
        if (messages.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("What is on your mind?", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Start a conversation with ORIN.", color = palette.muted, fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(messages) { item ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (item.first) Arrangement.End else Arrangement.Start) {
                        Text(item.second, color = Color.White, modifier = Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(16.dp)).background(if (item.first) palette.accentDeep else palette.panelMid).border(1.dp, palette.border, RoundedCornerShape(16.dp)).padding(13.dp))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = draft, onValueChange = { draft = it.take(6000) }, modifier = Modifier.weight(1f), placeholder = { Text("Message ORIN…") }, maxLines = 4)
            Spacer(Modifier.width(8.dp))
            Button(enabled = draft.isNotBlank() && !busy, onClick = {
                val prompt = draft.trim()
                draft = ""
                messages = messages + (true to prompt)
                scope.launch {
                    busy = true
                    try {
                        val result = api.sendOrinMessage(prompt, conversationId)
                        onConversationChange(result.conversationId)
                        messages = messages + (false to result.content)
                        status = if (result.mode == "ai") "AI connected" else "Demo mode"
                    } catch (e: Exception) {
                        messages = messages + (false to (e.message ?: "ORIN could not reply. Try again."))
                    } finally { busy = false }
                }
            }, modifier = Modifier.height(50.dp)) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Send")
            }
        }
    }
}