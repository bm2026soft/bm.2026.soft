package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.domain.ActivityType

data class ActivityVisualSet(
    val heroIcon: ImageVector,
    val posIcon: ImageVector,
    val itemIcon: ImageVector,
    val accountIcon: ImageVector,
    val supplierIcon: ImageVector,
    val receiptIcon: ImageVector,
    val reportIcon: ImageVector,
    val voucherIcon: ImageVector,
    val broadcastIcon: ImageVector,
    val accentColor: Color,
    val secondaryAccentColor: Color,
    val softContainer: Color,
    val gradientStart: Color,
    val gradientEnd: Color
)

@Composable
fun ActivityType.visualSet(isDark: Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f): ActivityVisualSet {
    return when (this) {
        ActivityType.GROCERY -> ActivityVisualSet(
            heroIcon = Icons.Default.LocalGroceryStore,
            posIcon = Icons.Default.ShoppingBasket,
            itemIcon = Icons.Default.ShoppingBasket,
            accountIcon = Icons.Default.People,
            supplierIcon = Icons.Default.LocalShipping,
            receiptIcon = Icons.AutoMirrored.Filled.ReceiptLong,
            reportIcon = Icons.Default.Assessment,
            voucherIcon = Icons.Default.Payments,
            broadcastIcon = Icons.Default.Campaign,
            accentColor = Color(0xFF047857),
            secondaryAccentColor = Color(0xFF10B981),
            softContainer = if (isDark) Color(0xFF064E3B) else Color(0xFFECFDF5),
            gradientStart = Color(0xFF065F46),
            gradientEnd = Color(0xFF10B981)
        )
        ActivityType.PHARMACY -> ActivityVisualSet(
            heroIcon = Icons.Default.LocalPharmacy,
            posIcon = Icons.Default.MedicalServices,
            itemIcon = Icons.Default.Medication,
            accountIcon = Icons.Default.People,
            supplierIcon = Icons.Default.MedicalServices,
            receiptIcon = Icons.Default.Medication,
            reportIcon = Icons.Default.MedicalServices,
            voucherIcon = Icons.Default.AccountBalanceWallet,
            broadcastIcon = Icons.Default.Campaign,
            accentColor = Color(0xFF0F766E),
            secondaryAccentColor = Color(0xFF14B8A6),
            softContainer = if (isDark) Color(0xFF134E4A) else Color(0xFFF0FDFA),
            gradientStart = Color(0xFF115E59),
            gradientEnd = Color(0xFF0D9488)
        )
        ActivityType.BOOKSTORE -> ActivityVisualSet(
            heroIcon = Icons.AutoMirrored.Filled.MenuBook,
            posIcon = Icons.Default.Print,
            itemIcon = Icons.AutoMirrored.Filled.MenuBook,
            accountIcon = Icons.Default.Groups,
            supplierIcon = Icons.AutoMirrored.Filled.MenuBook,
            receiptIcon = Icons.Default.Print,
            reportIcon = Icons.Default.Assessment,
            voucherIcon = Icons.Default.AccountBalanceWallet,
            broadcastIcon = Icons.Default.Campaign,
            accentColor = Color(0xFF1D4ED8),
            secondaryAccentColor = Color(0xFF3B82F6),
            softContainer = if (isDark) Color(0xFF1E3A8A) else Color(0xFFEFF6FF),
            gradientStart = Color(0xFF1E40AF),
            gradientEnd = Color(0xFF2563EB)
        )
        ActivityType.SCHOOL -> ActivityVisualSet(
            heroIcon = Icons.Default.School,
            posIcon = Icons.Default.Payments,
            itemIcon = Icons.AutoMirrored.Filled.MenuBook,
            accountIcon = Icons.Default.School,
            supplierIcon = Icons.Default.Groups,
            receiptIcon = Icons.Default.School,
            reportIcon = Icons.Default.Assessment,
            voucherIcon = Icons.Default.AccountBalanceWallet,
            broadcastIcon = Icons.Default.Campaign,
            accentColor = Color(0xFF312E81),
            secondaryAccentColor = Color(0xFFD97706),
            softContainer = if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2FF),
            gradientStart = Color(0xFF1E3A8A),
            gradientEnd = Color(0xFF4338CA)
        )
        ActivityType.GENERAL -> ActivityVisualSet(
            heroIcon = Icons.Default.Storefront,
            posIcon = Icons.AutoMirrored.Filled.ReceiptLong,
            itemIcon = Icons.Default.Inventory2,
            accountIcon = Icons.Default.People,
            supplierIcon = Icons.Default.LocalShipping,
            receiptIcon = Icons.AutoMirrored.Filled.ReceiptLong,
            reportIcon = Icons.Default.Assessment,
            voucherIcon = Icons.Default.Payments,
            broadcastIcon = Icons.Default.Campaign,
            accentColor = Color(0xFF334155),
            secondaryAccentColor = Color(0xFF059669),
            softContainer = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9),
            gradientStart = Color(0xFF1E293B),
            gradientEnd = Color(0xFF0F766E)
        )
    }
}
