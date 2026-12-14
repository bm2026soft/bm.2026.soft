package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsEntity
import com.example.data.repository.ActivityDbCounts
import com.example.domain.MoneyMath
import com.example.ui.DriveUiState
import com.example.ui.components.DriveAuthDiagnosticBanner
import com.example.ui.components.DriveUploadOptionsDialog
import com.example.ui.components.RealisticIconBadge
import com.example.ui.components.TajerCard
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalTajerColors
import com.example.ui.theme.TajerDeepBlue
import com.example.ui.theme.TajerDeepBlueSoft
import com.example.ui.theme.TajerGold
import com.example.ui.theme.TajerGoldSoft
import com.example.ui.theme.TajerPureWhite
import com.example.util.DriveBackupSecurity

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BackupScreen(
    settings: AppSettingsEntity?,
    dbCounts: ActivityDbCounts,
    driveState: DriveUiState,
    isSendingEmailBackup: Boolean,
    onOpenDriveScreen: () -> Unit,
    onOpenEmailScreen: () -> Unit,
    onOpenLocalScreen: () -> Unit,
    onLinkOrSwitchGoogleAccount: () -> Unit,
    onUploadToDriveNow: (encryptionPassword: String?) -> Unit,
    onOpenDriveRestoreBrowser: () -> Unit,
    onSendEncryptedEmailBackup: (recipientEmail: String, password: String) -> Unit,
    onSaveLocalJsonBackup: () -> Unit,
    onRestoreExternalLocalFile: () -> Unit,
    onFallbackSystemAccountPicker: (() -> Unit)? = null,
    onDismissAuthError: (() -> Unit)? = null
) {
    val semantic = LocalTajerColors.current
    val linkedEmail = settings?.driveAccountEmail?.trim().orEmpty()
    val isDriveLinked = linkedEmail.isNotBlank()

    var showDriveUploadDialog by remember { mutableStateOf(false) }
    var emailInput by rememberSaveable { mutableStateOf("") }
    var emailPassword by remember { mutableStateOf("") }
    var showEmailPassword by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var pwdError by remember { mutableStateOf<String?>(null) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("backup_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dedicated Last Backup Date Line
            item {
                LastBackupStatusLine(settings = settings)
            }

            // 1. Google Drive Section
            item {
                TajerCard(modifier = Modifier.testTag("backup_section_drive_card")) {
                    BackupSectionHeader(
                        icon = if (isDriveLinked) Icons.Default.CloudDone else Icons.Default.CloudQueue,
                        title = "Google Drive",
                        subtitle = "ربط حسابك الشخصي والنسخ والاستعادة السحابية",
                        iconTint = TajerDeepBlue,
                        iconBg = TajerDeepBlueSoft,
                        onOpenDetails = onOpenDriveScreen,
                        detailsTestTag = "open_drive_screen_button"
                    )

                    Spacer(Modifier.height(12.dp))

                    Surface(
                        color = if (isDriveLinked) {
                            semantic.profitGreenContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "حساب Google Drive",
                                tint = if (isDriveLinked) semantic.profitGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "الإيميل المرتبط",
                                    fontFamily = CairoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (isDriveLinked) linkedEmail else "غير مرتبط بحساب حالياً",
                                    fontFamily = CairoFontFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDriveLinked) semantic.profitGreen else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("drive_linked_email_text")
                                )
                            }
                        }
                    }

                    if (!driveState.lastAuthError.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        DriveAuthDiagnosticBanner(
                            errorMessage = driveState.lastAuthError,
                            errorCode = driveState.lastAuthErrorCode,
                            onRetry = onLinkOrSwitchGoogleAccount,
                            onFallbackAccountPicker = onFallbackSystemAccountPicker,
                            onDismiss = onDismissAuthError
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = onLinkOrSwitchGoogleAccount,
                        enabled = !driveState.isLinking,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TajerDeepBlue,
                            contentColor = TajerPureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("hub_drive_link_account_button")
                    ) {
                        if (driveState.isLinking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = TajerPureWhite
                            )
                        } else {
                            Icon(
                                imageVector = if (isDriveLinked) Icons.Default.SwapHoriz else Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = TajerGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                driveState.isLinking -> "جاري التحقق والربط..."
                                isDriveLinked -> "تبديل الحساب"
                                else -> "ربط الحساب"
                            },
                            fontFamily = CairoFontFamily
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showDriveUploadDialog = true },
                            enabled = isDriveLinked && !driveState.isUploading && !driveState.isRestoring,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = semantic.profitGreen,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(min = 136.dp)
                                .heightIn(min = 48.dp)
                                .testTag("hub_drive_upload_button")
                        ) {
                            if (driveState.isUploading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text("رفع نسخة", fontFamily = CairoFontFamily)
                        }

                        OutlinedButton(
                            onClick = onOpenDriveRestoreBrowser,
                            enabled = isDriveLinked && !driveState.isUploading && !driveState.isRestoring,
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(min = 136.dp)
                                .heightIn(min = 48.dp)
                                .testTag("hub_drive_restore_button")
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("استعادة", fontFamily = CairoFontFamily)
                        }
                    }
                }
            }

            // 2. Email (Encrypted JSON) Section
            item {
                TajerCard(modifier = Modifier.testTag("backup_section_email_card")) {
                    BackupSectionHeader(
                        icon = Icons.Default.Email,
                        title = "البريد الإلكتروني",
                        subtitle = "إرسال نسخة احتياطية بصيغة JSON مشفرة",
                        iconTint = TajerDeepBlue,
                        iconBg = TajerGoldSoft,
                        onOpenDetails = onOpenEmailScreen,
                        detailsTestTag = "open_email_screen_button"
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = {
                            emailInput = it
                            emailError = null
                        },
                        label = { Text("البريد الإلكتروني", fontFamily = CairoFontFamily) },
                        placeholder = { Text("name@example.com") },
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = TajerDeepBlue)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = emailError != null,
                        supportingText = emailError?.let { err -> { Text(err, fontFamily = CairoFontFamily) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_email_input")
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = emailPassword,
                        onValueChange = {
                            emailPassword = it
                            pwdError = null
                        },
                        label = { Text("كلمة مرور التشفير (4 أحرف على الأقل)", fontFamily = CairoFontFamily) },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = semantic.warningAmber)
                        },
                        singleLine = true,
                        visualTransformation = if (showEmailPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(
                                onClick = { showEmailPassword = !showEmailPassword },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (showEmailPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "إظهار أو إخفاء كلمة المرور"
                                )
                            }
                        },
                        isError = pwdError != null,
                        supportingText = pwdError?.let { err -> { Text(err, fontFamily = CairoFontFamily) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_email_password_input")
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val trimmedEmail = emailInput.trim()
                            val trimmedPwd = emailPassword.trim()
                            when {
                                !DriveBackupSecurity.isValidAccountEmail(trimmedEmail) -> {
                                    emailError = "يرجى إدخال بريد إلكتروني صحيح"
                                }
                                trimmedPwd.length < 4 -> {
                                    pwdError = "أدخل كلمة مرور التشفير (4 أحرف أو أرقام على الأقل)"
                                }
                                else -> {
                                    onSendEncryptedEmailBackup(trimmedEmail, trimmedPwd)
                                }
                            }
                        },
                        enabled = !isSendingEmailBackup,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TajerDeepBlue,
                            contentColor = TajerPureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("hub_send_encrypted_email_button")
                    ) {
                        if (isSendingEmailBackup) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = TajerGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("إرسال نسخة (JSON مشفرة)", fontFamily = CairoFontFamily)
                    }
                }
            }

            // 3. Local Backups Section
            item {
                TajerCard(modifier = Modifier.testTag("backup_section_local_card")) {
                    BackupSectionHeader(
                        icon = Icons.Default.Storage,
                        title = "النسخ المحلية",
                        subtitle = "حفظ ملف JSON على الجهاز أو استعادة ملف خارجي",
                        iconTint = semantic.profitGreen,
                        iconBg = semantic.profitGreenContainer,
                        onOpenDetails = onOpenLocalScreen,
                        detailsTestTag = "open_local_screen_button"
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "السجلات الحالية: ${dbCounts.items} صنف • ${dbCounts.accounts} حساب • ${dbCounts.invoices} فاتورة",
                        fontFamily = CairoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = onSaveLocalJsonBackup,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TajerDeepBlue,
                            contentColor = TajerPureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("hub_save_local_json_button")
                    ) {
                        Icon(Icons.Default.SaveAlt, contentDescription = null, tint = TajerGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("حفظ نسخة (JSON)", fontFamily = CairoFontFamily)
                    }

                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = onRestoreExternalLocalFile,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = semantic.debtRed,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("hub_restore_external_file_button")
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("استعادة ملف خارجي", fontFamily = CairoFontFamily)
                    }
                }
            }
        }
    }

    if (showDriveUploadDialog) {
        DriveUploadOptionsDialog(
            onDismiss = { showDriveUploadDialog = false },
            onConfirmUpload = { pwd ->
                showDriveUploadDialog = false
                onUploadToDriveNow(pwd)
            }
        )
    }
}

