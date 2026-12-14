package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsEntity
import com.example.ui.components.TajerCard
import com.example.ui.theme.LocalTajerColors
import com.example.util.DriveBackupSecurity

@Composable
fun EmailBackupScreen(
    settings: AppSettingsEntity?,
    isSendingEmailBackup: Boolean,
    onSendEncryptedEmailBackup: (recipientEmail: String, password: String) -> Unit
) {
    val semantic = LocalTajerColors.current
    var emailInput by rememberSaveable { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("email_backup_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LastBackupStatusLine(settings = settings)
        }

        item {
            TajerCard {
                BackupSectionHeader(
                    icon = Icons.Default.Email,
                    title = "النسخ عبر البريد الإلكتروني",
                    subtitle = "تصدير ملف JSON مشفر وإرساله مرفقاً إلى بريدك",
                    iconTint = semantic.accentPurple,
                    iconBg = semantic.accentPurpleContainer
                )

                Spacer(Modifier.height(12.dp))

                Surface(
                    color = semantic.accentPurpleContainer.copy(alpha = 0.35f),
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
                            tint = semantic.accentPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "يتم تشفير النسخة بخوارزمية AES-256 قبل فتح تطبيق البريد، ولا يمكن فتحها بدون كلمة المرور.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = emailInput,
                    onValueChange = {
                        emailInput = it
                        emailError = null
                    },
                    label = { Text("البريد الإلكتروني") },
                    placeholder = { Text("example@domain.com") },
                    leadingIcon = {
                        Icon(Icons.Default.Email, contentDescription = null, tint = semantic.accentPurple)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = emailError != null,
                    supportingText = emailError?.let { err -> { Text(err) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_screen_recipient_input")
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = {
                        passwordInput = it
                        passwordError = null
                    },
                    label = { Text("كلمة مرور التشفير (لا تُحفظ أبداً)") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = semantic.warningAmber)
                    },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            onClick = { showPassword = !showPassword },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "إظهار أو إخفاء كلمة المرور"
                            )
                        }
                    },
                    isError = passwordError != null,
                    supportingText = passwordError?.let { err -> { Text(err) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_screen_password_input")
                )

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = {
                        val trimmedEmail = emailInput.trim()
                        val trimmedPwd = passwordInput.trim()
                        when {
                            !DriveBackupSecurity.isValidAccountEmail(trimmedEmail) -> {
                                emailError = "يرجى إدخال عنوان بريد إلكتروني صحيح"
                            }
                            trimmedPwd.length < 4 -> {
                                passwordError = "كلمة مرور التشفير يجب أن تكون 4 أحرف أو أرقام على الأقل"
                            }
                            else -> {
                                onSendEncryptedEmailBackup(trimmedEmail, trimmedPwd)
                            }
                        }
                    },
                    enabled = !isSendingEmailBackup,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.accentPurple,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("email_screen_send_button")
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
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("إرسال نسخة (JSON مشفرة)")
                }
            }
        }

        item {
            TajerCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "طريقة استعادة نسخة البريد الإلكتروني",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "1. احفظ ملف النسخة المرفق (.json) من بريدك إلى جهازك.\n" +
                            "2. ادخل إلى النسخ الاحتياطي ← النسخ المحلية ← استعادة ملف خارجي.\n" +
                            "3. اختر الملف وأدخل كلمة مرور التشفير نفسها لاستعادة كامل بياناتك.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
