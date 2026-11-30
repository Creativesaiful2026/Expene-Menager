package com.example.core

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AccountType
import com.example.data.model.DatePeriodFilter
import com.example.data.model.SyncState
import com.example.data.model.TransactionType
import com.example.data.model.VisibilityScope

data class AppStrings(
    val appName: String,
    val tagline: String,
    val signInWithGoogle: String,
    val signingIn: String,
    val signInBenefitCloud: String,
    val signInBenefitOffline: String,
    val signInBenefitFamily: String,
    val welcomeTitle: String,
    val workspaceSetupSubtitle: String,
    val createWorkspaceTitle: String,
    val createWorkspaceHint: String,
    val workspaceNameLabel: String,
    val createWorkspaceBtn: String,
    val joinFamilyTitle: String,
    val joinFamilyHint: String,
    val inviteCodeLabel: String,
    val sendJoinRequestBtn: String,
    val joinRequestSent: String,
    val pendingApprovalNote: String,
    val navHome: String,
    val navTransactions: String,
    val navBudget: String,
    val navReports: String,
    val navSettings: String,
    val addExpense: String,
    val addIncome: String,
    val addTransfer: String,
    val editTransaction: String,
    val totalBalance: String,
    val todayLabel: String,
    val incomeLabel: String,
    val expenseLabel: String,
    val transferLabel: String,
    val savingsLabel: String,
    val debtsLabel: String,
    val budgetOverview: String,
    val recentTransactions: String,
    val seeAll: String,
    val filterAll: String,
    val filterPersonal: String,
    val filterShared: String,
    val periodToday: String,
    val periodWeek: String,
    val periodMonth: String,
    val periodYear: String,
    val periodAll: String,
    val syncSynced: String,
    val syncPending: String,
    val syncOffline: String,
    val syncError: String,
    val offlineBanner: String,
    val amountLabel: String,
    val categoryLabel: String,
    val accountLabel: String,
    val fromAccountLabel: String,
    val toAccountLabel: String,
    val paymentMethodLabel: String,
    val noteLabel: String,
    val visibilityLabel: String,
    val dateLabel: String,
    val saveBtn: String,
    val cancelBtn: String,
    val deleteBtn: String,
    val restoreBtn: String,
    val confirmBtn: String,
    val closeBtn: String,
    val searchHint: String,
    val noTransactionsTitle: String,
    val noTransactionsHint: String,
    val noBudgetsTitle: String,
    val noBudgetsHint: String,
    val addBudgetBtn: String,
    val monthlyLimitLabel: String,
    val warningThresholdLabel: String,
    val spentLabel: String,
    val remainingLabel: String,
    val budgetWarn50: String,
    val budgetWarn80: String,
    val budgetOver100: String,
    val incomeVsExpense: String,
    val categoryBreakdown: String,
    val accountSummary: String,
    val topCategoryLabel: String,
    val monthComparisonLabel: String,
    val accountsTitle: String,
    val addAccountBtn: String,
    val openingBalanceLabel: String,
    val currentBalanceLabel: String,
    val accountTypeLabel: String,
    val categoriesTitle: String,
    val addCategoryBtn: String,
    val familyTitle: String,
    val familyCodeLabel: String,
    val copyCode: String,
    val regenerateCode: String,
    val membersTitle: String,
    val joinRequestsTitle: String,
    val approveBtn: String,
    val rejectBtn: String,
    val removeBtn: String,
    val roleAdmin: String,
    val roleMember: String,
    val savingsGoalsTitle: String,
    val addGoalBtn: String,
    val contributeBtn: String,
    val targetAmountLabel: String,
    val savedAmountLabel: String,
    val debtsTitle: String,
    val addDebtBtn: String,
    val lentLabel: String,
    val borrowedLabel: String,
    val personNameLabel: String,
    val repayBtn: String,
    val settledLabel: String,
    val backupRestoreTitle: String,
    val exportJsonBtn: String,
    val exportCsvBtn: String,
    val restoreJsonBtn: String,
    val exportPrivacyWarning: String,
    val restorePreviewTitle: String,
    val trashTitle: String,
    val emptyTrashHint: String,
    val languageLabel: String,
    val themeLabel: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val signOutBtn: String,
    val pendingSignOutWarning: String,
    val activeLabel: String,
    val inactiveLabel: String,
    val retryBtn: String,
    val noFamilyInviteFound: String,
    val categoryNameByKey: (String, String) -> String,
    val accountTypeLabelFn: (AccountType) -> String,
    val visibilityText: (VisibilityScope) -> String,
    val transactionTypeText: (TransactionType) -> String,
    val periodText: (DatePeriodFilter) -> String,
    val syncText: (SyncState) -> String
)

