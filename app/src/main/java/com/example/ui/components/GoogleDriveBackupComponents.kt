package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsEntity
import com.example.domain.MoneyMath
import com.example.ui.DriveUiState
import com.example.ui.theme.LocalTajerColors
import com.example.util.DriveBackupFile
import com.example.util.DriveBackupSecurity

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoogleDriveBackupCard(
    settings: AppSettingsEntity?,
    driveState: DriveUiState,
    onLinkOrSwitchAccount: () -> Unit,
    onDisconnectAccount: () -> Unit,
    onToggleDailyAutoUpload: (Boolean) -> Unit,
    onToggleDeleteOldAfterUpload: (Boolean) -> Unit,
    onUploadNow: (encryptionPassword: String?) -> Unit,
    onOpenBackupsBrowser: () -> Unit,
    onFallbackSystemAccountPicker: (() -> Unit)? = null,
    onDismissAuthError: (() -> Unit)? = null
) {
    val semantic = LocalTajerColors.current
    val linkedEmail = settings?.driveAccountEmail?.trim().orEmpty()
    val isLinked = linkedEmail.isNotBlank()
    val dailyEnabled = settings?.driveAutoBackupDaily ?: false
    val deleteOldEnabled = settings?.driveDeleteOldAfterUpload ?: false

    var showUploadOptions by remember { mutableStateOf(false) }
    var showDisconnectConfirm by remember { mutableStateOf(false) }

    TajerCard {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "النسخ الاحتياطي السحابي (Google Drive)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "حفظ النسخ في حسابك الشخصي على Google Drive مع الاسترجاع المباشر",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(10.dp))

        // Privacy guarantee banner
        Surface(
            color = semantic.infoBlueContainer.copy(alpha = 0.4f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = semantic.infoBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "خصوصية مقيدة: وصول لمجلد نسخ التطبيق فقط (TajerPro_Backups) دون الاطلاع على ملفاتك الشخصية، وبجلسات مؤقتة بالذاكرة فقط.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Account status panel
        Surface(
            color = if (isLinked) semantic.profitGreenContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isLinked) Icons.Default.CloudDone else Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = if (isLinked) semantic.profitGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isLinked) "الحساب المرتبط حالياً:" else "حالة الربط:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isLinked) linkedEmail else "غير مرتبط بحساب Google Drive بعد",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isLinked) semantic.profitGreen else MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                settings?.lastDriveBackupAt?.let { ts ->
                    Text(
                        text = "آخر رفع سحابي: ${MoneyMath.formatDateTime(ts)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = semantic.profitGreen
                    )
                }
                if (settings?.lastDriveBackupStatus?.isNotBlank() == true) {
                    Text(
                        text = settings.lastDriveBackupStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (!driveState.lastAuthError.isNullOrBlank()) {
            DriveAuthDiagnosticBanner(
                errorMessage = driveState.lastAuthError,
                errorCode = driveState.lastAuthErrorCode,
                onRetry = onLinkOrSwitchAccount,
                onFallbackAccountPicker = onFallbackSystemAccountPicker,
                onDismiss = onDismissAuthError
            )
            Spacer(Modifier.height(10.dp))
        }

        // Account pick / switch / disconnect actions
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onLinkOrSwitchAccount,
                enabled = !driveState.isLinking,
                modifier = Modifier
                    .widthIn(min = 160.dp)
                    .heightIn(min = 48.dp)
                    .testTag("drive_link_switch_btn")
            ) {
                if (driveState.isLinking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = if (isLinked) Icons.Default.SwapHoriz else Icons.Default.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    when {
                        driveState.isLinking -> "جاري التحقق والربط..."
                        isLinked -> "تبديل الحساب"
                        else -> "ربط حساب Google Drive"
                    },
                    maxLines = 2
                )
            }

            if (onFallbackSystemAccountPicker != null && !driveState.isLinking) {
                OutlinedButton(
                    onClick = onFallbackSystemAccountPicker,
                    modifier = Modifier
                        .widthIn(min = 140.dp)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("حسابات الجهاز (بديل)", maxLines = 1)
                }
            }

            if (isLinked) {
                OutlinedButton(
                    onClick = { showDisconnectConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.debtRed),
                    modifier = Modifier
                        .widthIn(min = 140.dp)
                        .heightIn(min = 48.dp)
                        .testTag("drive_disconnect_btn")
                ) {
                    Icon(Icons.Default.LinkOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("فصل الحساب", maxLines = 1)
                }
            }
        }

        if (isLinked) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // Instant upload + browse Drive backups
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showUploadOptions = true },
                    enabled = !driveState.isUploading && !driveState.isRestoring,
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.profitGreen),
                    modifier = Modifier
                        .widthIn(min = 160.dp)
                        .heightIn(min = 48.dp)
                        .testTag("drive_upload_now_btn")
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
                    Text("رفع نسخة فورية", maxLines = 2)
                }

                OutlinedButton(
                    onClick = onOpenBackupsBrowser,
                    enabled = !driveState.isUploading && !driveState.isRestoring,
                    modifier = Modifier
                        .widthIn(min = 160.dp)
                        .heightIn(min = 48.dp)
                        .testTag("drive_browse_backups_btn")
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("النسخ على Drive", maxLines = 2)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // Daily Auto-Upload toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("الرفع اليومي التلقائي إلى Drive", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "يرفع نسخة جديدة يومياً تلقائياً عند توفر الإنترنت",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = dailyEnabled,
                    onCheckedChange = onToggleDailyAutoUpload,
                    modifier = Modifier.testTag("drive_daily_auto_switch")
                )
            }

            Spacer(Modifier.height(8.dp))

            // Delete older backups ONLY after verified upload
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("حذف النسخ القديمة من Drive تلقائياً", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "يتم الحذف فقط بعد التحقق المؤكد من نجاح رفع النسخة الجديدة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = deleteOldEnabled,
                    onCheckedChange = onToggleDeleteOldAfterUpload,
                    modifier = Modifier.testTag("drive_prune_old_switch")
                )
            }
        }
    }

    if (showUploadOptions) {
        DriveUploadOptionsDialog(
            onDismiss = { showUploadOptions = false },
            onConfirmUpload = { pwd ->
                showUploadOptions = false
                onUploadNow(pwd)
            }
        )
    }

    if (showDisconnectConfirm) {
        AlertDialog(
            onDismissRequest = { showDisconnectConfirm = false },
            title = { Text("فصل حساب Google Drive") },
            text = {
                Text(
                    "سيتم إلغاء جلسة الوصول المؤقتة ومسح رمز الدخول وإيقاف الرفع اليومي التلقائي لحساب ($linkedEmail)، بينما تبقى ملفاتك محفوظة داخل Google Drive دون حذف."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDisconnectConfirm = false
                        onDisconnectAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.debtRed),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("تأكيد الفصل وإلغاء الجلسة")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDisconnectConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DriveAuthDiagnosticBanner(
    errorMessage: String,
    errorCode: String,
    onRetry: () -> Unit,
    onFallbackAccountPicker: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null
) {
    val semantic = LocalTajerColors.current
    val clipboard = LocalClipboardManager.current
    var showTechnicalSetup by remember { mutableStateOf(false) }

    Surface(
        color = semantic.debtRed.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("drive_auth_error_banner")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = "تنبيه ربط Google Drive",
                    tint = semantic.debtRed,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (errorCode.isNotBlank()) {
                        Text(
                            text = "رمز التشخيص: $errorCode",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.debtRed
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("إعادة المحاولة")
                }
                if (onFallbackAccountPicker != null) {
                    OutlinedButton(
                        onClick = onFallbackAccountPicker,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("اختيار حساب من الجهاز")
                    }
                }
                TextButton(
                    onClick = { showTechnicalSetup = !showTechnicalSetup },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (showTechnicalSetup) "إخفاء بيانات OAuth" else "بيانات الربط (SHA-1)")
                }
                if (onDismiss != null) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("إغلاق")
                    }
                }
            }

            if (showTechnicalSetup) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val oauthSummary = "Package: ${DriveBackupSecurity.APP_PACKAGE_ID}\n" +
                            "SHA-1: ${DriveBackupSecurity.DEBUG_CERT_SHA1}\n" +
                            "Scope: ${DriveBackupSecurity.DRIVE_FILE_SCOPE_URI}\n" +
                            "Project #: ${DriveBackupSecurity.CLOUD_PROJECT_NUMBER}"
                        Text(
                            text = "في حال استمرار رفض التسجيل من Google Cloud تأكد من إضافة عميل Android OAuth بالبيانات التالية:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = oauthSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(
                            onClick = { clipboard.setText(AnnotatedString(oauthSummary)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "نسخ بيانات OAuth", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("نسخ بيانات التهيئة")
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun DriveUploadOptionsDialog(
    onDismiss: () -> Unit,
    onConfirmUpload: (encryptionPassword: String?) -> Unit
) {
    var encryptWithPassword by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("رفع نسخة احتياطية إلى Google Drive") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "سيتم رفع جميع بيانات الأنشطة والفواتير والسندات والقيود إلى مجلد TajerPro_Backups داخل حسابك الشخصي.",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = encryptWithPassword,
                        onCheckedChange = {
                            encryptWithPassword = it
                            errorMsg = null
                        }
                    )
                    Text("تشفير النسخة بكلمة مرور (AES-256)", style = MaterialTheme.typography.titleSmall)
                }
                if (encryptWithPassword) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMsg = null
                        },
                        label = { Text("كلمة مرور التشفير (لا تُخزن أبداً)") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "إظهار أو إخفاء كلمة المرور"
                                )
                            }
                        },
                        isError = errorMsg != null,
                        supportingText = errorMsg?.let { err -> { Text(err) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (encryptWithPassword && password.trim().length < 4) {
                        errorMsg = "أدخل كلمة مرور من 4 أحرف أو أرقام على الأقل"
                        return@Button
                    }
                    onConfirmUpload(if (encryptWithPassword) password.trim() else null)
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("رفع الآن")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun DriveBackupsManagerDialog(
    driveState: DriveUiState,
    onRefresh: () -> Unit,
    onRestore: (DriveBackupFile) -> Unit,
    onDelete: (DriveBackupFile) -> Unit,
    onDismiss: () -> Unit
) {
    var pendingDelete by remember { mutableStateOf<DriveBackupFile?>(null) }
    var pendingRestore by remember { mutableStateOf<DriveBackupFile?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("النسخ الاحتياطية على Drive", modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onRefresh,
                    enabled = !driveState.isRefreshing,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    if (driveState.isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "تحديث")
                    }
                }
            }
        },
        text = {
            if (driveState.backups.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (driveState.isRefreshing) "جاري جلب النسخ من Google Drive..."
                        else "لا توجد نسخ احتياطية محفوظة في مجلد TajerPro_Backups حتى الآن.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(driveState.backups, key = { it.id }) { file ->
                        DriveBackupRowItem(
                            file = file,
                            isDeleting = driveState.deletingFileId == file.id,
                            isBusy = driveState.isRestoring || driveState.isUploading,
                            onRestoreClick = {
                                if (file.isEncrypted) onRestore(file)
                                else pendingRestore = file
                            },
                            onDeleteClick = { pendingDelete = file }
                        )
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("إغلاق")
            }
        }
    )

    pendingRestore?.let { file ->
        DriveRestoreConfirmDialog(
            file = file,
            onDismiss = { pendingRestore = null },
            onConfirm = {
                pendingRestore = null
                onRestore(file)
            }
        )
    }

    pendingDelete?.let { file ->
        DriveDeleteConfirmDialog(
            file = file,
            onDismiss = { pendingDelete = null },
            onConfirm = {
                pendingDelete = null
                onDelete(file)
            }
        )
    }
}

