package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.TajerDeepBlue
import com.example.ui.theme.TajerDeepBlueDark
import com.example.ui.theme.TajerDeepBlueNight
import com.example.ui.theme.TajerGold
import com.example.ui.theme.TajerGoldBright
import com.example.ui.theme.TajerPureWhite
import com.example.util.OnboardingPrefs

@Composable
fun SplashScreen(
    onStartUsingClick: () -> Unit
) {
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            TajerDeepBlueNight,
                            TajerDeepBlue,
                            TajerDeepBlueDark
                        )
                    )
                )
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                TajerGold.copy(alpha = 0.16f),
                                TajerDeepBlue.copy(alpha = 0f)
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.42f),
                            radius = size.minDimension * 0.65f
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.42f),
                        radius = size.minDimension * 0.65f
                    )
                }
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("splash_screen")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .align(Alignment.Center)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(Modifier.height(12.dp))

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(450)) + scaleIn(initialScale = 0.94f, animationSpec = tween(450))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(22.dp)
                    ) {
                        // Centered sacred & blessing text in luminous gold
                        Surface(
                            color = TajerDeepBlueNight.copy(alpha = 0.42f),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, TajerGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "بسم الله الرحمن الرحيم",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    lineHeight = 36.sp,
                                    color = TajerGoldBright,
                                    textAlign = TextAlign.Center
                                )

                                HorizontalDivider(
                                    modifier = Modifier.width(120.dp),
                                    thickness = 1.dp,
                                    color = TajerGold.copy(alpha = 0.45f)
                                )

                                Text(
                                    text = "اللهم صلِّ وسلم على نبينا محمد",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 19.sp,
                                    lineHeight = 30.sp,
                                    color = TajerGoldBright,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = "اللهم بارك لنا في أرزاقنا وأعمالنا",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 18.sp,
                                    lineHeight = 29.sp,
                                    color = TajerPureWhite.copy(alpha = 0.95f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // 3D App Logo below text
                        Surface(
                            color = TajerPureWhite.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(30.dp),
                            border = BorderStroke(2.dp, TajerGold.copy(alpha = 0.75f)),
                            shadowElevation = 14.dp
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_tajer_pro_logo),
                                contentDescription = "شعار تاجر لايت ثلاثي الأبعاد",
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(124.dp)
                                    .clip(RoundedCornerShape(24.dp))
                            )
                        }

                        Text(
                            text = "تاجر لايت",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = TajerPureWhite,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Large Golden Bottom Button
                Button(
                    onClick = {
                        OnboardingPrefs.markSplashCompleted(context)
                        onStartUsingClick()
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TajerGold,
                        contentColor = TajerDeepBlueNight
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("splash_start_button")
                ) {
                    Text(
                        text = "ابدأ الاستخدام",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
