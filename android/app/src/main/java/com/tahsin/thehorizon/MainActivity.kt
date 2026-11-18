package com.tahsin.thehorizon

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.activity.ComponentActivity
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
                            initialOffsetY = { it / 5 },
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
                                .shadow(28.dp, CircleShape)
                                .clip(CircleShape)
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
    var draft by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("A calmer place to connect.") }
    var viewingProfile by remember { mutableStateOf<Profile?>(null) }
    var bioDraft by remember { mutableStateOf("") }
    var displayNameDraft by remember { mutableStateOf("") }
    var compactUi by remember { mutableStateOf(context.getSharedPreferences("horizon_appearance", 0).getBoolean("compact_ui", false)) }
    var wallpaperStyle by remember { mutableIntStateOf(context.getSharedPreferences("horizon_appearance", 0).getInt("wallpaper_style", 0)) }
    val appearancePrefs = remember { context.getSharedPreferences("horizon_appearance", 0) }
    LaunchedEffect(profile?.id) { profile?.let { bioDraft = it.bio; displayNameDraft = it.displayName } }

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
            primary = Violet,
            onPrimary = Color.White,
            secondary = Lilac,
            background = Ink,
            surface = Glass,
            onSurface = Color.White,
            error = Color(0xFFFF8CBA)
        )
    ) {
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
                            listOf(
                                Color(0xCC10091D),
                                Color(0xAA160D28),
                                Color(0xE6100B1D)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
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
                            .background(Brush.linearGradient(listOf(Violet, Color(0xFF5231A0))), CircleShape),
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
                        Text("your world, a little closer", color = Muted, fontSize = 11.sp)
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
                                        ambientColor = Violet.copy(alpha = 0.55f),
                                        spotColor = Lilac.copy(alpha = 0.65f)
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
                                            listOf(Color.White, Lilac, Violet)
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
                                color = Lilac,
                                fontSize = 12.sp,
                                letterSpacing = 1.sp
                            )
                            Spacer(Modifier.height(22.dp))
                        }
                    }

                    val createTabColor by animateColorAsState(
                        targetValue = if (isRegister) Color(0xFF7545C8) else Color(0x44251A3D),
                        animationSpec = tween(250),
                        label = "createTabColor"
                    )
                    val signInTabColor by animateColorAsState(
                        targetValue = if (!isRegister) Color(0xFF7545C8) else Color(0x44251A3D),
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
                            color = Muted, fontSize = 14.sp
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
                                .shadow(14.dp, RoundedCornerShape(16.dp), ambientColor = Violet.copy(alpha = 0.35f), spotColor = Violet.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF7545C8),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF302044),
                                disabledContentColor = Muted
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
                                    else -> Muted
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
                                    else -> "Your profile"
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
                                    else -> "Your identity across Horizon."
                                },
                                color = Muted,
                                fontSize = 12.sp
                            )
                        }
                        TextButton(onClick = { refreshHome(me) }) {
                            Text("↻", color = Lilac, fontSize = 22.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (viewingProfile != null) {
                        val viewed = viewingProfile!!
                        GlassPanel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { viewingProfile = null }) { Text("← Back", color = Lilac) }
                                Spacer(Modifier.weight(1f))
                                Text("HORIZON PROFILE", color = Lilac, fontSize = 10.sp, letterSpacing = 1.4.sp)
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GlowAvatar(viewed.username, 76)
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(viewed.displayName.ifBlank { viewed.username }, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                    Text("@${viewed.username}", color = Lilac, fontSize = 13.sp)
                                }
                            }
                            Spacer(Modifier.height(20.dp))
                            Text("ABOUT", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(7.dp))
                            Text(viewed.bio.ifBlank { "This user has not added a bio yet." }, color = if (viewed.bio.isBlank()) Muted else Color.White, fontSize = 14.sp)
                            Spacer(Modifier.height(18.dp))
                            Text("HORIZON ID", color = Muted, fontSize = 10.sp, letterSpacing = 1.4.sp)
                            Text(viewed.userId, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else if (tab == 0) {
                        GlassPanel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("YOUR HORIZON", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                                    Spacer(Modifier.height(5.dp))
                                    Text("Welcome back, ${me.displayName.ifBlank { me.username }}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Find your people. Start a conversation.", color = Muted, fontSize = 11.sp)
                                }
                                GlowAvatar(me.username, 54)
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(color = Color(0x553F2B67), shape = RoundedCornerShape(12.dp)) {
                                    Text("${friends.size} friends", color = Lilac, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
                                }
                                Surface(color = Color(0x553F2B67), shape = RoundedCornerShape(12.dp)) {
                                    Text("${requests.size} requests", color = Lilac, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
                                }
                            }
                        }
                        if (friends.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("YOUR CIRCLE", color = Lilac, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { tab = 2 }) { Text("Open chats", color = Muted, fontSize = 11.sp) }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                                items(friends, key = { it.id }) { friend ->
                                    Column(modifier = Modifier.width(76.dp).clickable { viewingProfile = friend }, horizontalAlignment = Alignment.CenterHorizontally) {
                                        GlowAvatar(friend.username, 52)
                                        Spacer(Modifier.height(6.dp))
                                        Text(friend.displayName.ifBlank { friend.username }, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("DISCOVER PEOPLE", color = Lilac, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Spacer(Modifier.height(8.dp))
                        HorizonField(search, { search = it }, "Search by username or 14-digit Horizon ID", false)
                        Spacer(Modifier.height(8.dp))
                        val filtered = people.filter {
                            it.username.contains(search.trim(), true) ||
                                it.userId.contains(search.trim())
                        }
                        if (filtered.isEmpty()) {
                            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                Text("No people found yet.", color = Muted)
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
                                Text("No incoming requests.", color = Muted)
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
                            Text("Your conversations", color = Lilac, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            if (friends.isEmpty()) {
                                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                    Text("Accept a friend request to start chatting.", color = Muted)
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
                                        GlowAvatar(selectedChat!!.username, 42)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(selectedChat!!.displayName.ifBlank { selectedChat!!.username }, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("@${selectedChat!!.username} · View profile", color = Muted, fontSize = 10.sp)
                                    }
                                    TextButton(onClick = {
                                        scope.launch {
                                            try { conversationId?.let { chatMessages = api.getMessages(it) } }
                                            catch (e: Exception) { message = e.message ?: "Could not load messages." }
                                        }
                                    }) { Text("↻", color = Lilac, fontSize = 20.sp) }
                                    TextButton(onClick = {
                                        selectedChat = null
                                        conversationId = null
                                        chatMessages = emptyList()
                                    }) { Text("Back", color = Lilac, fontSize = 11.sp) }
                                }
                            }
                            if (chatMessages.isEmpty()) {
                                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        GlowAvatar(selectedChat!!.username, 58)
                                        Spacer(Modifier.height(12.dp))
                                        Text("A new conversation starts here.", color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text("Send a message to say hello.", color = Muted, fontSize = 12.sp)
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
                                                    .shadow(10.dp, bubbleShape, ambientColor = Violet.copy(alpha = 0.18f), spotColor = Violet.copy(alpha = 0.25f))
                                                    .background(
                                                        brush = if (isMine) Brush.linearGradient(listOf(Color(0xFF7545C8), Color(0xFF40236F)))
                                                        else Brush.linearGradient(listOf(Color(0xCC302447), Color(0xCC1C152B))),
                                                        shape = bubbleShape
                                                    )
                                                    .border(1.dp, if (isMine) Lilac.copy(alpha = 0.45f) else Violet.copy(alpha = 0.28f), bubbleShape)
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
                                    placeholder = { Text("Write a message…", color = Muted) },
                                    shape = RoundedCornerShape(16.dp),
                                    maxLines = 3,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Lilac, unfocusedBorderColor = Violet.copy(alpha = 0.38f),
                                        focusedContainerColor = Color(0x442F2050), unfocusedContainerColor = Color(0x33251A3D),
                                        focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = Lilac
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
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7545C8), contentColor = Color.White, disabledContainerColor = Color(0xFF302044), disabledContentColor = Muted)
                                ) { Text("Send", fontWeight = FontWeight.Bold) }
                            }
                            }
                        }
                    } else if (tab == 3) {
                        GlassPanel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GlowAvatar(me.username, 72)
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        me.displayName.ifBlank { me.username },
                                        color = Color.White,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("@${me.username}", color = Lilac, fontSize = 13.sp)
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            Text("HORIZON ID", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(5.dp))
                            Text(me.userId, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(14.dp))
                            Text("ABOUT YOU", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                            Spacer(Modifier.height(7.dp))
                            OutlinedTextField(value = displayNameDraft, onValueChange = { displayNameDraft = it.take(40) }, modifier = Modifier.fillMaxWidth(), label = { Text("Display name") }, singleLine = true)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = bioDraft, onValueChange = { bioDraft = it.take(160) }, modifier = Modifier.fillMaxWidth(), label = { Text("Bio · up to 160 characters") }, minLines = 3, maxLines = 4)
                            Text("${bioDraft.length}/160", color = Muted, fontSize = 10.sp, modifier = Modifier.align(Alignment.End))
                            Button(onClick = {
                                scope.launch {
                                    busy = true
                                    try { api.updateProfile(me.id, displayNameDraft, bioDraft); profile = api.getProfile(me.id); message = "Profile updated." }
                                    catch (e: Exception) { message = e.message ?: "Could not update profile." }
                                    finally { busy = false }
                                }
                            }, enabled = !busy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7545C8)), shape = RoundedCornerShape(14.dp)) { Text("Save profile") }
                        }
                        Spacer(Modifier.height(14.dp))
                        GlassPanel {
                            Text("CUSTOMIZE YOUR HORIZON", color = Lilac, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                            Spacer(Modifier.height(12.dp))
                            Text("Background", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Cosmic Nebula", "Deep Space").forEachIndexed { index, label ->
                                    FilterChip(selected = wallpaperStyle == index, onClick = { wallpaperStyle = index; appearancePrefs.edit().putInt("wallpaper_style", index).apply() }, label = { Text(label, fontSize = 11.sp) })
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Compact layout", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text("Reduce spacing across screens", color = Muted, fontSize = 11.sp)
                                }
                                Switch(checked = compactUi, onCheckedChange = { compactUi = it; appearancePrefs.edit().putBoolean("compact_ui", it).apply() })
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        GlassPanel {
                            Text("ACCOUNT", color = Lilac, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Friends", color = Muted, modifier = Modifier.weight(1f))
                                Text(friends.size.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Pending requests", color = Muted, modifier = Modifier.weight(1f))
                                Text(requests.size.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.weight(1f))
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
                            border = BorderStroke(1.dp, Color(0xFFFF8CBA).copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFA8C8))
                        ) {
                            Text("Sign out")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(message, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    NavigationBar(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        containerColor = Color(0xE9161028),
                        contentColor = Lilac,
                        tonalElevation = 0.dp
                    ) {
                        NavigationBarItem(
                            selected = tab == 0,
                            onClick = { tab = 0; selectedChat = null; conversationId = null },
                            icon = { Text("⌂", fontSize = 20.sp) },
                            label = { Text("Home", fontSize = 10.sp) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Lilac,
                                selectedTextColor = Lilac,
                                indicatorColor = Color(0x553F2B67),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                        NavigationBarItem(
                            selected = tab == 1,
                            onClick = { tab = 1; selectedChat = null; conversationId = null },
                            icon = { Text("◇", fontSize = 20.sp) },
                            label = { Text("Requests", fontSize = 10.sp) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Lilac,
                                selectedTextColor = Lilac,
                                indicatorColor = Color(0x553F2B67),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                        NavigationBarItem(
                            selected = tab == 2,
                            onClick = { tab = 2; selectedChat = null; conversationId = null },
                            icon = { Text("✉", fontSize = 19.sp) },
                            label = { Text("Chats", fontSize = 10.sp) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Lilac,
                                selectedTextColor = Lilac,
                                indicatorColor = Color(0x553F2B67),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                        NavigationBarItem(
                            selected = tab == 3,
                            onClick = { tab = 3; selectedChat = null; conversationId = null },
                            icon = { Text("◎", fontSize = 20.sp) },
                            label = { Text("Profile", fontSize = 10.sp) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Lilac,
                                selectedTextColor = Lilac,
                                indicatorColor = Color(0x553F2B67),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassPanel(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(26.dp)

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
                    ambientColor = Violet.copy(alpha = 0.22f),
                    spotColor = Violet.copy(alpha = 0.32f)
                )
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xE62D1D49),
                            Color(0xD91D1433),
                            Color(0xE626193F)
                        )
                    ),
                    shape = shape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Lilac.copy(alpha = 0.48f),
                            Violet.copy(alpha = 0.22f),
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
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Violet.copy(alpha = 0.10f),
                spotColor = Violet.copy(alpha = 0.14f)
            ),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (secret) PasswordVisualTransformation()
            else androidx.compose.ui.text.input.VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Lilac,
            unfocusedBorderColor = Violet.copy(alpha = 0.38f),
            focusedContainerColor = Color(0x442F2050),
            unfocusedContainerColor = Color(0x33251A3D),
            focusedLabelColor = Lilac,
            unfocusedLabelColor = Muted,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Lilac
        )
    )
}
@Composable
private fun GlowAvatar(seed: String, size: Int) {
    val initials = seed.trim().take(1).uppercase().ifBlank { "H" }

    Box(
        modifier = Modifier
            .size(size.dp)
            .shadow(
                elevation = 20.dp,
                shape = CircleShape,
                ambientColor = Violet.copy(alpha = 0.55f),
                spotColor = Violet.copy(alpha = 0.7f)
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
                        Lilac.copy(alpha = 0.45f),
                        Violet.copy(alpha = 0.65f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (seed.isBlank() || seed == "?") {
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
                    ambientColor = Violet.copy(alpha = 0.16f),
                    spotColor = Violet.copy(alpha = 0.24f)
                )
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xCC30204D),
                            Color(0xCC1C142F),
                            Color(0xCC281B40)
                        )
                    ),
                    shape
                )
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            Lilac.copy(alpha = 0.35f),
                            Violet.copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.06f)
                        )
                    ),
                    shape
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlowAvatar(person?.username ?: "?", 44)
            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    person?.displayName?.ifBlank { person.username } ?: "Horizon user",
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("@${person?.username ?: "unknown"}", color = Lilac, fontSize = 12.sp)
                Text(person?.userId ?: "Profile not loaded", color = Muted, fontSize = 10.sp)
            }

            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Violet.copy(alpha = 0.75f))
            ) {
                Text(actionLabel, fontSize = 11.sp, color = Lilac)
            }
        }
    }
}
