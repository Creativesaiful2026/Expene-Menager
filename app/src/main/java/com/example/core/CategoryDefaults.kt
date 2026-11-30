package com.example.core

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.model.AccountType

data class StarterCategorySeed(
    val key: String,
    val nameBn: String,
    val type: String,
    val iconKey: String,
    val colorHex: String
)

data class StarterAccountSeed(
    val idSuffix: String,
    val nameBn: String,
    val type: AccountType
)

object CategoryDefaults {

    val starterAccounts = listOf(
        StarterAccountSeed("cash", "নগদ (Cash)", AccountType.CASH),
        StarterAccountSeed("bank", "ব্যাংক", AccountType.BANK),
        StarterAccountSeed("bkash", "বিকাশ", AccountType.BKASH),
        StarterAccountSeed("nagad", "নগদ ডিজিটাল", AccountType.NAGAD)
    )

    val starterCategories = listOf(
        // Expense categories
        StarterCategorySeed("food", "খাবার ও নাস্তা", "expense", "restaurant", "#EA580C"),
        StarterCategorySeed("groceries", "বাজার", "expense", "basket", "#16A34A"),
        StarterCategorySeed("transport", "যাতায়াত", "expense", "bus", "#2563EB"),
        StarterCategorySeed("rent", "বাসা ভাড়া", "expense", "home", "#7C3AED"),
        StarterCategorySeed("utilities", "বিদ্যুৎ/গ্যাস/পানি", "expense", "bolt", "#D97706"),
        StarterCategorySeed("mobile_internet", "মোবাইল ও ইন্টারনেট", "expense", "phone", "#0891B2"),
        StarterCategorySeed("medical", "চিকিৎসা", "expense", "hospital", "#DC2626"),
        StarterCategorySeed("education", "শিক্ষা", "expense", "school", "#4F46E5"),
        StarterCategorySeed("clothing", "পোশাক", "expense", "clothing", "#DB2777"),
        StarterCategorySeed("personal", "ব্যক্তিগত খরচ", "expense", "person", "#65A30D"),
        StarterCategorySeed("entertainment", "বিনোদন", "expense", "movie", "#9333EA"),
        StarterCategorySeed("gift", "উপহার", "expense", "gift", "#E11D48"),
        StarterCategorySeed("other", "অন্যান্য", "expense", "category", "#64748B"),
        // Income categories
        StarterCategorySeed("salary", "বেতন", "income", "payments", "#059669"),
        StarterCategorySeed("business", "ব্যবসা/ফ্রিল্যান্সিং", "income", "business", "#0D9488"),
        StarterCategorySeed("extra_income", "অতিরিক্ত আয়", "income", "trending", "#10B981"),
        StarterCategorySeed("gift_income", "উপহার প্রাপ্তি", "income", "gift", "#F59E0B"),
        StarterCategorySeed("other_income", "অন্যান্য আয়", "income", "wallet", "#0284C7")
    )

    fun iconForKey(iconKey: String): ImageVector = when (iconKey) {
        "restaurant" -> Icons.Filled.Restaurant
        "basket" -> Icons.Filled.ShoppingBasket
        "bus" -> Icons.Filled.DirectionsBus
        "home" -> Icons.Filled.Home
        "bolt" -> Icons.Filled.Bolt
        "phone" -> Icons.Filled.PhoneAndroid
        "hospital" -> Icons.Filled.LocalHospital
        "school" -> Icons.Filled.School
        "clothing" -> Icons.Filled.Checkroom
        "person" -> Icons.Filled.Person
        "movie" -> Icons.Filled.Movie
        "gift" -> Icons.Filled.CardGiftcard
        "payments" -> Icons.Filled.Payments
        "business" -> Icons.Filled.BusinessCenter
        "trending" -> Icons.Filled.TrendingUp
        "wallet" -> Icons.Filled.AccountBalanceWallet
        "transfer" -> Icons.AutoMirrored.Filled.CompareArrows
        else -> Icons.Filled.Category
    }

    fun accountIcon(type: AccountType): ImageVector = when (type) {
        AccountType.CASH -> Icons.Filled.Payments
        AccountType.BANK -> Icons.Filled.AccountBalance
        AccountType.BKASH -> Icons.Filled.PhoneAndroid
        AccountType.NAGAD -> Icons.Filled.AccountBalanceWallet
        AccountType.CARD -> Icons.Filled.CreditCard
        AccountType.OTHER -> Icons.Filled.Wallet
    }

    fun parseColorSafe(hex: String, fallback: Color = Color(0xFF0B6E4F)): Color {
        return try {
            Color(android.graphics.Color.parseColor(hex))
        } catch (_: Exception) {
            fallback
        }
    }
}
