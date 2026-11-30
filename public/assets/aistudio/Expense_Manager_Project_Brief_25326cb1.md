# Expense Manager — Project Brief & Development Guide

> **এই ডকুমেন্টটি Claude-কে দিয়ে প্রজেক্ট শুরু করানোর জন্য তৈরি।**
> Claude-কে একবারে পুরো অ্যাপ বানাতে বলা যাবে না। এই নির্দেশনা পড়ে প্রথমে পরিকল্পনা ও Phase 0 সম্পন্ন করবে, তারপর প্রতিটি ধাপ পরীক্ষা করে পরের ধাপে যাবে।

---

## 1. প্রজেক্ট পরিচিতি

**প্রজেক্ট/অ্যাপের নাম:** Expense Manager
**প্রজেক্টের মূল ফোল্ডার:** `Expense_Manager/`
**Project Brief ফাইলের নাম:** `Expense_Manager_Project_Brief.md`
**নামকরণের নিয়ম:** প্রজেক্ট-সম্পর্কিত মূল ফোল্ডার, ডকুমেন্ট ও ZIP ফাইলের নাম `Expense_` দিয়ে শুরু হবে। Flutter-এর বাধ্যতামূলক ফাইল/প্যাকেজ নামের নিয়ম আলাদা হলে সেই নিয়ম মানতে হবে।

অ্যাপটি হবে **Cloud-first এবং Offline-capable**। মূল তথ্য ক্লাউডে থাকবে, যাতে অ্যাপ আনইনস্টল বা ফোন পরিবর্তন করলেও একই অ্যাকাউন্টে লগইন করে তথ্য ফিরে পাওয়া যায়। অফলাইনে করা পরিবর্তন ইন্টারনেট ফিরে এলে সিঙ্ক হবে—তবে সিঙ্ক সম্পন্ন হয়েছে কি না, তা ব্যবহারকারীকে স্পষ্টভাবে দেখাতে হবে।

## 2. মূল প্রযুক্তি (প্রস্তাবিত)

| প্রযুক্তি | ব্যবহার |
|---|---|
| Flutter | Android অ্যাপ |
| Dart | অ্যাপের প্রোগ্রামিং ভাষা |
| Firebase Authentication | Google/Gmail দিয়ে সাইন-ইন |
| Cloud Firestore | পরিবারের তথ্য ও আর্থিক লেনদেন |
| GitHub Private Repository | সোর্স কোড ও ডকুমেন্টেশন |
| Claude Free | ধাপে ধাপে কোড তৈরি ও সংশোধন |

### গুরুত্বপূর্ণ প্রযুক্তিগত নিয়ম

- Firebase Storage আপাতত ব্যবহার করা হবে না।
- কোনো রসিদ, ছবি বা ফাইল আপলোড/ব্যাকআপ ফিচার প্রথম সংস্করণে থাকবে না।
- অপ্রয়োজনীয় Paid API বা Paid Service ব্যবহার করা যাবে না।
- প্রথম লক্ষ্য Firebase Spark (Free) Plan-এ কাজ করা।
- Firebase-এর ফ্রি কোটা, Auth-এর শর্ত এবং বর্তমান মূল্য/বিলিং নীতি কাজ শুরুর আগে অফিসিয়াল ডকুমেন্টেশন থেকে যাচাই করতে হবে। ফ্রি কোটা স্থায়ী বা সীমাহীন নয়।
- Spark Plan-এর সীমা অতিক্রম করলে কিছু Firebase সেবা থেমে যেতে পারে। খরচ স্বয়ংক্রিয়ভাবে হবে—এমন ধরে নেওয়া যাবে না; আবার ভবিষ্যতে কোনো খরচই হবে না—এমন নিশ্চয়তাও দেওয়া যাবে না।
- Firestore-এর built-in backup/export বা scheduled backup-কে ফ্রি ধরে নেওয়া যাবে না। প্রয়োজন হলে আলাদা billing লাগতে পারে। প্রথম সংস্করণে অ্যাপের ভেতরে JSON/CSV Export ও Restore পরিকল্পনা করতে হবে।
- Firebase Admin SDK-এর service-account private key কখনো Android অ্যাপ বা GitHub repository-তে রাখা যাবে না।

অফিসিয়াল রেফারেন্স:
- Flutter: https://flutter.dev/
- Firebase Pricing: https://firebase.google.com/pricing
- Firebase Authentication: https://firebase.google.com/docs/auth
- Cloud Firestore: https://firebase.google.com/docs/firestore
- Firestore Offline: https://firebase.google.com/docs/firestore/manage-data/enable-offline
- Firebase Security Rules: https://firebase.google.com/docs/firestore/security/get-started
- GitHub: https://github.com/

## 3. ব্যবহারকারী ও Family Group

একাধিক ব্যবহারকারী নিজ নিজ Google Account দিয়ে সাইন-ইন করবেন। একজন ব্যবহারকারী একটি Family Group তৈরি করতে পারবেন অথবা অনুমতি পেয়ে বিদ্যমান Family Group-এ যোগ দিতে পারবেন।

### প্রস্তাবিত Role

**Admin**
- Family তৈরি ও সেটিংস পরিচালনা।
- সদস্য আমন্ত্রণ, অনুমোদন ও অপসারণ।
- পরিবারের শেয়ার করা হিসাব দেখা।
- পরিবারের ক্যাটাগরি ও বাজেট পরিচালনা।
- পরিবারের রিপোর্ট দেখা।
- Family Backup/Export পরিচালনা।

**Member**
- অনুমোদিত Family-তে যোগদান।
- নিজের লেনদেন যোগ, দেখা ও সম্পাদনা।
- অনুমোদিত শেয়ার করা লেনদেন দেখা।
- নিজের প্রোফাইল ও পছন্দ পরিবর্তন।

### প্রস্তাবিত Privacy Model

চূড়ান্ত সিদ্ধান্ত না পাওয়া পর্যন্ত নিরাপদ ডিফল্ট হিসেবে:
- **Personal transaction:** শুধু তৈরি করা ব্যবহারকারী এবং Admin (যদি Family policy-তে অনুমোদিত হয়) দেখতে পারবেন।
- **Shared/Family transaction:** Family-র অনুমোদিত সদস্যরা দেখতে পারবেন।
- প্রতিটি transaction-এ `visibility` বা সমমানের field থাকবে।
- শুধু UI দিয়ে তথ্য লুকানো যথেষ্ট নয়; Firestore Security Rules-এ একই অনুমতি কার্যকর করতে হবে।

### Family-তে যোগদানের পদ্ধতি

পরিকল্পিতভাবে দুটি পদ্ধতি রাখা যেতে পারে:
1. Admin-এর পাঠানো invitation link/code।
2. Family Code দিয়ে যোগদানের অনুরোধ, যা Admin অনুমোদন করবেন।

Family Code অনুমান করে কেউ যেন অনুমতি ছাড়া যোগ দিতে না পারে। Code-এর মেয়াদ, ব্যবহারসীমা, অনুমোদন এবং abuse protection বিবেচনা করতে হবে। Firebase Authentication-এ সাইন-ইন করা ছাড়া Family data পড়া বা লেখা যাবে না।

## 4. অ্যাপের প্রধান মডিউল ও ফিচার

### 4.1 Authentication & Profile
- Google/Gmail Sign-in।
- Sign-out।
- User profile: নাম, ইমেইল, ছবি/প্রোফাইল তথ্য (Google profile থেকে পাওয়া গেলে)।
- Account deletion ও Family membership-এর প্রভাব পরিষ্কারভাবে দেখানো।
- লগইন না করা অবস্থায় ব্যক্তিগত/পারিবারিক ডেটা অ্যাক্সেস বন্ধ।

