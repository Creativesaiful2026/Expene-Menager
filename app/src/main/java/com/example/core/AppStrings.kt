package com.example.core

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AccountType
import com.example.data.model.DatePeriodFilter
import com.example.data.model.SyncState
import com.example.data.model.TransactionType
import com.example.data.model.VisibilityScope

interface AppStrings {
    val appName: String
    val tagline: String
    val signInWithGoogle: String
    val signingIn: String
    val signInBenefitCloud: String
    val signInBenefitOffline: String
    val signInBenefitFamily: String
    val welcomeTitle: String
    val workspaceSetupSubtitle: String
    val createWorkspaceTitle: String
    val createWorkspaceHint: String
    val workspaceNameLabel: String
    val createWorkspaceBtn: String
    val joinFamilyTitle: String
    val joinFamilyHint: String
    val inviteCodeLabel: String
    val sendJoinRequestBtn: String
    val joinRequestSent: String
    val pendingApprovalNote: String
    val navHome: String
    val navTransactions: String
    val navBudget: String
    val navReports: String
    val navSettings: String
    val addExpense: String
    val addIncome: String
    val addTransfer: String
    val editTransaction: String
    val totalBalance: String
    val todayLabel: String
    val incomeLabel: String
    val expenseLabel: String
    val transferLabel: String
    val savingsLabel: String
    val debtsLabel: String
    val budgetOverview: String
    val recentTransactions: String
    val seeAll: String
    val filterAll: String
    val filterPersonal: String
    val filterShared: String
    val periodToday: String
    val periodWeek: String
    val periodMonth: String
    val periodYear: String
    val periodAll: String
    val syncSynced: String
    val syncPending: String
    val syncOffline: String
    val syncError: String
    val offlineBanner: String
    val amountLabel: String
    val categoryLabel: String
    val accountLabel: String
    val fromAccountLabel: String
    val toAccountLabel: String
    val paymentMethodLabel: String
    val noteLabel: String
    val visibilityLabel: String
    val dateLabel: String
    val saveBtn: String
    val cancelBtn: String
    val deleteBtn: String
    val restoreBtn: String
    val confirmBtn: String
    val closeBtn: String
    val searchHint: String
    val noTransactionsTitle: String
    val noTransactionsHint: String
    val noBudgetsTitle: String
    val noBudgetsHint: String
    val addBudgetBtn: String
    val monthlyLimitLabel: String
    val warningThresholdLabel: String
    val spentLabel: String
    val remainingLabel: String
    val budgetWarn50: String
    val budgetWarn80: String
    val budgetOver100: String
    val incomeVsExpense: String
    val categoryBreakdown: String
    val accountSummary: String
    val topCategoryLabel: String
    val monthComparisonLabel: String
    val accountsTitle: String
    val addAccountBtn: String
    val openingBalanceLabel: String
    val currentBalanceLabel: String
    val accountTypeLabel: String
    val categoriesTitle: String
    val addCategoryBtn: String
    val familyTitle: String
    val familyCodeLabel: String
    val copyCode: String
    val regenerateCode: String
    val membersTitle: String
    val joinRequestsTitle: String
    val approveBtn: String
    val rejectBtn: String
    val removeBtn: String
    val roleAdmin: String
    val roleMember: String
    val savingsGoalsTitle: String
    val addGoalBtn: String
    val contributeBtn: String
    val targetAmountLabel: String
    val savedAmountLabel: String
    val debtsTitle: String
    val addDebtBtn: String
    val lentLabel: String
    val borrowedLabel: String
    val personNameLabel: String
    val repayBtn: String
    val settledLabel: String
    val backupRestoreTitle: String
    val exportJsonBtn: String
    val exportCsvBtn: String
    val exportReportTitle: String
    val exportPdfBtn: String
    val exportJpgBtn: String
    val sharePdfLabel: String
    val shareJpgLabel: String
    val pdfSavedToast: String
    val jpgSavedToast: String
    val exportingReportLabel: String
    val reportGeneratedLabel: String
    val reportScopeLabel: String
    val restoreJsonBtn: String
    val exportPrivacyWarning: String
    val restorePreviewTitle: String
    val trashTitle: String
    val emptyTrashHint: String
    val languageLabel: String
    val themeLabel: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val signOutBtn: String
    val pendingSignOutWarning: String
    val activeLabel: String
    val inactiveLabel: String
    val retryBtn: String
    val noFamilyInviteFound: String
    val groupSplitTitle: String
    val groupSplitSubtitle: String
    val createGroupBtn: String
    val editGroupBtn: String
    val groupNameLabel: String
    val participantsInputLabel: String
    val participantsInputHint: String
    val addSplitBillBtn: String
    val billTitleLabel: String
    val whoPaidLabel: String
    val whoAteLabel: String
    val selectAllLabel: String
    val clearSelectionLabel: String
    val equalSplitLabel: String
    val customSplitLabel: String
    val perPersonShareLabel: String
    val customRemainderLabel: String
    val recordInMyAccountLabel: String
    val netBalancesTitle: String
    val whoOwesWhomTitle: String
    val settleUpBtn: String
    val allSettledLabel: String
    val receivableShort: String
    val payableShort: String
    val settledZeroShort: String
    val paidShort: String
    val shareShort: String
    val noSplitGroupsTitle: String
    val noSplitGroupsHint: String
    val noSplitBillsHint: String
    val splitHistoryTitle: String
    val settlementTag: String
    val deleteConfirmTitle: String
    val deleteConfirmMessage: String
    val singlePayerLabel: String
    val multiPayerLabel: String
    val payerRemainderLabel: String
    val shareGroupBtn: String
    val groupVisibilityHint: String
    val themeColorPaletteLabel: String
    val familyCodeHowItWorksTitle: String
    val familyCodeHowItWorksBody: String
    val digitalNumberLabel: String
    val digitalRefNumberLabel: String
    val digitalNumberHint: String
    val showNumbersInReportLabel: String
    val digitalNumbersReportTitle: String
    val includeNumbersInCsvLabel: String
    val noDigitalNumbersHint: String
    val userGuideTitle: String
    val userGuideSubtitle: String
    val homeGroupTabLabel: String
    val openFullGroupSplitBtn: String
    val markAsPaidBtn: String
    val paidByDebtorTitle: String
    val settleConfirmTitle: String
    val settleConfirmBody: (String, String, String) -> String
    val deleteSplitConfirmTitle: String
    val deleteSplitConfirmMessage: String
    val roleChoiceMemberTab: String
    val roleChoiceAdminTab: String
    val joinRoleGuarantee: String
    val createRoleWarning: String
    val pendingRequestTitle: String
    val myFamiliesTitle: String
    val switchBtn: String
    val currentWorkspaceBadge: String
    val joinAnotherFamilyTitle: String
    val joinAnotherFamilyHint: String
    val makeAdminBtn: String
    val makeMemberBtn: String
    val roleOwner: String
    val personalWorkspaceTitle: String
    val personalOnlyBadge: String
    val personalModeCardTitle: String
    val personalModeCardDesc: String
    val switchToPersonalBtn: String
    val createSharedFamilyOptionalTitle: String
    val createSharedFamilyOptionalHint: String
    val personalOnlyVisibilityHint: String
    val heroCardStyleLabel: String
    val bottomNavStyleLabel: String
    val livePreviewLabel: String
    val activeStyleBadge: String
    val tapPreviewToApplyHint: String
    val personalGroupNoCodeWarning: String
    val createGroupInviteCodeBtn: String
    val enableLiveInviteTitle: String
    val enableLiveInviteHint: String
    val sharedWorkspaceNameLabel: String
    val moveGroupBillsHint: String
    val shareInviteCodeBtn: String
    val shareInviteCodeMessage: (String, String) -> String
    val liveAppMembersLabel: String
    val liveCodeHeaderLabel: String
    val splitGroupPrivateInSharedHint: String
    val makeGroupSharedBtn: String
    val groupScopePrivateOption: String
    val groupScopeLiveInviteOption: String
    val addParticipantQuickHint: String
    val categoryNameByKey: (String, String) -> String
    val accountTypeLabelFn: (AccountType) -> String
    val visibilityText: (VisibilityScope) -> String
    val transactionTypeText: (TransactionType) -> String
    val periodText: (DatePeriodFilter) -> String
    val syncText: (SyncState) -> String
    val onboardingSkipBtn: String
    val onboardingNextBtn: String
    val onboardingGoToLoginBtn: String
    val onboardingBackToSlidesBtn: String
    val onboardingStepLabel: (Int, Int) -> String
    val onboardingHowItWorksLabel: String
    val onboardingSlide1Badge: String
    val onboardingSlide1Title: String
    val onboardingSlide1Desc: String
    val onboardingSlide1Step1: String
    val onboardingSlide1Step2: String
    val onboardingSlide2Badge: String
    val onboardingSlide2Title: String
    val onboardingSlide2Desc: String
    val onboardingSlide2Step1: String
    val onboardingSlide2Step2: String
    val onboardingSlide3Badge: String
    val onboardingSlide3Title: String
    val onboardingSlide3Desc: String
    val onboardingSlide3Step1: String
    val onboardingSlide3Step2: String
    val onboardingSlide4Badge: String
    val onboardingSlide4Title: String
    val onboardingSlide4Desc: String
    val onboardingSlide4Step1: String
    val onboardingSlide4Step2: String
    val loginWelcomeTitle: String
    val loginWelcomeSubtitle: String
    val loginTrustOffline: String
    val loginTrustSecurity: String
    val loginTrustReports: String
    val orDividerLabel: String
    val exploreAsGuestBtn: String
    val guestModeHint: String
    val guestBannerText: String
    val guestLoginNowBtn: String
    val guestLoginDialogTitle: String
    val guestLoginDialogBody: String
    val guestContinueBrowsingBtn: String
    val guestExitToLoginBtn: String
    val trashSelectedCountLabel: (Int) -> String
    val trashSelectAllLabel: String
    val trashDeselectAllLabel: String
    val trashMultiSelectHint: String
    val trashRestoreSelectedBtn: String
    val trashDeleteSelectedBtn: String
    val trashRestoreConfirmTitle: (Int) -> String
    val trashRestoreConfirmBody: (Int) -> String
    val trashDeleteConfirmTitle: (Int) -> String
    val trashDeleteConfirmBody: (Int) -> String
    val trashRestoredSuccess: (Int) -> String
    val trashDeletedSuccess: (Int) -> String
}

