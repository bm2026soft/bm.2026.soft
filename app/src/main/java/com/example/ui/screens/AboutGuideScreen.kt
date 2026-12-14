package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.TajerCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalTajerColors
import com.example.util.MessagingHelper

private enum class AboutFilter(val labelAr: String) {
    ALL("الكل"),
    VISION("الشعار والرؤية"),
    PRIVACY("الخصوصية والأمان"),
    DISCLAIMER("إخلاء المسؤولية"),
    GUIDE("شرح البرنامج"),
    DEVELOPER("المطور")
}

private data class GuideStep(
    val number: Int,
    val title: String,
    val body: String
)

@Composable
fun AboutGuideScreen(
    isAdmin: Boolean,
    onOpenSettings: () -> Unit,
    onCopiedToast: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var activeFilter by remember { mutableStateOf(AboutFilter.ALL) }
    var expandedStep by remember { mutableStateOf<Int?>(1) }

    val guideSteps = remember {
        listOf(
            GuideStep(
                1,
                "1. إعداد النشاط وتفعيل تعدد الأنشطة (الإعدادات)",
                "ابدأ بضبط اسم النشاط واسم المرسل والعملة ونوع النشاط (بقالة، صيدلية، مكتبة، مدرسة، أو عام) لتتكيف كل الشاشات تلقائياً. يمكنك من الإعدادات تفعيل «تعدد الأنشطة» لإدارة أكثر من متجر أو مدرسة بعزل تام للبيانات، كما يمكنك ضبط عرض ورق الطباعة (58mm/80mm) وتفعيل صلاحيات المدير والكاشير."
            ),
            GuideStep(
                2,
                "2. إدارة الأصناف أو الرسوم والاستيراد/التصدير من إكسل (المخزون / الرسوم)",
                "أضف الأصناف أو الرسوم الدراسية مع أسعار الشراء والبيع والكمية وحد التنبيه، بالإضافة لحقول تاريخ الانتهاء والتشغيلة للصيدليات وخدمات الطباعة للمكتبات. من قائمة ⋮ العلوية يمكنك تنزيل نموذج Excel فارغ أو استيراد آلاف الأصناف دفعة واحدة مع معاينة المكرر."
            ),
            GuideStep(
                3,
                "3. البيع السريع والفواتير وقراءة الباركود والطباعة الحرارية (نقطة البيع)",
                "ابحث بالاسم أو امسح الباركود بالكاميرا لإضافة الصنف فوراً للسلة، واختر الدفع (نقدي، آجل بالكامل، أو دفع جزئي مع ترحيل الباقي آلياً للحساب). عند الاعتماد تظهر نافذة الإيصال للطباعة الحرارية 58mm/80mm أو التصدير PDF أو المشاركة عبر واتساب."
            ),
            GuideStep(
                4,
                "4. العملاء/الطلاب والموردين والسندات وكشوف الحساب (الحسابات)",
                "تابع أرصدة العملاء أو الطلاب وأولياء الأمور والموردين بألوان واضحة (أحمر للديون وأخضر للأرصدة الدائنة). استخدم قائمة ⋮ بجانب كل اسم لإصدار سند قبض أو صرف أو استعراض كشف حساب مفلتر بالتاريخ وتصديره بصيغة PDF عربية."
            ),
            GuideStep(
                5,
                "5. المراسلات الفردية والجماعية عبر واتساب وSMS (المراسلات الذكية)",
                "صمم قوالب رسائل بالمتغيرات ({name}، {balance}، {currency}، {date}) أو رسالة موحدة مع إضافة ترويسة اسم النشاط تلقائياً. صفِّ المدينين أو المتأخرين وأطلق قائمة الإرسال الجماعي خطوة بخطوة مع توثيق كل رسالة في السجل المحلي."
            ),
            GuideStep(
                6,
                "6. التقارير الذكية والأرباح والنسخ الاحتياطي (التقارير والإعدادات)",
                "راجع قائمة الأرباح والخسائر المحسوبة بتكلفة المتوسط المرجح، ومطابقة الصندوق النقدي، ورادار الصلاحية، وسجل التدقيق المحاسبي. ويمكنك تفعيل خيار النسخ الاحتياطي من الإعدادات لتصدير أو استعادة نسخة JSON كاملة في أي وقت."
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Filter Pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AboutFilter.entries) { filter ->
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { activeFilter = filter },
                        label = { Text(filter.labelAr) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("about_filter_${filter.name}")
                    )
                }
            }
        }

        // 2. Hero Brand Card + Vision & Mission
        if (activeFilter == AboutFilter.ALL || activeFilter == AboutFilter.VISION) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF064E3B))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_tajer_pro_logo),
                                contentDescription = "شعار تاجر برو",
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column {
                                Text(
                                    text = "تاجر برو",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = GoldLight,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "منظومة محاسبة وإدارة متكاملة تعمل 100% بدون إنترنت للمتاجر والصيدليات والمكتبات ومحلات الخضار والمدارس وتعدد الأنشطة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }

                        Surface(
                            color = GoldAccent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "«أمانةُ الرقم.. وراحةُ البال»",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                            )
                        }
                    }
                }
            }

            item {
                TajerCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("رؤيتنا", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "أن يكون «تاجر برو» المرجع المحاسبي والإداري العملي لكل صاحب مشروع أو متجر أو مدرسة لإدارة المبيعات والمخزون والحسابات والأقساط والتقارير بدقة وسهولة بدون الاعتماد على الإنترنت.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Text("رسالتنا", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "توفير نظام رقمي موثوق يعمل محلياً بسرعة عالية، يكيّف مسمياته وتقاريره حسب النشاط، ويسهّل الفواتير والسندات والرسائل وتقارير الربحية مع التزام صارم بخصوصية البيانات.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // 4. Privacy & Security Section
        if (activeFilter == AboutFilter.ALL || activeFilter == AboutFilter.PRIVACY) {
            item {
                TajerCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = LocalTajerColors.current.profitGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("الخصوصية والأمان (Offline-First)", style = MaterialTheme.typography.titleMedium, color = LocalTajerColors.current.profitGreen)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("• تخزين محلي 100% على جهازك (SQLite/Room) بدون أي رفع تلقائي للسحابة.", style = MaterialTheme.typography.bodyMedium)
                    Text("• لا توجد إعلانات أو تتبع أو جمع بيانات مالية خارج جهازك.", style = MaterialTheme.typography.bodyMedium)
                    Text("• نسخ احتياطية منظمة (JSON) وتصديرات Excel/PDF اختيارية تحت تحكمك الكامل.", style = MaterialTheme.typography.bodyMedium)
                    Text("• حماية برمز مرور (PIN) لفصل صلاحيات المدير عن الكاشير وقفل الشاشة.", style = MaterialTheme.typography.bodyMedium)
                    Text("• أقل صلاحيات ممكنة: الكاميرا تُطلب فقط عند مسح الباركود مع بديل يدوي دائم.", style = MaterialTheme.typography.bodyMedium)
                    if (isAdmin) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("فتح إعدادات الأمان والنسخ الاحتياطي")
                        }
                    }
                }
            }
        }

        // 5. Disclaimer & Terms Section
        if (activeFilter == AboutFilter.ALL || activeFilter == AboutFilter.DISCLAIMER) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Gavel, contentDescription = null, tint = LocalTajerColors.current.warningAmber)
                        Spacer(Modifier.width(8.dp))
                        Text("إخلاء المسؤولية والشروط", style = MaterialTheme.typography.titleMedium)
                    }
                    DisclaimerCard(
                        title = "أداة تنظيم محاسبية وإدارية مساعدة",
                        desc = "يعمل «تاجر برو» كأداة تقنية مساعدة لتنظيم الفواتير والمخزون والحسابات والتقارير، ولا يُغني عن المراجعة المحاسبية أو الضريبية القانونية المعتمدة عند الحاجة."
                    )
                    DisclaimerCard(
                        title = "دقة الإدخال والمراجعة",
                        desc = "تعتمد صحة التقارير والأرباح والأرصدة على دقة البيانات والأسعار والكميات المُدخلة من قِبل المستخدم أو المستوردة من ملفات Excel."
                    )
                    DisclaimerCard(
                        title = "مسؤولية النسخ الاحتياطي ورموز المرور",
                        desc = "نظراً لأن جميع البيانات محفوظة محلياً على جهازك فقط، يتحمل المستخدم مسؤولية أخذ نسخ احتياطية دورية وحفظ رمز مرور المدير (PIN) في مكان آمن."
                    )
                }
            }
        }

        // 6. Step-by-Step Accordion Guide
        if (activeFilter == AboutFilter.ALL || activeFilter == AboutFilter.GUIDE) {
            item {
                Text(
                    "شرح عمل البرنامج خطوة بخطوة",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(guideSteps, key = { it.number }) { step ->
                val isOpen = expandedStep == step.number
                TajerCard(onClick = { expandedStep = if (isOpen) null else step.number }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            step.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isOpen) "طي" else "عرض"
                        )
                    }
                    AnimatedVisibility(visible = isOpen) {
                        Text(
                            text = step.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }

        // 7. Developer & Contact Card (BM-SOFT®)
        if (activeFilter == AboutFilter.ALL || activeFilter == AboutFilter.DEVELOPER) {
            item {
                TajerCard {
                    Text(
                        "معلومات المطور والتواصل (BM-SOFT®)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))

                    ContactActionRow(
                        icon = Icons.Default.Email,
                        label = "البريد الإلكتروني",
                        value = "bm.2026.soft@gmail.com",
                        onOpen = { MessagingHelper.launchEmail(context, "bm.2026.soft@gmail.com") },
                        onCopy = {
                            clipboard.setText(AnnotatedString("bm.2026.soft@gmail.com"))
                            onCopiedToast("تم نسخ البريد الإلكتروني")
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    ContactActionRow(
                        icon = Icons.Default.Message,
                        label = "واتساب الدعم الفني",
                        value = "+967717806060",
                        onOpen = { MessagingHelper.launchUrl(context, "https://wa.me/967717806060") },
                        onCopy = {
                            clipboard.setText(AnnotatedString("+967717806060"))
                            onCopiedToast("تم نسخ رقم الواتساب")
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    ContactActionRow(
                        icon = Icons.Default.Send,
                        label = "تيليجرام",
                        value = "@BM_2026_SOFT",
                        onOpen = { MessagingHelper.launchUrl(context, "https://t.me/BM_2026_SOFT") },
                        onCopy = {
                            clipboard.setText(AnnotatedString("@BM_2026_SOFT"))
                            onCopiedToast("تم نسخ معرف التيليجرام")
                        }
                    )

                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "حقوق الملكية محفوظة ® BM-SOFT",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DisclaimerCard(title: String, desc: String) {
    TajerCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = LocalTajerColors.current.warningAmber, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ContactActionRow(
    icon: ImageVector,
    label: String,
    value: String,
    onOpen: () -> Unit,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
        Button(
            onClick = onOpen,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text("فتح")
        }
        Spacer(Modifier.width(4.dp))
        IconButton(
            onClick = onCopy,
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Icon(Icons.Default.ContentCopy, contentDescription = "نسخ $label")
        }
    }
}
