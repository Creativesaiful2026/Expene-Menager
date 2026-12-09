package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.LocalStrings

private data class GuideSection(
    val icon: ImageVector,
    val title: String,
    val summary: String,
    val steps: List<String>
)

@Composable
fun UserGuideScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    val sections = remember(language) { guideSectionsFor(language) }
    var expandedIndex by remember { mutableStateOf<Int?>(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("guide_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(s.userGuideTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    s.userGuideSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("user_guide_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(sections) { index, section ->
                val isExpanded = expandedIndex == index
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedIndex = if (isExpanded) null else index }
                        .testTag("guide_section_$index")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = section.icon,
                                        contentDescription = section.title,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = section.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = section.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                section.steps.forEach { step ->
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun guideSectionsFor(language: AppLanguage): List<GuideSection> = if (language == AppLanguage.BN) {
    listOf(
        GuideSection(
            icon = Icons.Filled.AccountBalanceWallet,
            title = "১. শুরু করা ও অ্যাকাউন্ট সেটআপ",
            summary = "ক্যাশ, বিকাশ, নগদ বা ব্যাংক অ্যাকাউন্ট যোগ ও ব্যালেন্স দেখা",
            steps = listOf(
                "• Google দিয়ে সাইন-ইন করলেই সরাসরি কোনো রোল ছাড়াই আপনার 'ব্যক্তিগত হিসাব' চালু হয়ে যাবে।",
                "• শুরুতেই Cash, বিকাশ, নগদ ও ব্যাংক অ্যাকাউন্ট থাকে। চাইলে 'সেটিংস → অ্যাকাউন্ট সমূহ' থেকে আরো যোগ করুন।",
                "• অ্যাকাউন্টের পাশে ব্যালেন্স সবসময় আয় (+), ব্যয় (-) এবং ট্রান্সফার অনুযায়ী স্বয়ংক্রিয়ভাবে আপডেট হয়।"
            )
        ),
        GuideSection(
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            title = "২. আয়, খরচ, ট্রান্সফার ও ডিলিট",
            summary = "নিচের + বাটন দিয়ে লেনদেন লেখা, এডিট ও নিরাপদে মুছে ফেলা",
            steps = listOf(
                "• হোম বা লেনদেন পাতার নিচের '+' বাটনে চাপ দিয়ে খরচ, আয় বা এক অ্যাকাউন্ট থেকে আরেক অ্যাকাউন্টে ট্রান্সফার লিখুন।",
                "• কোনো লেনদেনে চাপ দিলে সেটি এডিট করতে পারবেন। ডিলিট আইকনে চাপলে আগে কনফার্মেশন চাইবে।",
                "• ডিলিট করা লেনদেন সরাসরি হারায় না—'সেটিংস → ট্র্যাশ' থেকে যেকোনো সময় পুনরুদ্ধার (Restore) করা যায়।"
            )
        ),
        GuideSection(
            icon = Icons.Filled.Lock,
            title = "৩. ব্যক্তিগত বনাম পারিবারিক গোপনীয়তা",
            summary = "নিজের হিসাব আলাদা রেখে যৌথ খরচ শেয়ার করা",
            steps = listOf(
                "• প্রতিটি লেনদেন, অ্যাকাউন্ট ও বাজেটে দুটি অপশন আছে: 'ব্যক্তিগত' ও 'পারিবারিক'।",
                "• 'ব্যক্তিগত' হিসেবে সেভ করা হিসাব কেবল আপনি নিজেই দেখতে পাবেন—পরিবারের অন্য কেউ দেখতে পারবে না।",
                "• 'পারিবারিক' হিসেবে সেভ করা হিসাব পরিবারের অনুমোদিত সব সদস্য দেখতে পারবেন।"
            )
        ),
        GuideSection(
            icon = Icons.Filled.Group,
            title = "৪. পরিবার ও সদস্য কোড কিভাবে কাজ করে",
            summary = "চাইলে পরবর্তীতে ফ্যামিলি কোড দিয়ে অন্য পরিবারে যোগ দেওয়া",
            steps = listOf(
                "• লগইনের সময় সবার হিসাবই ব্যক্তিগত থাকে—কোনো অ্যাডমিন বা মেম্বার রোল থাকে না।",
                "• পরবর্তীতে অন্য কারো পরিবারে যুক্ত হতে চাইলে 'সেটিংস → পরিবার ও সদস্য' পাতায় গিয়ে ৮ অক্ষরের ফ্যামিলি কোড লিখে অনুরোধ পাঠাবেন।",
                "• ওই পরিবারের Admin অনুরোধ অনুমোদন করলেই আপনি সাধারণ সদস্য (Member) হিসেবে যুক্ত হবেন এবং প্রয়োজন হলে 'ব্যক্তিগত হিসাব' ও পরিবারের হিসাবের মধ্যে সুইচ করতে পারবেন।",
                "• আর আপনি নিজে একটি যৌথ পরিবার পরিচালনা করতে চাইলে সেখান থেকেই আলাদা পরিবার তৈরি করে কোড শেয়ার করতে পারবেন।"
            )
        ),
        GuideSection(
            icon = Icons.Filled.Restaurant,
            title = "৫. গ্রুপ খরচ ও খাওয়া-দাওয়ার বন্টন",
            summary = "একাধিক জন মিলে খাওয়া, ১ বা একাধিক জনের পেমেন্ট ও দেনা-পাওনা",
            steps = listOf(
                "• হোম বা সেটিংস থেকে 'গ্রুপ খরচ ও বন্টন'-এ যান এবং সদস্যদের নাম লিখে (যেমন: ৫ জন) গ্রুপ তৈরি করুন।",
                "• বিল যোগ করার সময় 'একজন দিয়েছে' অথবা 'একাধিক জন দিয়েছে' বেছে নিন—একাধিক ব্যক্তি টাকা দিলে কে কত দিয়েছে আলাদা লিখুন।",
                "• ৫ জনের গ্রুপে যেকোনো বিলে ২ জন, ৩ জন বা 'সবাই' সিলেক্ট করে সমান ভাগ বা কম/বেশি ভাগ করতে পারবেন।",
                "• অ্যাপ নিজে থেকেই হিসাব করে দেখাবে 'কে কাকে কত দেবে'। 'হিসাব শেয়ার করুন' বাটনে চাপ দিয়ে WhatsApp/Messenger-এ পুরো হিসাব পাঠাতে পারবেন।"
            )
        ),
        GuideSection(
            icon = Icons.Filled.BarChart,
            title = "৬. ডিজিটাল নাম্বার হাইড ও রিপোর্ট দেখা",
            summary = "বিকাশ/নগদ/ব্যাংক নাম্বার লুকিয়ে রাখা ও রিপোর্টে দেখা",
            steps = listOf(
                "• অ্যাকাউন্ট তৈরি বা লেনদেন যোগ করার সময় ঐচ্ছিকভাবে মোবাইল/অ্যাকাউন্ট নাম্বার লিখে রাখতে পারবেন।",
                "• সাধারণ স্ক্রিন ও লেনদেনের তালিকায় নিরাপত্তা ও গোপনীয়তার জন্য নাম্বার হাইড (•••• ৫৬৭৮) থাকবে।",
                "• পূর্ণ নাম্বার দেখতে চাইলে 'রিপোর্ট' ট্যাবে গিয়ে 'রিপোর্টে ডিজিটাল নাম্বার দেখান' সুইচটি চালু করুন অথবা CSV এক্সপোর্টে নাম্বার অপশন অন করুন।"
            )
        ),
        GuideSection(
            icon = Icons.Filled.PieChart,
            title = "৭. বাজেট, সঞ্চয় ও দেনা-পাওনা",
            summary = "মাসিক খরচের সীমা, জমানোর লক্ষ্য ও ধারের হিসাব",
            steps = listOf(
                "• 'বাজেট' ট্যাবে মাস ও ক্যাটাগরি অনুযায়ী খরচের সীমা সেট করুন; ৮০% ও ১০০% পার হলে রঙিন সতর্কতা দেখাবে।",
                "• 'সেটিংস → সঞ্চয় ও লক্ষ্য' এবং 'দেনা ও পাওনা'-তে আলাদা জমানো টাকা ও ধার দেওয়া/নেওয়ার হিসাব রাখুন।"
            )
        ),
        GuideSection(
            icon = Icons.Filled.Palette,
            title = "৮. থিম, ভাষা, অফলাইন ও ব্যাকআপ",
            summary = "রঙিন থিম পরিবর্তন, বাংলা/ইংরেজি ও JSON/CSV ব্যাকআপ",
            steps = listOf(
                "• 'সেটিংস' থেকে বাংলা/English ভাষা, Light/Dark মোড এবং ৬টি রঙিন কালার থিমের যেকোনোটি বেছে নিন।",
                "• ইন্টারনেট না থাকলেও লেনদেন লিখতে পারবেন—নেট পেলেই স্বয়ংক্রিয়ভাবে ক্লাউডে সিঙ্ক হয়ে যাবে।",
                "• 'সেটিংস → ব্যাকআপ ও রিস্টোর' থেকে সম্পূর্ণ ডেটা JSON ব্যাকআপ বা Excel (CSV) হিসেবে সংরক্ষণ করতে পারবেন।"
            )
        )
    )
} else {
    listOf(
        GuideSection(
            icon = Icons.Filled.AccountBalanceWallet,
            title = "1. Getting Started & Accounts",
            summary = "Set up Cash, bKash, Nagad, or Bank wallets",
            steps = listOf(
                "• Sign in with Google to jump straight into your Personal Account—no roles or family setup required.",
                "• Add or customize wallets in Settings → Accounts (Cash, bKash, Nagad, Bank, Card) with optional hidden account numbers.",
                "• Account balances reconcile automatically from opening balance + income - expense ± transfers."
            )
        ),
        GuideSection(
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            title = "2. Transactions, Edits & Safe Delete",
            summary = "Add income/expense/transfer with confirmation before delete",
            steps = listOf(
                "• Tap the '+' button on Home or Activity to add Expense, Income, or Account Transfer.",
                "• Tap any transaction card to edit it. Deleting asks for confirmation first and moves the entry to Trash.",
                "• Restore or permanently delete items anytime under Settings → Trash."
            )
        ),
        GuideSection(
            icon = Icons.Filled.Lock,
            title = "3. Personal vs Family Privacy",
            summary = "Keep personal entries private while sharing family expenses",
            steps = listOf(
                "• Every transaction, account, and budget can be marked Personal or Family.",
                "• Personal entries are strictly private to your account; Family entries sync with approved workspace members."
            )
        ),
        GuideSection(
            icon = Icons.Filled.Group,
            title = "4. How Family & Member Code Works",
            summary = "Join a family anytime later as a Member or create a Shared Family",
            steps = listOf(
                "• Everyone starts in Personal Account mode with no Admin or Member role at sign-in.",
                "• Anytime later, open Settings → Family & Members, enter an 8-character Family Code, and send a join request.",
                "• Once the family Admin approves, you join as a Member and can switch freely between Personal and Family workspaces."
            )
        ),
        GuideSection(
            icon = Icons.Filled.Restaurant,
            title = "5. Group Dining & Multi-Payer Bill Split",
            summary = "Split among all or fewer members, with 1 or multiple payers",
            steps = listOf(
                "• Create a group with participant names in Group Bill Split.",
                "• When adding a bill, toggle 'Multiple Payers' if 2 or more people contributed to paying the bill.",
                "• Select everyone or only the members who ate, split equally or customize individual shares.",
                "• Use 'Share Summary' to send the calculated balances and who-owes-whom list on WhatsApp/Messenger."
            )
        ),
        GuideSection(
            icon = Icons.Filled.BarChart,
            title = "6. Hidden Digital Numbers & Reports",
            summary = "Mask phone/account numbers normally, reveal in Reports on demand",
            steps = listOf(
                "• Optionally enter a mobile/account number in Accounts or a reference number in Transactions.",
                "• Numbers stay masked (•••• 5678) across lists for privacy.",
                "• Toggle 'Show Digital Numbers in Report' on the Reports tab (or enable it in CSV export) whenever needed."
            )
        ),
        GuideSection(
            icon = Icons.Filled.PieChart,
            title = "7. Budgets, Savings & Debts",
            summary = "Monthly category limits, goals, and lent/borrowed tracker",
            steps = listOf(
                "• Set monthly category or overall budgets on the Budget tab with 50%/80%/100% visual alerts.",
                "• Track savings goals and personal debts under Settings."
            )
        ),
        GuideSection(
            icon = Icons.Filled.Backup,
            title = "8. Themes, Offline Sync & Backup",
            summary = "6 vibrant themes, Bengali/English toggle, and JSON/CSV export",
            steps = listOf(
                "• Switch between 6 colorful themes, Light/Dark mode, and বাংলা/English in Settings.",
                "• Changes saved offline sync automatically once back online. Export JSON/CSV anytime under Backup & Restore."
            )
        )
    )
}
