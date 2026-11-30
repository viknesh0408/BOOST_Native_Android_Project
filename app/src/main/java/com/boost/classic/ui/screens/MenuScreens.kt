package com.boost.classic.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boost.classic.ui.i18n.BoostStrings
import com.boost.classic.ui.theme.*

/**
 * Screen 1: Splash Screen
 */
@Composable
fun SplashScreen(
    isTamil: Boolean,
    onFinish: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1800)
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF29190F), Color(0xFF4A2A14), Color(0xFF24150B))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .scale(scale)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF5A351A), Color(0xFF9E5C23), GoldenYellow)
                        )
                    )
                    .padding(horizontal = 36.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "BOOST!",
                    color = Color.White,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = BoostStrings.subtitle(isTamil),
                color = GoldenYellow,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = BoostStrings.tagline(isTamil),
                color = LightCream.copy(alpha = 0.85f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(36.dp))

            CircularProgressIndicator(
                color = GoldenYellow,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

/**
 * Screen 2: Main Menu Screen
 */
@Composable
fun MainMenuScreen(
    isTamil: Boolean,
    onPlayLocal: () -> Unit,
    onPlayOnline: () -> Unit,
    onHowToPlay: () -> Unit,
    onSettings: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightCream)
            .padding(18.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header with Language switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BOOST",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp,
                color = WarmBrown
            )
            TextButton(
                onClick = onToggleLanguage,
                colors = ButtonDefaults.textButtonColors(contentColor = WarmBrown)
            ) {
                Text(
                    text = "🌐 " + BoostStrings.languageToggle(isTamil),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF381F0D), Color(0xFF6E3E18), GoldenYellow)
                    )
                )
                .padding(22.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = BoostStrings.subtitle(isTamil),
                    color = LightCream.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "BOOST!",
                    color = Color.White,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                Text(
                    text = BoostStrings.tagline(isTamil),
                    color = LightCream,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(26.dp))

        // Menu Options
        MenuCardButton(
            title = BoostStrings.playLocal(isTamil),
            subtitle = if (isTamil) "3-10 வீரர்கள் • போனை மாற்றி விளையாடுங்கள்" else "3–10 players • Pass the phone around",
            icon = "📱",
            badge = if (isTamil) "செயலில் உள்ளது" else "READY TO PLAY",
            onClick = onPlayLocal
        )

        Spacer(Modifier.height(14.dp))

        MenuCardButton(
            title = BoostStrings.playOnline(isTamil),
            subtitle = if (isTamil) "அறை குறியீட்டுடன் தனி போன்களில் இணையுங்கள்" else "Create or join room with 6-char code",
            icon = "🌐",
            badge = if (isTamil) "மல்டிபிளேயர்" else "ROOM MULTIPLAYER",
            onClick = onPlayOnline
        )

        Spacer(Modifier.height(14.dp))

        MenuCardButton(
            title = BoostStrings.howToPlay(isTamil),
            subtitle = if (isTamil) "விதிகள், சீட்டு சுற்று மற்றும் கைகள் அடுக்குதல்" else "Traditional rules, token rotation & hand stacking",
            icon = "📖",
            badge = null,
            onClick = onHowToPlay
        )

        Spacer(Modifier.height(14.dp))

        MenuCardButton(
            title = BoostStrings.settings(isTamil),
            subtitle = if (isTamil) "மொழி, ஒலி மற்றும் அனிமேஷன் விருப்பங்கள்" else "Audio, language, haptics & preferences",
            icon = "⚙️",
            badge = null,
            onClick = onSettings
        )
    }
}

@Composable
fun MenuCardButton(
    title: String,
    subtitle: String,
    icon: String,
    badge: String?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PaperBeige),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 24.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = InkBrown
                    )
                    if (badge != null) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(GoldenYellow.copy(alpha = 0.25f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badge,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmBrown
                            )
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Text(
                text = "➔",
                fontSize = 18.sp,
                color = WarmBrown,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * How to Play Screen
 */
@Composable
fun HowToPlayScreen(
    isTamil: Boolean,
    onBack: () -> Unit
) {
    val rules = BoostStrings.rulesList(isTamil)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightCream)
            .padding(18.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("← " + if (isTamil) "பின்னால்" else "BACK", color = WarmBrown, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = BoostStrings.howToPlay(isTamil),
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = WarmBrown
            )
        }

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = BoostStrings.rulesIntro(isTamil),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = InkBrown
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        rules.forEachIndexed { index, rule ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(GoldenYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = InkBrown
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = rule,
                        fontSize = 13.sp,
                        color = InkBrown,
                        lineHeight = 19.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Screen 10: Settings Screen
 */
@Composable
fun SettingsScreen(
    isTamil: Boolean,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit
) {
    var soundEnabled by remember { mutableStateOf(true) }
    var musicEnabled by remember { mutableStateOf(true) }
    var hapticsEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightCream)
            .padding(18.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("← " + if (isTamil) "பின்னால்" else "BACK", color = WarmBrown, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = BoostStrings.settings(isTamil),
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = WarmBrown
            )
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                // Language
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (isTamil) "மொழி" else "Language", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkBrown)
                        Text(if (isTamil) "தற்போதைய மொழி: தமிழ்" else "Current language: English", fontSize = 12.sp, color = Color.Gray)
                    }
                    Button(
                        onClick = onToggleLanguage,
                        colors = ButtonDefaults.buttonColors(containerColor = WarmBrown)
                    ) {
                        Text(BoostStrings.languageToggle(isTamil))
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                // Sound
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (isTamil) "ஒலி விளைவுகள்" else "Sound Effects", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkBrown)
                        Text(if (isTamil) "BOOST கூவல் மற்றும் சீட்டு சத்தம்" else "Card deal & BOOST shout effects", fontSize = 12.sp, color = Color.Gray)
                    }
                    Switch(checked = soundEnabled, onCheckedChange = { soundEnabled = it })
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                // Haptics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (isTamil) "அதிர்வு (Haptic Feedback)" else "Haptic Feedback", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkBrown)
                        Text(if (isTamil) "கைகள் அடுக்கும் போது அதிர்வு" else "Vibration on hand stack & boost", fontSize = 12.sp, color = Color.Gray)
                    }
                    Switch(checked = hapticsEnabled, onCheckedChange = { hapticsEnabled = it })
                }
            }
        }
    }
}
