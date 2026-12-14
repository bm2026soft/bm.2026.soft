package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.components.TajerCard
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.tabularNumbers
import com.example.util.DeviceIdentifier
import com.example.util.LicenseStatusInfo
import com.example.util.LicenseStatusType
import com.example.util.MessagingHelper

const val SUBSCRIPTION_WHATSAPP_NUMBER = "967717806060"

fun buildSubscriptionRenewalWhatsAppMessage(deviceId: String): String =
    "مرحباً، أريد تجديد اشتراك تاجر برو. معرف جهازي: $deviceId"

fun openSubscriptionWhatsApp(context: Context, deviceId: String): Boolean {
    val message = buildSubscriptionRenewalWhatsAppMessage(deviceId)
    return MessagingHelper.launchWhatsApp(context, SUBSCRIPTION_WHATSAPP_NUMBER, message)
}

private fun featureDisplayNameAr(code: String): String = when (code.lowercase()) {
    "pos" -> "نقاط البيع والفواتير"
    "inv" -> "المخزون والأصناف"
    "cust" -> "العملاء والموردون"
    "rep" -> "التقارير المالية"
    "bkp" -> "النسخ الاحتياطي"
    "wa" -> "مراسلات واتساب"
    else -> code.uppercase()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivationScreen(
    licenseStatus: LicenseStatusInfo,
    onVerifyCode: (String) -> Result<LicenseStatusInfo>,
    onNotify: (String) -> Unit,
    onActivationSuccess: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val semantic = LocalTajerColors.current

    val deviceId = remember(context) { DeviceIdentifier.getDeviceId(context) }
    var codeInput by rememberSaveable { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val statusColor = when (licenseStatus.status) {
        LicenseStatusType.ACTIVE -> semantic.profitGreen
        LicenseStatusType.TRIAL -> semantic.infoBlue
        LicenseStatusType.EXPIRED, LicenseStatusType.REVOKED, LicenseStatusType.TAMPERED -> semantic.debtRed
    }
    val statusContainer = when (licenseStatus.status) {
        LicenseStatusType.ACTIVE -> semantic.profitGreenContainer
        LicenseStatusType.TRIAL -> semantic.infoBlueContainer
        LicenseStatusType.EXPIRED, LicenseStatusType.REVOKED, LicenseStatusType.TAMPERED -> semantic.debtRedContainer
    }
    val statusIcon = when (licenseStatus.status) {
        LicenseStatusType.ACTIVE -> Icons.Default.VerifiedUser
        LicenseStatusType.TRIAL -> Icons.Default.Schedule
        LicenseStatusType.EXPIRED, LicenseStatusType.REVOKED, LicenseStatusType.TAMPERED -> Icons.Default.Lock
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("activation_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Current Subscription Status Summary Card
        item {
            TajerCard(containerColor = statusContainer.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = statusColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = licenseStatus.status.labelAr,
                            tint = statusColor,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "حالة الترخيص: ${licenseStatus.status.labelAr}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                        if (licenseStatus.expiryFormatted.isNotBlank() && licenseStatus.expiryFormatted != "--") {
                            Text(
                                text = "تاريخ الانتهاء: ${licenseStatus.expiryFormatted} • المتبقي: ${licenseStatus.remainingDays} يوم",
                                style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else if (licenseStatus.message.isNotBlank()) {
                            Text(
                                text = licenseStatus.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = statusColor
                            )
                        }
                    }
                }

                if (licenseStatus.isReadOnly) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = semantic.debtRedContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = semantic.debtRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (licenseStatus.status == LicenseStatusType.TAMPERED ||
                                    licenseStatus.status == LicenseStatusType.REVOKED
                                ) {
                                    licenseStatus.message
                                } else {
                                    "التطبيق حالياً في وضع القراءة فقط. الطباعة وتصدير PDF والنسخ الاحتياطي متاحة دائماً."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.debtRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else if (licenseStatus.enabledFeatures.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "الوحدات المفعّلة:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        licenseStatus.enabledFeatures.forEach { feat ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = featureDisplayNameAr(feat),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Prominent Device Identifier Card with Copy & WhatsApp buttons
        item {
            TajerCard {
                Text(
                    text = "معرف الجهاز الخاص بك",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "معرف جهازك: $deviceId",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("activation_device_id_text")
                        )
                        SelectionContainer {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = deviceId.ifBlank { "-" },
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(deviceId))
                            onNotify("تم نسخ معرف الجهاز")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("copy_device_id_btn")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "نسخ معرف الجهاز", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("نسخ")
                    }

                    Button(
                        onClick = {
                            val launched = openSubscriptionWhatsApp(context, deviceId)
                            if (!launched) {
                                onNotify("تعذر فتح واتساب")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = semantic.profitGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("send_device_id_whatsapp_btn")
                    ) {
                        Icon(Icons.Default.Message, contentDescription = "إرسال عبر واتساب", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إرسال عبر واتساب")
                    }
                }
            }
        }

        // 3. Offline Activation Code Input Card
        item {
            TajerCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "إدخال كود التفعيل",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "الصق كود الاشتراك المستلم عبر واتساب لتفعيل التطبيق بدون إنترنت.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = {
                            codeInput = it
                            errorMessage = null
                            successMessage = null
                        },
                        label = { Text("كود التفعيل (License Code)") },
                        placeholder = { Text("eyJhbGciOiJSUzI1NiIs...") },
                        minLines = 3,
                        maxLines = 6,
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        isError = errorMessage != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("activation_code_input")
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clipText = clipboardManager.getText()?.text.orEmpty()
                            if (clipText.isNotBlank()) {
                                codeInput = clipText
                                errorMessage = null
                                successMessage = null
                            } else {
                                onNotify("الحافظة فارغة")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("paste_activation_code_btn")
                    ) {
                        Text("لصق الكود")
                    }

                    Button(
                        onClick = {
                            val result = onVerifyCode(codeInput)
                            result.onSuccess { info ->
                                errorMessage = null
                                successMessage = "تم تفعيل الاشتراك بنجاح حتى ${info.expiryFormatted}"
                                onNotify("تم تفعيل الاشتراك بنجاح")
                                onActivationSuccess()
                            }.onFailure { err ->
                                successMessage = null
                                errorMessage = err.message ?: "فشل التحقق من كود التفعيل"
                            }
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                            .testTag("activate_license_btn")
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تفعيل")
                    }
                }

                errorMessage?.let { err ->
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = semantic.debtRedContainer,
                        border = BorderStroke(1.dp, semantic.debtRed.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("activation_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = "خطأ في التفعيل",
                                tint = semantic.debtRed
                            )
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = semantic.debtRed
                            )
                        }
                    }
                }

                successMessage?.let { ok ->
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = semantic.profitGreenContainer,
                        border = BorderStroke(1.dp, semantic.profitGreen.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("activation_success_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "نجاح التفعيل",
                                tint = semantic.profitGreen
                            )
                            Text(
                                text = ok,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = semantic.profitGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionExpiredDialog(
    onOpenActivation: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val semantic = LocalTajerColors.current
    val deviceId = remember(context) { DeviceIdentifier.getDeviceId(context) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.WarningAmber,
                contentDescription = "انتهى الاشتراك",
                tint = semantic.warningAmber,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "انتهى الاشتراك",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "عزيزي العميل، لقد انتهت صلاحية اشتراكك. أنت الآن في وضع القراءة فقط. للاستمرار يرجى تجديد الاشتراك.",
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(
                    onClick = {
                        onDismiss()
                        onOpenActivation()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("expired_dialog_enter_code_btn")
                ) {
                    Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("لدي كود تفعيل بالفعل — إدخال الكود")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    openSubscriptionWhatsApp(context, deviceId)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = semantic.profitGreen,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("expired_dialog_whatsapp_btn")
            ) {
                Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("تجديد عبر واتساب")
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("expired_dialog_later_btn")
            ) {
                Text("لاحقاً")
            }
        }
    )
}