### 4.2 Family Management
- Family তৈরি।
- Family name ও basic settings।
- সদস্য তালিকা ও Role।
- Invitation/Family Code।
- Join request approval।
- সদস্য অপসারণ ও Admin transfer-এর নিরাপদ নিয়ম।
- একাধিক Family-তে যোগদানের প্রয়োজন হলে ডেটা মডেল যেন ভবিষ্যতে তা সমর্থন করতে পারে।

### 4.3 Dashboard
- আজকের আয় ও ব্যয়।
- চলতি সপ্তাহ/মাসের আয় ও ব্যয়।
- বর্তমান মোট ব্যালেন্স (অ্যাকাউন্টগুলোর হিসাব অনুযায়ী)।
- সঞ্চয়ের সারাংশ।
- বাজেট ব্যবহারের অগ্রগতি।
- সাম্প্রতিক লেনদেন।
- Category-wise chart।
- Today, This Week, This Month, This Year ও Custom Date Filter।
- Personal / Family / All permitted data filter।

### 4.4 Expense Management
প্রতিটি খরচে:
- Amount
- Category
- Date ও Time
- Account
- Payment method (প্রয়োজন অনুযায়ী)
- Note
- Personal বা Shared visibility
- Created by / Updated by
- Created at / Updated at

প্রাথমিক Category উদাহরণ:
- খাবার ও নাস্তা
- বাজার
- যাতায়াত
- বাসা ভাড়া
- বিদ্যুৎ/গ্যাস/পানি
- মোবাইল ও ইন্টারনেট
- চিকিৎসা
- শিক্ষা
- পোশাক
- ব্যক্তিগত খরচ
- বিনোদন
- উপহার
- অন্যান্য

ব্যবহারকারী নিজস্ব Category যোগ, সম্পাদনা ও নিষ্ক্রিয় করতে পারবেন। ব্যবহৃত Category সরাসরি delete করলে পুরোনো transaction নষ্ট হবে না।

### 4.5 Income Management
- বেতন
- ব্যবসা/ফ্রিল্যান্সিং
- অতিরিক্ত আয়
- উপহার
- অন্যান্য
- Amount, source, date, account, note এবং visibility।

### 4.6 Account Management
উদাহরণ: Cash, Bank, bKash, Nagad।
- Account তৈরি/সম্পাদনা/নিষ্ক্রিয়।
- Opening balance।
- Current balance।
- Account-wise transaction history।
- এক account থেকে অন্য account-এ transfer।
- Transfer-কে income বা expense হিসেবে গণনা করা যাবে না।
- Transfer-এর দুই পাশ একই logical transfer ID দিয়ে যুক্ত থাকবে।
- Balance সরাসরি হাতে বদলানোর বদলে opening balance/adjustment transaction-এর মাধ্যমে হিসাব রাখা উত্তম।

### 4.7 Budget Management
- মাসিক ও category-wise budget।
- Budget amount, spent amount, remaining amount।
- ৫০%, ৮০%, ১০০% অতিক্রমে configurable warning।
- Personal ও Family budget আলাদা করা।
- Budget calculation-এ কোন transaction অন্তর্ভুক্ত হবে তা নথিভুক্ত করতে হবে।

### 4.8 Reports & Analytics
- Daily, Weekly, Monthly, Yearly report।
- Income vs Expense।
- Category-wise expense।
- Account-wise summary।
- Personal vs Family summary।
- মাসভিত্তিক তুলনা।
- সর্বোচ্চ খরচের Category।
- PDF/Excel/CSV export ভবিষ্যৎ ধাপে; প্রথমে CSV/JSON অগ্রাধিকার।

### 4.9 Savings & Goals
- Savings goal তৈরি।
- লক্ষ্য পরিমাণ, জমা, অবশিষ্ট, target date।
- Savings contribution history।
- সঞ্চয়কে সাধারণ expense হিসেবে ভুল গণনা করা যাবে না; account transfer/goal contribution-এর হিসাব স্পষ্টভাবে ডিজাইন করতে হবে।

### 4.10 Debt & Receivables
- কার কাছে টাকা ধার দেওয়া হয়েছে।
- কার কাছ থেকে টাকা ধার নেওয়া হয়েছে।
- ব্যক্তি, পরিমাণ, তারিখ, due date, note।
- আংশিক পরিশোধ ও repayment history।
- ঋণ গ্রহণ/পরিশোধকে সাধারণ আয়-ব্যয়ের সঙ্গে দ্বিগুণ গণনা করা যাবে না।

### 4.11 Advanced Features (Core স্থিতিশীল হওয়ার পর)
- Recurring transaction।
- Calendar view।
- Search ও advanced filters।
- Daily spending limit।
- No-spending days।
- Month-to-month comparison।
- Spending insights।
- Voice expense entry (বাংলা ভাষা সমর্থন যাচাই করে)।
- Receipt OCR আপাতত নয়; ছবি/রসিদ সংরক্ষণও নয়।
- Notification/reminders।
- Financial health score কেবল স্বচ্ছ ও ব্যাখ্যাযোগ্য নিয়মের ভিত্তিতে; বিভ্রান্তিকর স্কোর নয়।

## 5. Navigation ও UI/UX

প্রস্তাবিত Bottom Navigation:
1. Home
2. Transactions
3. Budget
4. Reports
5. Settings

একটি prominent `+` action থাকবে:
- Add Expense
- Add Income
- Transfer

UI নীতি:
- পরিষ্কার, আধুনিক, মিনিমাল ও প্রফেশনাল ডিজাইন।
- প্রথমে বাংলা UI।
- BDT (৳) এবং বাংলাদেশি সংখ্যা/তারিখ দেখানোর পছন্দ (যেখানে উপযুক্ত)।
- Light/Dark Mode।
- বড় ও সহজে চাপা যায় এমন controls।
- Loading, empty, offline, sync-pending, sync-failed এবং error state স্পষ্টভাবে দেখাতে হবে।
- শুধু রঙ দিয়ে আয়/ব্যয়ের পার্থক্য বোঝানো যাবে না; text/icon-ও ব্যবহার করতে হবে।
- Accessibility ও ছোট স্ক্রিনে layout পরীক্ষা করতে হবে।

## 6. ভাষা ও Localization

- প্রথম সংস্করণে বাংলা।
- সব UI text এক জায়গায় localization resource হিসেবে রাখতে হবে; widget-এর ভেতরে বাংলা string ছড়িয়ে দেওয়া যাবে না।
- পরবর্তীতে English যোগ করার জন্য Flutter localization structure শুরু থেকেই প্রস্তুত রাখতে হবে।
- Date, number ও currency formatting locale-aware হতে হবে।
- Database-এ category name-এর বদলে stable category ID রাখা উত্তম; display name localization থেকে আসবে।

## 7. Database Design — প্রাথমিক প্রস্তাব

Firestore-এর collection design চূড়ান্ত করার আগে query pattern ও Security Rules একসঙ্গে ডিজাইন করতে হবে। নিচেরটি ধারণাগত কাঠামো; Claude যেন যাচাই ছাড়া অন্ধভাবে implement না করে।

```text
users/{uid}
families/{familyId}
families/{familyId}/members/{uid}
families/{familyId}/invitations/{inviteId}
families/{familyId}/accounts/{accountId}
families/{familyId}/categories/{categoryId}
families/{familyId}/transactions/{transactionId}
families/{familyId}/budgets/{budgetId}
families/{familyId}/savingsGoals/{goalId}
families/{familyId}/debts/{debtId}
families/{familyId}/settings/{settingId}
```

প্রয়োজন অনুযায়ী ব্যক্তিগত ডেটা `users/{uid}`-এর অধীনে বা user-scoped collection-এ রাখা যেতে পারে। Shared ও personal transaction-এর access pattern এবং Rules জটিল হলে implementation-এর আগে ছোট architecture note তৈরি করতে হবে।

