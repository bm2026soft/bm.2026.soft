package com.example.domain

enum class AppFontChoice(
    val code: String,
    val titleAr: String,
    val subtitleAr: String
) {
    CAIRO("CAIRO", "القاهرة (Cairo)", "عصري ومتوازن وواضح للأرقام"),
    TAJAWAL("TAJAWAL", "تجوّل (Tajawal)", "ناعم وأنيق ومريح للعين"),
    IBM_PLEX("IBM_PLEX", "IBM العربي", "هندسي احترافي للتقارير والحسابات"),
    READEX("READEX", "ريدكس (Readex)", "خط كبير واضح للصغار والكبار"),
    SYSTEM("SYSTEM", "خط النظام الافتراضي", "خط الجهاز الرسمي السريع والواضح للجميع");

    companion object {
        fun fromCode(code: String?): AppFontChoice =
            entries.firstOrNull { it.code == code } ?: CAIRO
    }
}

enum class AppFontScale(
    val scale: Float,
    val titleAr: String
) {
    SMALL(0.92f, "صغير"),
    NORMAL(1.0f, "عادي"),
    LARGE(1.14f, "كبير"),
    XLARGE(1.26f, "كبير جداً");

    companion object {
        fun fromScale(value: Float): AppFontScale =
            entries.minByOrNull { kotlin.math.abs(it.scale - value) } ?: NORMAL
    }
}

enum class AppPaletteTheme(
    val code: String,
    val titleAr: String,
    val primaryHex: Long,
    val secondaryHex: Long
) {
    EMERALD("EMERALD", "زمردي هادئ", 0xFF047857, 0xFFD97706),
    ROYAL_BLUE("ROYAL_BLUE", "أزرق ملكي", 0xFF1D4ED8, 0xFF0891B2),
    TEAL_OCEAN("TEAL_OCEAN", "تركوازي مريح", 0xFF0F766E, 0xFFEA580C),
    WARM_AMBER("WARM_AMBER", "زيتوني دافئ", 0xFF3F6212, 0xFFB45309),
    INDIGO_NIGHT("INDIGO_NIGHT", "نيلي حديث", 0xFF4338CA, 0xFF0EA5E9),
    ROSE_BERRY("ROSE_BERRY", "عنابي عصري", 0xFFBE185D, 0xFFD97706),
    MIDNIGHT_SLATE("MIDNIGHT_SLATE", "رمادي فحمي", 0xFF334155, 0xFF0D9488),
    CRIMSON_RUBY("CRIMSON_RUBY", "ياقوتي فاخر", 0xFFB91C1C, 0xFFF59E0B),
    VIOLET_LUXE("VIOLET_LUXE", "بنفسجي أنيق", 0xFF6D28D9, 0xFF10B981),
    CYAN_SKY("CYAN_SKY", "سماوي مشرق", 0xFF0369A1, 0xFF14B8A6);

    companion object {
        fun fromCode(code: String?): AppPaletteTheme =
            entries.firstOrNull { it.code == code } ?: EMERALD
    }
}

enum class PdfColorTheme(
    val code: String,
    val titleAr: String,
    val headerArgb: Long,
    val tintArgb: Long
) {
    ACTIVITY_DEFAULT("ACTIVITY_DEFAULT", "لون النشاط الافتراضي", 0xFF0F766E, 0xFFF1F5F9),
    CLASSIC_NAVY("CLASSIC_NAVY", "كحلي رسمي", 0xFF1E3A8A, 0xFFEFF6FF),
    EMERALD_EXECUTIVE("EMERALD_EXECUTIVE", "زمردي تنفيذي", 0xFF047857, 0xFFECFDF5),
    ROYAL_PURPLE("ROYAL_PURPLE", "بنفسجي ملكي", 0xFF6D28D9, 0xFFF5F3FF),
    BURGUNDY_GOLD("BURGUNDY_GOLD", "عنابي فاخر", 0xFF9F1239, 0xFFFFF1F2),
    TEAL_MODERN("TEAL_MODERN", "تركوازي عصري", 0xFF0F766E, 0xFFF0FDFA),
    MONOCHROME_INK("MONOCHROME_INK", "أسود وأبيض للطباعة", 0xFF1E293B, 0xFFF1F5F9);

    companion object {
        fun fromCode(code: String?): PdfColorTheme =
            entries.firstOrNull { it.code == code } ?: ACTIVITY_DEFAULT
    }
}