val LocalStrings = staticCompositionLocalOf { bengaliStrings() }

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.BN) bengaliStrings() else englishStrings()

fun bengaliStrings(): AppStrings = AppStrings(
    appName = "Expense Manager",
    tagline = "ব্যক্তিগত ও পারিবারিক স্মার্ট হিসাব",
    signInWithGoogle = "Google দিয়ে সাইন-ইন করুন",
    signingIn = "সাইন-ইন হচ্ছে...",
    signInBenefitCloud = "ক্লাউডে সুরক্ষিত ব্যাকআপ — ফোন হারালেও ডেটা নিরাপদ",
    signInBenefitOffline = "অফলাইনেও লেনদেন লিখুন, ইন্টারনেট পেলেই অটো সিঙ্ক",
    signInBenefitFamily = "ব্যক্তিগত হিসাব গোপন রেখেই পরিবারের যৌথ খরচ ট্র্যাক",
    welcomeTitle = "স্বাগতম!",
    workspaceSetupSubtitle = "আপনার ব্যক্তিগত বা পারিবারিক হিসাব শুরু করতে একটি ওয়ার্কস্পেস তৈরি করুন অথবা ফ্যামিলি কোড দিয়ে যোগ দিন।",
    createWorkspaceTitle = "নতুন পরিবার / হিসাব তৈরি করুন",
    createWorkspaceHint = "আপনি এই ওয়ার্কস্পেসের Admin হবেন এবং পরে পরিবারের সদস্যদের আমন্ত্রণ জানাতে পারবেন।",
    workspaceNameLabel = "পরিবার বা হিসাবের নাম",
    createWorkspaceBtn = "হিসাব শুরু করুন",
    joinFamilyTitle = "ফ্যামিলি কোড দিয়ে যোগ দিন",
    joinFamilyHint = "পরিবারের Admin-এর দেওয়া আমন্ত্রণ কোড দিন; অনুমোদনের পর যুক্ত হবেন।",
    inviteCodeLabel = "ফ্যামিলি কোড (যেমন EM7K9P2X)",
    sendJoinRequestBtn = "যোগদানের অনুরোধ পাঠান",
    joinRequestSent = "যোগদানের অনুরোধ পাঠানো হয়েছে! Admin অনুমোদন করলে স্বয়ংক্রিয়ভাবে যুক্ত হবেন।",
    pendingApprovalNote = "অনুরোধ অপেক্ষমাণ রয়েছে",
    navHome = "হোম",
    navTransactions = "লেনদেন",
    navBudget = "বাজেট",
    navReports = "রিপোর্ট",
    navSettings = "সেটিংস",
    addExpense = "খরচ যোগ করুন",
    addIncome = "আয় যোগ করুন",
    addTransfer = "ট্রান্সফার",
    editTransaction = "লেনদেন সম্পাদনা",
    totalBalance = "মোট ব্যালেন্স",
    todayLabel = "আজকের হিসাব",
    incomeLabel = "আয়",
    expenseLabel = "ব্যয়",
    transferLabel = "ট্রান্সফার",
    savingsLabel = "সঞ্চয়",
    debtsLabel = "দেনা-পাওনা",
    budgetOverview = "বাজেটের অবস্থা",
    recentTransactions = "সাম্প্রতিক লেনদেন",
    seeAll = "সব দেখুন",
    filterAll = "সব",
    filterPersonal = "ব্যক্তিগত",
    filterShared = "পারিবারিক",
    periodToday = "আজ",
    periodWeek = "সপ্তাহ",
    periodMonth = "মাস",
    periodYear = "বছর",
    periodAll = "সবসময়",
    syncSynced = "ক্লাউডে সিঙ্কড",
    syncPending = "সিঙ্ক বাকি",
    syncOffline = "অফলাইন মোড",
    syncError = "সিঙ্ক ত্রুটি",
    offlineBanner = "অফলাইন: নতুন লেনদেন ফোনে সেভ হচ্ছে, নেট পেলেই ক্লাউডে সিঙ্ক হবে।",
    amountLabel = "পরিমাণ (৳)",
    categoryLabel = "ক্যাটাগরি",
    accountLabel = "অ্যাকাউন্ট",
    fromAccountLabel = "কোন অ্যাকাউন্ট থেকে",
    toAccountLabel = "কোন অ্যাকাউন্টে",
    paymentMethodLabel = "পেমেন্ট মাধ্যম",
    noteLabel = "নোট / বিবরণ",
    visibilityLabel = "কে দেখতে পারবে?",
    dateLabel = "তারিখ ও সময়",
    saveBtn = "সংরক্ষণ করুন",
    cancelBtn = "বাতিল",
    deleteBtn = "মুছুন",
    restoreBtn = "পুনরুদ্ধার",
    confirmBtn = "নিশ্চিত করুন",
    closeBtn = "বন্ধ করুন",
    searchHint = "নোট, ক্যাটাগরি বা অ্যাকাউন্ট খুঁজুন...",
    noTransactionsTitle = "এখনো কোনো লেনদেন নেই",
    noTransactionsHint = "নিচের + বাটনে চাপ দিয়ে প্রথম আয় বা খরচ যোগ করুন।",
    noBudgetsTitle = "এই মাসে কোনো বাজেট সেট করা নেই",
    noBudgetsHint = "খরচ নিয়ন্ত্রণে রাখতে মাসিক ক্যাটাগরি বাজেট যোগ করুন।",
    addBudgetBtn = "বাজেট যোগ করুন",
    monthlyLimitLabel = "মাসিক সীমা (৳)",
    warningThresholdLabel = "সতর্কতা সীমা (%)",
    spentLabel = "খরচ হয়েছে",
    remainingLabel = "বাকি আছে",
    budgetWarn50 = "৫০% ব্যবহৃত",
    budgetWarn80 = "৮০% সতর্কতা!",
    budgetOver100 = "বাজেট অতিক্রম!",
    incomeVsExpense = "আয় বনাম ব্যয়",
    categoryBreakdown = "ক্যাটাগরি অনুযায়ী ব্যয়",
    accountSummary = "অ্যাকাউন্ট ভিত্তিক সারাংশ",
    topCategoryLabel = "সর্বোচ্চ খরচের খাত",
    monthComparisonLabel = "গত মাসের তুলনা",
    accountsTitle = "অ্যাকাউন্ট সমূহ",
    addAccountBtn = "নতুন অ্যাকাউন্ট",
    openingBalanceLabel = "প্রাথমিক ব্যালেন্স (৳)",
    currentBalanceLabel = "বর্তমান ব্যালেন্স",
    accountTypeLabel = "অ্যাকাউন্টের ধরন",
    categoriesTitle = "ক্যাটাগরি পরিচালনা",
    addCategoryBtn = "নতুন ক্যাটাগরি",
    familyTitle = "পরিবার ও সদস্য",
    familyCodeLabel = "ফ্যামিলি আমন্ত্রণ কোড",
    copyCode = "কপি করুন",
    regenerateCode = "নতুন কোড তৈরি",
    membersTitle = "সদস্য তালিকা",
    joinRequestsTitle = "যোগদানের অনুরোধ",
    approveBtn = "অনুমোদন",
    rejectBtn = "বাতিল",
    removeBtn = "অপসারণ",
    roleAdmin = "অ্যাডমিন",
    roleMember = "সদস্য",
    savingsGoalsTitle = "সঞ্চয় ও লক্ষ্য",
    addGoalBtn = "নতুন সঞ্চয় লক্ষ্য",
    contributeBtn = "টাকা জমা দিন",
    targetAmountLabel = "লক্ষ্য পরিমাণ (৳)",
    savedAmountLabel = "জমা হয়েছে (৳)",
    debtsTitle = "দেনা ও পাওনা",
    addDebtBtn = "নতুন হিসাব যোগ",
    lentLabel = "পাওনা (ধার দিয়েছি)",
    borrowedLabel = "দেনা (ধার নিয়েছি)",
    personNameLabel = "ব্যক্তির নাম",
    repayBtn = "পরিশোধ লিখুন",
    settledLabel = "পরিশোধিত",
    backupRestoreTitle = "ব্যাকআপ ও রিস্টোর",
    exportJsonBtn = "JSON ব্যাকআপ এক্সপোর্ট",
    exportCsvBtn = "CSV (Excel) এক্সপোর্ট",
    restoreJsonBtn = "JSON থেকে রিস্টোর",
    exportPrivacyWarning = "সতর্কতা: ব্যাকআপ ফাইলে আপনার ব্যক্তিগত আর্থিক তথ্য থাকবে। ফাইলটি নিরাপদ স্থানে সংরক্ষণ করুন।",
    restorePreviewTitle = "রিস্টোর প্রিভিউ",
    trashTitle = "সাম্প্রতিক মোছা লেনদেন (Trash)",
    emptyTrashHint = "ট্র্যাশে কোনো মোছা লেনদেন নেই।",
    languageLabel = "ভাষা / Language",
    themeLabel = "থিম / Theme",
    themeSystem = "সিস্টেম",
    themeLight = "লাইট",
    themeDark = "ডার্ক",
    signOutBtn = "সাইন-আউট",
    pendingSignOutWarning = "কিছু পরিবর্তন এখনো ক্লাউডে সিঙ্ক হয়নি। সাইন-আউট করলে অফলাইন ডেটা হারিয়ে যেতে পারে। তবুও সাইন-আউট করবেন?",
    activeLabel = "সক্রিয়",
    inactiveLabel = "নিষ্ক্রিয়",
    retryBtn = "আবার চেষ্টা করুন",
    noFamilyInviteFound = "ফ্যামিলি কোডটি সঠিক নয় বা মেয়াদ শেষ হয়েছে।",
    categoryNameByKey = { key, fallback ->
        when (key) {
            "food" -> "খাবার ও নাস্তা"
            "groceries" -> "বাজার"
            "transport" -> "যাতায়াত"
            "rent" -> "বাসা ভাড়া"
            "utilities" -> "বিদ্যুৎ/গ্যাস/পানি"
            "mobile_internet" -> "মোবাইল ও ইন্টারনেট"
            "medical" -> "চিকিৎসা"
            "education" -> "শিক্ষা"
            "clothing" -> "পোশাক"
            "personal" -> "ব্যক্তিগত খরচ"
            "entertainment" -> "বিনোদন"
            "gift" -> "উপহার"
            "other" -> "অন্যান্য"
            "salary" -> "বেতন"
            "business" -> "ব্যবসা/ফ্রিল্যান্সিং"
            "extra_income" -> "অতিরিক্ত আয়"
            "gift_income" -> "উপহার প্রাপ্তি"
            "other_income" -> "অন্যান্য আয়"
            "all" -> "মোট মাসিক বাজেট"
            "transfer" -> "অ্যাকাউন্ট ট্রান্সফার"
            else -> fallback.ifBlank { key }
        }
    },
    accountTypeLabelFn = { type ->
        when (type) {
            AccountType.CASH -> "নগদ (Cash)"
            AccountType.BANK -> "ব্যাংক"
            AccountType.BKASH -> "বিকাশ"
            AccountType.NAGAD -> "নগদ (Nagad)"
            AccountType.CARD -> "কার্ড"
            AccountType.OTHER -> "অন্যান্য"
        }
    },
    visibilityText = { v -> if (v == VisibilityScope.PERSONAL) "ব্যক্তিগত" else "পারিবারিক" },
    transactionTypeText = { t ->
        when (t) {
            TransactionType.EXPENSE -> "খরচ"
            TransactionType.INCOME -> "আয়"
            TransactionType.TRANSFER -> "ট্রান্সফার"
        }
    },
    periodText = { p ->
        when (p) {
            DatePeriodFilter.TODAY -> "আজ"
            DatePeriodFilter.WEEK -> "সপ্তাহ"
            DatePeriodFilter.MONTH -> "মাস"
            DatePeriodFilter.YEAR -> "বছর"
            DatePeriodFilter.ALL -> "সবসময়"
        }
    },
    syncText = { s ->
        when (s) {
            SyncState.SYNCED -> "সিঙ্কড"
            SyncState.PENDING -> "সিঙ্ক হচ্ছে..."
            SyncState.OFFLINE -> "অফলাইন"
            SyncState.ERROR -> "ত্রুটি"
        }
    }
)