### Transaction-এ প্রস্তাবিত field

```json
{
  "id": "unique-id",
  "familyId": "family-id",
  "type": "expense",
  "amountMinor": 12500,
  "currency": "BDT",
  "categoryId": "food",
  "accountId": "cash",
  "occurredAt": "timestamp",
  "note": "lunch",
  "visibility": "personal",
  "createdBy": "firebase-uid",
  "updatedBy": "firebase-uid",
  "createdAt": "server-timestamp",
  "updatedAt": "server-timestamp",
  "schemaVersion": 1,
  "isDeleted": false
}
```

**টাকার হিসাব:** Floating-point দিয়ে টাকা সংরক্ষণ করা যাবে না। BDT-এর ক্ষেত্রে পয়সা হিসেবে integer (`amountMinor`) রাখা যেতে পারে; UI-তে টাকা-পয়সা হিসেবে দেখাতে হবে। সব transaction-এ currency field রাখলে ভবিষ্যতে একাধিক currency সমর্থন সহজ হবে।

### ডেটা মডেলের নিয়ম
- প্রতিটি document-এ প্রয়োজনীয় owner/family reference থাকবে।
- প্রতিটি transaction-এর unique ID হবে।
- `createdBy`, `updatedBy`, `createdAt`, `updatedAt` সংরক্ষণ করতে হবে।
- Soft delete বা reversible delete বিবেচনা করতে হবে।
- পুরোনো transaction-এর category/account মুছে গেলে historical report ভেঙে যাওয়া যাবে না।
- Schema versioning রাখতে হবে।
- Query-এর জন্য প্রয়োজনীয় composite index নথিভুক্ত করতে হবে।
- Firestore document size ও read/write cost মাথায় রেখে data duplication সীমিত ও পরিকল্পিত হতে হবে।

## 8. Data Safety, Sync ও Backup — সর্বোচ্চ অগ্রাধিকার

এটি প্রজেক্টের সবচেয়ে গুরুত্বপূর্ণ অংশ।

### 8.1 Cloud as Source of Truth
- সফলভাবে Firestore-এ লেখা হলে তথ্য ক্লাউডে সংরক্ষিত হবে।
- অ্যাপ uninstall বা ফোন হারালেও Cloud data থাকবে।
- একই Firebase project ও একই Google account দিয়ে লগইন করলে অনুমোদিত ডেটা আবার পাওয়া যাবে।
- Local cache-কে একমাত্র কপি হিসেবে ধরা যাবে না।

### 8.2 Offline Support
- Firestore offline persistence-এর আচরণ পরীক্ষা করতে হবে।
- Offline-এ তৈরি/সম্পাদিত transaction-এর sync status দেখাতে হবে।
- `Pending`, `Synced`, `Failed` state ব্যবহার করতে হবে।
- Pending write থাকা অবস্থায় user-কে data sync হয়েছে বলে ভুল বার্তা দেওয়া যাবে না।
- একই transaction বারবার submit হলে duplicate ঠেকাতে stable ID/idempotency strategy ব্যবহার করতে হবে।
- একাধিক device-এ একই record edit হলে conflict policy নির্ধারণ করতে হবে; নীরবে গুরুত্বপূর্ণ data overwrite করা যাবে না।
- Sign-out-এর আগে pending write আছে কি না সতর্ক করতে হবে।

### 8.3 Backup & Restore
প্রথম সংস্করণে:
- Admin বা অনুমোদিত user JSON export করতে পারবেন।
- CSV export করা যাবে।
- Restore-এর আগে confirmation ও preview দেখাতে হবে।
- Restore-এ duplicate তৈরি না করে ID মিলিয়ে merge/replace policy দিতে হবে।
- Restore action-এর আগে বর্তমান ডেটার backup নিতে উৎসাহিত করতে হবে।
- Backup file-এ ব্যক্তিগত আর্থিক তথ্য থাকবে—export করার আগে সতর্কবার্তা দিতে হবে।
- Backup file শেয়ার/সংরক্ষণের দায়িত্ব ব্যবহারকারীর; অ্যাপ নিজে Google Drive-এ ফাইল রাখবে না।

পরবর্তী সময়ে:
- Firebase/Google Cloud-এর managed backup বিবেচনা করা যেতে পারে; pricing ও billing requirement যাচাই ছাড়া চালু করা যাবে না।
- আলাদা automated backup service যুক্ত করলে তার খরচ, retention ও restore test নথিভুক্ত করতে হবে।

### 8.4 Delete Protection
- ভুলে delete হলে restore করার সুযোগ।
- Soft delete এবং প্রয়োজনমতো Trash/Recently Deleted।
- Permanent delete কেবল স্পষ্ট confirmation ও যথাযথ permission-এ।
- Member বাদ দিলে তার তৈরি transaction স্বয়ংক্রিয়ভাবে মুছে যাবে না।
- Family delete করার আগে export/backup ও multi-step confirmation।

**কোনো সিস্টেমই শতভাগ data-loss-proof নয়।** তাই backup restore নিয়মিত পরীক্ষা করতে হবে।

## 9. Security Requirements

- Firebase Authentication ছাড়া কোনো private data read/write নয়।
- Firestore Security Rules-এ প্রতিটি read/write-এর জন্য `request.auth.uid` যাচাই।
- Family membership ও role server-side Rules-এ যাচাই।
- Client থেকে নিজেকে Admin বানানো যাবে না।
- Client থেকে অন্য user-এর `createdBy`/owner পরিবর্তন করা যাবে না।
- Amount, familyId, visibility, role ইত্যাদির validation Rules-এ যতটা সম্ভব করতে হবে।
- Admin action-এর audit trail রাখা।
- Firebase test mode বা public read/write Rules production-এ ব্যবহার করা যাবে না।
- Security Rules Emulator দিয়ে test করতে হবে।
- GitHub-এ `.env`, private key, service-account JSON, signing key, password বা secret commit করা যাবে না।
- `.gitignore` ও GitHub secret scanning ব্যবহার করতে হবে।
- Android app-এ থাকা Firebase client configuration নিজে server secret নয়; কিন্তু সেটি Security Rules-এর বিকল্পও নয়।
- Admin-only backup/export ও member-level access আলাদা করে যাচাই করতে হবে।

## 10. মোবাইল-ভিত্তিক কাজের পদ্ধতি ও Project Folder

### 10.1 ব্যবহারকারীর কাজের পরিবেশ

- ব্যবহারকারী পুরো প্রজেক্টের কাজ Android মোবাইল দিয়ে করবেন।
- কোড Claude তৈরি করবে; ব্যবহারকারী প্রতিটি ফাইল ডাউনলোড করে নির্দিষ্ট project folder-এ রাখবেন।
- কোডের কাজ শেষ হওয়ার পর Private GitHub Repository-তে সম্পূর্ণ project upload করা হবে।
- GitHub শুরুতেই বাধ্যতামূলক নয়। তবে GitHub-এ upload করার আগ পর্যন্ত ফোনে অন্তত দুই জায়গায় project-এর backup রাখতে হবে (যেমন Internal Storage এবং আলাদা নিরাপদ storage/USB/Cloud Drive)। একই ফোনের একই folder-এ duplicate copy-কে নিরাপদ backup ধরা যাবে না।
- কোনো ধাপেই source code বা Project Brief হারিয়ে গেলে পরের ধাপে এগোনো যাবে না।

### 10.2 Canonical folder ও file naming

ফোনের Internal Storage-এ মূল project folder হবে:

```text
Expense_Manager/
├── Project_Documentation/
│   └── Expense_Manager_Project_Brief.md
├── lib/
├── assets/
├── android/
├── test/
├── docs/
├── pubspec.yaml
├── analysis_options.yaml
└── README.md
```