val LocalStrings = staticCompositionLocalOf { bengaliStrings() }

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.BN) bengaliStrings() else englishStrings()

fun bengaliStrings(): AppStrings = BengaliAppStrings

fun englishStrings(): AppStrings = EnglishAppStrings

private object BengaliAppStrings : AppStrings {
    override val appName = "Expense Manager"
    override val tagline = "ব্যক্তিগত ও পারিবারিক স্মার্ট হিসাব"
    override val signInWithGoogle = "Google দিয়ে সাইন-ইন করুন"
    override val signingIn = "সাইন-ইন হচ্ছে..."
    override val signInBenefitCloud = "ক্লাউডে সুরক্ষিত ব্যাকআপ — ফোন হারালেও ডেটা নিরাপদ"
    override val signInBenefitOffline = "অফলাইনেও লেনদেন লিখুন, ইন্টারনেট পেলেই অটো সিঙ্ক"
    override val signInBenefitFamily = "ব্যক্তিগত হিসাব গোপন রেখেই পরিবারের যৌথ খরচ ট্র্যাক"
    override val welcomeTitle = "স্বাগতম!"
    override val workspaceSetupSubtitle = "আপনার ব্যক্তিগত বা পারিবারিক হিসাব শুরু করতে একটি ওয়ার্কস্পেস তৈরি করুন অথবা ফ্যামিলি কোড দিয়ে যোগ দিন।"
    override val createWorkspaceTitle = "নতুন পরিবার / হিসাব তৈরি করুন"
    override val createWorkspaceHint = "আপনি এই ওয়ার্কস্পেসের Admin হবেন এবং পরে পরিবারের সদস্যদের আমন্ত্রণ জানাতে পারবেন।"
    override val workspaceNameLabel = "পরিবার বা হিসাবের নাম"
    override val createWorkspaceBtn = "হিসাব শুরু করুন"
    override val joinFamilyTitle = "ফ্যামিলি কোড দিয়ে যোগ দিন"
    override val joinFamilyHint = "পরিবারের Admin-এর দেওয়া আমন্ত্রণ কোড দিন; অনুমোদনের পর যুক্ত হবেন।"
    override val inviteCodeLabel = "ফ্যামিলি কোড (যেমন EM7K9P2X)"
    override val sendJoinRequestBtn = "যোগদানের অনুরোধ পাঠান"
    override val joinRequestSent = "যোগদানের অনুরোধ পাঠানো হয়েছে! Admin অনুমোদন করলে স্বয়ংক্রিয়ভাবে যুক্ত হবেন।"
    override val pendingApprovalNote = "অনুরোধ অপেক্ষমাণ রয়েছে"
    override val navHome = "হোম"
    override val navTransactions = "লেনদেন"
    override val navBudget = "বাজেট"
    override val navReports = "রিপোর্ট"
    override val navSettings = "সেটিংস"
    override val addExpense = "খরচ যোগ করুন"
    override val addIncome = "আয় যোগ করুন"
    override val addTransfer = "ট্রান্সফার"
    override val editTransaction = "লেনদেন সম্পাদনা"
    override val totalBalance = "মোট ব্যালেন্স"
    override val todayLabel = "আজকের হিসাব"
    override val incomeLabel = "আয়"
    override val expenseLabel = "ব্যয়"
    override val transferLabel = "ট্রান্সফার"
    override val savingsLabel = "সঞ্চয়"
    override val debtsLabel = "দেনা-পাওনা"
    override val budgetOverview = "বাজেটের অবস্থা"
    override val recentTransactions = "সাম্প্রতিক লেনদেন"
    override val seeAll = "সব দেখুন"
    override val filterAll = "সব"
    override val filterPersonal = "ব্যক্তিগত"
    override val filterShared = "পারিবারিক"
    override val periodToday = "আজ"
    override val periodWeek = "সপ্তাহ"
    override val periodMonth = "মাস"
    override val periodYear = "বছর"
    override val periodAll = "সবসময়"
    override val syncSynced = "ক্লাউডে সিঙ্কড"
    override val syncPending = "সিঙ্ক বাকি"
    override val syncOffline = "অফলাইন মোড"
    override val syncError = "সিঙ্ক ত্রুটি"
    override val offlineBanner = "অফলাইন: নতুন লেনদেন ফোনে সেভ হচ্ছে, নেট পেলেই ক্লাউডে সিঙ্ক হবে।"
    override val amountLabel = "পরিমাণ (৳)"
    override val categoryLabel = "ক্যাটাগরি"
    override val accountLabel = "অ্যাকাউন্ট"
    override val fromAccountLabel = "কোন অ্যাকাউন্ট থেকে"
    override val toAccountLabel = "কোন অ্যাকাউন্টে"
    override val paymentMethodLabel = "পেমেন্ট মাধ্যম"
    override val noteLabel = "নোট / বিবরণ"
    override val visibilityLabel = "কে দেখতে পারবে?"
    override val dateLabel = "তারিখ ও সময়"
    override val saveBtn = "সংরক্ষণ করুন"
    override val cancelBtn = "বাতিল"
    override val deleteBtn = "মুছুন"
    override val restoreBtn = "পুনরুদ্ধার"
    override val confirmBtn = "নিশ্চিত করুন"
    override val closeBtn = "বন্ধ করুন"
    override val searchHint = "নোট, ক্যাটাগরি বা অ্যাকাউন্ট খুঁজুন..."
    override val noTransactionsTitle = "এখনো কোনো লেনদেন নেই"
    override val noTransactionsHint = "নিচের + বাটনে চাপ দিয়ে প্রথম আয় বা খরচ যোগ করুন।"
    override val noBudgetsTitle = "এই মাসে কোনো বাজেট সেট করা নেই"
    override val noBudgetsHint = "খরচ নিয়ন্ত্রণে রাখতে মাসিক ক্যাটাগরি বাজেট যোগ করুন।"
    override val addBudgetBtn = "বাজেট যোগ করুন"
    override val monthlyLimitLabel = "মাসিক সীমা (৳)"
    override val warningThresholdLabel = "সতর্কতা সীমা (%)"
    override val spentLabel = "খরচ হয়েছে"
    override val remainingLabel = "বাকি আছে"
    override val budgetWarn50 = "৫০% ব্যবহৃত"
    override val budgetWarn80 = "৮০% সতর্কতা!"
    override val budgetOver100 = "বাজেট অতিক্রম!"
    override val incomeVsExpense = "আয় বনাম ব্যয়"
    override val categoryBreakdown = "ক্যাটাগরি অনুযায়ী ব্যয়"
    override val accountSummary = "অ্যাকাউন্ট ভিত্তিক সারাংশ"
    override val topCategoryLabel = "সর্বোচ্চ খরচের খাত"
    override val monthComparisonLabel = "গত মাসের তুলনা"
    override val accountsTitle = "অ্যাকাউন্ট সমূহ"
    override val addAccountBtn = "নতুন অ্যাকাউন্ট"
    override val openingBalanceLabel = "প্রাথমিক ব্যালেন্স (৳)"
    override val currentBalanceLabel = "বর্তমান ব্যালেন্স"
    override val accountTypeLabel = "অ্যাকাউন্টের ধরন"
    override val categoriesTitle = "ক্যাটাগরি পরিচালনা"
    override val addCategoryBtn = "নতুন ক্যাটাগরি"
    override val familyTitle = "পরিবার ও সদস্য"
    override val familyCodeLabel = "ফ্যামিলি আমন্ত্রণ কোড"
    override val copyCode = "কপি করুন"
    override val regenerateCode = "নতুন কোড তৈরি"
    override val membersTitle = "সদস্য তালিকা"
    override val joinRequestsTitle = "যোগদানের অনুরোধ"
    override val approveBtn = "অনুমোদন"
    override val rejectBtn = "বাতিল"
    override val removeBtn = "অপসারণ"
    override val roleAdmin = "অ্যাডমিন"
    override val roleMember = "সদস্য"
    override val savingsGoalsTitle = "সঞ্চয় ও লক্ষ্য"
    override val addGoalBtn = "নতুন সঞ্চয় লক্ষ্য"
    override val contributeBtn = "টাকা জমা দিন"
    override val targetAmountLabel = "লক্ষ্য পরিমাণ (৳)"
    override val savedAmountLabel = "জমা হয়েছে (৳)"
    override val debtsTitle = "দেনা ও পাওনা"
    override val addDebtBtn = "নতুন হিসাব যোগ"
    override val lentLabel = "পাওনা (ধার দিয়েছি)"
    override val borrowedLabel = "দেনা (ধার নিয়েছি)"
    override val personNameLabel = "ব্যক্তির নাম"
    override val repayBtn = "পরিশোধ লিখুন"
    override val settledLabel = "পরিশোধিত"
    override val backupRestoreTitle = "ব্যাকআপ ও রিস্টোর"
    override val exportJsonBtn = "JSON ব্যাকআপ এক্সপোর্ট"
    override val exportCsvBtn = "CSV (Excel) এক্সপোর্ট"
    override val exportReportTitle = "রিপোর্ট এক্সপোর্ট ও শেয়ার"
    override val exportPdfBtn = "PDF এক্সপোর্ট"
    override val exportJpgBtn = "JPG এক্সপোর্ট"
    override val sharePdfLabel = "PDF শেয়ার করুন"
    override val shareJpgLabel = "JPG শেয়ার করুন"
    override val pdfSavedToast = "PDF রিপোর্ট সংরক্ষণ করা হয়েছে"
    override val jpgSavedToast = "JPG রিপোর্ট সংরক্ষণ করা হয়েছে"
    override val exportingReportLabel = "রিপোর্ট তৈরি হচ্ছে..."
    override val reportGeneratedLabel = "তৈরির সময়"
    override val reportScopeLabel = "ফিল্টার"
    override val restoreJsonBtn = "JSON থেকে রিস্টোর"
    override val exportPrivacyWarning = "সতর্কতা: ব্যাকআপ ফাইলে আপনার ব্যক্তিগত আর্থিক তথ্য থাকবে। ফাইলটি নিরাপদ স্থানে সংরক্ষণ করুন।"
    override val restorePreviewTitle = "রিস্টোর প্রিভিউ"
    override val trashTitle = "সাম্প্রতিক মোছা লেনদেন (Trash)"
    override val emptyTrashHint = "ট্র্যাশে কোনো মোছা লেনদেন নেই।"
    override val languageLabel = "ভাষা / Language"
    override val themeLabel = "থিম / Theme"
    override val themeSystem = "সিস্টেম"
    override val themeLight = "লাইট"
    override val themeDark = "ডার্ক"
    override val signOutBtn = "সাইন-আউট"
    override val pendingSignOutWarning = "কিছু পরিবর্তন এখনো ক্লাউডে সিঙ্ক হয়নি। সাইন-আউট করলে অফলাইন ডেটা হারিয়ে যেতে পারে। তবুও সাইন-আউট করবেন?"
    override val activeLabel = "সক্রিয়"
    override val inactiveLabel = "নিষ্ক্রিয়"
    override val retryBtn = "আবার চেষ্টা করুন"
    override val noFamilyInviteFound = "ফ্যামিলি কোডটি সঠিক নয় বা মেয়াদ শেষ হয়েছে।"
    override val groupSplitTitle = "গ্রুপ খরচ ও বন্টন"
    override val groupSplitSubtitle = "একসাথে খাওয়া-দাওয়ার বিল বন্টন ও কে কাকে কত দেবে"
    override val createGroupBtn = "নতুন গ্রুপ"
    override val editGroupBtn = "সদস্য সম্পাদনা"
    override val groupNameLabel = "গ্রুপের নাম (যেমন: মেস, ট্যুর, বন্ধু)"
    override val participantsInputLabel = "সদস্যদের নাম (কমা দিয়ে লিখুন)"
    override val participantsInputHint = "যেমন: সাইফুল, করিম, রহিম, আরিফ, হাসান"
    override val addSplitBillBtn = "নতুন বিল / খাবার যোগ করুন"
    override val billTitleLabel = "খরচের বিবরণ (যেমন: দুপুরের খাবার)"
    override val whoPaidLabel = "কে টাকা দিয়েছে?"
    override val whoAteLabel = "কারা খেয়েছে / অংশ নিয়েছে?"
    override val selectAllLabel = "সবাই"
    override val clearSelectionLabel = "কম সিলেক্ট"
    override val equalSplitLabel = "সমান ভাগ"
    override val customSplitLabel = "কম/বেশি ভাগ"
    override val perPersonShareLabel = "জনপ্রতি অংশ"
    override val customRemainderLabel = "বণ্টনে বাকি/অতিরিক্ত"
    override val recordInMyAccountLabel = "আমার মূল অ্যাকাউন্ট থেকেও খরচটি কাটুন"
    override val netBalancesTitle = "সবার নিট হিসাব"
    override val whoOwesWhomTitle = "কে কাকে কত দেবে"
    override val settleUpBtn = "পরিশোধ"
    override val allSettledLabel = "সবার হিসাব সমান, কোনো দেনা-পাওনা বাকি নেই!"
    override val receivableShort = "পাওনা"
    override val payableShort = "দেনা"
    override val settledZeroShort = "সমান"
    override val paidShort = "দিয়েছে"
    override val shareShort = "অংশ"
    override val noSplitGroupsTitle = "এখনো কোনো গ্রুপ তৈরি হয়নি"
    override val noSplitGroupsHint = "একসাথে কয়জন থাকেন বা খান তাদের নামের গ্রুপ তৈরি করে সবাই বা কম জনের মাঝে খরচ ভাগ করুন।"
    override val noSplitBillsHint = "এই গ্রুপে এখনো কোনো খাবার বা বিল যোগ করা হয়নি।"
    override val splitHistoryTitle = "বিল ও পরিশোধের তালিকা"
    override val settlementTag = "পরিশোধ"
    override val deleteConfirmTitle = "লেনদেন মুছবেন?"
    override val deleteConfirmMessage = "এই লেনদেনটি ট্র্যাশে পাঠানো হবে। চাইলে পরে সেটিংস → ট্র্যাশ থেকে পুনরুদ্ধার করতে পারবেন।"
    override val singlePayerLabel = "একজন দিয়েছে"
    override val multiPayerLabel = "একাধিক জন দিয়েছে"
    override val payerRemainderLabel = "পরিশোধের বাকি/অতিরিক্ত"
    override val shareGroupBtn = "হিসাব শেয়ার করুন"
    override val groupVisibilityHint = "গ্রুপের সবাই অ্যাপে লাইভ দেখতে চাইলে ফ্যামিলি কোড দিয়ে সদস্যদের যুক্ত করুন; অ্যাপ না থাকলে 'হিসাব শেয়ার করুন' দিয়ে WhatsApp/Messenger-এ পাঠান।"
    override val themeColorPaletteLabel = "রঙের থিম (Color Theme)"
    override val familyCodeHowItWorksTitle = "পরিবার ও সদস্য কোড কিভাবে কাজ করে?"
    override val familyCodeHowItWorksBody = "১) সাইন-ইন করলেই সবাই সরাসরি কোনো রোল ছাড়াই নিজের 'ব্যক্তিগত হিসাব' শুরু করতে পারেন।\n২) পরবর্তীতে চাইলে 'সেটিংস → পরিবার ও সদস্য' থেকে ফ্যামিলি কোড দিয়ে অন্য পরিবারে সাধারণ সদস্য (Member) হিসেবে যোগ দিতে পারেন।\n৩) আর কেউ যৌথ পরিবার পরিচালনা করতে চাইলে আলাদাভাবে 'নতুন যৌথ পরিবার' তৈরি করে ৮ অক্ষরের কোড শেয়ার করতে পারেন।"
    override val digitalNumberLabel = "অ্যাকাউন্ট / মোবাইল নাম্বার (ঐচ্ছিক)"
    override val digitalRefNumberLabel = "ডিজিটাল লেনদেন নাম্বার / রেফারেন্স (ঐচ্ছিক)"
    override val digitalNumberHint = "বিকাশ/নগদ/ব্যাংক নাম্বার লিখুন — সাধারণ পর্দায় হাইড (••••) থাকবে, শুধু রিপোর্টে দেখা যাবে"
    override val showNumbersInReportLabel = "রিপোর্টে ডিজিটাল নাম্বার দেখান"
    override val digitalNumbersReportTitle = "ডিজিটাল অ্যাকাউন্ট ও লেনদেনের নাম্বার"
    override val includeNumbersInCsvLabel = "CSV এক্সপোর্টে ডিজিটাল নাম্বার যুক্ত করুন"
    override val noDigitalNumbersHint = "এই ফিল্টারে কোনো ডিজিটাল নাম্বার যুক্ত লেনদেন বা অ্যাকাউন্ট নেই।"
    override val userGuideTitle = "ব্যবহার নির্দেশিকা (ম্যানুয়াল)"
    override val userGuideSubtitle = "সহজ বাংলায় অ্যাপের প্রতিটি অংশ ব্যবহারের নিয়ম"
    override val homeGroupTabLabel = "গ্রুপ হিসাব"
    override val openFullGroupSplitBtn = "সম্পূর্ণ গ্রুপ হিসাব দেখুন"
    override val markAsPaidBtn = "পরিশোধ আপডেট"
    override val paidByDebtorTitle = "টাকা পরিশোধ আপডেট করুন"
    override val settleConfirmTitle = "টাকা পরিশোধ নিশ্চিত করবেন?"
    override val settleConfirmBody = { from: String, to: String, amt: String ->
        "$from থেকে $to-কে $amt পরিশোধ হিসেবে গ্রুপ হিসাবে যুক্ত করা হবে। নিশ্চিত করলে দেনা-পাওনার হিসাব আপডেট হয়ে যাবে।"
    }
    override val deleteSplitConfirmTitle = "গ্রুপ বিল মুছবেন?"
    override val deleteSplitConfirmMessage = "এই বিল বা পরিশোধের এন্ট্রিটি মুছে দিলে গ্রুপের দেনা-পাওনা নতুন করে হিসাব হবে।"
    override val roleChoiceMemberTab = "সদস্য হিসেবে যোগ দিন"
    override val roleChoiceAdminTab = "নতুন পরিবার (Admin)"
    override val joinRoleGuarantee = "আপনি সাধারণ সদস্য (সদস্য / Member) হিসেবে যুক্ত হবেন। Admin অনুমোদন করলেই স্বয়ংক্রিয়ভাবে পরিবারে প্রবেশ করবেন।"
    override val createRoleWarning = "নতুন পরিবার তৈরি করলে আপনি সেই পরিবারের অ্যাডমিন (Admin) হবেন। অন্য কারো পরিবারে সদস্য হিসেবে ঢুকতে চাইলে উপরের 'সদস্য হিসেবে যোগ দিন' ব্যবহার করুন।"
    override val pendingRequestTitle = "অপেক্ষমান যোগদান অনুরোধ"
    override val myFamiliesTitle = "আমার হিসাবসমূহ (পরিবর্তন করুন)"
    override val switchBtn = "চালু করুন"
    override val currentWorkspaceBadge = "সক্রিয়"
    override val joinAnotherFamilyTitle = "ফ্যামিলি কোড দিয়ে পরিবারে যোগ দিন"
    override val joinAnotherFamilyHint = "অন্যের ফ্যামিলি কোড দিয়ে সাধারণ সদস্য (Member) হিসেবে যুক্ত হোন। Admin অনুমোদন করলেই স্বয়ংক্রিয়ভাবে পরিবার চালু হয়ে যাবে।"
    override val makeAdminBtn = "অ্যাডমিন করুন"
    override val makeMemberBtn = "সদস্য করুন"
    override val roleOwner = "প্রধান অ্যাডমিন"
    override val personalWorkspaceTitle = "ব্যক্তিগত হিসাব"
    override val personalOnlyBadge = "ব্যক্তিগত"
    override val personalModeCardTitle = "ব্যক্তিগত আয়-ব্যয়ের হিসাব (রোলমুক্ত)"
    override val personalModeCardDesc = "লগইনের সময় আপনার কোনো অ্যাডমিন বা মেম্বার রোল থাকে না। আপনি শুধু নিজের ব্যক্তিগত হিসাব রাখতে পারেন অথবা চাইলে নিচে ফ্যামিলি কোড দিয়ে অন্য পরিবারে সদস্য হিসেবে যোগ দিতে পারেন।"
    override val switchToPersonalBtn = "ব্যক্তিগত হিসাবে যান"
    override val createSharedFamilyOptionalTitle = "নতুন যৌথ পরিবার তৈরি করুন (ঐচ্ছিক)"
    override val createSharedFamilyOptionalHint = "পরিবারের বা মেসের সবার সাথে একসাথে হিসাব শেয়ার করতে চাইলে তবেই নতুন পরিবার তৈরি করুন—তাহলে একটি ফ্যামিলি কোড পাবেন।"
    override val personalOnlyVisibilityHint = "ব্যক্তিগত হিসাব — এটি শুধুমাত্র আপনার নিজের হিসাবে গোপন থাকবে।"
    override val heroCardStyleLabel = "হোম ব্যালেন্স কার্ড স্টাইল"
    override val bottomNavStyleLabel = "বটম নেভিগেশন বার স্টাইল"
    override val livePreviewLabel = "লাইভ প্রিভিউ"
    override val activeStyleBadge = "চালু"
    override val tapPreviewToApplyHint = "যে স্টাইলটি পছন্দ সেটি ট্যাপ করলেই সাথে সাথে অ্যাপে চালু হবে"
    override val personalGroupNoCodeWarning = "এটি আপনার ব্যক্তিগত হিসাবে আছে—তাই কোনো ইনভাইট কোড নেই এবং অন্য সদস্যরা এই হিসাব দেখতে পাবে না।"
    override val createGroupInviteCodeBtn = "সদস্য যুক্ত করতে কোড তৈরি করুন"
    override val enableLiveInviteTitle = "অন্যদের যুক্ত করুন (লাইভ কোড)"
    override val enableLiveInviteHint = "একটি শেয়ারড গ্রুপ তৈরি করলে ৮ অক্ষরের কোড পাবেন। অন্যরা সেই কোড দিয়ে যোগ দিলে এই গ্রুপের সব হিসাব ও বিল লাইভ দেখতে পারবে।"
    override val sharedWorkspaceNameLabel = "শেয়ারড গ্রুপ / মেসের নাম"
    override val moveGroupBillsHint = "বর্তমান গ্রুপ ও এর সব বিল নতুন শেয়ারড গ্রুপে নিয়ে যাওয়া হবে (আপনার ব্যক্তিগত হিসাব আগের মতোই গোপন থাকবে)।"
    override val shareInviteCodeBtn = "কোড শেয়ার করুন"
    override val shareInviteCodeMessage = { groupName: String, code: String ->
        "Expense Manager অ্যাপে '$groupName'-এর লাইভ হিসাব দেখতে যোগ দিন!\nইনভাইট কোড: $code\n(সেটিংস → পরিবার ও সদস্য → ফ্যামিলি কোড দিয়ে যোগ দিন)"
    }
    override val liveAppMembersLabel = "অ্যাপে যুক্ত সদস্য"
    override val liveCodeHeaderLabel = "লাইভ ইনভাইট কোড (সদস্যদের দিন)"
    override val splitGroupPrivateInSharedHint = "এই গ্রুপটি 'ব্যক্তিগত' অবস্থায় আছে—অন্য সদস্যরা এটি দেখতে পাচ্ছে না।"
    override val makeGroupSharedBtn = "সব সদস্যকে দেখান"
    override val groupScopePrivateOption = "শুধু আমার (কোড ছাড়া)"
    override val groupScopeLiveInviteOption = "অন্যদের যুক্ত করুন (কোডসহ)"
    override val addParticipantQuickHint = "নতুন সদস্যের নাম লিখে + চাপুন"
    override val categoryNameByKey = { key: String, fallback: String ->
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
    }
    override val accountTypeLabelFn = { type: AccountType ->
        when (type) {
            AccountType.CASH -> "নগদ (Cash)"
            AccountType.BANK -> "ব্যাংক"
            AccountType.BKASH -> "বিকাশ"
            AccountType.NAGAD -> "নগদ (Nagad)"
            AccountType.CARD -> "কার্ড"
            AccountType.OTHER -> "অন্যান্য"
        }
    }
    override val visibilityText = { v: VisibilityScope -> if (v == VisibilityScope.PERSONAL) "ব্যক্তিগত" else "পারিবারিক" }
    override val transactionTypeText = { t: TransactionType ->
        when (t) {
            TransactionType.EXPENSE -> "খরচ"
            TransactionType.INCOME -> "আয়"
            TransactionType.TRANSFER -> "ট্রান্সফার"
        }
    }
    override val periodText = { p: DatePeriodFilter ->
        when (p) {
            DatePeriodFilter.TODAY -> "আজ"
            DatePeriodFilter.WEEK -> "সপ্তাহ"
            DatePeriodFilter.MONTH -> "মাস"
            DatePeriodFilter.YEAR -> "বছর"
            DatePeriodFilter.ALL -> "সবসময়"
        }
    }
    override val syncText = { s: SyncState ->
        when (s) {
            SyncState.SYNCED -> "সিঙ্কড"
            SyncState.PENDING -> "সিঙ্ক হচ্ছে..."
            SyncState.OFFLINE -> "অফলাইন"
            SyncState.ERROR -> "ত্রুটি"
        }
    }
    override val onboardingSkipBtn = "এড়িয়ে যান"
    override val onboardingNextBtn = "পরেরটি"
    override val onboardingGoToLoginBtn = "লগিন পর্দায় যান"
    override val onboardingBackToSlidesBtn = "ফিচার গাইড"
    override val onboardingStepLabel = { cur: Int, total: Int ->
        "${MoneyFormatter.formatNumber(cur.toLong(), AppLanguage.BN)} / ${MoneyFormatter.formatNumber(total.toLong(), AppLanguage.BN)}"
    }
    override val onboardingHowItWorksLabel = "কিভাবে কাজ করে?"
    override val onboardingSlide1Badge = "১ • স্মার্ট ওয়ালেট"
    override val onboardingSlide1Title = "আয়-ব্যয়ের পরিপূর্ণ হিসাব"
    override val onboardingSlide1Desc = "নগদ, বিকাশ, নগদ ডিজিটাল ও ব্যাংক সব অ্যাকাউন্টের ব্যালেন্স রাখুন এক জায়গায়।"
    override val onboardingSlide1Step1 = "+ বাটনে চাপ দিয়ে ২ সেকেন্ডে আয়, খরচ বা ট্রান্সফার যোগ করুন"
    override val onboardingSlide1Step2 = "ইন্টারনেট না থাকলেও সেভ হবে, নেট পেলেই অটো ক্লাউডে সিঙ্ক"
    override val onboardingSlide2Badge = "২ • গোপনীয়তা ও পরিবার"
    override val onboardingSlide2Title = "ব্যক্তিগত ও পারিবারিক হিসাব আলাদা"
    override val onboardingSlide2Desc = "লগইন করলেই সরাসরি ব্যক্তিগত হিসাব শুরু হয়—কোনো বাধ্যতামূলক রোল নেই।"
    override val onboardingSlide2Step1 = "আপনার ব্যক্তিগত লেনদেন সবসময় শুধু আপনার কাছেই গোপন থাকবে"
    override val onboardingSlide2Step2 = "চাইলে ৮ অক্ষরের কোড দিয়ে পরিবার বা মেসে সদস্য হিসেবে যোগ দিন"
    override val onboardingSlide3Badge = "৩ • গ্রুপ বিল বণ্টন"
    override val onboardingSlide3Title = "মেস ও বন্ধুর বিল অটো ভাগ"
    override val onboardingSlide3Desc = "একসাথে খাবার বা ট্যুরের খরচে কে কাকে কত দেবে তা নিখুঁতভাবে হিসাব হবে।"
    override val onboardingSlide3Step1 = "গ্রুপ তৈরি করে সবাই মিলে বা কম-বেশি অংশে বিল যোগ করুন"
    override val onboardingSlide3Step2 = "কোড শেয়ার করলে সবাই অ্যাপে লাইভ দেখবে, অথবা WhatsApp-এ হিসাব পাঠান"
    override val onboardingSlide4Badge = "৪ • বাজেট ও রিপোর্ট"
    override val onboardingSlide4Title = "স্মার্ট বাজেট ও PDF/JPG রিপোর্ট"
    override val onboardingSlide4Desc = "মাসিক খরচের সীমা, সঞ্চয় লক্ষ্য ও দেনা-পাওনার হিসাব সব হাতের মুঠোয়।"
    override val onboardingSlide4Step1 = "ক্যাটাগরি বাজেটে ৫০%, ৮০% ও ১০০% খরচ হলেই সতর্কতা দেখুন"
    override val onboardingSlide4Step2 = "রিপোর্ট পর্দা থেকে এক ট্যাপেই PDF, JPG বা CSV ডাউনলোড ও শেয়ার করুন"
    override val loginWelcomeTitle = "অ্যাকাউন্টে প্রবেশ করুন"
    override val loginWelcomeSubtitle = "সব ফিচার, ক্লাউড ব্যাকআপ, গ্রুপ বণ্টন ও PDF/JPG রিপোর্ট উপভোগ করতে Google দিয়ে লগিন করুন।"
    override val loginTrustOffline = "অফলাইন রেডি"
    override val loginTrustSecurity = "গোপনীয়তা সুরক্ষিত"
    override val loginTrustReports = "PDF/JPG রিপোর্ট"
    override val orDividerLabel = "অথবা"
    override val exploreAsGuestBtn = "গেস্ট মোডে ঘুরে দেখুন"
    override val guestModeHint = "লগিন ছাড়াই ডেমো ডেটায় পুরো অ্যাপ ঘুরে দেখুন। আসল হিসাব ও সেভ করতে লগিন লাগবে।"
    override val guestBannerText = "গেস্ট প্রিভিউ মোড • ফিচার ব্যবহার ও সেভ করতে লগিন করুন"
    override val guestLoginNowBtn = "লগিন করুন"
    override val guestLoginDialogTitle = "ফিচার উপভোগ করতে লগিন করুন"
    override val guestLoginDialogBody = "আপনি এখন গেস্ট মোডে অ্যাপটি ঘুরে দেখছেন। নতুন লেনদেন যোগ, বাজেট সেট, গ্রুপ তৈরি বা রিপোর্ট এক্সপোর্ট করতে Google অ্যাকাউন্ট দিয়ে লগিন করুন।"
    override val guestContinueBrowsingBtn = "ঘুরে দেখা চালিয়ে যান"
    override val guestExitToLoginBtn = "লগিন পর্দায় যান"
    override val trashSelectedCountLabel = { count: Int -> "${MoneyFormatter.formatNumber(count.toLong(), AppLanguage.BN)}টি নির্বাচিত" }
    override val trashSelectAllLabel = "সব সিলেক্ট"
    override val trashDeselectAllLabel = "সব বাদ"
    override val trashMultiSelectHint = "একাধিক লেনদেন সিলেক্ট করতে ট্যাপ বা চেপে ধরুন"
    override val trashRestoreSelectedBtn = "রিস্টোর করুন"
    override val trashDeleteSelectedBtn = "স্থায়ীভাবে মুছুন"
    override val trashRestoreConfirmTitle = { count: Int ->
        if (count == 1) "লেনদেন রিস্টোর করবেন?" else "${MoneyFormatter.formatNumber(count.toLong(), AppLanguage.BN)}টি লেনদেন রিস্টোর করবেন?"
    }
    override val trashRestoreConfirmBody = { count: Int ->
        "নির্বাচিত ${MoneyFormatter.formatNumber(count.toLong(), AppLanguage.BN)}টি লেনদেন আবার আপনার মূল লেনদেনের তালিকায় ফিরে যাবে।"
    }
    override val trashDeleteConfirmTitle = { count: Int ->
        if (count == 1) "স্থায়ীভাবে মুছে ফেলবেন?" else "${MoneyFormatter.formatNumber(count.toLong(), AppLanguage.BN)}টি লেনদেন স্থায়ীভাবে মুছবেন?"
    }
    override val trashDeleteConfirmBody = { count: Int ->
        "নির্বাচিত ${MoneyFormatter.formatNumber(count.toLong(), AppLanguage.BN)}টি লেনদেন স্থায়ীভাবে মুছে যাবে এবং আর কখনো ফিরিয়ে আনা যাবে না!"
    }
    override val trashRestoredSuccess = { count: Int -> "${MoneyFormatter.formatNumber(count.toLong(), AppLanguage.BN)}টি লেনদেন রিস্টোর করা হয়েছে" }
    override val trashDeletedSuccess = { count: Int -> "${MoneyFormatter.formatNumber(count.toLong(), AppLanguage.BN)}টি লেনদেন স্থায়ীভাবে মুছে ফেলা হয়েছে" }
}