@Composable
private fun DriveBackupRowItem(
    file: DriveBackupFile,
    isDeleting: Boolean,
    isBusy: Boolean,
    onRestoreClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val semantic = LocalTajerColors.current
    val sizeKb = ((file.sizeBytes + 1023L) / 1024L).coerceAtLeast(1L)
    val dateStr = if (file.createdTimeMillis > 0L) MoneyMath.formatDateTime(file.createdTimeMillis) else "تاريخ غير محدد"

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (file.isEncrypted) Icons.Default.Lock else Icons.Default.CloudDone,
                    contentDescription = if (file.isEncrypted) "نسخة مشفرة" else "نسخة احتياطية",
                    tint = if (file.isEncrypted) semantic.warningAmber else semantic.profitGreen,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = file.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$dateStr • ${sizeKb} KB" + if (file.isEncrypted) " • مشفرة بكلمة مرور" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRestoreClick,
                    enabled = !isDeleting && !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("استعادة")
                }
                OutlinedButton(
                    onClick = onDeleteClick,
                    enabled = !isDeleting && !isBusy,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.debtRed),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    Text("حذف")
                }
            }
        }
    }
}

@Composable
private fun DriveRestoreConfirmDialog(
    file: DriveBackupFile,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تأكيد استعادة النسخة السحابية") },
        text = {
            Text(
                "سيتم استبدال بيانات التطبيق وسنداته الحالية بالنسخة (${file.name}). هل تريد المتابعة؟"
            )
        },
        confirmButton = {
            Button(onClick = onConfirm, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("استعادة الآن")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun DriveDeleteConfirmDialog(
    file: DriveBackupFile,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val semantic = LocalTajerColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("حذف النسخة من Google Drive", color = semantic.debtRed) },
        text = { Text("هل تريد حذف النسخة (${file.name}) نهائياً من Google Drive؟") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = semantic.debtRed),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("حذف")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun DriveDecryptPasswordDialog(
    file: DriveBackupFile,
    errorMessage: String?,
    isBusy: Boolean,
    onConfirmDecryptRestore: (password: String) -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember(file.id) { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = { Text("نسخة احتياطية مشفرة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "الملف (${file.name}) محمي بكلمة مرور. أدخل كلمة المرور لفك التشفير واستعادة البيانات والسندات.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("كلمة مرور فك التشفير") },
                    singleLine = true,
                    enabled = !isBusy,
                    isError = !errorMessage.isNullOrBlank(),
                    supportingText = errorMessage?.let { err ->
                        { Text(err, color = LocalTajerColors.current.debtRed) }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "إظهار أو إخفاء كلمة المرور"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmDecryptRestore(password) },
                enabled = !isBusy && password.isNotBlank(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("فك التشفير والاستعادة")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isBusy,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun LocalEncryptedRestorePasswordDialog(
    fileName: String,
    errorMessage: String?,
    isBusy: Boolean,
    onConfirmDecryptRestore: (password: String) -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember(fileName) { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = { Text("ملف نسخة خارجي مشفر") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "الملف ($fileName) مشفر بكلمة مرور. أدخل كلمة المرور لفك التشفير واستعادة البيانات.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("كلمة مرور فك التشفير") },
                    singleLine = true,
                    enabled = !isBusy,
                    isError = !errorMessage.isNullOrBlank(),
                    supportingText = errorMessage?.let { err ->
                        { Text(err, color = LocalTajerColors.current.debtRed) }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "إظهار أو إخفاء كلمة المرور"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_decrypt_password_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmDecryptRestore(password) },
                enabled = !isBusy && password.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("local_decrypt_confirm_button")
            ) {
                Text("فك التشفير والاستعادة")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isBusy,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("إلغاء")
            }
        }
    )
}