এটি Flutter project-এর চূড়ান্ত কাঠামো নয়; Flutter tool যে প্রয়োজনীয় standard files তৈরি করবে সেগুলোও রাখতে হবে। Claude কোনো standard Flutter file বাদ দিতে বা নিজে থেকে অপ্রয়োজনীয়ভাবে তৈরি করতে বলবে না।

### 10.3 প্রতিটি code delivery-র বাধ্যতামূলক নিয়ম

প্রতিটি coding task-এ Claude-কে code দেওয়ার আগে/সঙ্গে একটি file placement table দিতে হবে:

| File name | Exact path inside `Expense_Manager/` | Action |
|---|---|---|
| `home_screen.dart` | `lib/features/dashboard/presentation/home_screen.dart` | নতুন ফাইল তৈরি |
| `main.dart` | `lib/main.dart` | বিদ্যমান ফাইলের backup নিয়ে replace |

প্রতিটি ফাইলের জন্য অবশ্যই জানাতে হবে:
1. সম্পূর্ণ file name ও extension।
2. Project root থেকে সঠিক relative path।
3. কোন folder না থাকলে সেটি আগে তৈরি করতে হবে।
4. নতুন ফাইল, replace, নাকি অপরিবর্তিত রাখতে হবে।
5. সম্পূর্ণ code; শুধু snippet নয়, যদি না ব্যবহারকারী patch চান।
6. replace করার আগে পুরোনো ফাইলের backup প্রয়োজন কি না।
7. একই কাজের জন্য অন্য কোন ফাইলও তৈরি/পরিবর্তন করতে হবে।

Claude যেন কখনো শুধু “lib folder-এ রাখুন” বা “project folder-এ রাখুন” বলে না। সুনির্দিষ্ট path দিতে হবে।

### 10.4 Android ফোনে ফাইল সংরক্ষণের ধাপ

প্রতিটি coding task শেষে Claude সহজ বাংলায় জানাবে:
1. কোন ফাইলটি download করতে হবে।
2. ফোনের Downloads folder থেকে কোন নির্দিষ্ট project path-এ move/copy করতে হবে।
3. folder না থাকলে কীভাবে তৈরি করতে হবে।
4. পুরোনো ফাইল replace করলে আগে কীভাবে backup রাখতে হবে।
5. কাজ শেষে কোন ফাইলগুলো তৈরি/পরিবর্তন/মুছে ফেলা হয়েছে।

Downloads folder কেবল অস্থায়ী জায়গা; final source file অবশ্যই নির্দিষ্ট project path-এ রাখতে হবে।

### 10.5 মোবাইলে Build ও Test করার বাস্তবতা

- শুধু file manager দিয়ে Flutter app compile বা APK build করা যায় না।
- Phase 0-তে Claude-কে মোবাইল থেকে বাস্তবে Flutter project তৈরি, dependency install, code analyze, test এবং APK build করার সবচেয়ে নির্ভরযোগ্য পদ্ধতি যাচাই করে প্রস্তাব দিতে হবে।
- Android-only local workflow সম্ভব না হলে browser-based cloud development/build workflow প্রস্তাব করতে হবে; free tier/usage limit ও প্রয়োজনীয় account স্পষ্ট করতে হবে।
- ব্যবহারকারীর কাছে PC আছে—এমন ধরে নেওয়া যাবে না।
- build/test সত্যিই চালানো না হলে Claude `NOT RUN` বা `NEEDS VERIFICATION` লিখবে; pass বলে দাবি করবে না।

## 11. GitHub Repository ও Code Organization

GitHub upload ব্যবহারকারীর পরিকল্পনা অনুযায়ী **মূল coding কাজ শেষ হওয়ার পর** করা হবে। তখন repository অবশ্যই **Private** হবে।

প্রস্তাবিত repository name: `Expense_Manager`

প্রস্তাবিত project structure:

```text
Expense_Manager/
├── android/
├── assets/
│   ├── fonts/
│   ├── icons/
│   └── images/
├── lib/
│   ├── app/
│   ├── core/
│   ├── data/
│   ├── models/
│   ├── services/
│   ├── repositories/
│   ├── providers/
│   ├── features/
│   │   ├── auth/
│   │   ├── family/
│   │   ├── dashboard/
│   │   ├── transactions/
│   │   ├── accounts/
│   │   ├── budgets/
│   │   ├── reports/
│   │   ├── savings/
│   │   └── debts/
│   └── main.dart
├── test/
├── docs/
├── .gitignore
├── README.md
└── pubspec.yaml
```

এটি প্রস্তাবিত structure; Flutter tool-এর তৈরি standard files অক্ষত রাখতে হবে। Claude অকারণে অতিরিক্ত জটিল architecture তৈরি করবে না।

### GitHub-এ upload-এর আগে নিরাপত্তা

- `google-services.json`-এর মতো configuration file এবং অন্যান্য Firebase config-এর ক্ষেত্রে বর্তমান Firebase নির্দেশনা ও file-এর contents যাচাই করে সিদ্ধান্ত নিতে হবে। কোনো private key, service-account JSON, signing key, password, token বা secret কখনো commit করা যাবে না।
- `.gitignore` সঠিকভাবে তৈরি ও পরীক্ষা করতে হবে।
- GitHub-এ upload-এর আগে পুরো project review করতে হবে; secret scan করতে হবে।
- Repository Private করতে হবে এবং পরিবারের বাইরের কাউকে access দেওয়া যাবে না।
- GitHub-এ প্রথম upload-এর পর থেকে নিয়মিত commit/push করে backup ও version history বজায় রাখতে হবে।

## 11. Development Roadmap

প্রতিটি Phase শেষ না হওয়া পর্যন্ত পরের Phase শুরু করা যাবে না।

| Phase | কাজ | সম্পন্ন হওয়ার শর্ত |
|---|---|---|
| 0 | Requirement review, architecture, project plan | সিদ্ধান্ত, assumptions ও file plan নথিভুক্ত |
| 1 | Flutter setup, mobile workflow validation, folder structure | project structure তৈরি; build workflow যাচাই |
| 2 | Firebase project/configuration | app Firebase-এর সঙ্গে যুক্ত |
| 3 | Google Sign-in, profile, sign-out | Auth flow test pass |
| 4 | Family create/join, roles, invitations | membership ও permission test pass |
| 5 | Firestore schema, Security Rules, emulator tests | unauthorized access blocked |
| 6 | Dashboard shell ও বাংলা UI | responsive screen test pass |
| 7 | Expense & Income | CRUD, validation, attribution test pass |
| 8 | Accounts & Transfers | balance reconciliation test pass |
| 9 | Categories & Search/Filters | historical transaction safe |
| 10 | Budgets | budget calculation test pass |
| 11 | Reports & Analytics | report totals match source transactions |
| 12 | Savings & Debts | double-counting test pass |
| 13 | Offline, sync status, conflict handling | airplane-mode and multi-device tests pass |
| 14 | JSON/CSV export & restore | backup/restore test pass |
| 15 | Notifications, recurring, calendar, insights | optional features tested |
| 16 | Security, performance, usability testing | release checklist pass |
| 17 | APK build & family distribution | install/update/restore test pass |
| 18 | English localization | language switch and formatting test pass |

## 12. Testing Checklist

প্রতিটি গুরুত্বপূর্ণ Phase-এ অন্তত নিচের পরীক্ষা করতে হবে:

### Authentication
- সঠিক Gmail দিয়ে login।
- Sign-out।
- অন্য Google account দিয়ে login।
- Auth ছাড়া Firestore access blocked।
- একই user অন্য ফোনে login করলে data পাওয়া।