enum class AppSectionKey(val code: String, val titleAr: String) {
    DASHBOARD("DASHBOARD", "الرئيسية"),
    POS("POS", "البيع والفواتير"),
    ACCOUNTS("ACCOUNTS", "العملاء والموردون"),
    INVENTORY("INVENTORY", "المخزون والمنتجات"),
    EXPENSES("EXPENSES", "المصروفات والمسحوبات"),
    REPORTS("REPORTS", "التقارير والأرباح"),
    MESSAGING("MESSAGING", "الرسائل والتنبيهات"),
    ABOUT("ABOUT", "عن التطبيق والدليل");

    companion object {
        fun fromCode(code: String): AppSectionKey? =
            entries.firstOrNull { it.code == code }
    }
}

enum class FeaturePlacement(val code: String, val titleAr: String) {
    VISIBLE("VISIBLE", "ظاهر بالشاشة"),
    HIDDEN_MENU("HIDDEN_MENU", "القائمة المخفية ⋮"),
    HIDDEN("HIDDEN", "مخفي تماماً");

    companion object {
        fun fromCode(code: String?): FeaturePlacement =
            entries.firstOrNull { it.code == code } ?: VISIBLE
    }
}

enum class FeatureCategory(val titleAr: String) {
    TABS("الأقسام والشاشات الرئيسية"),
    DASHBOARD("شاشة الرئيسية"),
    POS("نقطة البيع والفواتير"),
    ACCOUNTS("العملاء والموردين والسندات"),
    INVENTORY("المخزون والمنتجات"),
    REPORTS_MESSAGING("التقارير والمراسلات")
}