private object EnglishAppStrings : AppStrings {
    override val appName = "Expense Manager"
    override val tagline = "Smart Personal & Family Finance"
    override val signInWithGoogle = "Sign in with Google"
    override val signingIn = "Signing in..."
    override val signInBenefitCloud = "Cloud-backed safety — recover your data on any phone"
    override val signInBenefitOffline = "Log offline anytime — auto-syncs when online"
    override val signInBenefitFamily = "Share family expenses while keeping personal entries private"
    override val welcomeTitle = "Welcome!"
    override val workspaceSetupSubtitle = "Create your personal or family workspace, or join an existing family using an invite code."
    override val createWorkspaceTitle = "Create New Family / Workspace"
    override val createWorkspaceHint = "You will be the Admin and can invite family members anytime."
    override val workspaceNameLabel = "Family or Workspace Name"
    override val createWorkspaceBtn = "Start Workspace"
    override val joinFamilyTitle = "Join with Family Code"
    override val joinFamilyHint = "Enter the invite code from your family Admin. You will join after approval."
    override val inviteCodeLabel = "Family Code (e.g. EM7K9P2X)"
    override val sendJoinRequestBtn = "Send Join Request"
    override val joinRequestSent = "Join request sent! You will join automatically once approved by Admin."
    override val pendingApprovalNote = "Approval pending"
    override val navHome = "Home"
    override val navTransactions = "Activity"
    override val navBudget = "Budget"
    override val navReports = "Reports"
    override val navSettings = "Settings"
    override val addExpense = "Add Expense"
    override val addIncome = "Add Income"
    override val addTransfer = "Transfer"
    override val editTransaction = "Edit Transaction"
    override val totalBalance = "Total Balance"
    override val todayLabel = "Today"
    override val incomeLabel = "Income"
    override val expenseLabel = "Expense"
    override val transferLabel = "Transfer"
    override val savingsLabel = "Savings"
    override val debtsLabel = "Debts"
    override val budgetOverview = "Budget Progress"
    override val recentTransactions = "Recent Transactions"
    override val seeAll = "See all"
    override val filterAll = "All"
    override val filterPersonal = "Personal"
    override val filterShared = "Family"
    override val periodToday = "Today"
    override val periodWeek = "Week"
    override val periodMonth = "Month"
    override val periodYear = "Year"
    override val periodAll = "All Time"
    override val syncSynced = "Synced to Cloud"
    override val syncPending = "Sync Pending"
    override val syncOffline = "Offline Mode"
    override val syncError = "Sync Error"
    override val offlineBanner = "Offline: changes are saved locally and will sync automatically when back online."
    override val amountLabel = "Amount (৳)"
    override val categoryLabel = "Category"
    override val accountLabel = "Account"
    override val fromAccountLabel = "From Account"
    override val toAccountLabel = "To Account"
    override val paymentMethodLabel = "Payment Method"
    override val noteLabel = "Note"
    override val visibilityLabel = "Visibility"
    override val dateLabel = "Date & Time"
    override val saveBtn = "Save"
    override val cancelBtn = "Cancel"
    override val deleteBtn = "Delete"
    override val restoreBtn = "Restore"
    override val confirmBtn = "Confirm"
    override val closeBtn = "Close"
    override val searchHint = "Search notes, categories, or accounts..."
    override val noTransactionsTitle = "No transactions yet"
    override val noTransactionsHint = "Tap + below to add your first expense or income."
    override val noBudgetsTitle = "No budgets set for this month"
    override val noBudgetsHint = "Add monthly category budgets to stay on track."
    override val addBudgetBtn = "Add Budget"
    override val monthlyLimitLabel = "Monthly Limit (৳)"
    override val warningThresholdLabel = "Alert Threshold (%)"
    override val spentLabel = "Spent"
    override val remainingLabel = "Remaining"
    override val budgetWarn50 = "50% used"
    override val budgetWarn80 = "80% warning!"
    override val budgetOver100 = "Over budget!"
    override val incomeVsExpense = "Income vs Expense"
    override val categoryBreakdown = "Category Breakdown"
    override val accountSummary = "Account Summary"
    override val topCategoryLabel = "Top Expense Category"
    override val monthComparisonLabel = "vs Last Month"
    override val accountsTitle = "Accounts"
    override val addAccountBtn = "New Account"
    override val openingBalanceLabel = "Opening Balance (৳)"
    override val currentBalanceLabel = "Current Balance"
    override val accountTypeLabel = "Account Type"
    override val categoriesTitle = "Categories"
    override val addCategoryBtn = "New Category"
    override val familyTitle = "Family & Members"
    override val familyCodeLabel = "Family Invite Code"
    override val copyCode = "Copy"
    override val regenerateCode = "New Code"
    override val membersTitle = "Members"
    override val joinRequestsTitle = "Join Requests"
    override val approveBtn = "Approve"
    override val rejectBtn = "Reject"
    override val removeBtn = "Remove"
    override val roleAdmin = "Admin"
    override val roleMember = "Member"
    override val savingsGoalsTitle = "Savings & Goals"
    override val addGoalBtn = "New Savings Goal"
    override val contributeBtn = "Contribute"
    override val targetAmountLabel = "Target Amount (৳)"
    override val savedAmountLabel = "Saved (৳)"
    override val debtsTitle = "Debts & Receivables"
    override val addDebtBtn = "Add Debt"
    override val lentLabel = "Lent (Receivable)"
    override val borrowedLabel = "Borrowed (Payable)"
    override val personNameLabel = "Person Name"
    override val repayBtn = "Record Payment"
    override val settledLabel = "Settled"
    override val backupRestoreTitle = "Backup & Restore"
    override val exportJsonBtn = "Export JSON Backup"
    override val exportCsvBtn = "Export CSV"
    override val exportReportTitle = "Export & Share Report"
    override val exportPdfBtn = "Export PDF"
    override val exportJpgBtn = "Export JPG"
    override val sharePdfLabel = "Share PDF"
    override val shareJpgLabel = "Share JPG"
    override val pdfSavedToast = "PDF report saved"
    override val jpgSavedToast = "JPG report saved"
    override val exportingReportLabel = "Generating report..."
    override val reportGeneratedLabel = "Generated"
    override val reportScopeLabel = "Filter"
    override val restoreJsonBtn = "Restore from JSON"
    override val exportPrivacyWarning = "Warning: Backup files contain sensitive financial data. Store them safely."
    override val restorePreviewTitle = "Restore Preview"
    override val trashTitle = "Recently Deleted (Trash)"
    override val emptyTrashHint = "Trash is empty."
    override val languageLabel = "Language"
    override val themeLabel = "Theme"
    override val themeSystem = "System"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val signOutBtn = "Sign Out"
    override val pendingSignOutWarning = "Some changes have not synced to the cloud yet. Signing out now may lose pending offline edits. Sign out anyway?"
    override val activeLabel = "Active"
    override val inactiveLabel = "Inactive"
    override val retryBtn = "Retry"
    override val noFamilyInviteFound = "Invalid or expired family invite code."
    override val groupSplitTitle = "Group Bill Split"
    override val groupSplitSubtitle = "Split group meals among everyone or selected people"
    override val createGroupBtn = "New Group"
    override val editGroupBtn = "Edit Members"
    override val groupNameLabel = "Group Name (e.g., Mess, Lunch Gang, Trip)"
    override val participantsInputLabel = "Participant Names (comma-separated)"
    override val participantsInputHint = "e.g., Saiful, Karim, Rahim, Arif, Hasan"
    override val addSplitBillBtn = "Add Meal / Bill"
    override val billTitleLabel = "Bill Title (e.g., Lunch, Dinner)"
    override val whoPaidLabel = "Who paid?"
    override val whoAteLabel = "Who participated?"
    override val selectAllLabel = "Select All"
    override val clearSelectionLabel = "Select Fewer"
    override val equalSplitLabel = "Equal Split"
    override val customSplitLabel = "Custom Shares"
    override val perPersonShareLabel = "Per person share"
    override val customRemainderLabel = "Unassigned difference"
    override val recordInMyAccountLabel = "Also deduct paid amount from my account"
    override val netBalancesTitle = "Member Net Balances"
    override val whoOwesWhomTitle = "Who Owes Whom"
    override val settleUpBtn = "Settle Up"
    override val allSettledLabel = "All settled! No balances remaining."
    override val receivableShort = "Gets back"
    override val payableShort = "Owes"
    override val settledZeroShort = "Settled"
    override val paidShort = "Paid"
    override val shareShort = "Share"
    override val noSplitGroupsTitle = "No split groups yet"
    override val noSplitGroupsHint = "Create a group with your friends or mess mates to split bills among everyone or only selected diners."
    override val noSplitBillsHint = "No meals or bills added to this group yet."
    override val splitHistoryTitle = "Bills & Settlements"
    override val settlementTag = "Settled"
    override val deleteConfirmTitle = "Delete Transaction?"
    override val deleteConfirmMessage = "This transaction will be moved to Trash. You can restore it anytime from Settings → Trash."
    override val singlePayerLabel = "Single Payer"
    override val multiPayerLabel = "Multiple Payers"
    override val payerRemainderLabel = "Paid sum difference"
    override val shareGroupBtn = "Share Summary"
    override val groupVisibilityHint = "Members who join via your Family Code sync live automatically. Tap Share Summary to send balances via WhatsApp/Messenger."
    override val themeColorPaletteLabel = "Color Theme"
    override val familyCodeHowItWorksTitle = "How Family & Member Code Works"
    override val familyCodeHowItWorksBody = "1) Everyone starts directly in Personal Account mode with no Admin/Member role at sign-in.\n2) Anytime later, you can join another family as a Member via Settings → Family & Members using a Family Code.\n3) Only create a Shared Family if you want to manage a joint household/mess and share an 8-character invite code."
    override val digitalNumberLabel = "Account / Mobile Number (Optional)"
    override val digitalRefNumberLabel = "Digital Number / Txn Ref (Optional)"
    override val digitalNumberHint = "bKash/Nagad/Bank number — masked (••••) on normal screens, revealed in Reports if toggled"
    override val showNumbersInReportLabel = "Show Digital Numbers in Report"
    override val digitalNumbersReportTitle = "Digital Account & Transaction Numbers"
    override val includeNumbersInCsvLabel = "Include digital numbers in CSV export"
    override val noDigitalNumbersHint = "No accounts or transactions with digital numbers in this filter."
    override val userGuideTitle = "App User Manual"
    override val userGuideSubtitle = "Step-by-step guide to use every feature easily"
    override val homeGroupTabLabel = "Group Split"
    override val openFullGroupSplitBtn = "Open Full Group Split"
    override val markAsPaidBtn = "Mark Paid"
    override val paidByDebtorTitle = "Record Debt Payment"
    override val settleConfirmTitle = "Confirm Debt Payment?"
    override val settleConfirmBody = { from: String, to: String, amt: String ->
        "Record $amt paid by $from to $to? Group net balances will update immediately."
    }
    override val deleteSplitConfirmTitle = "Delete Group Entry?"
    override val deleteSplitConfirmMessage = "Deleting this bill or settlement will recalculate everyone's group balances."
    override val roleChoiceMemberTab = "Join as Member"
    override val roleChoiceAdminTab = "New Family (Admin)"
    override val joinRoleGuarantee = "You will join as a regular Member (not Admin). Once the family Admin approves, you will enter automatically."
    override val createRoleWarning = "Creating a new family makes you the Admin of your own workspace. To join an existing family as a Member, use 'Join as Member'."
    override val pendingRequestTitle = "Pending Join Request"
    override val myFamiliesTitle = "My Workspaces (Switch)"
    override val switchBtn = "Switch"
    override val currentWorkspaceBadge = "Active"
    override val joinAnotherFamilyTitle = "Join a Family with Code"
    override val joinAnotherFamilyHint = "Enter an Admin's invite code to join as a Member. Once approved, this device switches into that family automatically."
    override val makeAdminBtn = "Make Admin"
    override val makeMemberBtn = "Make Member"
    override val roleOwner = "Owner (Admin)"
    override val personalWorkspaceTitle = "Personal Account"
    override val personalOnlyBadge = "Personal"
    override val personalModeCardTitle = "Personal Account Mode (No Role)"
    override val personalModeCardDesc = "There is no Admin or Member role at sign-in. Track your personal income & expenses privately forever, or join an existing family as a Member using a code below."
    override val switchToPersonalBtn = "Open Personal Account"
    override val createSharedFamilyOptionalTitle = "Create a Shared Family (Optional)"
    override val createSharedFamilyOptionalHint = "Only create a shared family if you want to invite family/mess members and get an 8-character invite code."
    override val personalOnlyVisibilityHint = "Personal Account — entries stay strictly private to your account."
    override val heroCardStyleLabel = "Home Balance Card Style"
    override val bottomNavStyleLabel = "Bottom Navigator Style"
    override val livePreviewLabel = "Live Preview"
    override val activeStyleBadge = "Active"
    override val tapPreviewToApplyHint = "Tap any preview card below to apply it live"
    override val personalGroupNoCodeWarning = "This group is in your Personal Account, so there is no invite code yet and other app users cannot view these balances."
    override val createGroupInviteCodeBtn = "Create Invite Code for Members"
    override val enableLiveInviteTitle = "Invite Members Live"
    override val enableLiveInviteHint = "Creating a shared workspace gives you an 8-character invite code so other members can join and see these group bills live."
    override val sharedWorkspaceNameLabel = "Shared Group / Mess Name"
    override val moveGroupBillsHint = "This group and all its bills will be copied into the new shared group while your personal finances remain private."
    override val shareInviteCodeBtn = "Share Code"
    override val shareInviteCodeMessage = { groupName: String, code: String ->
        "Join '$groupName' in Expense Manager to view live shared balances!\nInvite Code: $code\n(Go to Settings → Family & Members → Join with Code)"
    }
    override val liveAppMembersLabel = "Connected App Members"
    override val liveCodeHeaderLabel = "Live Invite Code (Share with Members)"
    override val splitGroupPrivateInSharedHint = "This group is set to Personal — other connected members cannot see it yet."
    override val makeGroupSharedBtn = "Share with Members"
    override val groupScopePrivateOption = "Private Only (No Code)"
    override val groupScopeLiveInviteOption = "Invite Members Live (With Code)"
    override val addParticipantQuickHint = "Type a member name and tap +"
    override val categoryNameByKey = { key: String, fallback: String ->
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
    }
    override val accountTypeLabelFn = { type: AccountType ->
        when (type) {
            AccountType.CASH -> "Cash"
            AccountType.BANK -> "Bank"
            AccountType.BKASH -> "bKash"
            AccountType.NAGAD -> "Nagad"
            AccountType.CARD -> "Card"
            AccountType.OTHER -> "Other"
        }
    }
    override val visibilityText = { v: VisibilityScope -> if (v == VisibilityScope.PERSONAL) "Personal" else "Family" }
    override val transactionTypeText = { t: TransactionType ->
        when (t) {
            TransactionType.EXPENSE -> "Expense"
            TransactionType.INCOME -> "Income"
            TransactionType.TRANSFER -> "Transfer"
        }
    }
    override val periodText = { p: DatePeriodFilter ->
        when (p) {
            DatePeriodFilter.TODAY -> "Today"
            DatePeriodFilter.WEEK -> "Week"
            DatePeriodFilter.MONTH -> "Month"
            DatePeriodFilter.YEAR -> "Year"
            DatePeriodFilter.ALL -> "All"
        }
    }
    override val syncText = { s: SyncState ->
        when (s) {
            SyncState.SYNCED -> "Synced"
            SyncState.PENDING -> "Syncing..."
            SyncState.OFFLINE -> "Offline"
            SyncState.ERROR -> "Error"
        }
    }
    override val onboardingSkipBtn = "Skip"
    override val onboardingNextBtn = "Next"
    override val onboardingGoToLoginBtn = "Continue to Login"
    override val onboardingBackToSlidesBtn = "Feature Guide"
    override val onboardingStepLabel = { cur: Int, total: Int -> "$cur / $total" }
    override val onboardingHowItWorksLabel = "How it works"
    override val onboardingSlide1Badge = "1 • Smart Wallets"
    override val onboardingSlide1Title = "Track Income & Expenses Effortlessly"
    override val onboardingSlide1Desc = "Keep Cash, bKash, Nagad, Cards, and Bank accounts synced in one clear dashboard."
    override val onboardingSlide1Step1 = "Tap + to record income, expenses, or transfers in seconds"
    override val onboardingSlide1Step2 = "Works offline anytime and syncs automatically to the cloud"
    override val onboardingSlide2Badge = "2 • Privacy & Family"
    override val onboardingSlide2Title = "Private Personal & Shared Family Mode"
    override val onboardingSlide2Desc = "Start in your private Personal Account on login with no forced roles."
    override val onboardingSlide2Step1 = "Personal entries remain strictly private to your account forever"
    override val onboardingSlide2Step2 = "Join or create a shared family anytime using an 8-character code"
    override val onboardingSlide3Badge = "3 • Group Bill Split"
    override val onboardingSlide3Title = "Mess & Group Bills Settled Automatically"
    override val onboardingSlide3Desc = "Split meals, mess bills, or trip expenses equally or with custom shares."
    override val onboardingSlide3Step1 = "Add bills with single or multiple payers and see who owes whom"
    override val onboardingSlide3Step2 = "Share a live invite code or send instant WhatsApp summaries"
    override val onboardingSlide4Badge = "4 • Budgets & Reports"
    override val onboardingSlide4Title = "Smart Budgets & PDF/JPG Reports"
    override val onboardingSlide4Desc = "Control monthly spending limits, savings goals, and debts at a glance."
    override val onboardingSlide4Step1 = "Get clear 50%, 80%, and 100% category budget alerts automatically"
    override val onboardingSlide4Step2 = "Export and share clean PDF, JPG, or CSV reports with one tap"
    override val loginWelcomeTitle = "Sign In to Get Started"
    override val loginWelcomeSubtitle = "Sign in with Google to unlock cloud sync, group bill splitting, and PDF/JPG report exports."
    override val loginTrustOffline = "Offline Ready"
    override val loginTrustSecurity = "Private & Secure"
    override val loginTrustReports = "PDF/JPG Export"
    override val orDividerLabel = "OR"
    override val exploreAsGuestBtn = "Explore in Guest Mode"
    override val guestModeHint = "Tour the full interface with sample data. Sign in to save real transactions and sync."
    override val guestBannerText = "Guest Preview • Sign in to unlock all features & save data"
    override val guestLoginNowBtn = "Sign In"
    override val guestLoginDialogTitle = "Sign In Required"
    override val guestLoginDialogBody = "You are exploring in Guest Mode with sample data. Sign in with your Google account to add transactions, manage budgets, join groups, or export reports."
    override val guestContinueBrowsingBtn = "Keep Exploring"
    override val guestExitToLoginBtn = "Go to Login"
    override val trashSelectedCountLabel = { count: Int -> "$count selected" }
    override val trashSelectAllLabel = "Select All"
    override val trashDeselectAllLabel = "Clear"
    override val trashMultiSelectHint = "Tap the circle or long-press to select multiple transactions"
    override val trashRestoreSelectedBtn = "Restore"
    override val trashDeleteSelectedBtn = "Delete Forever"
    override val trashRestoreConfirmTitle = { count: Int ->
        if (count == 1) "Restore Transaction?" else "Restore $count Transactions?"
    }
    override val trashRestoreConfirmBody = { count: Int ->
        "$count selected transaction(s) will be restored to your active transactions list."
    }
    override val trashDeleteConfirmTitle = { count: Int ->
        if (count == 1) "Delete Permanently?" else "Delete $count Transactions Forever?"
    }
    override val trashDeleteConfirmBody = { count: Int ->
        "$count selected transaction(s) will be permanently erased and cannot be recovered!"
    }
    override val trashRestoredSuccess = { count: Int -> "Restored $count transaction(s)" }
    override val trashDeletedSuccess = { count: Int -> "Permanently deleted $count transaction(s)" }
}