### Family & Permission
- Admin ও Member permission।
- ভুল Family Code।
- অনুমতি ছাড়া Family data read/write।
- Family থেকে member remove করলে access বন্ধ।
- এক পরিবারের user অন্য পরিবারের data দেখতে না পারা।

### Financial Calculation
- Income, expense ও balance সঠিক।
- Transfer income/expense-এ double count না হওয়া।
- Decimal/পয়সার হিসাব।
- Date/time ও month boundary।
- Partial debt repayment।
- Budget ও report totals মিল।

### Data Safety
- App বন্ধ/খুলে data থাকে।
- App uninstall/reinstall-এর পর cloud data ফেরত আসে।
- নতুন device-এ login।
- Offline transaction পরে sync।
- একই action বারবার করলে duplicate না হওয়া।
- Sync failure হলে স্পষ্ট status।
- JSON export/restore।
- Backup file থেকে test environment-এ restore পরীক্ষা।

### Security
- Firestore Rules Emulator tests।
- Member নিজেকে Admin করতে না পারে।
- অন্য Family ID দিয়ে data access না হয়।
- User অন্যের transaction edit/delete করতে না পারে।
- Production Rules কখনো test mode-এ না থাকে।

## 13. Claude-এর সঙ্গে কাজ করার নিয়ম

Claude Free-এর context/usage limit বিবেচনায় কাজ ছোট ছোট অংশে ভাগ করতে হবে।

Claude-কে এই নিয়মগুলো মানতে হবে:

1. প্রথমে পুরো ডকুমেন্ট পড়বে এবং requirement বুঝেছে কি না সংক্ষেপে জানাবে।
2. একবারে পুরো অ্যাপ তৈরি করবে না।
3. একবারে একটি Phase বা ছোট task করবে।
4. কোড লেখার আগে কোন ফাইল তৈরি/পরিবর্তন হবে তার তালিকা দেবে।
5. বিদ্যমান ফাইল না দেখে overwrite করবে না।
6. প্রয়োজন ছাড়া architecture বা package পরিবর্তন করবে না।
7. কোনো ফাইল পরিবর্তন করলে সম্পূর্ণ updated file দেবে, অথবা স্পষ্ট diff দেবে।
8. প্রতিটি package-এর বর্তমান compatible version যাচাই করবে; অযথা version অনুমান করবে না।
9. Firebase Security Rules ও data model-কে UI-এর পরে ফেলে রাখবে না।
10. প্রতিটি কাজের শেষে run/test করার command ও manual test steps দেবে।
11. Test না করে কোনো Phase-কে complete বলবে না।
12. কোনো requirement অস্পষ্ট হলে অনুমান করে চূড়ান্ত implementation না করে প্রশ্ন করবে; অস্থায়ী assumption হলে তা লিখে রাখবে।
13. নতুন Chat শুরু হলে `docs/PROGRESS.md`, এই brief এবং সংশ্লিষ্ট docs পড়ে কাজ চালাবে।
14. Secret, password, private key বা real family financial data চাইবে না।
15. Build error বা test failure থাকলে সেটি লুকাবে না; নির্দিষ্ট error ও সম্ভাব্য কারণ জানাবে।

### প্রতিটি Phase শেষে Claude-এর রিপোর্ট ফরম্যাট

```text
PHASE:
STATUS: Complete / Incomplete / Blocked

CREATED FILES:
- ...

UPDATED FILES:
- ...

IMPLEMENTED:
- ...

TESTS RUN:
- ...

TEST RESULTS:
- ...

KNOWN ISSUES:
- ...

SECURITY NOTES:
- ...

NEXT STEP:
- ...

GITHUB COMMIT SUGGESTION:
- ...
```

`docs/PROGRESS.md`-এ এই রিপোর্টের সারাংশ আপডেট করতে হবে।

## 14. এখনো চূড়ান্ত সিদ্ধান্ত প্রয়োজন

নিচের বিষয়গুলো ব্যবহারকারীর কাছ থেকে নিশ্চিত না হওয়া পর্যন্ত Claude এগুলোকে **প্রস্তাবিত default** হিসেবে ধরবে, স্থায়ী সিদ্ধান্ত হিসেবে নয়।

1. **Visibility:** পরিবারের সবাই কি সবার সব আয়-ব্যয় দেখবে, নাকি personal ও shared—দুই ধরনের transaction থাকবে?
   - প্রস্তাব: Personal + Shared দুই ধরনের transaction।
2. **Family structure:** ব্যক্তিগত হিসাব ও যৌথ পারিবারিক হিসাব—দুটিই থাকবে কি?
   - প্রস্তাব: দুটোই থাকবে।
3. **Joining:** Admin invitation এবং Family Code—দুটোই থাকবে কি?
   - প্রস্তাব: দুটোই থাকবে; Family Code join request Admin approve করবেন।
4. **App name:** চূড়ান্ত নাম পরে নির্ধারণ হবে; আপাতত Expense Manager।
5. **Cost:** প্রথমে Firebase Spark Free Plan; প্রয়োজন হলে ভবিষ্যতে খরচের সিদ্ধান্ত ব্যবহারকারী নেবেন।
6. **Admin visibility:** Admin কি সদস্যদের private transaction দেখতে পারবেন?
   - প্রস্তাব: না; private transaction কেবল owner দেখবেন। Family-shared transaction Admin ও অনুমোদিত সদস্যরা দেখবেন। প্রয়োজনে পরিবারের নীতিমালা অনুযায়ী এটি পরিবর্তন হবে।

---

# 15. Claude-এর জন্য প্রথম কাজ (Copy & Paste)

নিচের নির্দেশনাটি এই Markdown ফাইলের সঙ্গে Claude-কে দাও:

```text
তুমি এই প্রজেক্টের Senior Flutter Engineer ও Technical Lead হিসেবে কাজ করবে।

প্রথমে সংযুক্ত/প্রদত্ত Expense Manager Project Brief সম্পূর্ণ পড়ো। এটি আমাদের মূল requirement document। কোনো গুরুত্বপূর্ণ requirement বাদ দেবে না।

গুরুত্বপূর্ণ নিয়ম:
- একবারে পুরো অ্যাপ তৈরি করবে না।
- প্রথমে শুধু Phase 0 সম্পন্ন করবে।
- Phase 0-তে requirement review, architecture proposal, unresolved decisions, Firestore data model draft, security approach, project folder plan এবং development sequence তৈরি করবে।
- Flutter + Dart + Firebase Authentication (Google Sign-in) + Cloud Firestore ব্যবহার করার প্রস্তাব অনুসরণ করবে।
- Firebase Storage আপাতত ব্যবহার করবে না।
- কোড প্রথমে Android ফোনের `Expense_Manager/` folder-এ সংরক্ষণ হবে; মূল coding শেষ হলে Private GitHub Repository-তে upload করা হবে।
- প্রথম লক্ষ্য Firebase Spark Free Plan; কোনো paid service চালু করার আগে আমাকে জানাবে।
- ডেটা নিরাপত্তা ও recovery সর্বোচ্চ অগ্রাধিকার।
- Firestore Security Rules ছাড়া কখনো private family data implementation complete বলবে না।
- Personal এবং Shared transaction-এর permission আলাদা করে বিবেচনা করবে।
- টাকা floating point-এ সংরক্ষণ করবে না।
- Offline sync, duplicate prevention, conflict handling এবং backup/restore পরিকল্পনায় অন্তর্ভুক্ত করবে।
- কোনো secret বা private key source code-এ রাখবে না।
- প্রতিটি code file-এর সঙ্গে exact destination path, filename, create/replace action এবং Android-এ save করার ধাপ দেবে।
- Project root হবে `Expense_Manager/`; project-related document/ZIP filename `Expense_` দিয়ে শুরু করবে।
- Phase 0-তে mobile-only Flutter coding/build/test workflow বাস্তবসম্মত কি না যাচাই করবে।

প্রথম উত্তরে:
1. Brief-এর requirement তুমি কীভাবে বুঝেছ তা সংক্ষেপে লেখো।
2. কোনো contradiction বা missing decision থাকলে তালিকা করো।
3. প্রস্তাবিত architecture ও Firestore structure ব্যাখ্যা করো।
4. Data security ও backup-এর ঝুঁকি এবং সমাধান লেখো।
5. Phase 0-এর deliverable ও acceptance criteria দাও।
6. আমার অনুমতি ছাড়া Phase 1 বা পরবর্তী coding শুরু করবে না।

কোনো কিছু অনিশ্চিত হলে অনুমানকে সত্য হিসেবে উপস্থাপন করবে না। প্রস্তাবিত সিদ্ধান্তকে clearly “Assumption” হিসেবে চিহ্নিত করবে।
```

