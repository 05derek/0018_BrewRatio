package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AnimatedEntrance
import com.example.ui.components.CremaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onEnterOfflineMode: () -> Unit
) {
    var activeSlide by remember { mutableIntStateOf(0) }
    val slideMessages = listOf(
        "Ukur rasio presisi.\nCatat profil rasa.\nSempurnakan seduhan V60 Anda.",
        "Kelola koleksi biji pilihan.\nSimpan metode V60 favorit.\nPantau konsistensi ekstraksi.",
        "Ekspor catatan logbook (.txt)\nsecara mandiri dan luring\nkapan saja di perangkat Anda."
    )

    val infiniteTransition = rememberInfiniteTransition(label = "float_emblem")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamCanvas)
    ) {
        // Roasted Espresso Brown curved top backdrop (matching Image 2 detail header)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.40f)
                .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .background(Brush.verticalGradient(listOf(EspressoBrownStart, EspressoBrownEnd)))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(0.2f))

            AnimatedEntrance(delayMillis = 60) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp),
                    cornerRadius = 30.dp,
                    containerColor = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 28.dp, vertical = 38.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EspressoBrownEnd,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .size(74.dp)
                                .offset(y = floatOffset.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Coffee,
                                    contentDescription = "BrewRatio Logo",
                                    tint = LatteWarm,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Text(
                            text = stringResource(id = R.string.app_name),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp),
                            color = CharcoalEspresso,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = stringResource(id = R.string.tagline),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 0.5.sp
                            ),
                            color = CaramelGoldDeep,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        AnimatedContent(
                            targetState = activeSlide,
                            transitionSpec = {
                                fadeIn(tween(280)) togetherWith fadeOut(tween(200))
                            },
                            label = "welcome_slide"
                        ) { idx ->
                            Text(
                                text = slideMessages[idx],
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                color = MutedTaupe,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        CremaGradientButton(
                            text = stringResource(id = R.string.btn_get_started),
                            onClick = onNavigateToLogin,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("welcome_get_started_button")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onNavigateToRegister,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, TaupeBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SandSurface,
                                contentColor = CharcoalEspresso
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("welcome_register_button")
                        ) {
                            Text(
                                text = stringResource(id = R.string.btn_register),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val isSelected = index == activeSlide
                    val dotWidth by animateDpAsState(
                        targetValue = if (isSelected) 22.dp else 8.dp,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "dot_width"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(if (isSelected) CaramelGold else TaupeBorder)
                            .clickable { activeSlide = index }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = onEnterOfflineMode,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("welcome_offline_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Calculate,
                    contentDescription = null,
                    tint = CaramelGoldDeep,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.btn_offline_mode),
                    style = MaterialTheme.typography.labelLarge,
                    color = CharcoalEspresso
                )
            }

            Spacer(modifier = Modifier.weight(0.2f))
        }
    }
}
