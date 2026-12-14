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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsEntity
import com.example.domain.MoneyMath
import com.example.ui.DriveUiState
import com.example.ui.components.DriveAuthDiagnosticBanner
import com.example.ui.components.DriveUploadOptionsDialog
import com.example.ui.components.TajerCard
import com.example.ui.theme.LocalTajerColors
import com.example.util.DriveBackupFile

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoogleDriveBackupScreen(
    settings: AppSettingsEntity?,
    driveState: DriveUiState,
    onLinkOrSwitchAccount: () -> Unit,
    onDisconnectAccount: () -> Unit,
    onUploadNow: (encryptionPassword: String?) -> Unit,
    onOpenBackupsBrowser: () -> Unit,
    onRefreshBackups: () -> Unit,
    onRestoreBackup: (DriveBackupFile) -> Unit,
    onDeleteBackup: (DriveBackupFile) -> Unit,
    onToggleDailyAutoUpload: (Boolean) -> Unit,
    onToggleDeleteOldAfterUpload: (Boolean) -> Unit,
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
    var pendingRestore by remember { mutableStateOf<DriveBackupFile?>(null) }
    var pendingDelete by remember { mutableStateOf<DriveBackupFile?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("google_drive_backup_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LastBackupStatusLine(settings = settings)
        }

        // Account connection & primary actions
        item {
            TajerCard {
                BackupSectionHeader(
                    icon = if (isLinked) Icons.Default.CloudDone else Icons.Default.CloudQueue,
                    title = "حساب Google Drive",
                    subtitle = "مجلد التطبيق المخصص: TajerPro_Backups",
                    iconTint = semantic.infoBlue,
                    iconBg = semantic.infoBlueContainer
                )

                Spacer(Modifier.height(12.dp))

                Surface(
                    color = semantic.infoBlueContainer.copy(alpha = 0.35f),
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
                            text = "وصول مقيد بمجلد نسخ التطبيق فقط دون الاطلاع على بقية ملفات Google Drive.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Surface(
                    color = if (isLinked) {
                        semantic.profitGreenContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "الحساب المرتبط:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isLinked) linkedEmail else "لم يتم ربط حساب Google بعد",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isLinked) semantic.profitGreen else MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("drive_screen_email_text")
                        )
                        settings?.lastDriveBackupAt?.let { ts ->
                            Text(
                                text = "آخر رفع إلى Drive: ${MoneyMath.formatDateTime(ts)}",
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

                if (!driveState.lastAuthError.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    DriveAuthDiagnosticBanner(
                        errorMessage = driveState.lastAuthError,
                        errorCode = driveState.lastAuthErrorCode,
                        onRetry = onLinkOrSwitchAccount,
                        onFallbackAccountPicker = onFallbackSystemAccountPicker,
                        onDismiss = onDismissAuthError
                    )
                }

                Spacer(Modifier.height(12.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onLinkOrSwitchAccount,
                        enabled = !driveState.isLinking,
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(min = 150.dp)
                            .heightIn(min = 48.dp)
                            .testTag("drive_screen_link_button")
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
                                driveState.isLinking -> "جاري التحقق..."
                                isLinked -> "تبديل الحساب"
                                else -> "ربط الحساب"
                            }
                        )
                    }

                    if (onFallbackSystemAccountPicker != null && !driveState.isLinking) {
                        OutlinedButton(
                            onClick = onFallbackSystemAccountPicker,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("حسابات الجهاز")
                        }
                    }

                    if (isLinked) {
                        OutlinedButton(
                            onClick = { showDisconnectConfirm = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.debtRed),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("drive_screen_disconnect_button")
                        ) {
                            Icon(Icons.Default.LinkOff, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("فصل الحساب")
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showUploadOptions = true },
                        enabled = isLinked && !driveState.isUploading && !driveState.isRestoring,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = semantic.profitGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(min = 140.dp)
                            .heightIn(min = 48.dp)
                            .testTag("drive_screen_upload_button")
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
                        Text("رفع نسخة")
                    }

                    OutlinedButton(
                        onClick = onOpenBackupsBrowser,
                        enabled = isLinked && !driveState.isUploading && !driveState.isRestoring,
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(min = 140.dp)
                            .heightIn(min = 48.dp)
                            .testTag("drive_screen_restore_button")
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("استعادة")
                    }
                }
            }
        }

        // Auto-backup toggles & saved Drive files
        if (isLinked) {
            item {
                TajerCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الرفع اليومي التلقائي", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "رفع نسخة تلقائياً مرة واحدة يومياً عند توفر الإنترنت",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = dailyEnabled,
                            onCheckedChange = onToggleDailyAutoUpload,
                            modifier = Modifier.testTag("drive_screen_daily_switch")
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("حذف النسخ الأقدم بعد النجاح", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "تنظيف النسخ القديمة من Drive بعد التحقق من نجاح الرفع الجديد",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = deleteOldEnabled,
                            onCheckedChange = onToggleDeleteOldAfterUpload,
                            modifier = Modifier.testTag("drive_screen_prune_switch")
                        )
                    }
                }
            }

            item {
                TajerCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "النسخ المتوفرة في Google Drive",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${driveState.backups.size} نسخة في مجلد التطبيق",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onRefreshBackups,
                            enabled = !driveState.isRefreshing,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("drive_screen_refresh_button")
                        ) {
                            if (driveState.isRefreshing) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Refresh, contentDescription = "تحديث قائمة Drive")
                            }
                        }
                    }
                    if (driveState.backups.isEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "لا توجد نسخ مرفوعة بعد، أو اضغط تحديث لجلب القائمة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(driveState.backups, key = { it.id }) { file ->
                TajerCard {
                    val sizeKb = ((file.sizeBytes + 1023L) / 1024L).coerceAtLeast(1L)
                    val dateStr = if (file.createdTimeMillis > 0L) {
                        MoneyMath.formatDateTime(file.createdTimeMillis)
                    } else "تاريخ غير محدد"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (file.isEncrypted) Icons.Default.Lock else Icons.Default.CloudDone,
                            contentDescription = null,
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
                                text = "$dateStr • $sizeKb KB" + if (file.isEncrypted) " • مشفرة" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (file.isEncrypted) onRestoreBackup(file)
                                else pendingRestore = file
                            },
                            enabled = !driveState.isRestoring && !driveState.isUploading && driveState.deletingFileId != file.id,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("استعادة")
                        }

                        OutlinedButton(
                            onClick = { pendingDelete = file },
                            enabled = !driveState.isRestoring && !driveState.isUploading && driveState.deletingFileId != file.id,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.debtRed),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            if (driveState.deletingFileId == file.id) {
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
                Text("سيتم إلغاء الجلسة لحساب ($linkedEmail) وإيقاف الرفع التلقائي، مع بقاء ملفاتك في Drive.")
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
                    Text("تأكيد الفصل")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDisconnectConfirm = false }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("إلغاء")
                }
            }
        )
    }

    pendingRestore?.let { file ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text("تأكيد استعادة النسخة") },
            text = { Text("سيتم استبدال البيانات الحالية بالنسخة (${file.name}). هل تريد المتابعة؟") },
            confirmButton = {
                Button(
                    onClick = {
                        val target = file
                        pendingRestore = null
                        onRestoreBackup(target)
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("استعادة الآن")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { pendingRestore = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("إلغاء")
                }
            }
        )
    }

    pendingDelete?.let { file ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف النسخة من Drive", color = semantic.debtRed) },
            text = { Text("هل تريد حذف النسخة (${file.name}) نهائياً من Google Drive؟") },
            confirmButton = {
                Button(
                    onClick = {
                        val target = file
                        pendingDelete = null
                        onDeleteBackup(target)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.debtRed),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { pendingDelete = null }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("إلغاء")
                }
            }
        )
    }
}