enum class AppFeatureKey(
    val code: String,
    val titleAr: String,
    val category: FeatureCategory,
    val supportsHiddenMenuOption: Boolean = false,
    val defaultPlacement: FeaturePlacement = FeaturePlacement.VISIBLE
) {
    // Main Screens / Tabs
    TAB_POS("TAB_POS", "شاشة البيع والفواتير", FeatureCategory.TABS),
    TAB_ACCOUNTS("TAB_ACCOUNTS", "شاشة العملاء والموردين", FeatureCategory.TABS),
    TAB_INVENTORY("TAB_INVENTORY", "شاشة المخزون / الرسوم", FeatureCategory.TABS),
    TAB_REPORTS("TAB_REPORTS", "شاشة التقارير والأرباح", FeatureCategory.TABS),
    TAB_EXPENSES("TAB_EXPENSES", "شاشة المصروفات والمسحوبات", FeatureCategory.TABS),
    TAB_MESSAGING("TAB_MESSAGING", "شاشة الرسائل الذكية", FeatureCategory.TABS),
    TAB_ABOUT("TAB_ABOUT", "شاشة حول التطبيق والدليل", FeatureCategory.TABS),

    // Dashboard Cards & Shortcuts
    DASH_HERO_BALANCE("DASH_HERO_BALANCE", "بطاقة الخزينة وصافي الربح", FeatureCategory.DASHBOARD),
    DASH_QUICK_ACTIONS("DASH_QUICK_ACTIONS", "أزرار الاختصارات السريعة", FeatureCategory.DASHBOARD),
    DASH_KPI_CARDS("DASH_KPI_CARDS", "بطاقات مؤشرات اليوم", FeatureCategory.DASHBOARD),
    DASH_BALANCES_HUB("DASH_BALANCES_HUB", "ملخص أرصدة العملاء والموردين", FeatureCategory.DASHBOARD),
    DASH_SCHOOL_THRESHOLD("DASH_SCHOOL_THRESHOLD", "متابعة الأقساط والحد الثابت", FeatureCategory.DASHBOARD),
    DASH_WEEKLY_CHART("DASH_WEEKLY_CHART", "الرسم البياني للأسبوع", FeatureCategory.DASHBOARD),
    DASH_EXPIRY_RADAR("DASH_EXPIRY_RADAR", "رادار انتهاء الصلاحية", FeatureCategory.DASHBOARD),
    DASH_LOW_STOCK("DASH_LOW_STOCK", "تنبيه انخفاض المخزون", FeatureCategory.DASHBOARD),
    DASH_OVERDUE_ALERTS("DASH_OVERDUE_ALERTS", "تنبيهات الاشتراكات والديون", FeatureCategory.DASHBOARD),
    DASH_SHIFT_CLOSING("DASH_SHIFT_CLOSING", "إقفال الوردية اليومي", FeatureCategory.DASHBOARD, supportsHiddenMenuOption = true),

    // POS Controls
    POS_INVOICE_MODES("POS_INVOICE_MODES", "المشتريات والتالف وعروض الأسعار", FeatureCategory.POS, supportsHiddenMenuOption = true),
    POS_FAVORITES("POS_FAVORITES", "شريط الأصناف المفضلة", FeatureCategory.POS),
    POS_BARCODE_SCAN("POS_BARCODE_SCAN", "مسح الباركود بالكاميرا", FeatureCategory.POS, supportsHiddenMenuOption = true),
    POS_HOLD_CART("POS_HOLD_CART", "تعليق الفواتير", FeatureCategory.POS, supportsHiddenMenuOption = true),
    POS_WEIGHT_TOOLS("POS_WEIGHT_TOOLS", "حاسبة الوزن والأوزان السريعة", FeatureCategory.POS),
    POS_DISCOUNT_VAT("POS_DISCOUNT_VAT", "إظهار تفاصيل الضريبة والعملة الموازية", FeatureCategory.POS),

    // Accounts & Vouchers
    ACC_SUPPLIERS_TAB("ACC_SUPPLIERS_TAB", "تبويب الموردين", FeatureCategory.ACCOUNTS),
    ACC_VOUCHERS_TAB("ACC_VOUCHERS_TAB", "تبويب سندات القبض والصرف", FeatureCategory.ACCOUNTS),
    ACC_SUMMARY_CARD("ACC_SUMMARY_CARD", "شريط ملخص الأرصدة وتقرير PDF", FeatureCategory.ACCOUNTS, supportsHiddenMenuOption = true),
    ACC_PAYMENT_PROGRESS("ACC_PAYMENT_PROGRESS", "شريط نسبة السداد والحد الثابت", FeatureCategory.ACCOUNTS),
    ACC_BATCH_BILLING("ACC_BATCH_BILLING", "قيد الرسوم الجماعي", FeatureCategory.ACCOUNTS, supportsHiddenMenuOption = true, defaultPlacement = FeaturePlacement.HIDDEN_MENU),
    ACC_QUICK_WHATSAPP("ACC_QUICK_WHATSAPP", "زر رسالة واتساب السريع", FeatureCategory.ACCOUNTS),

    // Inventory
    INV_QUICK_TOOLS("INV_QUICK_TOOLS", "الجرد السريع وطلبات الشراء", FeatureCategory.INVENTORY, supportsHiddenMenuOption = true, defaultPlacement = FeaturePlacement.HIDDEN_MENU),
    INV_PDF_TOOLS("INV_PDF_TOOLS", "ملصقات الباركود وتقرير الصلاحية PDF", FeatureCategory.INVENTORY, supportsHiddenMenuOption = true, defaultPlacement = FeaturePlacement.HIDDEN_MENU),
    INV_COST_WHOLESALE("INV_COST_WHOLESALE", "إظهار سعر التكلفة والجملة", FeatureCategory.INVENTORY),
    INV_EXPIRY_FIELDS("INV_EXPIRY_FIELDS", "حقول الصلاحية والتشغيلة", FeatureCategory.INVENTORY),
    INV_SECONDARY_UNITS("INV_SECONDARY_UNITS", "الوحدات الثانوية (كرتون/شد)", FeatureCategory.INVENTORY),

    // Reports & Messaging
    REP_PROFIT_LOSS("REP_PROFIT_LOSS", "قائمة الأرباح والخسائر والمقارنة", FeatureCategory.REPORTS_MESSAGING),
    REP_BALANCES_INSTALLMENTS("REP_BALANCES_INSTALLMENTS", "تقارير الأرصدة والأقساط", FeatureCategory.REPORTS_MESSAGING),
    REP_CASH_SHIFTS("REP_CASH_SHIFTS", "مطابقة الصندوق والورديات", FeatureCategory.REPORTS_MESSAGING),
    REP_AUDIT_LOG("REP_AUDIT_LOG", "سجل التدقيق والمراجعة", FeatureCategory.REPORTS_MESSAGING, supportsHiddenMenuOption = true, defaultPlacement = FeaturePlacement.HIDDEN_MENU),
    MSG_BULK_SEND("MSG_BULK_SEND", "الإرسال الجماعي للرسائل", FeatureCategory.REPORTS_MESSAGING),
    MSG_HISTORY("MSG_HISTORY", "سجل الرسائل المرسلة", FeatureCategory.REPORTS_MESSAGING)
}

