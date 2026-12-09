package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.AccountType
import com.example.data.model.Category
import com.example.data.model.DashboardScopeFilter
import com.example.data.model.DatePeriodFilter
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.ui.viewmodel.AccountWithBalance
import com.example.ui.viewmodel.CategoryBreakdownItem
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ReportExportPayload(
    val workspaceName: String,
    val isPersonal: Boolean,
    val scopeFilter: DashboardScopeFilter,
    val periodFilter: DatePeriodFilter,
    val language: AppLanguage,
    val strings: AppStrings,
    val totalIncome: Long,
    val totalExpense: Long,
    val net: Long,
    val thisMonthExpense: Long,
    val prevMonthExpense: Long,
    val prevMonthKey: String,
    val breakdown: List<CategoryBreakdownItem>,
    val accounts: List<AccountWithBalance>,
    val transactions: List<TransactionRecord>,
    val categoriesByKey: Map<String, Category>,
    val showDigitalNumbers: Boolean
)

object ReportExporter {

    private const val PDF_PAGE_WIDTH = 595
    private const val PDF_PAGE_HEIGHT = 842
    private const val PDF_MARGIN = 30f
    private const val PDF_BOTTOM_LIMIT = 800f

    private const val JPG_WIDTH = 1080
    private const val JPG_MARGIN = 44f

    private const val COLOR_BRAND = 0xFF0B6E4F.toInt()
    private const val COLOR_BRAND_LIGHT = 0xFFE6F4EF.toInt()
    private const val COLOR_INCOME = 0xFF0F9D58.toInt()
    private const val COLOR_INCOME_BG = 0xFFE8F7EE.toInt()
    private const val COLOR_EXPENSE = 0xFFD93025.toInt()
    private const val COLOR_EXPENSE_BG = 0xFFFDECEC.toInt()
    private const val COLOR_TEXT_PRIMARY = 0xFF111827.toInt()
    private const val COLOR_TEXT_SECONDARY = 0xFF6B7280.toInt()
    private const val COLOR_SURFACE_ALT = 0xFFF8FAFC.toInt()
    private const val COLOR_BORDER = 0xFFE2E8F0.toInt()
    private const val COLOR_TRACK = 0xFFE5E7EB.toInt()

