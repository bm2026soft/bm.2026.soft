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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ActivityType
import com.example.domain.AppLanguage
import com.example.domain.CurrencyCatalog
import com.example.domain.LocalTajerStrings
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LocalTajerColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupWizardScreen(
    isAddingAdditionalActivity: Boolean = false,
    selectedLanguage: AppLanguage = AppLanguage.AR,
    onLanguageChange: (AppLanguage) -> Unit = {},
    onCancelAdd: (() -> Unit)? = null,
    onComplete: (
        businessName: String,
        senderName: String,
        phoneNumbers: String,
        businessAddress: String,
        currency: String,
        activityType: ActivityType,
        loadSampleData: Boolean
    ) -> Unit
) {
    val s = LocalTajerStrings.current
    var businessName by remember { mutableStateOf("") }
    var senderName by remember { mutableStateOf("") }
    var phoneNumbers by remember { mutableStateOf("") }
    var businessAddress by remember { mutableStateOf("") }
    var senderEditedManually by remember { mutableStateOf(false) }
    var currency by remember { mutableStateOf(CurrencyCatalog.DEFAULT_BASE_CURRENCY) }
    var selectedType by remember { mutableStateOf(ActivityType.GROCERY) }
    var loadSample by remember { mutableStateOf(true) }

    val currencies = remember { CurrencyCatalog.presets.map { it.symbol } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(EmeraldPrimary, EmeraldDark)))
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_tajer_pro_logo),
                        contentDescription = "شعار تاجر برو",
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Column {
                        Text(
                            text = if (isAddingAdditionalActivity) s.setupNewActivity else s.appName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "نظام محاسبي ومخزني متكامل يعمل 100% بدون إنترنت",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            // Global Language Picker Card
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalTajerColors.current.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = s.languageLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val isSelected = selectedLanguage == lang
                            FilterChip(
                                selected = isSelected,
                                onClick = { onLanguageChange(lang) },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                label = { Text(lang.nativeName, maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("setup_lang_${lang.code}")
                            )
                        }
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalTajerColors.current.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. بيانات النشاط التجاري",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = businessName,
                        onValueChange = {
                            businessName = it
                            if (!senderEditedManually) senderName = it
                        },
                        label = { Text("اسم المتجر / النشاط *") },
                        placeholder = { Text("مثال: سوبرماركت البركة أو صيدلية النور") },
                        leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_business_name")
                    )

                    OutlinedTextField(
                        value = senderName,
                        onValueChange = {
                            senderName = it
                            senderEditedManually = true
                        },
                        label = { Text("اسم المرسل في رسائل واتساب و SMS") },
                        placeholder = { Text("يظهر تلقائياً في رأس كل رسالة وتقرير") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_sender_name")
                    )

                    OutlinedTextField(
                        value = phoneNumbers,
                        onValueChange = { phoneNumbers = it },
                        label = { Text("أرقام المنشأة للتواصل (جوال / هاتف / واتساب)") },
                        placeholder = { Text("مثال: 0501234567 • 0112233445") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_phone_numbers")
                    )

                    OutlinedTextField(
                        value = businessAddress,
                        onValueChange = { businessAddress = it },
                        label = { Text("العنوان / الفرع (اختياري)") },
                        placeholder = { Text("يظهر في ترويسة التقارير وكشوف الحساب PDF") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "${s.baseCurrencyTitle} (${CurrencyCatalog.displayName(currency, selectedLanguage)})",
                        style = MaterialTheme.typography.titleSmall
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currencies.forEach { sym ->
                            FilterChip(
                                selected = currency == sym,
                                onClick = { currency = sym },
                                label = { Text(sym) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = currency,
                        onValueChange = { currency = it },
                        label = { Text("أو اكتب رمز عملة مخصص") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LocalTajerColors.current.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "2. نوع النشاط (يتكيف التطبيق تلقائياً)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    ActivityType.entries.forEach { type ->
                        val isSelected = selectedType == type
                        Card(
                            onClick = { selectedType = type },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else LocalTajerColors.current.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("activity_type_${type.code}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        type.titleAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        type.subtitleAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "محدد",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                onClick = { loadSample = !loadSample },
                shape = MaterialTheme.shapes.medium,
                color = GoldAccent.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = loadSample, onCheckedChange = { loadSample = it })
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "تحميل بيانات تجريبية للتجربة الفورية",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            "يضيف أصنافاً وحسابات وفواتير تناسب النشاط المختار",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (onCancelAdd != null) {
                    OutlinedButton(
                        onClick = onCancelAdd,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                    ) {
                        Text(s.cancel)
                    }
                }
                Button(
                    onClick = {
                        val finalName = businessName.trim().ifEmpty { selectedType.titleAr }
                        val finalSender = senderName.trim().ifEmpty { finalName }
                        onComplete(
                            finalName,
                            finalSender,
                            phoneNumbers.trim(),
                            businessAddress.trim(),
                            currency.trim().ifEmpty { CurrencyCatalog.DEFAULT_BASE_CURRENCY },
                            selectedType,
                            loadSample
                        )
                    },
                    modifier = Modifier
                        .weight(2f)
                        .heightIn(min = 52.dp)
                        .testTag("setup_complete_button")
                ) {
                    Text(
                        if (isAddingAdditionalActivity) "إنشاء وتفعيل النشاط" else "بدء العمل في تاجر برو",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
