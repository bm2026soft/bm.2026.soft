package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.TajerDeepBlue
import com.example.ui.theme.TajerDeepBlueDark
import com.example.ui.theme.TajerDeepBlueNight
import com.example.ui.theme.TajerDeepBlueSoft
import com.example.ui.theme.TajerGold
import com.example.ui.theme.TajerGoldBorder
import com.example.ui.theme.TajerGoldSoft
import com.example.ui.theme.TajerInkDark
import com.example.ui.theme.TajerMutedInk
import com.example.ui.theme.TajerPureWhite
import com.example.util.OnboardingPrefs

private data class DisclaimerSection(
    val title: String,
    val description: String,
    val icon: ImageVector
)

private val disclaimerSections = listOf(
    DisclaimerSection(
        title = "أداة تنظيم مساعدة",
        description = "التطبيق أداة إلكترونية شخصية لتسهيل متابعة الأعمال، ولا يغني عن المستندات القانونية أو الاستشارات المحاسبية والضريبية المعتمدة.",
        icon = Icons.Default.Gavel
    ),
    DisclaimerSection(
        title = "دقة الإدخال والمراجعة",
        description = "تعتمد دقة التقارير على صحة البيانات التي يدخلها المستخدم، لذا ينصح دائماً بمطابقة الأرصدة مع الوثائق.",
        icon = Icons.Default.FactCheck
    ),
    DisclaimerSection(
        title = "مسؤولية النسخ الاحتياطي",
        description = "نظراً لعدم وجود خوادم سحابية إجبارية، فإن أخذ نسخ احتياطية دورية وحفظها في مكان آمن (بما فيها Drive) وكلمة المرور يقع ضمن مسؤولية المستخدم، ولا يتحمل المطور مسؤولية فقدان البيانات.",
        icon = Icons.Default.Backup
    ),
    DisclaimerSection(
        title = "حفظ خاص على هاتفك 100%",
        description = "جميع البيانات محفوظة محلياً (Offline-First) ولا يتم رفعها لأي جهة خارجية إلا إذا اختار المستخدم النسخ الاحتياطي.",
        icon = Icons.Default.PhoneAndroid
    ),
    DisclaimerSection(
        title = "بدون إعلانات",
        description = "التطبيق خالٍ تماماً من الإعلانات وأدوات التتبع.",
        icon = Icons.Default.Block
    )
)

@Composable
fun DisclaimerScreen(
    isFullScreen: Boolean = true,
    onAcceptAndContinue: () -> Unit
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
                .background(TajerDeepBlueSoft.copy(alpha = 0.4f))
                .then(safeInsetsModifier)
                .testTag("disclaimer_screen")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
                    .align(Alignment.TopCenter)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Main Title
                    Text(
                        text = "إخلاء المسؤولية والشروط",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        color = TajerDeepBlue
                    )

                    // Light Highlighted Card
                    Surface(
                        color = TajerGoldSoft,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.2.dp, TajerGoldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = TajerPureWhite,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, TajerGoldBorder),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = "الخصوصية والأمان",
                                        tint = TajerDeepBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Text(
                                text = "خصوصيتك وأمان بياناتك في تاجر لايت أولوية قصوى دائماً",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                lineHeight = 23.sp,
                                color = TajerDeepBlueDark,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Ordered Section Cards with Icons
                    disclaimerSections.forEach { section ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = TajerPureWhite),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, TajerDeepBlue.copy(alpha = 0.12f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = TajerDeepBlueSoft,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = section.icon,
                                            contentDescription = section.title,
                                            tint = TajerDeepBlue,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = section.title,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TajerInkDark
                                    )
                                    Text(
                                        text = section.description,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 13.5.sp,
                                        lineHeight = 22.sp,
                                        color = TajerMutedInk
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                }

                // Bottom Acceptance Bar
                Surface(
                    color = TajerPureWhite,
                    tonalElevation = 4.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            OnboardingPrefs.markDisclaimerAccepted(context)
                            onAcceptAndContinue()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TajerDeepBlue,
                            contentColor = TajerPureWhite
                        ),
                        border = BorderStroke(1.5.dp, TajerGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .heightIn(min = 54.dp)
                            .testTag("disclaimer_accept_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = TajerGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "أوافق وأتحمل المسؤولية",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TajerPureWhite
                        )
                    }
                }
            }
        }
    }
}