fun englishStrings(): AppStrings = AppStrings(
    appName = "Expense Manager",
    tagline = "Smart Personal & Family Finance",
    signInWithGoogle = "Sign in with Google",
    signingIn = "Signing in...",
    signInBenefitCloud = "Cloud-backed safety — recover your data on any phone",
    signInBenefitOffline = "Log offline anytime — auto-syncs when online",
    signInBenefitFamily = "Share family expenses while keeping personal entries private",
    welcomeTitle = "Welcome!",
    workspaceSetupSubtitle = "Create your personal or family workspace, or join an existing family using an invite code.",
    createWorkspaceTitle = "Create New Family / Workspace",
    createWorkspaceHint = "You will be the Admin and can invite family members anytime.",
    workspaceNameLabel = "Family or Workspace Name",
    createWorkspaceBtn = "Start Workspace",
    joinFamilyTitle = "Join with Family Code",
    joinFamilyHint = "Enter the invite code from your family Admin. You will join after approval.",
    inviteCodeLabel = "Family Code (e.g. EM7K9P2X)",
    sendJoinRequestBtn = "Send Join Request",
    joinRequestSent = "Join request sent! You will join automatically once approved by Admin.",
    pendingApprovalNote = "Approval pending",
    navHome = "Home",
    navTransactions = "Activity",
    navBudget = "Budget",
    navReports = "Reports",
    navSettings = "Settings",
    addExpense = "Add Expense",
    addIncome = "Add Income",
    addTransfer = "Transfer",
    editTransaction = "Edit Transaction",
    totalBalance = "Total Balance",
    todayLabel = "Today",
    incomeLabel = "Income",
    expenseLabel = "Expense",
    transferLabel = "Transfer",
    savingsLabel = "Savings",
    debtsLabel = "Debts",
    budgetOverview = "Budget Progress",
    recentTransactions = "Recent Transactions",
    seeAll = "See all",
    filterAll = "All",
    filterPersonal = "Personal",
    filterShared = "Family",
    periodToday = "Today",
    periodWeek = "Week",
    periodMonth = "Month",
    periodYear = "Year",
    periodAll = "All Time",
    syncSynced = "Synced to Cloud",
    syncPending = "Sync Pending",
    syncOffline = "Offline Mode",
    syncError = "Sync Error",
    offlineBanner = "Offline: changes are saved locally and will sync automatically when back online.",
    amountLabel = "Amount (৳)",
    categoryLabel = "Category",
    accountLabel = "Account",
    fromAccountLabel = "From Account",
    toAccountLabel = "To Account",
    paymentMethodLabel = "Payment Method",
    noteLabel = "Note",
    visibilityLabel = "Visibility",
    dateLabel = "Date & Time",
    saveBtn = "Save",
    cancelBtn = "Cancel",
    deleteBtn = "Delete",
    restoreBtn = "Restore",
    confirmBtn = "Confirm",
    closeBtn = "Close",
    searchHint = "Search notes, categories, or accounts...",
    noTransactionsTitle = "No transactions yet",
    noTransactionsHint = "Tap + below to add your first expense or income.",
    noBudgetsTitle = "No budgets set for this month",
    noBudgetsHint = "Add monthly category budgets to stay on track.",
    addBudgetBtn = "Add Budget",
    monthlyLimitLabel = "Monthly Limit (৳)",
    warningThresholdLabel = "Alert Threshold (%)",
    spentLabel = "Spent",
    remainingLabel = "Remaining",
    budgetWarn50 = "50% used",
    budgetWarn80 = "80% warning!",
    budgetOver100 = "Over budget!",
    incomeVsExpense = "Income vs Expense",
    categoryBreakdown = "Category Breakdown",
    accountSummary = "Account Summary",
    topCategoryLabel = "Top Expense Category",
    monthComparisonLabel = "vs Last Month",
    accountsTitle = "Accounts",
    addAccountBtn = "New Account",
    openingBalanceLabel = "Opening Balance (৳)",
    currentBalanceLabel = "Current Balance",
    accountTypeLabel = "Account Type",
    categoriesTitle = "Categories",
    addCategoryBtn = "New Category",
    familyTitle = "Family & Members",
    familyCodeLabel = "Family Invite Code",
    copyCode = "Copy",
    regenerateCode = "New Code",
    membersTitle = "Members",
    joinRequestsTitle = "Join Requests",
    approveBtn = "Approve",
    rejectBtn = "Reject",
    removeBtn = "Remove",
    roleAdmin = "Admin",
    roleMember = "Member",
    savingsGoalsTitle = "Savings & Goals",
    addGoalBtn = "New Savings Goal",
    contributeBtn = "Contribute",
    targetAmountLabel = "Target Amount (৳)",
    savedAmountLabel = "Saved (৳)",
    debtsTitle = "Debts & Receivables",
    addDebtBtn = "Add Debt",
    lentLabel = "Lent (Receivable)",
    borrowedLabel = "Borrowed (Payable)",
    personNameLabel = "Person Name",
    repayBtn = "Record Payment",
    settledLabel = "Settled",
    backupRestoreTitle = "Backup & Restore",
    exportJsonBtn = "Export JSON Backup",
    exportCsvBtn = "Export CSV",
    restoreJsonBtn = "Restore from JSON",
    exportPrivacyWarning = "Warning: Backup files contain sensitive financial data. Store them safely.",
    restorePreviewTitle = "Restore Preview",
    trashTitle = "Recently Deleted (Trash)",
    emptyTrashHint = "Trash is empty.",
    languageLabel = "Language",
    themeLabel = "Theme",
    themeSystem = "System",
    themeLight = "Light",
    themeDark = "Dark",
    signOutBtn = "Sign Out",
    pendingSignOutWarning = "Some changes have not synced to the cloud yet. Signing out now may lose pending offline edits. Sign out anyway?",
    activeLabel = "Active",
    inactiveLabel = "Inactive",
    retryBtn = "Retry",
    noFamilyInviteFound = "Invalid or expired family invite code.",
    categoryNameByKey = { key, fallback ->
        when (key) {
            "food" -> "Food & Snacks"
            "groceries" -> "Groceries"
            "transport" -> "Transport"
            "rent" -> "House Rent"
            "utilities" -> "Utilities"
            "mobile_internet" -> "Mobile & Internet"
            "medical" -> "Medical"
            "education" -> "Education"
            "clothing" -> "Clothing"
            "personal" -> "Personal"
            "entertainment" -> "Entertainment"
            "gift" -> "Gift"
            "other" -> "Other"
            "salary" -> "Salary"
            "business" -> "Business / Freelance"
            "extra_income" -> "Extra Income"
            "gift_income" -> "Gift Received"
            "other_income" -> "Other Income"
            "all" -> "Overall Monthly Budget"
            "transfer" -> "Account Transfer"
            else -> fallback.ifBlank { key }
        }
    },
    accountTypeLabelFn = { type ->
        when (type) {
            AccountType.CASH -> "Cash"
            AccountType.BANK -> "Bank"
            AccountType.BKASH -> "bKash"
            AccountType.NAGAD -> "Nagad"
            AccountType.CARD -> "Card"
            AccountType.OTHER -> "Other"
        }
    },
    visibilityText = { v -> if (v == VisibilityScope.PERSONAL) "Personal" else "Family" },
    transactionTypeText = { t ->
        when (t) {
            TransactionType.EXPENSE -> "Expense"
            TransactionType.INCOME -> "Income"
            TransactionType.TRANSFER -> "Transfer"
        }
    },
    periodText = { p ->
        when (p) {
            DatePeriodFilter.TODAY -> "Today"
            DatePeriodFilter.WEEK -> "Week"
            DatePeriodFilter.MONTH -> "Month"
            DatePeriodFilter.YEAR -> "Year"
            DatePeriodFilter.ALL -> "All"
        }
    },
    syncText = { s ->
        when (s) {
            SyncState.SYNCED -> "Synced"
            SyncState.PENDING -> "Syncing..."
            SyncState.OFFLINE -> "Offline"
            SyncState.ERROR -> "Error"
        }
    }
)
