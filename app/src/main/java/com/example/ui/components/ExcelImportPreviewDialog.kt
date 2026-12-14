package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalTajerColors
import com.example.util.ExcelImportPreview

@Composable
fun ExcelImportPreviewDialog(
    preview: ExcelImportPreview,
    onDismiss: () -> Unit,
    onConfirm: (updateExisting: Boolean) -> Unit
) {
    var updateExisting by remember { mutableStateOf(true) }
    val semantic = LocalTajerColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.TableChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("معاينة استيراد Excel — ${preview.section.titleAr}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = semantic.profitGreenContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("صفوف صالحة للاستيراد:", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${preview.validCount} / ${preview.totalRows}",
                            style = MaterialTheme.typography.titleSmall,
                            color = semantic.profitGreen
                        )
                    }
                }

                if (preview.duplicateCount > 0) {
                    Surface(
                        color = semantic.warningAmberContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = semantic.warningAmber)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "تم اكتشاف ${preview.duplicateCount} سجل مكرر (مطابقة بالباركود/الجوال أو الاسم)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = semantic.warningAmber
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    if (updateExisting) "تحديث البيانات الموجودة" else "تجاهل السجلات المكررة",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Switch(
                                    checked = updateExisting,
                                    onCheckedChange = { updateExisting = it }
                                )
                            }
                        }
                    }
                }

                if (preview.warningMessages.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ملاحظات الفحص:", style = MaterialTheme.typography.labelMedium)
                        preview.warningMessages.forEach { warn ->
                            Text(
                                "• $warn",
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.debtRed
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(updateExisting) },
                enabled = preview.validCount > 0,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("اعتماد الاستيراد (${preview.validCount})")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("إلغاء")
            }
        }
    )
}
