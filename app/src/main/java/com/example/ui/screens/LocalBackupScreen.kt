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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsEntity
import com.example.data.repository.ActivityDbCounts
import com.example.ui.components.TajerCard
import com.example.ui.theme.LocalTajerColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocalBackupScreen(
    settings: AppSettingsEntity?,
    dbCounts: ActivityDbCounts,
    onSaveLocalJsonBackup: () -> Unit,
    onRestoreExternalFile: () -> Unit,
    onToggleSevenDayReminder: (Boolean) -> Unit
) {
    val semantic = LocalTajerColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("local_backup_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LastBackupStatusLine(settings = settings)
        }

        item {
            TajerCard {
                BackupSectionHeader(
                    icon = Icons.Default.Storage,
                    title = "النسخ المحلية (JSON)",
                    subtitle = "تصدير كامل قاعدة البيانات إلى ملف محلي أو استعادته من أي مجلد",
                    iconTint = semantic.profitGreen,
                    iconBg = semantic.profitGreenContainer
                )

                Spacer(Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LocalCountBadge("الأصناف", dbCounts.items, semantic.infoBlue)
                    LocalCountBadge("الحسابات", dbCounts.accounts, semantic.profitGreen)
                    LocalCountBadge("الفواتير", dbCounts.invoices, semantic.accentPurple)
                    LocalCountBadge("السندات", dbCounts.vouchers, semantic.warningAmber)
                    LocalCountBadge("المصروفات", dbCounts.expenses, semantic.debtRed)
                }

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = onSaveLocalJsonBackup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("local_screen_save_json_button")
                ) {
                    Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("حفظ نسخة (JSON)")
                }

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = onRestoreExternalFile,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.debtRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("local_screen_restore_external_button")
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("استعادة ملف خارجي")
                }

                Spacer(Modifier.height(10.dp))

                Surface(
                    color = semantic.debtRedContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = semantic.debtRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "ملاحظة: استعادة ملف خارجي (عادي أو مشفر) تستبدل البيانات الحالية بمحتوى الملف المحدد.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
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
                        Text("تذكير النسخ الاحتياطي الدوري", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "إظهار تنبيه في الرئيسية عند مرور أكثر من 7 أيام دون حفظ نسخة احتياطية",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings?.cloudBackupEnabled ?: false,
                        onCheckedChange = onToggleSevenDayReminder,
                        modifier = Modifier.testTag("local_screen_reminder_switch")
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(top = 8.dp), color = Color.Transparent)
            }
        }
    }
}

@Composable
private fun LocalCountBadge(label: String, count: Int, color: Color) {
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = "$label: $count",
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