enum class HiddenMenuShortcut(
    val code: String,
    val titleAr: String,
    val targetSection: AppSectionKey? = null
) {
    OPEN_POS("OPEN_POS", "فاتورة بيع جديدة", AppSectionKey.POS),
    OPEN_ACCOUNTS("OPEN_ACCOUNTS", "العملاء والأرصدة", AppSectionKey.ACCOUNTS),
    OPEN_INVENTORY("OPEN_INVENTORY", "المخزون والمنتجات", AppSectionKey.INVENTORY),
    OPEN_EXPENSES("OPEN_EXPENSES", "تسجيل مصروف سريع", AppSectionKey.EXPENSES),
    OPEN_REPORTS("OPEN_REPORTS", "التقارير والأرباح", AppSectionKey.REPORTS),
    OPEN_MESSAGING("OPEN_MESSAGING", "رسائل واتساب و SMS", AppSectionKey.MESSAGING),
    OPEN_SETTINGS("OPEN_SETTINGS", "إعدادات النشاط والظهور", null),
    EXPORT_BALANCES_PDF("EXPORT_BALANCES_PDF", "تصدير أرصدة العملاء PDF", null),
    EXPORT_EXPIRING_PDF("EXPORT_EXPIRING_PDF", "تصدير تقرير الصلاحية PDF", null),
    EXPORT_BACKUP("EXPORT_BACKUP", "نسخة احتياطية سريعة", null),
    CLOSE_SHIFT("CLOSE_SHIFT", "إقفال الوردية اليومية", null);

    companion object {
        fun fromCode(code: String): HiddenMenuShortcut? =
            entries.firstOrNull { it.code == code }
    }
}

enum class HomeTileGroup(
    val code: String,
    val titleAr: String,
    val subtitleAr: String,
    val order: Int
) {
    QUICK_OPS("QUICK_OPS", "العمليات السريعة", "البيع والشراء والسندات والمصروفات اليومية", 1),
    DEBTS_ACCOUNTS("DEBTS_ACCOUNTS", "الديون والحسابات", "متابعة ما لك عند العملاء وما عليك للموردين", 2),
    LOGS_LEDGER("LOGS_LEDGER", "السجلات وكشوف الحركة", "أرشيف الفواتير والتسديدات والمشتريات والمصاريف", 3),
    STOCK_REPORTS("STOCK_REPORTS", "المخزون والتقارير المالية", "الجرد والأرباح وميزان المراجعة والقوائم", 4),
    COMM_SYSTEM("COMM_SYSTEM", "التواصل والحماية والإعدادات", "المراسلات والنسخ الاحتياطي وتخصيص التطبيق", 5);

    companion object {
        val orderedEntries: List<HomeTileGroup>
            get() = entries.sortedBy { it.order }
    }
}