---

## শেষ কথা

এই প্রজেক্টে সবচেয়ে বেশি গুরুত্ব পাবে **ডেটার নির্ভরযোগ্যতা, নিরাপত্তা, সঠিক হিসাব এবং ভবিষ্যতে সহজে আপডেট করার সক্ষমতা**। সুন্দর ডিজাইনের চেয়ে আগে সঠিক data model, access control, backup এবং testing নিশ্চিত করতে হবে।


# 16. বাধ্যতামূলক Project Memory ও Handoff Protocol

> **এই নিয়মগুলো পুরো প্রজেক্টের জন্য বাধ্যতামূলক।** ব্যবহারকারী প্রতিবার Claude-কে শুধু এই একটি `.md` ফাইল দেবেন। তাই এই ফাইলই হবে প্রজেক্টের একমাত্র handoff document এবং বর্তমান কাজের নির্ভরযোগ্য রেকর্ড।

## 16.1 একমাত্র Source of Truth

- প্রতিটি নতুন Claude Chat/Account-এ সর্বশেষ আপডেট করা এই Markdown ফাইলটি দেওয়া হবে।
- Claude ধরে নিতে পারবে না যে তার আগের Chat, Account বা Context-এর কোনো স্মৃতি আছে।
- আগের কথোপকথনের ওপর নির্ভর করা যাবে না; এই ফাইলে যা লেখা আছে সেটিই বর্তমান সত্য।
- কোডের প্রকৃত অবস্থা যাচাই করতে ব্যবহারকারীর কাছ থেকে বর্তমান GitHub repository/ZIP বা প্রয়োজনীয় ফাইল নিতে হবে। শুধু এই Markdown দেখে Claude কখনো দাবি করবে না যে সে বর্তমান source code দেখেছে।
- এই ফাইলের `Current Project State`, `Completed Work`, `Known Issues` এবং `Next Exact Task` অংশ না পড়ে কোনো coding শুরু করা যাবে না।
- ফাইলে কোনো তথ্য অনুপস্থিত বা পরস্পরবিরোধী হলে অনুমান না করে ব্যবহারকারীকে জিজ্ঞেস করতে হবে।

## 16.2 প্রতিটি কাজ শেষে Markdown আপডেট বাধ্যতামূলক

প্রতিটি ছোট Task বা Phase শেষ হলে Claude-কে এই একই Markdown ফাইলের **সম্পূর্ণ হালনাগাদ সংস্করণ** তৈরি করে ব্যবহারকারীকে দিতে হবে। শুধু পরিবর্তিত কয়েকটি লাইন বা আলাদা progress note দেওয়া যথেষ্ট নয়।

ফাইল আপডেট না করে কোনো কাজকে সম্পন্ন বলা যাবে না।

প্রতিবার ফাইলের নিচের State অংশগুলো আপডেট করতে হবে:

### Current Project State

```text
PROJECT STATUS: Not Started / In Progress / Paused / Completed
CURRENT PHASE: Phase N — [নাম]
CURRENT TASK: [নির্দিষ্ট কাজ]
LAST COMPLETED TASK: [সর্বশেষ সম্পন্ন কাজ]
LAST UPDATED: [YYYY-MM-DD]
CURRENT VERSION / GIT COMMIT: [জানা থাকলে লিখবে; না জানলে Unknown]
```

### Phase & Task Tracker

প্রতিটি Phase-এর জন্য নিচের Status ব্যবহার করতে হবে:

- `NOT STARTED`
- `IN PROGRESS`
- `BLOCKED`
- `COMPLETED`
- `NEEDS VERIFICATION`

উদাহরণ:

```text
Phase 0 — Requirement & Architecture: COMPLETED
Phase 1 — Flutter Project Setup: COMPLETED
Phase 2 — Firebase Configuration: IN PROGRESS
Phase 3 — Google Sign-in: NOT STARTED
...
```

কোনো Phase-এর সব Acceptance Criteria পরীক্ষা না হওয়া পর্যন্ত সেটিকে `COMPLETED` করা যাবে না। কোড লেখা হয়েছে কিন্তু ব্যবহারকারী রান করে পরীক্ষা করেননি—এমন হলে `NEEDS VERIFICATION` লিখতে হবে।

### Completed Work Log

প্রতিটি সম্পন্ন কাজের জন্য লিখতে হবে:
- কী করা হয়েছে।
- কোন কোন ফাইল তৈরি হয়েছে।
- কোন কোন ফাইল পরিবর্তন হয়েছে।
- কী পরীক্ষা চালানো হয়েছে এবং ফলাফল কী।
- Git commit hash থাকলে সেটি।
- কোনো কাজ এখনো ব্যবহারকারীর পরীক্ষা/অনুমোদনের অপেক্ষায় আছে কি না।

### Known Issues & Risks

- বর্তমানে জানা Bug/Error।
- অসম্পূর্ণ কাজ।
- Security বা data-loss risk।
- Firebase/Flutter configuration-এর pending বিষয়।
- ব্যবহারকারীর কাছ থেকে প্রয়োজনীয় সিদ্ধান্ত।

সমাধান না হওয়া পর্যন্ত কোনো Issue এই তালিকা থেকে বাদ দেওয়া যাবে না।

### Next Exact Task — এখান থেকেই পরের Chat শুরু হবে

পরবর্তী Claude Chat-এ ঠিক কোন কাজটি করতে হবে তা দ্ব্যর্থহীনভাবে লিখতে হবে।

উদাহরণ:

```text
NEXT PHASE: Phase 3 — Google Sign-in
NEXT TASK: Google Sign-in button ও Firebase Authentication flow implement করা।
FIRST ACTION:
1. সর্বশেষ source code/repository files পরীক্ষা করো।
2. বর্তমান architecture ও এই brief-এর সঙ্গে মিলিয়ে দেখো।
3. পরিবর্তনের আগে affected files-এর তালিকা দাও।
4. শুধু নির্দিষ্ট Task সম্পন্ন করো।
DO NOT:
- Phase 4 শুরু করবে না।
- অপ্রাসঙ্গিক ফাইল rewrite করবে না।
- বিদ্যমান কাজ না দেখে নতুন implementation বানাবে না।
ACCEPTANCE CRITERIA:
- Google Sign-in সফল।
- Sign-out কাজ করে।
- Auth state app restart-এর পর সঠিক থাকে।
- Error ও loading state দেখা যায়।
- সংশ্লিষ্ট tests pass করে।
```

## 16.3 একাধিক Claude Account/Chat-এ কাজ করার নিয়ম

ব্যবহারকারী Free Account-এর সীমা এড়াতে বা কাজ চালিয়ে যেতে একাধিক Claude Account/Chat ব্যবহার করতে পারেন। তাই প্রতিটি Chat-কে সম্পূর্ণ নতুন কাজের পরিবেশ হিসেবে ধরতে হবে।