@Composable
fun LastBackupStatusLine(
    settings: AppSettingsEntity?,
    modifier: Modifier = Modifier
) {
    val semantic = LocalTajerColors.current
    val latestTimestamp = listOfNotNull(
        settings?.lastBackupAt,
        settings?.lastDriveBackupAt
    ).maxOrNull()

    Surface(
        color = if (latestTimestamp != null) {
            semantic.profitGreenContainer.copy(alpha = 0.5f)
        } else {
            TajerGoldSoft
        },
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("last_backup_date_line")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = "تاريخ آخر نسخة احتياطية",
                tint = if (latestTimestamp != null) semantic.profitGreen else TajerDeepBlue,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (latestTimestamp != null) {
                    "تاريخ آخر نسخة احتياطية: ${MoneyMath.formatDateTime(latestTimestamp)}"
                } else {
                    "تاريخ آخر نسخة احتياطية: لم يتم إنشاء نسخة بعد"
                },
                fontFamily = CairoFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
internal fun BackupSectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    iconBg: Color,
    onOpenDetails: (() -> Unit)? = null,
    detailsTestTag: String = ""
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RealisticIconBadge(
            icon = icon,
            iconTint = iconTint,
            containerColor = iconBg,
            size = 42.dp,
            iconSize = 22.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = CairoFontFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontFamily = CairoFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (onOpenDetails != null) {
            TextButton(
                onClick = onOpenDetails,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(detailsTestTag)
            ) {
                Text("التفاصيل", fontFamily = CairoFontFamily)
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                    contentDescription = "فتح قسم $title",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
    HorizontalDivider(
        modifier = Modifier.padding(top = 10.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    )
}
