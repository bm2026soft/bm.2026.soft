package com.example

import com.example.data.local.AccountEntity
import com.example.data.local.ActivityProfileEntity
import com.example.data.local.ItemEntity
import com.example.data.local.MessageChannel
import com.example.data.local.TemplateMode
import com.example.data.repository.InventoryValuationSummary
import com.example.data.repository.ProfitLossSummary
import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFeatureKey
import com.example.domain.AppFontChoice
import com.example.domain.AppLanguage
import com.example.domain.AppSectionKey
import com.example.domain.CurrencyCatalog
import com.example.domain.FeaturePlacement
import com.example.domain.HiddenMenuShortcut
import com.example.domain.L10n
import com.example.domain.MoneyMath
import com.example.domain.UiConfigPreset
import com.example.domain.branding
import com.example.domain.groupBroadcastOptions
import com.example.domain.messagePresets
import com.example.util.ExcelSection
import com.example.util.MessagingHelper
import com.example.util.XlsxEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TajerAccountingTest {

    @Test
    fun weightedAverageCost_computesAccurately() {
        // 10 units @ 10.00 + 10 units @ 20.00 = 20 units @ 15.00
        val wac = MoneyMath.computeWeightedAverageCost(10.0, 10.0, 10.0, 20.0)
        assertEquals(15.0, wac, 0.001)

        // 5 units @ 12.50 + 15 units @ 16.50 = (62.5 + 247.5)/20 = 15.50
        val wac2 = MoneyMath.computeWeightedAverageCost(5.0, 12.5, 15.0, 16.5)
        assertEquals(15.5, wac2, 0.001)
    }

    @Test
    fun vatComputation_handlesInclusiveExclusiveAndDisabled() {
        // 15% inclusive on 115.00 -> base = 100.00, vat = 15.00, total = 115.00
        val vatInc = MoneyMath.computeVat(115.0, 15.0, vatInclusive = true, vatEnabled = true)
        assertEquals(15.0, vatInc, 0.01)
        assertEquals(115.0, MoneyMath.computeTotalWithVat(115.0, vatInc, vatInclusive = true), 0.01)

        // 15% exclusive on 100.00 -> vat = 15.00, total = 115.00
        val vatExc = MoneyMath.computeVat(100.0, 15.0, vatInclusive = false, vatEnabled = true)
        assertEquals(15.0, vatExc, 0.01)
        assertEquals(115.0, MoneyMath.computeTotalWithVat(100.0, vatExc, vatInclusive = false), 0.01)

        // Disabled -> 0.00
        val vatOff = MoneyMath.computeVat(200.0, 15.0, vatInclusive = false, vatEnabled = false)
        assertEquals(0.0, vatOff, 0.001)
        assertEquals(200.0, MoneyMath.computeTotalWithVat(200.0, vatOff, vatInclusive = false), 0.01)
    }

    @Test
    fun secondaryUnitConversion_computesBaseWacCorrectly() {
        // Old stock: 12 bottles @ 5.00 = 60.00
        // Purchase: 1 carton (12 bottles) @ 84.00 -> 12 bottles @ 7.00
        val conversionFactor = 12.0
        val boughtQtyBase = MoneyMath.round3(1.0 * conversionFactor)
        val unitCostBase = MoneyMath.round2(84.0 / conversionFactor)
        val wac = MoneyMath.computeWeightedAverageCost(12.0, 5.0, boughtQtyBase, unitCostBase)
        assertEquals(12.0, boughtQtyBase, 0.001)
        assertEquals(7.0, unitCostBase, 0.001)
        assertEquals(6.0, wac, 0.001)
    }

    @Test
    fun messagingHelper_prependsHeaderAndBuildsReorderMessage() {
        val act = ActivityProfileEntity(
            id = 1,
            businessName = "صيدلية النور",
            senderName = "صيدلية النور",
            currencySymbol = "ر.س",
            activityType = ActivityType.PHARMACY.code
        )
        val acc = AccountEntity(
            id = 1,
            activityId = 1,
            name = "خالد",
            balance = 250.0
        )
        val rendered = MessagingHelper.renderMessage(
            templateBody = "مرحباً {name}، رصيدك {balance} {currency}",
            mode = TemplateMode.VARIABLE,
            account = acc,
            activity = act,
            channel = MessageChannel.WHATSAPP
        )
        assertTrue(rendered.startsWith("*صيدلية النور*\n"))
        assertTrue(rendered.contains("250.00 ر.س"))

        val noDup = MessagingHelper.renderMessage(
            templateBody = "{businessName} ترحب بك يا {name}",
            mode = TemplateMode.VARIABLE,
            account = acc,
            activity = act,
            channel = MessageChannel.SMS
        )
        assertEquals("صيدلية النور ترحب بك يا خالد", noDup)

        val lowItems = listOf(
            ItemEntity(
                id = 10,
                activityId = 1,
                name = "بنادول إكسترا",
                unit = "علبة",
                stockQuantity = 2.0,
                minStockAlert = 10.0,
                purchasePrice = 12.0
            )
        )
        val reorderText = MessagingHelper.buildReorderWhatsAppText(act, lowItems)
        assertTrue(reorderText.contains("صيدلية النور"))
        assertTrue(reorderText.contains("بنادول إكسترا"))
    }

    @Test
    fun xlsxEngine_buildsValidZipSignature() {
        val bytes = XlsxEngine.buildXlsxBytes(
            sheetTitle = "تاجر برو",
            headers = XlsxEngine.headersFor(ExcelSection.INVENTORY, ActivityType.GROCERY),
            rows = listOf(listOf("طماطم", "1001", "كجم", "3.5", "5.5", "20", "5"))
        )
        // ZIP magic bytes 'P' 'K'
        assertTrue(bytes.size > 100)
        assertEquals(0x50.toByte(), bytes[0])
        assertEquals(0x4B.toByte(), bytes[1])
    }

    @Test
    fun accountPaymentProgress_detectsBelowAndAboveThreshold() {
        // Billed 2500, balance remaining 2000 -> paid 500 = 20% (below 50% threshold)
        val p1 = MoneyMath.computeAccountPaymentProgress(
            balance = 2000.0,
            netBilledFromInvoices = 2500.0,
            thresholdPercent = 50.0
        )
        assertEquals(2500.0, p1.totalCharged, 0.01)
        assertEquals(500.0, p1.totalPaid, 0.01)
        assertEquals(20.0, p1.paidPercent, 0.01)
        assertEquals(80.0, p1.unpaidPercent, 0.01)
        assertTrue(p1.isBelowThreshold)

        // Billed 2500, balance remaining 700 -> paid 1800 = 72% (above 50% threshold, below 80%)
        val p2 = MoneyMath.computeAccountPaymentProgress(
            balance = 700.0,
            netBilledFromInvoices = 2500.0,
            thresholdPercent = 50.0
        )
        assertEquals(72.0, p2.paidPercent, 0.01)
        assertFalse(p2.isBelowThreshold)

        val p2Strict = MoneyMath.computeAccountPaymentProgress(
            balance = 700.0,
            netBilledFromInvoices = 2500.0,
            thresholdPercent = 80.0
        )
        assertTrue(p2Strict.isBelowThreshold)

        // Opening balance only (0 invoices) -> 0% paid
        val pOpening = MoneyMath.computeAccountPaymentProgress(
            balance = 1000.0,
            netBilledFromInvoices = 0.0,
            thresholdPercent = 25.0
        )
        assertEquals(1000.0, pOpening.totalCharged, 0.01)
        assertEquals(0.0, pOpening.paidPercent, 0.01)
        assertTrue(pOpening.isBelowThreshold)

        // Zero balance -> 100% paid
        val pPaidFull = MoneyMath.computeAccountPaymentProgress(
            balance = 0.0,
            netBilledFromInvoices = 2500.0,
            thresholdPercent = 100.0
        )
        assertEquals(100.0, pPaidFull.paidPercent, 0.01)
        assertFalse(pPaidFull.isBelowThreshold)
    }

    @Test
    fun messagingHelper_rendersProgressTagsAndExpiryReport() {
        val school = ActivityProfileEntity(
            id = 2,
            businessName = "أكاديمية المستقبل",
            senderName = "أكاديمية المستقبل",
            currencySymbol = "ر.س",
            activityType = ActivityType.SCHOOL.code
        )
        val student = AccountEntity(
            id = 5,
            activityId = 2,
            name = "عمر الشهري",
            balance = 2000.0
        )
        val progress = MoneyMath.computeAccountPaymentProgress(2000.0, 2500.0, 50.0)
        val msg = MessagingHelper.renderMessage(
            templateBody = "الطالب {name} نسبة السداد {paidPercent} (الحد {threshold}) والمتبقي {balance} {currency}",
            mode = TemplateMode.VARIABLE,
            account = student,
            activity = school,
            channel = MessageChannel.WHATSAPP,
            progress = progress,
            thresholdPercent = 50.0
        )
        assertTrue(msg.contains("20%"))
        assertTrue(msg.contains("50%"))
        assertTrue(msg.contains("2,000.00 ر.س"))

        val expiryItem = ItemEntity(
            id = 9,
            activityId = 2,
            name = "حليب طازج",
            unit = "علبة",
            stockQuantity = 15.0,
            batchNumber = "B-42",
            expiryDate = MoneyMath.daysFromNowMillis(10)
        )
        val expiryText = MessagingHelper.buildExpiryWhatsAppText(school, listOf(expiryItem), 30)
        assertTrue(expiryText.contains("حليب طازج"))
        assertTrue(expiryText.contains("B-42"))
        assertTrue(expiryText.contains("30 يوم"))
    }

    @Test
    fun activityUiConfig_defaultsPresetsShortcutsAndSerialization() {
        val base = ActivityUiConfig()
        assertEquals(
            FeaturePlacement.VISIBLE,
            base.placementOf(AppFeatureKey.DASH_SCHOOL_THRESHOLD, ActivityType.SCHOOL)
        )
        assertEquals(
            FeaturePlacement.HIDDEN,
            base.placementOf(AppFeatureKey.DASH_SCHOOL_THRESHOLD, ActivityType.GROCERY)
        )
        assertEquals(
            FeaturePlacement.VISIBLE,
            base.placementOf(AppFeatureKey.DASH_EXPIRY_RADAR, ActivityType.PHARMACY)
        )
        assertEquals(
            FeaturePlacement.HIDDEN_MENU,
            base.placementOf(AppFeatureKey.POS_INVOICE_MODES, ActivityType.GROCERY)
        )

        val customized = base
            .withPlacement(AppFeatureKey.TAB_EXPENSES, FeaturePlacement.HIDDEN)
            .withPlacement(AppFeatureKey.DASH_SHIFT_CLOSING, FeaturePlacement.HIDDEN_MENU)
            .toggleShortcutInSection(AppSectionKey.POS, HiddenMenuShortcut.OPEN_EXPENSES)
            .toggleShortcutInSection(AppSectionKey.POS, HiddenMenuShortcut.EXPORT_BACKUP)

        val json = customized.toJson()
        val restored = ActivityUiConfig.fromJson(json, ActivityType.PHARMACY)

        assertFalse(restored.isEnabledAnywhere(AppFeatureKey.TAB_EXPENSES, ActivityType.PHARMACY))
        assertTrue(restored.isInHiddenMenu(AppFeatureKey.DASH_SHIFT_CLOSING, ActivityType.PHARMACY))
        assertTrue(restored.hasShortcutInSection(AppSectionKey.POS, HiddenMenuShortcut.OPEN_EXPENSES))
        assertTrue(restored.hasShortcutInSection(AppSectionKey.POS, HiddenMenuShortcut.EXPORT_BACKUP))

        val toggledOff = restored.toggleShortcutInSection(AppSectionKey.POS, HiddenMenuShortcut.OPEN_EXPENSES)
        assertFalse(toggledOff.hasShortcutInSection(AppSectionKey.POS, HiddenMenuShortcut.OPEN_EXPENSES))

        val simpleSchool = ActivityUiConfig.forPreset(UiConfigPreset.SIMPLE_EASY, ActivityType.SCHOOL)
        assertTrue(simpleSchool.isVisibleOnScreen(AppFeatureKey.ACC_PAYMENT_PROGRESS, ActivityType.SCHOOL))
        assertFalse(simpleSchool.isEnabledAnywhere(AppFeatureKey.POS_WEIGHT_TOOLS, ActivityType.SCHOOL))
    }

    @Test
    fun orgContactBranding_rendersInMessagesReportsAndActivityPresets() {
        val org = ActivityProfileEntity(
            id = 7,
            businessName = "مدارس المستقبل الأهلية",
            senderName = "إدارة مدارس المستقبل",
            phoneNumbers = "0501234567 - 0114445566",
            businessAddress = "حي الياسمين - الرياض",
            footerNote = "نسعد بخدمتكم من 7 صباحاً حتى 3 عصراً",
            currencySymbol = "ر.س",
            activityType = ActivityType.SCHOOL.code
        )
        val student = AccountEntity(
            id = 12,
            activityId = 7,
            name = "خالد الدوسري",
            balance = 1200.0
        )

        val withFooter = MessagingHelper.renderMessage(
            templateBody = "تذكير رصيد {name}: {balance} {currency}",
            mode = TemplateMode.VARIABLE,
            account = student,
            activity = org,
            channel = MessageChannel.WHATSAPP,
            includeOrgSignature = true
        )
        assertTrue(withFooter.startsWith("*إدارة مدارس المستقبل*\n"))
        assertTrue(withFooter.contains("0501234567 - 0114445566"))
        assertTrue(withFooter.contains("حي الياسمين - الرياض"))
        assertTrue(withFooter.contains("نسعد بخدمتكم"))

        val withoutFooter = MessagingHelper.renderMessage(
            templateBody = "تذكير رصيد {name}",
            mode = TemplateMode.VARIABLE,
            account = student,
            activity = org,
            channel = MessageChannel.SMS,
            includeOrgSignature = false
        )
        assertFalse(withoutFooter.contains("0501234567"))

        val inlinePhone = MessagingHelper.renderMessage(
            templateBody = "{businessName} - للتواصل {orgPhone}",
            mode = TemplateMode.VARIABLE,
            account = student,
            activity = org,
            channel = MessageChannel.WHATSAPP,
            includeOrgSignature = true
        )
        assertTrue(inlinePhone.contains("0501234567 - 0114445566"))
        assertFalse(inlinePhone.contains("────"))

        val waReport = MessagingHelper.buildPeriodReportWhatsAppText(
            activity = org,
            periodLabel = "هذا الشهر",
            profitLoss = ProfitLossSummary(
                salesTotal = 15000.0,
                cogsTotal = 3000.0,
                grossProfit = 12000.0,
                expensesTotal = 2000.0,
                netProfit = 10000.0,
                cashDrawerBalance = 8500.0,
                cardBankBalance = 1500.0
            ),
            receivables = 4200.0,
            payables = 900.0,
            inventoryValuation = InventoryValuationSummary(
                totalItemsCount = 12,
                totalCostValue = 5000.0,
                totalRetailValue = 8000.0,
                lowStockCount = 2
            ),
            belowThresholdCount = 3,
            thresholdPercent = 50.0,
            expiringCount = 0,
            expiryAlertDays = 90
        )
        assertTrue(waReport.contains("إدارة مدارس المستقبل"))
        assertTrue(waReport.contains("0501234567 - 0114445566"))
        assertTrue(waReport.contains("هذا الشهر"))
        assertTrue(waReport.contains("تحت حد السداد (50%): 3"))

        ActivityType.entries.forEach { actType ->
            val presets = actType.messagePresets(60.0)
            assertTrue(presets.size >= 3)
        }
        assertTrue(ActivityType.SCHOOL.messagePresets(60.0).any { it.balanceHint == "BELOW_THRESHOLD" && it.title.contains("60%") })
    }

    @Test
    fun systemFontAndPresetDetection_workCorrectly() {
        assertEquals(AppFontChoice.SYSTEM, AppFontChoice.fromCode("SYSTEM"))
        assertTrue(AppFontChoice.SYSTEM.titleAr.contains("النظام"))

        ActivityType.entries.forEach { actType ->
            UiConfigPreset.entries.forEach { preset ->
                val cfg = ActivityUiConfig.forPreset(preset, actType)
                assertEquals(preset, cfg.detectActivePreset(actType))
            }
        }

        val defaultConfig = ActivityUiConfig()
        assertEquals(UiConfigPreset.PRO_BALANCED, defaultConfig.detectActivePreset(ActivityType.GROCERY))

        val customTweaked = ActivityUiConfig.forPreset(UiConfigPreset.SIMPLE_EASY, ActivityType.GROCERY)
            .withPlacement(AppFeatureKey.DASH_WEEKLY_CHART, FeaturePlacement.VISIBLE)
        assertNull(customTweaked.detectActivePreset(ActivityType.GROCERY))
    }

    @Test
    fun globalLanguages_coverSixLocalesWithCorrectDirection() {
        assertEquals(6, AppLanguage.entries.size)
        assertTrue(AppLanguage.AR.isRtl)
        assertTrue(AppLanguage.UR.isRtl)
        assertFalse(AppLanguage.EN.isRtl)
        assertFalse(AppLanguage.FR.isRtl)
        assertFalse(AppLanguage.TR.isRtl)
        assertFalse(AppLanguage.ES.isRtl)
        assertEquals(AppLanguage.AR, AppLanguage.fromCode("unknown"))

        AppLanguage.entries.forEach { lang ->
            val s = L10n.strings(lang)
            assertEquals(lang, s.language)
            assertTrue(s.appName.isNotBlank())
            assertTrue(s.navDashboard.isNotBlank())
            assertTrue(s.treasuryByCurrency.isNotBlank())
            assertTrue(s.fxGainLossLabel.isNotBlank())
            assertTrue(s.trialBalance.isNotBlank())
            assertTrue(s.incomeStatement.isNotBlank())
            assertTrue(s.balanceSheet.isNotBlank())
            assertTrue(s.cashFlowStatement.isNotBlank())
            assertTrue(s.equityChangesStatement.isNotBlank())
        }
    }

    @Test
    fun decimalsToggleAndFxConversions_preserveAccountingPrecision() {
        // Explicit showDecimals parameter works cleanly for whole numbers vs fractions
        assertEquals("15,500 ر.ي", MoneyMath.formatMoney(15500.40, "ر.ي", showDecimals = false))
        assertEquals("15,501 ر.ي", MoneyMath.formatMoney(15500.60, "ر.ي", showDecimals = false))
        assertEquals("15,500.40 ر.ي", MoneyMath.formatMoney(15500.40, "ر.ي", showDecimals = true))

        // Yemeni Rial is the default base currency
        assertEquals("ر.ي", CurrencyCatalog.DEFAULT_BASE_CURRENCY)
        assertEquals(1.0, CurrencyCatalog.findPresetBySymbol("ر.ي")?.defaultRateToYemeniRial ?: 0.0, 0.0001)

        // Foreign <-> Base conversion using BigDecimal
        // 100 USD @ 530 YER = 53,000 YER
        assertEquals(53000.0, MoneyMath.convertForeignToBase(100.0, 530.0), 0.01)
        // 26,500 YER @ 530 = 50.00 USD
        assertEquals(50.0, MoneyMath.convertBaseToForeign(26500.0, 530.0), 0.01)

        // FX Gain/Loss on Customer Receipt:
        // Customer pays $100 @ 530 (53,000 base) to settle 50,000 base debt -> +3,000 FX Gain
        assertEquals(3000.0, MoneyMath.computeReceiptFxGainLoss(53000.0, 50000.0), 0.01)
        // FX Loss when rate drops: $100 @ 490 (49,000 base) settles 50,000 debt -> -1,000 FX Loss
        assertEquals(-1000.0, MoneyMath.computeReceiptFxGainLoss(49000.0, 50000.0), 0.01)

        // FX Gain/Loss on Supplier Payment:
        // Paying $100 @ 500 (50,000 cash out) settles 53,000 supplier payable -> +3,000 FX Gain
        assertEquals(3000.0, MoneyMath.computePaymentFxGainLoss(50000.0, 53000.0), 0.01)
    }

    @Test
    fun perActivityBranding_andOneClickGroupBroadcast_areDistinctAndAccurate() {
        val brandings = ActivityType.entries.map { it.branding() }
        assertEquals(5, brandings.map { it.primaryHex }.toSet().size)
        assertEquals(5, brandings.map { it.receiptTitle }.toSet().size)
        assertEquals(5, brandings.map { it.statementTitle }.toSet().size)
        assertEquals(5, brandings.map { it.comprehensiveReportTitle }.toSet().size)
        assertEquals(5, brandings.map { it.badgeTag }.toSet().size)

        val allTitles = ActivityType.entries.flatMap { actType ->
            val options = actType.groupBroadcastOptions(65.0)
            assertTrue("Missing broadcast options for $actType", options.size >= 2)
            options.map { it.title }
        }
        assertEquals(allTitles.size, allTitles.toSet().size)

        val pharm = ActivityProfileEntity(
            id = 5,
            businessName = "صيدلية الشفاء الحديثة",
            senderName = "صيدلية الشفاء",
            phoneNumbers = "777112233",
            currencySymbol = "ر.ي",
            activityType = ActivityType.PHARMACY.code
        )
        val recipients = listOf(
            AccountEntity(id = 1, activityId = 5, name = "خالد", phone = "777 000 111", balance = 1200.0),
            AccountEntity(id = 2, activityId = 5, name = "خالد مكرر", phone = "777000111", balance = 500.0),
            AccountEntity(id = 3, activityId = 5, name = "بدون هاتف", phone = "   ", balance = 300.0),
            AccountEntity(id = 4, activityId = 5, name = "سالم", phone = "+967-771-223-344", balance = 400.0)
        )
        val phones = MessagingHelper.buildGroupPhonesList(recipients)
        assertEquals(listOf("777000111", "+967771223344"), phones)

        val groupVarText = MessagingHelper.renderGroupBroadcastMessage(
            templateBody = "مرحباً {name} رصيدك {balance} {currency}",
            mode = TemplateMode.VARIABLE,
            recipients = recipients.take(2),
            activity = pharm,
            channel = MessageChannel.WHATSAPP,
            includeOrgSignature = true
        )
        assertTrue(groupVarText.contains("صيدلية الشفاء"))
        assertTrue(groupVarText.contains("مراجعينا الكرام"))
        assertTrue(groupVarText.contains("الرصيد المستحق بحسابكم"))
        assertTrue(groupVarText.contains("777112233"))
        assertFalse(groupVarText.contains("{name}"))
        assertFalse(groupVarText.contains("{balance}"))
    }
}