প্রতিটি নতুন Chat-এর নিয়ম:

1. ব্যবহারকারী সর্বশেষ `.md` ফাইল দেবেন।
2. Claude প্রথমে `Current Project State` ও `Next Exact Task` পড়বে।
3. Claude সংক্ষেপে জানাবে: সর্বশেষ কোন Phase সম্পন্ন, কোন Phase চলমান এবং এখন ঠিক কী করতে হবে।
4. এরপর source code/repository-এর বর্তমান অবস্থা চাইবে বা দেওয়া ফাইল পরীক্ষা করবে।
5. আগের কাজ পুনরায় তৈরি করার আগে বিদ্যমান code যাচাই করবে।
6. শুধু নির্ধারিত Task করবে।
7. কাজ শেষে সম্পূর্ণ updated `.md` ফাইল তৈরি করে দেবে।
8. পরবর্তী Chat-এ দেওয়ার জন্য updated file-টিই ব্যবহারকারী সংরক্ষণ করবেন।

**গুরুত্বপূর্ণ:** Claude Account বদলালেই code নিজে থেকে অন্য Account-এ চলে যায় না। Source code অবশ্যই Private GitHub Repository-তে commit/push করতে হবে অথবা বর্তমান source files/ZIP পরবর্তী Chat-এ দিতে হবে। Markdown ফাইল কাজের ইতিহাস ও পরবর্তী নির্দেশনা বহন করবে; এটি source code-এর বিকল্প নয়।

## 16.4 Code Preservation — বিদ্যমান কোড নষ্ট করা যাবে না

প্রতিটি Task-এ Claude-কে:

- পরিবর্তনের আগে বর্তমান ফাইল ও project structure পরীক্ষা করতে হবে।
- কোন ফাইল কেন পরিবর্তন করতে হবে তা আগে জানাতে হবে।
- অপ্রয়োজনীয়ভাবে পুরো ফাইল, folder বা architecture rewrite করা যাবে না।
- বিদ্যমান working feature অকারণে সরানো বা বদলানো যাবে না।
- package/version পরিবর্তনের আগে কারণ ও প্রভাব জানাতে হবে।
- পুরোনো API, model, field বা function সরানোর আগে project-wide reference পরীক্ষা করতে হবে।
- database schema পরিবর্তন হলে migration/compatibility plan দিতে হবে।
- Firestore field rename/delete করলে পুরোনো ডেটার migration strategy ছাড়া কাজ সম্পন্ন বলা যাবে না।
- একসঙ্গে অনেক অসংশ্লিষ্ট পরিবর্তন করা যাবে না।
- প্রতিটি পরিবর্তনের পরে `flutter analyze`, প্রাসঙ্গিক tests এবং build চালানোর নির্দেশনা দিতে হবে।
- কোনো test চালানো সম্ভব না হলে স্পষ্টভাবে `NOT RUN` লিখতে হবে; pass বলে দাবি করা যাবে না।
- ব্যবহারকারীর বর্তমান source code না দেখে “কোড ঠিক আছে” বা “সব আগের মতো আছে” বলা যাবে না।

### Safe Change Process

```text
1. Inspect current repository/files
2. Read this Markdown handoff
3. Identify exact task and acceptance criteria
4. List files to create/change with exact `Expense_Manager/` destination paths
5. Explain possible impact and Android save/replace steps
6. Make the smallest required change
7. Run analysis/tests/build where possible
8. Report changed files and test results
9. Update this entire Markdown document
10. Provide the updated `.md` file to the user (filename must start with `Expense_`)
11. Tell the user how to create a local backup; GitHub instructions apply after the planned first upload
12. State the next exact task
```

## 16.5 Local Checkpoint এবং পরবর্তী GitHub Backup

ব্যবহারকারীর পরিকল্পনা অনুযায়ী মূল coding শেষ হওয়ার পর GitHub-এ প্রথম upload হবে। তার আগে প্রতিটি Phase/বড় কাজের পর:

- Project folder-এর সম্পূর্ণ backup copy তৈরি করতে হবে; backup যেন মূল folder-এর বাইরে দ্বিতীয় নিরাপদ স্থানে থাকে।
- পরিবর্তিত ফাইলের তালিকা ও তারিখ এই Markdown-এ লিখতে হবে।
- পুরোনো working version মুছে ফেলা যাবে না; অন্তত সর্বশেষ কার্যকর backup রাখতে হবে।
- Project Brief-এর আগের সংস্করণও প্রয়োজন হলে পুনরুদ্ধার করা যায়—এমনভাবে সংরক্ষণ করতে হবে।
- Phase শেষ হলে ব্যবহারকারীকে backup নেওয়ার নির্দেশ দিতে হবে।

সব মূল coding ও প্রয়োজনীয় verification শেষ হলে Private GitHub Repository তৈরি করে প্রথম upload করা হবে। এরপর থেকে Git commit/push-কে নিয়মিত checkpoint হিসেবে ব্যবহার করতে হবে। GitHub-এ upload না হওয়া পর্যন্ত ফোনের local copy-ই একমাত্র working source—তাই একাধিক নিরাপদ backup বাধ্যতামূলক।

Claude নিজে GitHub-এ push করেছে—এমন দাবি করতে পারবে না, যদি সে বাস্তবে সেই কাজ করার অনুমোদিত tool/access না পায় এবং কাজটি সম্পন্ন না করে।

প্রস্তাবিত commit message:
- `chore: initialize flutter project`
- `feat: add google authentication`
- `feat: add family membership`
- `feat: add expense transactions`
- `fix: prevent duplicate transaction writes`
- `test: add firestore security rules tests`

## 16.6 Phase Complete করার নিয়ম

একটি Phase তখনই `COMPLETED` হবে যখন:

1. নির্ধারিত সব কাজ শেষ।
2. সংশ্লিষ্ট acceptance criteria পূরণ।
3. Static analysis ও প্রাসঙ্গিক tests pass।
4. Security ও data integrity পরীক্ষা করা হয়েছে।
5. ব্যবহারকারীকে প্রয়োজনীয় manual test steps দেওয়া হয়েছে।
6. ব্যবহারকারী manual test-এর ফল জানিয়েছেন, অথবা যে অংশ পরীক্ষা হয়নি তা `NEEDS VERIFICATION` হিসেবে স্পষ্ট লেখা হয়েছে।
7. Updated `.md` ফাইল ব্যবহারকারীকে দেওয়া হয়েছে।
8. Git checkpoint/commit-এর অবস্থা নথিভুক্ত হয়েছে।

কোনো Phase অসম্পূর্ণ থাকলে পরের Phase-এ যাওয়া যাবে না। তবে একই Phase-এর bug fix বা অসম্পূর্ণ test সম্পন্ন করা যাবে।

---

# 17. প্রতিটি নতুন Claude Chat-এর জন্য স্থায়ী Handoff Prompt

ব্যবহারকারী প্রতিবার এই Markdown ফাইলটি Claude-কে দেবেন। নিচের Prompt-টি এই ফাইলের সঙ্গে ব্যবহার করবেন:

```text
এই Markdown ফাইলটি Expense Manager প্রজেক্টের একমাত্র Project Brief এবং Handoff/Progress Record। পুরো ফাইলটি মনোযোগ দিয়ে পড়ো।

তুমি আগের Claude Chat বা Account-এর কোনো Context জানো—এমন ধরে নেবে না। এই ফাইলের Current Project State, Phase & Task Tracker, Completed Work Log, Known Issues এবং Next Exact Task-ই অনুসরণ করবে।

অত্যন্ত গুরুত্বপূর্ণ নিয়ম:

1. প্রথমে বর্তমান Project State ও Next Exact Task আমাকে সংক্ষেপে জানাও।
2. নির্ধারিত Next Exact Task ছাড়া অন্য Phase বা feature শুরু করবে না।
3. কাজ শুরুর আগে বর্তমান source code/repository/প্রাসঙ্গিক ফাইল পরীক্ষা করবে। শুধু Markdown দেখে source code-এর অবস্থা অনুমান করবে না।
4. বিদ্যমান code নষ্ট, overwrite বা অপ্রয়োজনীয়ভাবে refactor করবে না।
5. পরিবর্তনের আগে affected file list ও পরিবর্তনের কারণ জানাবে।
6. ছোট ও সীমিত পরিবর্তন করবে; একসঙ্গে অনেক অসংশ্লিষ্ট কাজ করবে না।
7. Security, Firestore Rules, data integrity, offline sync এবং backup বিষয়ে কোনো shortcut নেবে না।
8. পরীক্ষা না করে কোনো কাজ Complete বলবে না।
9. কোনো test চালানো না গেলে `NOT RUN` লিখবে।
10. কাজ শেষে এই একই Markdown ফাইলের সম্পূর্ণ updated version তৈরি করবে। শুধু progress-এর কয়েকটি লাইন নয়—পুরো ফাইল দিতে হবে।
11. Updated file-এ Current Project State, Tracker, Completed Work Log, Known Issues, Git checkpoint এবং Next Exact Task অবশ্যই আপডেট করবে।
12. আমাকে updated `.md` ফাইলটি ডাউনলোড/সংরক্ষণ করার উপযোগীভাবে দেবে। পরবর্তী Claude Chat-এ আমি এই নতুন ফাইলটিই দেব।
13. পরবর্তী Task/Phase স্পষ্ট করে লিখবে—যেমন “Phase 4 সম্পন্ন; এখন Phase 5 শুরু করো।”
14. GitHub-এ commit/push না হয়ে থাকলে তা হয়েছে বলে দাবি করবে না।
15. কোনো গুরুত্বপূর্ণ সিদ্ধান্ত অনুপস্থিত থাকলে কাজ থামিয়ে একটি নির্দিষ্ট প্রশ্ন করবে; নিজের মতো স্থায়ী সিদ্ধান্ত নেবে না।
16. প্রতিটি code file-এর exact destination path, filename, create/replace action, complete code এবং Android-এ save করার ধাপ দেবে।
17. Project root `Expense_Manager/` ব্যবহার করবে; project-related document/ZIP filename `Expense_` দিয়ে শুরু করবে।
18. ব্যবহারকারী Android phone দিয়ে কাজ করেন; PC আছে ধরে নেবে না।

এখন প্রথমে Project State ও Next Exact Task জানাও। তারপর প্রয়োজনীয় source files পরীক্ষা করে শুধু সেই Task-এ কাজ করো।
```

---

# 18. বর্তমান প্রজেক্ট স্টেট (প্রথমবার শুরু)

> **এই অংশ Claude প্রতিটি কাজ শেষে আপডেট করবে।** নতুন কাজ শুরু করার সময় এটি অবশ্যই পড়তে হবে।

```text
PROJECT STATUS: NOT STARTED
CURRENT PHASE: Phase 0 — Requirement Review & Architecture
CURRENT TASK: Review this brief and prepare Phase 0 deliverables.
LAST COMPLETED TASK: None
LAST UPDATED: 2026-11-22
CURRENT VERSION / GIT COMMIT: Not created yet

PHASE TRACKER:
Phase 0 — Requirement Review & Architecture: IN PROGRESS
Phase 1 — Flutter Project Setup: NOT STARTED
Phase 2 — Firebase Configuration: NOT STARTED
Phase 3 — Google Sign-in: NOT STARTED
Phase 4 — Family Management: NOT STARTED
Phase 5 — Database & Security Rules: NOT STARTED
Phase 6 — Dashboard UI: NOT STARTED
Phase 7 — Expense & Income: NOT STARTED
Phase 8 — Accounts & Transfers: NOT STARTED
Phase 9 — Categories & Search: NOT STARTED
Phase 10 — Budgets: NOT STARTED
Phase 11 — Reports & Analytics: NOT STARTED
Phase 12 — Savings & Debts: NOT STARTED
Phase 13 — Offline & Sync: NOT STARTED
Phase 14 — Backup & Restore: NOT STARTED
Phase 15 — Advanced Features: NOT STARTED
Phase 16 — Security & Final Testing: NOT STARTED
Phase 17 — APK Build & Distribution: NOT STARTED
Phase 18 — English Localization: NOT STARTED

KNOWN ISSUES:
- Family visibility/privacy decisions are not fully confirmed.
- Project/app name fixed for this project: Expense Manager; root folder: Expense_Manager/.
- GitHub repository has not yet been created; initial upload is planned after the main coding work is complete.
- Firebase project has not yet been created.
- No source code has been generated.

NEXT EXACT TASK:
Phase 0 only — review the brief, identify unresolved decisions, propose architecture and data model, list Phase 0 deliverables and acceptance criteria. Do not start Phase 1 until the user approves Phase 0.
```


## 19. Mandatory code file path and mobile save instructions

Whenever Claude creates, updates, or replaces any code/configuration/resource file, it MUST clearly state the exact destination path relative to the project root. The user works from an Android phone and saves downloaded files manually, so vague instructions such as "put this in the project folder" are not acceptable.

For every file delivered, Claude must provide:
1. **Exact file name** (including extension).
2. **Exact destination path** relative to the project root (for example: `lib/screens/home_screen.dart`).
3. **Full folder path** showing where it belongs in the project structure.
4. **Action required**: create a new file, replace an existing file, or keep the existing file unchanged.
5. **Complete file content** whenever a file is created or replaced; do not provide only partial snippets unless the user explicitly asks for a small patch.
6. **Any required folder creation** before saving the file.
7. **Any dependencies or follow-up changes** required for that file, including the exact file paths of those related changes.

Claude must present a clear file placement table for each coding task, for example:

| File name | Exact location inside project | Action |
|---|---|---|
| `home_screen.dart` | `lib/screens/home_screen.dart` | Create new file |
| `main.dart` | `lib/main.dart` | Replace existing file |

Mobile workflow requirements:
- Explain the save/replace steps in simple, numbered Android-phone instructions.
- Never assume the user knows the project root or relative paths.
- Do not tell the user to save source files in the Downloads folder as the final location; Downloads may be used temporarily, then files must be moved to the exact project path.
- If a file is part of the standard Flutter project structure, identify that clearly.
- Before asking the user to replace a file, explain whether they should keep a backup of the previous version.
- At the end of every coding task, list all files created, modified, or deleted and their exact paths.

This rule is mandatory for every future coding phase and every Claude handoff. It must not be omitted from the updated project brief.


## 20. Mobile-first workflow is a project-wide requirement

The entire project must be planned around the user working from an Android phone. Do not assume access to a Windows, macOS, or Linux PC.

Before writing application code, Phase 0 must provide a practical, tested-as-far-as-possible workflow for:
- creating and maintaining the Flutter project from a phone;
- downloading individual source files and placing them at exact paths;
- installing/resolving Flutter dependencies;
- running static analysis and tests;
- building an APK;
- preserving local backups before GitHub is introduced;
- performing the planned first Private GitHub upload after the main coding work is complete.

If any of these steps cannot reliably be done on the phone alone, clearly identify the limitation and propose the simplest workable browser/cloud alternative, including its free-tier limits. Never pretend a file manager alone can compile a Flutter app.

The canonical project root folder is `Expense_Manager/`. The canonical handoff document filename is `Expense_Manager_Project_Brief.md`. Project-specific documentation, ZIP archives, and backup archives must start with `Expense_` (except files whose names are fixed by Flutter, Dart, Android, Firebase, or another required tool).
