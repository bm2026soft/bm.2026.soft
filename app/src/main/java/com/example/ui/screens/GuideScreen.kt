package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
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

private data class ShopGuideStep(
    val number: Int,
    val title: String,
    val subtitle: String,
    val details: String,
    val accountingTip: String
)

private val shopGuideSteps = listOf(
    ShopGuideStep(
        number = 1,
        title = "إضافة الأصناف والمخزون",
        subtitle = "الأسعار، الصلاحية، والحد الأدنى",
        details = "ابدأ بإدخال أصناف محلك عبر قسم المخزون أو بالمسح السريع للباركود، وحدد سعر الشراء وسعر البيع والحد الأدنى للتنبيه، بالإضافة لتاريخ الصلاحية إن وجد.",
        accountingTip = "ملاحظة محاسبية: تسجيل تكلفة الشراء بدقة عند إضافة الصنف هو الأساس الصحيح لحساب صافي الربح وتقييم المخزون."
    ),
    ShopGuideStep(
        number = 2,
        title = "إدارة العملاء والموردين",
        subtitle = "تسجيل الأرصدة الافتتاحية",
        details = "أضف حسابات العملاء والموردين مع أرقام الهواتف، وسجّل أي رصيد سابق (لك أو عليك) كرصيد افتتاحي منظم مع إمكانية ضبط السقف التأميني للآجل.",
        accountingTip = "ملاحظة محاسبية: الفصل بين حساب العميل المدين وحساب المورد الدائن يمنع تداخل الذمم ويُبقي كشف الحساب دقيقاً من أول يوم."
    ),
    ShopGuideStep(
        number = 3,
        title = "إصدار الفواتير",
        subtitle = "بيع وشراء، نقدي وآجل",
        details = "أنشئ فواتير البيع والشراء بسرعة عبر نقطة البيع؛ اختر (نقدي) للتسوية الفورية للصندوق أو (آجل) لتقييد المبلغ في ذمة العميل أو المورد، مع دعم السداد الجزئي والمرتجعات.",
        accountingTip = "ملاحظة محاسبية: الفاتورة النقدية تُغذي الصندوق والمبيعات مباشرة دون زيادة دين العميل، بينما الفاتورة الآجلة تزيد الرصيد التراكمي للعميل."
    ),
    ShopGuideStep(
        number = 4,
        title = "الجرد الفعلي",
        subtitle = "تسوية الكميات",
        details = "قارن الكميات الحقيقية على الرفوف مع رصيد النظام عبر أداة الجرد السريع في المخزون، وسجّل الفروقات (الزيادة أو العجز أو التالف) لتحديث الكميات فوراً.",
        accountingTip = "ملاحظة محاسبية: إجراء الجرد الفعلي بانتظام ومعالجة التالف والهالك يحمي توازن المخزون ويمنع تضخم الأرباح الدفترية."
    ),
    ShopGuideStep(
        number = 5,
        title = "التقارير المحاسبية",
        subtitle = "ميزان المراجعة، الدخل والخرج، كشوف الحسابات PDF",
        details = "راجع أداء محلك في أي وقت عبر قسم التقارير: تحقق من ميزان المراجعة العام المتوازن، قائمة الدخل والمصروفات النقدية، واطبع أو شارك كشوف الحسابات بصيغة PDF.",
        accountingTip = "ملاحظة محاسبية: توازن جانبي المدين والدائن في ميزان المراجعة يؤكد سلامة جميع القيود والفواتير والسندات المسجلة."
    )
)

@Composable
fun GuideScreen() {
    var expandedStepNumber by rememberSaveable { mutableStateOf<Int?>(1) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TajerDeepBlueSoft.copy(alpha = 0.45f))
                .testTag("guide_screen")
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = TajerDeepBlue),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, TajerGold.copy(alpha = 0.6f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                color = TajerGold,
                                shape = CircleShape,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.MenuBook,
                                        contentDescription = "دليل صاحب المحل",
                                        tint = TajerDeepBlueNight,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "دليل استخدام تاجر لايت",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = TajerPureWhite
                                )
                                Text(
                                    text = "خطوات عملية مرتبة لإدارة حسابات محلك بدقة وسهولة",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 13.sp,
                                    color = TajerGoldSoft
                                )
                            }
                        }
                    }
                }

                items(shopGuideSteps, key = { it.number }) { step ->
                    val isExpanded = expandedStepNumber == step.number
                    GuideAccordionCard(
                        step = step,
                        expanded = isExpanded,
                        onToggle = {
                            expandedStepNumber = if (isExpanded) null else step.number
                        }
                    )
                }

                item {
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun GuideAccordionCard(
    step: ShopGuideStep,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(250),
        label = "guide_arrow_rotation"
    )

    Card(
        onClick = onToggle,
        colors = CardDefaults.cardColors(containerColor = TajerPureWhite),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (expanded) 1.5.dp else 1.dp,
            color = if (expanded) TajerGold else TajerDeepBlue.copy(alpha = 0.14f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 5.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guide_step_card_${step.number}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Step Number inside Golden Circle
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(TajerGold),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = step.number.toString(),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = TajerDeepBlueNight
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = step.title,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = TajerDeepBlue
                    )
                    Text(
                        text = step.subtitle,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = TajerMutedInk
                    )
                }

                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "طي التفاصيل" else "توسيع التفاصيل",
                    tint = TajerDeepBlue,
                    modifier = Modifier
                        .size(26.dp)
                        .rotate(arrowRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(200)) + expandVertically(tween(240)),
                exit = fadeOut(tween(150)) + shrinkVertically(tween(200))
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = TajerDeepBlueSoft)

                    Text(
                        text = step.details,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        color = TajerInkDark
                    )

                    // Golden Accounting Tip Box
                    Surface(
                        color = TajerGoldSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, TajerGoldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "نصيحة محاسبية",
                                tint = TajerDeepBlueDark,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                            )
                            Text(
                                text = step.accountingTip,
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                lineHeight = 22.sp,
                                color = TajerDeepBlueNight,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
