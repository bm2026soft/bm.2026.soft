package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.TajerDeepBlueSoft
import com.example.ui.theme.TajerGold
import com.example.ui.theme.TajerGoldBorder
import com.example.ui.theme.TajerGoldSoft
import com.example.ui.theme.TajerInkDark
import com.example.ui.theme.TajerMutedInk
import com.example.ui.theme.TajerPureWhite
import com.example.util.OnboardingPrefs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeScreen(
    isFullScreen: Boolean = true,
    onStartNow: () -> Unit
) {
    val context = LocalContext.current

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val safeInsetsModifier = if (isFullScreen) {
            Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
        } else {
            Modifier
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            TajerDeepBlueSoft,
                            TajerPureWhite,
                            TajerPureWhite
                        )
                    )
                )
                .then(safeInsetsModifier)
                .testTag("welcome_screen")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp)
                    .align(Alignment.Center)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(Modifier.height(6.dp))

                    // 3D Golden Briefcase Logo
                    Surface(
                        color = TajerDeepBlue,
                        shape = RoundedCornerShape(30.dp),
                        border = BorderStroke(2.5.dp, TajerGold),
                        shadowElevation = 12.dp
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_tajer_pro_logo),
                            contentDescription = "شعار تاجر لايت",
                            modifier = Modifier
                                .padding(10.dp)
                                .size(116.dp)
                                .clip(RoundedCornerShape(22.dp))
                        )
                    }

                    // Title & Tagline
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "تاجر لايت",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = TajerDeepBlue,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            color = TajerGoldSoft,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, TajerGoldBorder)
                        ) {
                            Text(
                                text = "دقة الحساب.. وسلاسة الإدارة",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TajerDeepBlueDark,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // White Vision Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = TajerPureWhite),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, TajerDeepBlue.copy(alpha = 0.14f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "رؤيتنا",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TajerDeepBlue
                            )
                            Text(
                                text = "أن يكون تاجر لايت هو المرجع المحاسبي الأول لكل صاحب محل، يجمع بين قوة الأنظمة العالمية وبساطة الاستخدام بدون إنترنت.",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.5.sp,
                                lineHeight = 26.sp,
                                color = TajerInkDark,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // 3 Feature Badges
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WelcomeFeatureBadge(
                            icon = Icons.Default.Lock,
                            label = "أمان محلي 100%"
                        )
                        WelcomeFeatureBadge(
                            icon = Icons.Default.Verified,
                            label = "تقارير معتمدة"
                        )
                        WelcomeFeatureBadge(
                            icon = Icons.Default.Bolt,
                            label = "سرعة فائقة"
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Start Now Button
                Button(
                    onClick = {
                        OnboardingPrefs.markWelcomeSeen(context)
                        onStartNow()
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TajerDeepBlue,
                        contentColor = TajerPureWhite
                    ),
                    border = BorderStroke(1.5.dp, TajerGold),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("welcome_start_now_button")
                ) {
                    Text(
                        text = "ابدأ الآن",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = TajerGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeFeatureBadge(
    icon: ImageVector,
    label: String
) {
    Surface(
        color = TajerPureWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, TajerGoldBorder),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TajerDeepBlue,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = TajerMutedInk
            )
        }
    }
}