    fun suggestedFileName(extension: String): String {
        val stamp = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US).format(Date())
        return "Expense_Manager_Report_$stamp.$extension"
    }

    fun writeShareTempFile(
        context: Context,
        extension: String,
        writer: (OutputStream) -> Unit
    ): Uri {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        dir.listFiles()?.forEach { old ->
            if (System.currentTimeMillis() - old.lastModified() > 60 * 60 * 1000L) {
                old.delete()
            }
        }
        val outFile = File(dir, suggestedFileName(extension))
        FileOutputStream(outFile).use { fos ->
            writer(fos)
            fos.flush()
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    fun writePdfReport(
        context: Context,
        payload: ReportExportPayload,
        outputStream: OutputStream
    ) {
        val fonts = loadFonts(context)
        val document = PdfDocument()
        try {
            val contentWidth = PDF_PAGE_WIDTH - PDF_MARGIN * 2
            var pageNumber = 1
            var page = document.startPage(
                PdfDocument.PageInfo.Builder(PDF_PAGE_WIDTH, PDF_PAGE_HEIGHT, pageNumber).create()
            )
            var canvas = page.canvas
            var y = PDF_MARGIN

            fun finishCurrentPage() {
                drawPdfFooter(canvas, fonts, payload, pageNumber)
                document.finishPage(page)
            }

            fun ensureSpace(neededHeight: Float) {
                if (y + neededHeight > PDF_BOTTOM_LIMIT) {
                    finishCurrentPage()
                    pageNumber += 1
                    page = document.startPage(
                        PdfDocument.PageInfo.Builder(PDF_PAGE_WIDTH, PDF_PAGE_HEIGHT, pageNumber).create()
                    )
                    canvas = page.canvas
                    canvas.drawColor(Color.WHITE)
                    y = PDF_MARGIN
                }
            }

            canvas.drawColor(Color.WHITE)
            y = drawHeader(canvas, fonts, payload, PDF_MARGIN, y, contentWidth, scale = 1f)
            y += 14f

            y = drawSummaryBlock(canvas, fonts, payload, PDF_MARGIN, y, contentWidth, scale = 1f)
            y += 14f

            if (payload.breakdown.isNotEmpty()) {
                ensureSpace(64f)
                y = drawSectionTitle(canvas, fonts, payload.strings.categoryBreakdown, PDF_MARGIN, y, contentWidth, scale = 1f)
                payload.breakdown.forEach { item ->
                    ensureSpace(34f)
                    y = drawBreakdownRow(canvas, fonts, payload, item, PDF_MARGIN, y, contentWidth, scale = 1f)
                }
                y += 10f
            }

            val activeAccounts = payload.accounts.filter { it.account.active }
            if (activeAccounts.isNotEmpty()) {
                ensureSpace(64f)
                y = drawSectionTitle(canvas, fonts, payload.strings.accountSummary, PDF_MARGIN, y, contentWidth, scale = 1f)
                activeAccounts.forEach { acc ->
                    ensureSpace(26f)
                    y = drawAccountRow(canvas, fonts, payload, acc, PDF_MARGIN, y, contentWidth, scale = 1f)
                }
                y += 10f
            }

            val txList = payload.transactions.sortedByDescending { it.occurredAtMillis }.take(100)
            if (txList.isNotEmpty()) {
                val accountMap = payload.accounts.associateBy { it.account.id }.mapValues { it.value.account }
                ensureSpace(64f)
                y = drawSectionTitle(
                    canvas,
                    fonts,
                    "${payload.strings.recentTransactions} (${MoneyFormatter.formatNumber(txList.size.toLong(), payload.language)})",
                    PDF_MARGIN,
                    y,
                    contentWidth,
                    scale = 1f
                )
                txList.forEach { tx ->
                    ensureSpace(38f)
                    y = drawTransactionRow(canvas, fonts, payload, tx, accountMap, PDF_MARGIN, y, contentWidth, scale = 1f)
                }
            }

            finishCurrentPage()
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    fun writeJpgReport(
        context: Context,
        payload: ReportExportPayload,
        outputStream: OutputStream
    ) {
        val fonts = loadFonts(context)
        val scale = 1.75f
        val contentWidth = JPG_WIDTH - JPG_MARGIN * 2

        val activeAccounts = payload.accounts.filter { it.account.active }
        val txList = payload.transactions.sortedByDescending { it.occurredAtMillis }.take(25)
        val remainingTx = (payload.transactions.size - txList.size).coerceAtLeast(0)

        // First pass: calculate total height cleanly on a dummy measure canvas or height estimator
        val estimatedHeight = measureJpgHeight(
            fonts = fonts,
            payload = payload,
            contentWidth = contentWidth,
            scale = scale,
            activeAccounts = activeAccounts,
            txList = txList,
            remainingTx = remainingTx
        )

        val bitmap = Bitmap.createBitmap(JPG_WIDTH, estimatedHeight, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)

            var y = JPG_MARGIN
            y = drawHeader(canvas, fonts, payload, JPG_MARGIN, y, contentWidth, scale)
            y += 14f * scale

            y = drawSummaryBlock(canvas, fonts, payload, JPG_MARGIN, y, contentWidth, scale)
            y += 14f * scale

            if (payload.breakdown.isNotEmpty()) {
                y = drawSectionTitle(canvas, fonts, payload.strings.categoryBreakdown, JPG_MARGIN, y, contentWidth, scale)
                payload.breakdown.forEach { item ->
                    y = drawBreakdownRow(canvas, fonts, payload, item, JPG_MARGIN, y, contentWidth, scale)
                }
                y += 10f * scale
            }

            if (activeAccounts.isNotEmpty()) {
                y = drawSectionTitle(canvas, fonts, payload.strings.accountSummary, JPG_MARGIN, y, contentWidth, scale)
                activeAccounts.forEach { acc ->
                    y = drawAccountRow(canvas, fonts, payload, acc, JPG_MARGIN, y, contentWidth, scale)
                }
                y += 10f * scale
            }

            if (txList.isNotEmpty()) {
                val accountMap = payload.accounts.associateBy { it.account.id }.mapValues { it.value.account }
                y = drawSectionTitle(
                    canvas,
                    fonts,
                    "${payload.strings.recentTransactions} (${MoneyFormatter.formatNumber(txList.size.toLong(), payload.language)})",
                    JPG_MARGIN,
                    y,
                    contentWidth,
                    scale
                )
                txList.forEach { tx ->
                    y = drawTransactionRow(canvas, fonts, payload, tx, accountMap, JPG_MARGIN, y, contentWidth, scale)
                }
                if (remainingTx > 0) {
                    val moreText = if (payload.language == AppLanguage.BN) {
                        "+ আরও ${MoneyFormatter.formatNumber(remainingTx.toLong(), payload.language)}টি লেনদেন (সম্পূর্ণ তালিকার জন্য PDF এক্সপোর্ট করুন)"
                    } else {
                        "+ $remainingTx more transactions (export PDF for full list)"
                    }
                    val p = makeTextPaint(fonts.regular, 9.5f * scale, COLOR_TEXT_SECONDARY)
                    val layout = buildStaticLayout(moreText, p, contentWidth.toInt(), maxLines = 2)
                    drawLayoutAt(canvas, layout, JPG_MARGIN, y)
                    y += layout.height + 8f * scale
                }
            }

            val footerPaint = makeTextPaint(fonts.regular, 9f * scale, COLOR_TEXT_SECONDARY)
            val footerLayout = buildStaticLayout(
                "${payload.strings.appName} • ${payload.strings.tagline}",
                footerPaint,
                contentWidth.toInt(),
                maxLines = 1
            )
            drawLayoutAt(canvas, footerLayout, JPG_MARGIN, y + 6f * scale)

            bitmap.compress(Bitmap.CompressFormat.JPEG, 94, outputStream)
        } finally {
            bitmap.recycle()
        }
    }

    private fun measureJpgHeight(
        fonts: FontSet,
        payload: ReportExportPayload,
        contentWidth: Float,
        scale: Float,
        activeAccounts: List<AccountWithBalance>,
        txList: List<TransactionRecord>,
        remainingTx: Int
    ): Int {
        val dummyBitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        return try {
            val canvas = Canvas(dummyBitmap)
            var y = JPG_MARGIN
            y = drawHeader(canvas, fonts, payload, JPG_MARGIN, y, contentWidth, scale)
            y += 14f * scale
            y = drawSummaryBlock(canvas, fonts, payload, JPG_MARGIN, y, contentWidth, scale)
            y += 14f * scale

            if (payload.breakdown.isNotEmpty()) {
                y = drawSectionTitle(canvas, fonts, payload.strings.categoryBreakdown, JPG_MARGIN, y, contentWidth, scale)
                payload.breakdown.forEach { item ->
                    y = drawBreakdownRow(canvas, fonts, payload, item, JPG_MARGIN, y, contentWidth, scale)
                }
                y += 10f * scale
            }
            if (activeAccounts.isNotEmpty()) {
                y = drawSectionTitle(canvas, fonts, payload.strings.accountSummary, JPG_MARGIN, y, contentWidth, scale)
                activeAccounts.forEach { acc ->
                    y = drawAccountRow(canvas, fonts, payload, acc, JPG_MARGIN, y, contentWidth, scale)
                }
                y += 10f * scale
            }
            if (txList.isNotEmpty()) {
                val accountMap = payload.accounts.associateBy { it.account.id }.mapValues { it.value.account }
                y = drawSectionTitle(
                    canvas,
                    fonts,
                    "${payload.strings.recentTransactions} (${MoneyFormatter.formatNumber(txList.size.toLong(), payload.language)})",
                    JPG_MARGIN,
                    y,
                    contentWidth,
                    scale
                )
                txList.forEach { tx ->
                    y = drawTransactionRow(canvas, fonts, payload, tx, accountMap, JPG_MARGIN, y, contentWidth, scale)
                }
                if (remainingTx > 0) {
                    val moreText = if (payload.language == AppLanguage.BN) {
                        "+ আরও ${MoneyFormatter.formatNumber(remainingTx.toLong(), payload.language)}টি লেনদেন (সম্পূর্ণ তালিকার জন্য PDF এক্সপোর্ট করুন)"
                    } else {
                        "+ $remainingTx more transactions (export PDF for full list)"
                    }
                    val p = makeTextPaint(fonts.regular, 9.5f * scale, COLOR_TEXT_SECONDARY)
                    val layout = buildStaticLayout(moreText, p, contentWidth.toInt(), maxLines = 2)
                    y += layout.height + 8f * scale
                }
            }
            val footerPaint = makeTextPaint(fonts.regular, 9f * scale, COLOR_TEXT_SECONDARY)
            val footerLayout = buildStaticLayout(
                "${payload.strings.appName} • ${payload.strings.tagline}",
                footerPaint,
                contentWidth.toInt(),
                maxLines = 1
            )
            y += 6f * scale + footerLayout.height + JPG_MARGIN
            y.toInt().coerceAtLeast(600)
        } finally {
            dummyBitmap.recycle()
        }
    }

    private fun drawHeader(
        canvas: Canvas,
        fonts: FontSet,
        payload: ReportExportPayload,
        x: Float,
        y: Float,
        width: Float,
        scale: Float
    ): Float {
        val s = payload.strings
        val scopeLabel = when (payload.scopeFilter) {
            DashboardScopeFilter.ALL -> s.filterAll
            DashboardScopeFilter.PERSONAL -> s.filterPersonal
            DashboardScopeFilter.SHARED -> s.filterShared
        }
        val periodLabel = s.periodText(payload.periodFilter)
        val workspaceTitle = if (payload.isPersonal) s.personalWorkspaceTitle else payload.workspaceName
        val generatedStr = MoneyFormatter.formatDateTime(System.currentTimeMillis(), payload.language)

        val titlePaint = makeTextPaint(fonts.bold, 17f * scale, Color.WHITE)
        val subPaint = makeTextPaint(fonts.regular, 10.5f * scale, 0xFFE6F4EF.toInt())

        val titleLayout = buildStaticLayout(s.appName, titlePaint, (width - 28f * scale).toInt(), maxLines = 1)
        val subText = "$workspaceTitle  •  ${s.reportScopeLabel}: $scopeLabel ($periodLabel)\n${s.reportGeneratedLabel}: $generatedStr"
        val subLayout = buildStaticLayout(subText, subPaint, (width - 28f * scale).toInt(), maxLines = 3)

        val boxHeight = 14f * scale + titleLayout.height + 4f * scale + subLayout.height + 14f * scale
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_BRAND }
        canvas.drawRoundRect(RectF(x, y, x + width, y + boxHeight), 12f * scale, 12f * scale, bgPaint)

        drawLayoutAt(canvas, titleLayout, x + 14f * scale, y + 14f * scale)
        drawLayoutAt(canvas, subLayout, x + 14f * scale, y + 14f * scale + titleLayout.height + 4f * scale)
        return y + boxHeight
    }

    private fun drawSummaryBlock(
        canvas: Canvas,
        fonts: FontSet,
        payload: ReportExportPayload,
        x: Float,
        y: Float,
        width: Float,
        scale: Float
    ): Float {
        val s = payload.strings
        val lang = payload.language
        val gap = 10f * scale
        val halfWidth = (width - gap) / 2f

        val labelPaint = makeTextPaint(fonts.regular, 9.5f * scale, COLOR_TEXT_SECONDARY)
        val incomeValPaint = makeTextPaint(fonts.bold, 15f * scale, COLOR_INCOME)
        val expenseValPaint = makeTextPaint(fonts.bold, 15f * scale, COLOR_EXPENSE)

        val incLabel = buildStaticLayout(s.incomeLabel, labelPaint, (halfWidth - 20f * scale).toInt(), maxLines = 1)
        val incVal = buildStaticLayout(MoneyFormatter.formatBdt(payload.totalIncome, lang), incomeValPaint, (halfWidth - 20f * scale).toInt(), maxLines = 1)
        val expLabel = buildStaticLayout(s.expenseLabel, labelPaint, (halfWidth - 20f * scale).toInt(), maxLines = 1)
        val expVal = buildStaticLayout(MoneyFormatter.formatBdt(payload.totalExpense, lang), expenseValPaint, (halfWidth - 20f * scale).toInt(), maxLines = 1)

        val kpiHeight = 12f * scale + maxOf(incLabel.height + incVal.height, expLabel.height + expVal.height) + 14f * scale

        val incBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_INCOME_BG }
        val expBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_EXPENSE_BG }
        canvas.drawRoundRect(RectF(x, y, x + halfWidth, y + kpiHeight), 10f * scale, 10f * scale, incBg)
        canvas.drawRoundRect(RectF(x + halfWidth + gap, y, x + width, y + kpiHeight), 10f * scale, 10f * scale, expBg)

        drawLayoutAt(canvas, incLabel, x + 10f * scale, y + 10f * scale)
        drawLayoutAt(canvas, incVal, x + 10f * scale, y + 12f * scale + incLabel.height)
        drawLayoutAt(canvas, expLabel, x + halfWidth + gap + 10f * scale, y + 10f * scale)
        drawLayoutAt(canvas, expVal, x + halfWidth + gap + 10f * scale, y + 12f * scale + expLabel.height)

        var curY = y + kpiHeight + 10f * scale

        // Net balance + comparison card
        val netColor = if (payload.net >= 0L) COLOR_INCOME else COLOR_EXPENSE
        val netPaint = makeTextPaint(fonts.bold, 12f * scale, netColor)
        val diff = payload.thisMonthExpense - payload.prevMonthExpense
        val topCat = payload.breakdown.firstOrNull()
        val extraText = buildString {
            append("${s.monthComparisonLabel}: ${MoneyFormatter.formatBdt(diff, lang, showSign = true)}")
            append(" (${MoneyFormatter.formatMonthYear(payload.prevMonthKey, lang)}: ${MoneyFormatter.formatBdt(payload.prevMonthExpense, lang)})")
            if (topCat != null) {
                append("\n${s.topCategoryLabel}: ${topCat.categoryName} — ${MoneyFormatter.formatBdt(topCat.amountMinor, lang)}")
            }
        }
        val netLayout = buildStaticLayout(
            "${s.remainingLabel}: ${MoneyFormatter.formatBdt(payload.net, lang, showSign = true)}",
            netPaint,
            (width - 24f * scale).toInt(),
            maxLines = 1
        )
        val extraPaint = makeTextPaint(fonts.regular, 9.5f * scale, COLOR_TEXT_SECONDARY)
        val extraLayout = buildStaticLayout(extraText, extraPaint, (width - 24f * scale).toInt(), maxLines = 3)

        val barHeight = 7f * scale
        val boxHeight = 10f * scale + netLayout.height + 6f * scale + barHeight + 8f * scale + extraLayout.height + 10f * scale

        val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_SURFACE_ALT }
        val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f * scale
        }
        val netRect = RectF(x, curY, x + width, curY + boxHeight)
        canvas.drawRoundRect(netRect, 10f * scale, 10f * scale, cardBg)
        canvas.drawRoundRect(netRect, 10f * scale, 10f * scale, cardBorder)

        drawLayoutAt(canvas, netLayout, x + 12f * scale, curY + 10f * scale)
        val barY = curY + 10f * scale + netLayout.height + 6f * scale
        val totalFlow = (payload.totalIncome + payload.totalExpense).coerceAtLeast(1L)
        val ratio = (payload.totalIncome.toFloat() / totalFlow.toFloat()).coerceIn(0f, 1f)
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_EXPENSE_BG }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_INCOME }
        val barWidth = width - 24f * scale
        canvas.drawRoundRect(RectF(x + 12f * scale, barY, x + 12f * scale + barWidth, barY + barHeight), barHeight / 2f, barHeight / 2f, trackPaint)
        if (ratio > 0f) {
            canvas.drawRoundRect(RectF(x + 12f * scale, barY, x + 12f * scale + barWidth * ratio, barY + barHeight), barHeight / 2f, barHeight / 2f, fillPaint)
        }
        drawLayoutAt(canvas, extraLayout, x + 12f * scale, barY + barHeight + 8f * scale)

        return curY + boxHeight
    }

    private fun drawSectionTitle(
        canvas: Canvas,
        fonts: FontSet,
        title: String,
        x: Float,
        y: Float,
        width: Float,
        scale: Float
    ): Float {
        val paint = makeTextPaint(fonts.bold, 12f * scale, COLOR_TEXT_PRIMARY)
        val layout = buildStaticLayout(title, paint, width.toInt(), maxLines = 1)
        drawLayoutAt(canvas, layout, x, y)
        val lineY = y + layout.height + 4f * scale
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BRAND
            strokeWidth = 1.5f * scale
        }
        canvas.drawLine(x, lineY, x + width, lineY, linePaint)
        return lineY + 8f * scale
    }

    private fun drawBreakdownRow(
        canvas: Canvas,
        fonts: FontSet,
        payload: ReportExportPayload,
        item: CategoryBreakdownItem,
        x: Float,
        y: Float,
        width: Float,
        scale: Float
    ): Float {
        val dotRadius = 4.5f * scale
        val dotColor = parseHexColorSafe(item.colorHex)
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dotColor }

        val rightStr = "${MoneyFormatter.formatBdt(item.amountMinor, payload.language)} (${MoneyFormatter.formatNumber(item.sharePercent.toLong(), payload.language)}%)"
        val rightPaint = makeTextPaint(fonts.bold, 10f * scale, COLOR_TEXT_PRIMARY)
        val rightWidth = rightPaint.measureText(rightStr) + 8f * scale
        val leftWidth = (width - rightWidth - 18f * scale).toInt().coerceAtLeast(80)

        val namePaint = makeTextPaint(fonts.regular, 10f * scale, COLOR_TEXT_PRIMARY)
        val nameLayout = buildStaticLayout(item.categoryName, namePaint, leftWidth, maxLines = 1)
        val rightLayout = buildStaticLayout(rightStr, rightPaint, rightWidth.toInt().coerceAtLeast(60), maxLines = 1, align = Layout.Alignment.ALIGN_OPPOSITE)

        canvas.drawCircle(x + dotRadius + 2f * scale, y + nameLayout.height / 2f, dotRadius, dotPaint)
        drawLayoutAt(canvas, nameLayout, x + 15f * scale, y)
        drawLayoutAt(canvas, rightLayout, x + width - rightLayout.width, y)

        val barY = y + maxOf(nameLayout.height, rightLayout.height) + 4f * scale
        val barH = 5f * scale
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_TRACK }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dotColor }
        canvas.drawRoundRect(RectF(x, barY, x + width, barY + barH), barH / 2f, barH / 2f, trackPaint)
        val fillW = (width * (item.sharePercent / 100f).coerceIn(0f, 1f))
        if (fillW > 0f) {
            canvas.drawRoundRect(RectF(x, barY, x + fillW, barY + barH), barH / 2f, barH / 2f, fillPaint)
        }
        return barY + barH + 8f * scale
    }

    private fun drawAccountRow(
        canvas: Canvas,
        fonts: FontSet,
        payload: ReportExportPayload,
        accBal: AccountWithBalance,
        x: Float,
        y: Float,
        width: Float,
        scale: Float
    ): Float {
        val typeLabel = payload.strings.accountTypeLabelFn(AccountType.fromWire(accBal.account.accountType))
        val numberPart = if (payload.showDigitalNumbers && accBal.account.accountNumber.isNotBlank()) {
            " • ${accBal.account.accountNumber}"
        } else ""
        val leftText = "${accBal.account.name} ($typeLabel)$numberPart"
        val rightText = MoneyFormatter.formatBdt(accBal.currentBalanceMinor, payload.language)

        val valColor = if (accBal.currentBalanceMinor < 0L) COLOR_EXPENSE else COLOR_TEXT_PRIMARY
        val rightPaint = makeTextPaint(fonts.bold, 10.5f * scale, valColor)
        val rightW = (rightPaint.measureText(rightText) + 12f * scale).toInt().coerceAtLeast(60)
        val leftW = (width - rightW - 8f * scale).toInt().coerceAtLeast(80)

        val leftPaint = makeTextPaint(fonts.regular, 10.5f * scale, COLOR_TEXT_PRIMARY)
        val leftLayout = buildStaticLayout(leftText, leftPaint, leftW, maxLines = 1)
        val rightLayout = buildStaticLayout(rightText, rightPaint, rightW, maxLines = 1, align = Layout.Alignment.ALIGN_OPPOSITE)

        drawLayoutAt(canvas, leftLayout, x, y)
        drawLayoutAt(canvas, rightLayout, x + width - rightLayout.width, y)

        val lineY = y + maxOf(leftLayout.height, rightLayout.height) + 6f * scale
        val divPaint = Paint().apply {
            color = COLOR_BORDER
            strokeWidth = 0.8f * scale
        }
        canvas.drawLine(x, lineY, x + width, lineY, divPaint)
        return lineY + 6f * scale
    }

    private fun drawTransactionRow(
        canvas: Canvas,
        fonts: FontSet,
        payload: ReportExportPayload,
        tx: TransactionRecord,
        accountMap: Map<String, com.example.data.model.Account>,
        x: Float,
        y: Float,
        width: Float,
        scale: Float
    ): Float {
        val s = payload.strings
        val lang = payload.language
        val catName = s.categoryNameByKey(tx.categoryId, payload.categoriesByKey[tx.categoryId]?.name ?: tx.categoryId)
        val accName = accountMap[tx.accountId]?.name.orEmpty()
        val dateStr = MoneyFormatter.formatDate(tx.occurredAtMillis, lang)

        val isIncome = tx.type == TransactionType.INCOME.wire
        val isExpense = tx.type == TransactionType.EXPENSE.wire
        val amtColor = when {
            isIncome -> COLOR_INCOME
            isExpense -> COLOR_EXPENSE
            else -> COLOR_TEXT_PRIMARY
        }
        val signedMinor = when {
            isIncome -> tx.amountMinor
            isExpense -> -tx.amountMinor
            else -> tx.amountMinor
        }
        val amtText = MoneyFormatter.formatBdt(signedMinor, lang, showSign = isIncome || isExpense)

        val rightPaint = makeTextPaint(fonts.bold, 10f * scale, amtColor)
        val rightW = (rightPaint.measureText(amtText) + 12f * scale).toInt().coerceAtLeast(70)
        val leftW = (width - rightW - 8f * scale).toInt().coerceAtLeast(100)

        val headline = if (tx.note.isNotBlank()) "$catName — ${tx.note}" else catName
        val refPart = if (payload.showDigitalNumbers && tx.referenceNumber.isNotBlank()) " • Ref: ${tx.referenceNumber}" else ""
        val meta = buildString {
            append(dateStr)
            if (accName.isNotBlank()) append(" • $accName")
            append(refPart)
        }

        val titlePaint = makeTextPaint(fonts.bold, 10f * scale, COLOR_TEXT_PRIMARY)
        val metaPaint = makeTextPaint(fonts.regular, 8.8f * scale, COLOR_TEXT_SECONDARY)

        val titleLayout = buildStaticLayout(headline, titlePaint, leftW, maxLines = 1)
        val metaLayout = buildStaticLayout(meta, metaPaint, leftW, maxLines = 1)
        val amtLayout = buildStaticLayout(amtText, rightPaint, rightW, maxLines = 1, align = Layout.Alignment.ALIGN_OPPOSITE)

        drawLayoutAt(canvas, titleLayout, x, y)
        drawLayoutAt(canvas, metaLayout, x, y + titleLayout.height + 1.5f * scale)
        drawLayoutAt(canvas, amtLayout, x + width - amtLayout.width, y)

        val rowBottom = y + maxOf(titleLayout.height + metaLayout.height + 1.5f * scale, amtLayout.height.toFloat()) + 6f * scale
        val divPaint = Paint().apply {
            color = COLOR_BORDER
            strokeWidth = 0.7f * scale
        }
        canvas.drawLine(x, rowBottom, x + width, rowBottom, divPaint)
        return rowBottom + 6f * scale
    }

    private fun drawPdfFooter(
        canvas: Canvas,
        fonts: FontSet,
        payload: ReportExportPayload,
        pageNumber: Int
    ) {
        val footerPaint = makeTextPaint(fonts.regular, 8.5f, COLOR_TEXT_SECONDARY)
        val left = buildStaticLayout("${payload.strings.appName} • ${payload.strings.tagline}", footerPaint, 380, maxLines = 1)
        val pageStr = if (payload.language == AppLanguage.BN) {
            "পৃষ্ঠা ${MoneyFormatter.formatNumber(pageNumber.toLong(), payload.language)}"
        } else {
            "Page $pageNumber"
        }
        val right = buildStaticLayout(pageStr, footerPaint, 140, maxLines = 1, align = Layout.Alignment.ALIGN_OPPOSITE)
        drawLayoutAt(canvas, left, PDF_MARGIN, 814f)
        drawLayoutAt(canvas, right, PDF_PAGE_WIDTH - PDF_MARGIN - right.width, 814f)
    }

    private data class FontSet(val regular: Typeface, val bold: Typeface)

    private fun loadFonts(context: Context): FontSet {
        val loaded = runCatching { ResourcesCompat.getFont(context, R.font.noto_sans_bengali) }.getOrNull()
        val regular = loaded ?: Typeface.DEFAULT
        val bold = Typeface.create(regular, Typeface.BOLD)
        return FontSet(regular = regular, bold = bold)
    }

    private fun makeTextPaint(typeface: Typeface, textSizePx: Float, colorInt: Int): TextPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = textSizePx
            color = colorInt
        }

    private fun buildStaticLayout(
        text: String,
        paint: TextPaint,
        widthPx: Int,
        maxLines: Int,
        align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
    ): StaticLayout {
        val safeWidth = widthPx.coerceAtLeast(16)
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, safeWidth)
            .setAlignment(align)
            .setMaxLines(maxLines)
            .setEllipsize(TextUtils.TruncateAt.END)
            .setIncludePad(false)
            .build()
    }

    private fun drawLayoutAt(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun parseHexColorSafe(hex: String): Int =
        runCatching { Color.parseColor(hex) }.getOrElse { COLOR_BRAND }
}