enum class HomeTileKey(
    val code: String,
    val defaultTitleAr: String,
    val order: Int,
    val group: HomeTileGroup
) {
    NEW_SALE("NEW_SALE", "فاتورة بيع", 1, HomeTileGroup.QUICK_OPS),
    NEW_PURCHASE("NEW_PURCHASE", "فاتورة شراء", 2, HomeTileGroup.QUICK_OPS),
    DEBT_SETTLEMENT("DEBT_SETTLEMENT", "تسديد / سند", 3, HomeTileGroup.QUICK_OPS),
    CASH_EXPENSE("CASH_EXPENSE", "مصروف نقدي", 4, HomeTileGroup.QUICK_OPS),
    RECEIVABLES_DUE("RECEIVABLES_DUE", "دين لك (العملاء)", 5, HomeTileGroup.DEBTS_ACCOUNTS),
    PAYABLES_DUE("PAYABLES_DUE", "دين عليك (الموردون)", 6, HomeTileGroup.DEBTS_ACCOUNTS),
    SUPPLIERS_STORES("SUPPLIERS_STORES", "المحلات والموردون", 7, HomeTileGroup.DEBTS_ACCOUNTS),
    OPERATIONS_LOG("OPERATIONS_LOG", "سجل العمليات", 8, HomeTileGroup.LOGS_LEDGER),
    CREDIT_PURCHASES_LOG("CREDIT_PURCHASES_LOG", "سجل المشتريات الآجلة", 9, HomeTileGroup.LOGS_LEDGER),
    PAYMENTS_LOG("PAYMENTS_LOG", "سجل التسديدات", 10, HomeTileGroup.LOGS_LEDGER),
    CASH_EXPENSES_LOG("CASH_EXPENSES_LOG", "سجل المصاريف النقدية", 11, HomeTileGroup.LOGS_LEDGER),
    INVENTORY("INVENTORY", "المخزون والأصناف", 12, HomeTileGroup.STOCK_REPORTS),
    REPORTS("REPORTS", "التقارير والميزان", 13, HomeTileGroup.STOCK_REPORTS),
    MESSAGING("MESSAGING", "المراسلات", 14, HomeTileGroup.COMM_SYSTEM),
    BACKUP("BACKUP", "النسخ الاحتياطي", 15, HomeTileGroup.COMM_SYSTEM),
    SETTINGS("SETTINGS", "الإعدادات", 16, HomeTileGroup.COMM_SYSTEM);

    companion object {
        val orderedEntries: List<HomeTileKey>
            get() = entries.sortedBy { it.order }

        fun fromCode(code: String): HomeTileKey? =
            entries.firstOrNull { it.code == code }
    }
}

enum class UiConfigPreset(val titleAr: String, val subtitleAr: String) {
    SIMPLE_EASY("الوضع السهل المبسط", "واجهة هادئة جداً للمستخدم اليومي مع إخفاء التعقيد داخل قائمة ⋮"),
    PRO_BALANCED("الوضع المتوازن الذكي", "أدوات النشاط الأساسية ظاهرة والأدوات المتقدمة في القائمة المخفية ⋮"),
    SHOW_ALL("الوضع الكامل (إظهار الكل)", "فتح جميع الشاشات والأزرار والحقول المتقدمة مباشرة")
}

data class ActivityUiConfig(
    val placements: Map<String, FeaturePlacement> = emptyMap(),
    val sectionHiddenShortcuts: Map<String, List<String>> = emptyMap(),
    val hiddenHomeTiles: Set<String> = emptySet(),
    val bottomBarTiles: List<String> = DEFAULT_BOTTOM_BAR_TILES,
    val pdfThemeCode: String = PdfColorTheme.ACTIVITY_DEFAULT.code
) {
    fun placementOf(feature: AppFeatureKey, activityType: ActivityType): FeaturePlacement {
        placements[feature.code]?.let { return it }
        return defaultPlacementFor(feature, activityType)
    }

    fun isVisibleOnScreen(feature: AppFeatureKey, activityType: ActivityType): Boolean =
        placementOf(feature, activityType) == FeaturePlacement.VISIBLE

    fun isInHiddenMenu(feature: AppFeatureKey, activityType: ActivityType): Boolean =
        placementOf(feature, activityType) == FeaturePlacement.HIDDEN_MENU

    fun isEnabledAnywhere(feature: AppFeatureKey, activityType: ActivityType): Boolean =
        placementOf(feature, activityType) != FeaturePlacement.HIDDEN

    fun withPlacement(feature: AppFeatureKey, placement: FeaturePlacement): ActivityUiConfig {
        val next = placements.toMutableMap()
        next[feature.code] = placement
        return copy(placements = next)
    }

    fun shortcutsForSection(section: AppSectionKey): List<HiddenMenuShortcut> =
        sectionHiddenShortcuts[section.code]
            .orEmpty()
            .mapNotNull { HiddenMenuShortcut.fromCode(it) }

    fun hasShortcutInSection(section: AppSectionKey, shortcut: HiddenMenuShortcut): Boolean =
        sectionHiddenShortcuts[section.code].orEmpty().contains(shortcut.code)

    fun toggleShortcutInSection(section: AppSectionKey, shortcut: HiddenMenuShortcut): ActivityUiConfig {
        val nextMap = sectionHiddenShortcuts.toMutableMap()
        val current = nextMap[section.code].orEmpty().toMutableList()
        if (current.contains(shortcut.code)) current.remove(shortcut.code) else current.add(shortcut.code)
        if (current.isEmpty()) nextMap.remove(section.code) else nextMap[section.code] = current
        return copy(sectionHiddenShortcuts = nextMap)
    }

    fun isHomeTileVisible(tile: HomeTileKey): Boolean =
        !hiddenHomeTiles.contains(tile.code)

    fun withHomeTileVisible(tile: HomeTileKey, visible: Boolean): ActivityUiConfig {
        val next = hiddenHomeTiles.toMutableSet()
        if (visible) next.remove(tile.code) else next.add(tile.code)
        return copy(hiddenHomeTiles = next)
    }

    fun toggleHomeTile(tile: HomeTileKey): ActivityUiConfig =
        withHomeTileVisible(tile, !isHomeTileVisible(tile))

    fun resolvedBottomBarTiles(): List<HomeTileKey> =
        bottomBarTiles.mapNotNull { HomeTileKey.fromCode(it) }.distinct()

    fun hasBottomBarTile(tile: HomeTileKey): Boolean =
        bottomBarTiles.contains(tile.code)

    fun toggleBottomBarTile(tile: HomeTileKey): ActivityUiConfig {
        val next = bottomBarTiles.toMutableList()
        if (next.contains(tile.code)) next.remove(tile.code) else next.add(tile.code)
        return copy(bottomBarTiles = next.distinct())
    }

    fun withDefaultBottomBar(): ActivityUiConfig =
        copy(bottomBarTiles = DEFAULT_BOTTOM_BAR_TILES)

    fun pdfColorTheme(): PdfColorTheme = PdfColorTheme.fromCode(pdfThemeCode)

    fun withPdfColorTheme(theme: PdfColorTheme): ActivityUiConfig =
        copy(pdfThemeCode = theme.code)

    fun toJson(): String {
        val placementsJson = placements.entries.joinToString(",") { (k, v) ->
            "\"${escapeJson(k)}\":\"${escapeJson(v.code)}\""
        }
        val shortcutsJson = sectionHiddenShortcuts.entries.joinToString(",") { (sec, list) ->
            val itemsJson = list.joinToString(",") { "\"${escapeJson(it)}\"" }
            "\"${escapeJson(sec)}\":[$itemsJson]"
        }
        val hiddenTilesJson = hiddenHomeTiles.sorted().joinToString(",") { "\"${escapeJson(it)}\"" }
        val bottomBarJson = bottomBarTiles.joinToString(",") { "\"${escapeJson(it)}\"" }
        return "{\"placements\":{$placementsJson},\"shortcuts\":{$shortcutsJson},\"hiddenTiles\":[$hiddenTilesJson],\"bottomBar\":[$bottomBarJson],\"pdfTheme\":\"${escapeJson(pdfThemeCode)}\"}"
    }

    fun detectActivePreset(activityType: ActivityType): UiConfigPreset? {
        return UiConfigPreset.entries.firstOrNull { preset ->
            val presetConfig = forPreset(preset, activityType)
            AppFeatureKey.entries.all { key ->
                placementOf(key, activityType) == presetConfig.placementOf(key, activityType)
            }
        }
    }

    companion object {
        val DEFAULT_BOTTOM_BAR_TILES = listOf(
            HomeTileKey.NEW_SALE.code,
            HomeTileKey.RECEIVABLES_DUE.code,
            HomeTileKey.DEBT_SETTLEMENT.code,
            HomeTileKey.CASH_EXPENSE.code,
            HomeTileKey.REPORTS.code
        )

        fun defaultPlacementFor(feature: AppFeatureKey, activityType: ActivityType): FeaturePlacement {
            return when (feature) {
                AppFeatureKey.DASH_SCHOOL_THRESHOLD ->
                    if (activityType == ActivityType.SCHOOL) FeaturePlacement.VISIBLE else FeaturePlacement.HIDDEN
                AppFeatureKey.DASH_EXPIRY_RADAR ->
                    if (activityType == ActivityType.SCHOOL || activityType == ActivityType.BOOKSTORE) FeaturePlacement.HIDDEN_MENU else FeaturePlacement.VISIBLE
                AppFeatureKey.POS_WEIGHT_TOOLS ->
                    if (activityType == ActivityType.GROCERY || activityType == ActivityType.GENERAL) FeaturePlacement.VISIBLE else FeaturePlacement.HIDDEN
                AppFeatureKey.POS_INVOICE_MODES -> FeaturePlacement.HIDDEN_MENU
                AppFeatureKey.POS_HOLD_CART -> FeaturePlacement.HIDDEN_MENU
                AppFeatureKey.ACC_BATCH_BILLING ->
                    if (activityType == ActivityType.SCHOOL) FeaturePlacement.VISIBLE else FeaturePlacement.HIDDEN_MENU
                AppFeatureKey.INV_EXPIRY_FIELDS ->
                    if (activityType == ActivityType.SCHOOL || activityType == ActivityType.BOOKSTORE) FeaturePlacement.HIDDEN else FeaturePlacement.VISIBLE
                else -> feature.defaultPlacement
            }
        }

        fun forPreset(preset: UiConfigPreset, activityType: ActivityType): ActivityUiConfig {
            return when (preset) {
                UiConfigPreset.SHOW_ALL -> ActivityUiConfig(
                    placements = AppFeatureKey.entries.associate { it.code to FeaturePlacement.VISIBLE }
                )
                UiConfigPreset.PRO_BALANCED -> ActivityUiConfig(
                    placements = AppFeatureKey.entries.associate { it.code to defaultPlacementFor(it, activityType) }
                )
                UiConfigPreset.SIMPLE_EASY -> {
                    val map = mutableMapOf<String, FeaturePlacement>()
                    AppFeatureKey.entries.forEach { f ->
                        map[f.code] = when (f) {
                            // Essential everyday screens & widgets only
                            AppFeatureKey.TAB_POS,
                            AppFeatureKey.TAB_ACCOUNTS,
                            AppFeatureKey.TAB_INVENTORY,
                            AppFeatureKey.TAB_REPORTS,
                            AppFeatureKey.TAB_EXPENSES,
                            AppFeatureKey.TAB_MESSAGING,
                            AppFeatureKey.TAB_ABOUT,
                            AppFeatureKey.DASH_HERO_BALANCE,
                            AppFeatureKey.DASH_QUICK_ACTIONS,
                            AppFeatureKey.DASH_KPI_CARDS,
                            AppFeatureKey.DASH_BALANCES_HUB,
                            AppFeatureKey.POS_FAVORITES,
                            AppFeatureKey.POS_BARCODE_SCAN,
                            AppFeatureKey.ACC_SUPPLIERS_TAB,
                            AppFeatureKey.ACC_VOUCHERS_TAB,
                            AppFeatureKey.ACC_QUICK_WHATSAPP,
                            AppFeatureKey.REP_PROFIT_LOSS,
                            AppFeatureKey.REP_BALANCES_INSTALLMENTS,
                            AppFeatureKey.MSG_BULK_SEND -> FeaturePlacement.VISIBLE

                            // Activity-critical alerts stay clear when relevant
                            AppFeatureKey.DASH_SCHOOL_THRESHOLD,
                            AppFeatureKey.ACC_PAYMENT_PROGRESS ->
                                if (activityType == ActivityType.SCHOOL) FeaturePlacement.VISIBLE else FeaturePlacement.HIDDEN

                            AppFeatureKey.DASH_EXPIRY_RADAR,
                            AppFeatureKey.INV_EXPIRY_FIELDS ->
                                if (activityType == ActivityType.PHARMACY || activityType == ActivityType.GROCERY) FeaturePlacement.VISIBLE else FeaturePlacement.HIDDEN

                            // Secondary tools neatly tucked into the Hidden Menu ⋮
                            AppFeatureKey.DASH_SHIFT_CLOSING,
                            AppFeatureKey.POS_INVOICE_MODES,
                            AppFeatureKey.POS_HOLD_CART,
                            AppFeatureKey.ACC_SUMMARY_CARD,
                            AppFeatureKey.ACC_BATCH_BILLING,
                            AppFeatureKey.INV_QUICK_TOOLS,
                            AppFeatureKey.INV_PDF_TOOLS,
                            AppFeatureKey.REP_AUDIT_LOG -> FeaturePlacement.HIDDEN_MENU

                            // Hide advanced technical widgets so screen stays spacious & calm
                            AppFeatureKey.DASH_WEEKLY_CHART,
                            AppFeatureKey.DASH_LOW_STOCK,
                            AppFeatureKey.DASH_OVERDUE_ALERTS,
                            AppFeatureKey.POS_WEIGHT_TOOLS,
                            AppFeatureKey.POS_DISCOUNT_VAT,
                            AppFeatureKey.INV_COST_WHOLESALE,
                            AppFeatureKey.INV_SECONDARY_UNITS,
                            AppFeatureKey.REP_CASH_SHIFTS,
                            AppFeatureKey.MSG_HISTORY -> FeaturePlacement.HIDDEN
                        }
                    }
                    ActivityUiConfig(placements = map)
                }
            }
        }

        private fun escapeJson(value: String): String =
            value.replace("\\", "\\\\").replace("\"", "\\\"")

        private fun unescapeJson(value: String): String =
            value.replace("\\\"", "\"").replace("\\\\", "\\")

        fun fromJson(json: String?, activityType: ActivityType): ActivityUiConfig {
            if (json.isNullOrBlank()) return ActivityUiConfig()
            return runCatching {
                val placements = mutableMapOf<String, FeaturePlacement>()
                val pBlockRegex = Regex("\"placements\"\\s*:\\s*\\{([^}]*)\\}")
                val pairRegex = Regex("\"([^\"]+)\"\\s*:\\s*\"([^\"]*)\"")
                pBlockRegex.find(json)?.groupValues?.getOrNull(1)?.let { pBody ->
                    pairRegex.findAll(pBody).forEach { m ->
                        val k = unescapeJson(m.groupValues[1])
                        val v = unescapeJson(m.groupValues[2])
                        placements[k] = FeaturePlacement.fromCode(v)
                    }
                }

                val shortcuts = mutableMapOf<String, List<String>>()
                val sBlockRegex = Regex("\"shortcuts\"\\s*:\\s*\\{([^}]*)\\}")
                val entryRegex = Regex("\"([^\"]+)\"\\s*:\\s*\\[([^\\]]*)\\]")
                val strRegex = Regex("\"([^\"]+)\"")
                sBlockRegex.find(json)?.groupValues?.getOrNull(1)?.let { sBody ->
                    entryRegex.findAll(sBody).forEach { m ->
                        val sec = unescapeJson(m.groupValues[1])
                        val items = strRegex.findAll(m.groupValues[2])
                            .map { unescapeJson(it.groupValues[1]) }
                            .filter { it.isNotBlank() }
                            .toList()
                        if (items.isNotEmpty()) shortcuts[sec] = items
                    }
                }

                val hiddenTiles = mutableSetOf<String>()
                val hBlockRegex = Regex("\"hiddenTiles\"\\s*:\\s*\\[([^\\]]*)\\]")
                hBlockRegex.find(json)?.groupValues?.getOrNull(1)?.let { hBody ->
                    strRegex.findAll(hBody)
                        .map { unescapeJson(it.groupValues[1]) }
                        .filter { it.isNotBlank() }
                        .forEach { hiddenTiles.add(it) }
                }

                val bBlockRegex = Regex("\"bottomBar\"\\s*:\\s*\\[([^\\]]*)\\]")
                val bottomBarMatch = bBlockRegex.find(json)
                val bottomBar = if (bottomBarMatch != null) {
                    strRegex.findAll(bottomBarMatch.groupValues[1])
                        .map { unescapeJson(it.groupValues[1]) }
                        .filter { it.isNotBlank() }
                        .toList()
                        .distinct()
                } else {
                    DEFAULT_BOTTOM_BAR_TILES
                }

                val pdfThemeRegex = Regex("\"pdfTheme\"\\s*:\\s*\"([^\"]*)\"")
                val pdfThemeCode = pdfThemeRegex.find(json)?.groupValues?.getOrNull(1)
                    ?.let { unescapeJson(it) }
                    ?.takeIf { it.isNotBlank() }
                    ?: PdfColorTheme.ACTIVITY_DEFAULT.code

                ActivityUiConfig(
                    placements = placements,
                    sectionHiddenShortcuts = shortcuts,
                    hiddenHomeTiles = hiddenTiles,
                    bottomBarTiles = bottomBar,
                    pdfThemeCode = pdfThemeCode
                )
            }.getOrDefault(ActivityUiConfig())
        }
    }
}
