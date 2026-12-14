package com.example.domain

enum class ActivityType(
    val code: String,
    val titleAr: String,
    val subtitleAr: String
) {
    GROCERY("GROCERY", "بقالة / خضار وفواكه", "يدعم الكسور (كجم/جم)، البيع السريع، الآجل، وتسجيل التالف"),
    PHARMACY("PHARMACY", "صيدلية", "يدعم تاريخ الانتهاء، رقم التشغيلة، ورادار الصلاحية 30/60/90 يوم"),
    BOOKSTORE("BOOKSTORE", "مكتبة وقرطاسية", "يدعم الخدمات (طباعة/تصوير) بدون خصم مخزون مع المنتجات"),
    SCHOOL("SCHOOL", "مدرسة / أكاديمية", "يحول العملاء إلى طلاب/أولياء أمور والمنتجات إلى رسوم وكتب وباصات"),
    GENERAL("GENERAL", "نشاط تجاري عام", "وضع تجاري مرن يناسب جميع المتاجر والمؤسسات");

    companion object {
        fun fromCode(code: String): ActivityType =
            entries.firstOrNull { it.code == code } ?: GENERAL
    }
}

data class ActivityLabels(
    val customersTabTitle: String,
    val customerSingular: String,
    val suppliersTabTitle: String,
    val supplierSingular: String,
    val itemsTitle: String,
    val itemSingular: String,
    val saleTitle: String,
    val purchaseTitle: String,
    val debtLabel: String,
    val overdueAlertTitle: String,
    val defaultUnit: String,
    val unitOptions: List<String>,
    val supportsFractionalQty: Boolean,
    val supportsExpiry: Boolean,
    val supportsServices: Boolean,
    val supportsSpoilage: Boolean,
    val defaultTemplateTitle: String,
    val defaultTemplateBody: String
)

fun ActivityType.labels(): ActivityLabels = when (this) {
    ActivityType.GROCERY -> ActivityLabels(
        customersTabTitle = "العملاء",
        customerSingular = "عميل",
        suppliersTabTitle = "الموردون",
        supplierSingular = "مورد",
        itemsTitle = "الأصناف والمخزون",
        itemSingular = "صنف",
        saleTitle = "فاتورة بيع",
        purchaseTitle = "فاتورة مشتريات",
        debtLabel = "الذمم المدينة (الآجل)",
        overdueAlertTitle = "ديون عملاء مستحقة",
        defaultUnit = "كجم",
        unitOptions = listOf("كجم", "جم", "حبة", "ربطة", "كرتون", "علبة"),
        supportsFractionalQty = true,
        supportsExpiry = true,
        supportsServices = false,
        supportsSpoilage = true,
        defaultTemplateTitle = "تذكير رصيد عميل",
        defaultTemplateBody = "السلام عليكم {name}، نود تذكيركم بالرصيد المستحق عليكم بقيمة {balance} {currency} حتى تاريخ {date}. نشكر لكم تعاملكم معنا."
    )
    ActivityType.PHARMACY -> ActivityLabels(
        customersTabTitle = "العملاء",
        customerSingular = "عميل",
        suppliersTabTitle = "شركات الأدوية والموردون",
        supplierSingular = "مورد",
        itemsTitle = "الأدوية والمستلزمات",
        itemSingular = "دواء / صنف",
        saleTitle = "فاتورة صرف / بيع",
        purchaseTitle = "فاتورة توريد أدوية",
        debtLabel = "ذمم العملاء (الآجل)",
        overdueAlertTitle = "رادار انتهاء الصلاحية",
        defaultUnit = "علبة",
        unitOptions = listOf("علبة", "شريط", "زجاجة", "أمبول", "قطعة"),
        supportsFractionalQty = false,
        supportsExpiry = true,
        supportsServices = false,
        supportsSpoilage = true,
        defaultTemplateTitle = "إشعار رصيد عميل",
        defaultTemplateBody = "السلام عليكم {name}، نذكركم بلطف بوجود رصيد مستحق بقيمة {balance} {currency} بتاريخ {date}. مع تمنياتنا لكم بدوام الصحة."
    )
    ActivityType.BOOKSTORE -> ActivityLabels(
        customersTabTitle = "العملاء",
        customerSingular = "عميل",
        suppliersTabTitle = "الموردون ودور النشر",
        supplierSingular = "مورد",
        itemsTitle = "المنتجات والخدمات",
        itemSingular = "صنف / خدمة",
        saleTitle = "فاتورة بيع / خدمة",
        purchaseTitle = "فاتورة مشتريات",
        debtLabel = "ذمم العملاء",
        overdueAlertTitle = "أصناف منخفضة المخزون",
        defaultUnit = "قطعة",
        unitOptions = listOf("قطعة", "نسخة", "ورقة", "مذكرة", "خدمة", "دستة"),
        supportsFractionalQty = false,
        supportsExpiry = false,
        supportsServices = true,
        supportsSpoilage = false,
        defaultTemplateTitle = "تذكير حساب عميل",
        defaultTemplateBody = "السلام عليكم {name}، نفيدكم بأن الرصيد المستحق على حسابكم هو {balance} {currency} حتى تاريخ {date}. شكراً لتعاملكم."
    )
    ActivityType.SCHOOL -> ActivityLabels(
        customersTabTitle = "الطلاب / أولياء الأمور",
        customerSingular = "طالب / ولي أمر",
        suppliersTabTitle = "الموردون والمقاولون",
        supplierSingular = "مورد",
        itemsTitle = "الرسوم الدراسية / الكتب / الباصات",
        itemSingular = "بند رسوم / كتاب",
        saleTitle = "قيد رسوم / فاتورة طالب",
        purchaseTitle = "فاتورة مشتريات / تجهيزات",
        debtLabel = "الأقساط والرسوم المتبقية",
        overdueAlertTitle = "أقساط دراسية متأخرة",
        defaultUnit = "قسط",
        unitOptions = listOf("قسط", "فصل", "سنة", "كتاب", "اشتراك شهري", "خدمة"),
        supportsFractionalQty = false,
        supportsExpiry = false,
        supportsServices = true,
        supportsSpoilage = false,
        defaultTemplateTitle = "تذكير قسط دراسي",
        defaultTemplateBody = "السلام عليكم ولي أمر الطالب/ة {name}، نود تذكيركم بأن الرسوم المتبقية المستحقة تبلغ {balance} {currency} حتى تاريخ {date}. يرجى التكرم بالسداد في أقرب وقت."
    )
    ActivityType.GENERAL -> ActivityLabels(
        customersTabTitle = "العملاء",
        customerSingular = "عميل",
        suppliersTabTitle = "الموردون",
        supplierSingular = "مورد",
        itemsTitle = "الأصناف والخدمات",
        itemSingular = "صنف",
        saleTitle = "فاتورة بيع",
        purchaseTitle = "فاتورة مشتريات",
        debtLabel = "الذمم المدينة (الآجل)",
        overdueAlertTitle = "حسابات مدينة للمتابعة",
        defaultUnit = "قطعة",
        unitOptions = listOf("قطعة", "كجم", "كرتون", "متر", "خدمة", "وحدة"),
        supportsFractionalQty = true,
        supportsExpiry = false,
        supportsServices = true,
        supportsSpoilage = false,
        defaultTemplateTitle = "تذكير برصيد مستحق",
        defaultTemplateBody = "السلام عليكم {name}، نذكركم بالرصيد المستحق عليكم بقيمة {balance} {currency} بتاريخ {date}. شاكرين حسن تعاونكم."
    )
}

data class QuickMessagePreset(
    val title: String,
    val mode: String,
    val partyHint: String,
    val balanceHint: String,
    val body: String
)

fun ActivityType.messagePresets(thresholdPercent: Double = 50.0): List<QuickMessagePreset> {
    val thresholdInt = thresholdPercent.toInt()
    val commonEnding = listOf(
        QuickMessagePreset(
            title = "شكر وتأكيد سداد",
            mode = "VARIABLE",
            partyHint = "CUSTOMER",
            balanceHint = "ALL",
            body = "السلام عليكم {name}، نشكركم على السداد. رصيدكم الحالي لدى {businessName} هو {balance} {currency} بتاريخ {date}."
        ),
        QuickMessagePreset(
            title = "مطابقة رصيد مورد",
            mode = "VARIABLE",
            partyHint = "SUPPLIER",
            balanceHint = "DEBTORS",
            body = "السلام عليكم {name}، نود مطابقة الرصيد المسجل لدينا بمبلغ {balance} {currency} حتى تاريخ {date}. نأمل التأكيد مشكورين."
        )
    )
    val specific = when (this) {
        ActivityType.GROCERY -> listOf(
            QuickMessagePreset(
                title = "تذكير حساب الآجل",
                mode = "VARIABLE",
                partyHint = "CUSTOMER",
                balanceHint = "DEBTORS",
                body = labels().defaultTemplateBody
            ),
            QuickMessagePreset(
                title = "عروض طازجة اليوم",
                mode = "UNIFIED",
                partyHint = "CUSTOMER",
                balanceHint = "ALL",
                body = "عروض اليوم الطازجة وصلت لدى {businessName}! خصومات خاصة على الخضار والفواكه والمواد الغذائية الأساسية. أهلاً بكم."
            )
        )
        ActivityType.PHARMACY -> listOf(
            QuickMessagePreset(
                title = "إشعار رصيد عميل",
                mode = "VARIABLE",
                partyHint = "CUSTOMER",
                balanceHint = "DEBTORS",
                body = labels().defaultTemplateBody
            ),
            QuickMessagePreset(
                title = "توفر دواء / وصفة",
                mode = "VARIABLE",
                partyHint = "CUSTOMER",
                balanceHint = "ALL",
                body = "السلام عليكم {name}، نود إعلامكم بتوفر طلبكم الدوائي حالياً في {businessName}. يسعدنا خدمتكم وتواصلكم."
            ),
            QuickMessagePreset(
                title = "تذكير تجديد وصفة شهرية",
                mode = "VARIABLE",
                partyHint = "CUSTOMER",
                balanceHint = "ALL",
                body = "السلام عليكم {name}، نذكركم بلطف بموعد صرف/تجديد علاجكم الشهري لدى {businessName}. مع تمنياتنا لكم بدوام الصحة."
            )
        )
        ActivityType.BOOKSTORE -> listOf(
            QuickMessagePreset(
                title = "تذكير رصيد عميل",
                mode = "VARIABLE",
                partyHint = "CUSTOMER",
                balanceHint = "DEBTORS",
                body = labels().defaultTemplateBody
            ),
            QuickMessagePreset(
                title = "جاهزية طلب طباعة/تجليد",
                mode = "VARIABLE",
                partyHint = "CUSTOMER",
                balanceHint = "ALL",
                body = "السلام عليكم {name}، طلبكم للطباعة والتجليد أصبح جاهزاً للاستلام من {businessName}. القيمة المستحقة: {balance} {currency}."
            ),
            QuickMessagePreset(
                title = "وصول كتب ومستلزمات",
                mode = "UNIFIED",
                partyHint = "CUSTOMER",
                balanceHint = "ALL",
                body = "تتوفر الآن تشكيلة جديدة من الكتب الدراسية والأدوات المكتبية في {businessName} مع خدمات الطباعة والتصوير الفورية."
            )
        )
        ActivityType.SCHOOL -> listOf(
            QuickMessagePreset(
                title = "تذكير تحت حد السداد (<$thresholdInt%)",
                mode = "VARIABLE",
                partyHint = "CUSTOMER",
                balanceHint = "BELOW_THRESHOLD",
                body = "السلام عليكم ولي أمر الطالب/ة {name}، نسبة السداد الحالية هي {paidPercent} (المسدد {paid} من {totalFees} {currency}) وهي أقل من الحد المطلوب ({threshold}). المتبقي: {balance} {currency}، يرجى المراجعة والسداد."
            ),
            QuickMessagePreset(
                title = "تذكير قسط دراسي عام",
                mode = "VARIABLE",
                partyHint = "CUSTOMER",
                balanceHint = "DEBTORS",
                body = labels().defaultTemplateBody
            ),
            QuickMessagePreset(
                title = "تنبيه انتهاء اشتراك الباص",
                mode = "VARIABLE",
                partyHint = "CUSTOMER",
                balanceHint = "ALL",
                body = "السلام عليكم ولي أمر الطالب/ة {name}، نود تذكيركم بقرب انتهاء اشتراك النقل المدرسي أو الرسوم الدورية. للمراجعة يرجى التواصل معنا."
            )
        )
        ActivityType.GENERAL -> listOf(
            QuickMessagePreset(
                title = "تذكير برصيد مستحق",
                mode = "VARIABLE",
                partyHint = "CUSTOMER",
                balanceHint = "DEBTORS",
                body = labels().defaultTemplateBody
            ),
            QuickMessagePreset(
                title = "عروض وخدمات مميزة",
                mode = "UNIFIED",
                partyHint = "CUSTOMER",
                balanceHint = "ALL",
                body = "يسر {businessName} دعوتكم للاستفادة من أحدث العروض والخدمات المتوفرة لدينا هذا الأسبوع. أهلاً بكم دائماً."
            )
        )
    }
    return specific + commonEnding
}

/**
 * Per-activity completely distinct visual & document identity across all 5 business types.
 * Zero shared titles/colors between GROCERY, PHARMACY, BOOKSTORE, SCHOOL, and GENERAL.
 */
data class ActivityBranding(
    val badgeTag: String,
    val primaryHex: String,
    val secondaryHex: String,
    val softTintHex: String,
    val receiptTitle: String,
    val purchaseReceiptTitle: String,
    val returnReceiptTitle: String,
    val quotationTitle: String,
    val statementTitle: String,
    val comprehensiveReportTitle: String,
    val balancesReportTitle: String,
    val receiptVoucherTitle: String,
    val paymentVoucherTitle: String,
    val counterpartyLabel: String,
    val inventorySectionTitle: String,
    val welcomeTagline: String
)

data class GroupBroadcastOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val partyFilter: String,
    val balanceFilter: String,
    val mode: String,
    val body: String
)

fun ActivityType.branding(): ActivityBranding = when (this) {
    ActivityType.GROCERY -> ActivityBranding(
        badgeTag = "سوق وتموين طازج",
        primaryHex = "#047857",
        secondaryHex = "#065F46",
        softTintHex = "#ECFDF5",
        receiptTitle = "إيصال مشتريات وسوبرماركت",
        purchaseReceiptTitle = "سند استلام توريد بضاعة",
        returnReceiptTitle = "إشعار مرتجع سلع تموينية",
        quotationTitle = "تسعيرة سلة مواد غذائية",
        statementTitle = "بيان مسحوبات وحساب العميل",
        comprehensiveReportTitle = "تقرير المبيعات اليومية والمخزون الطازج",
        balancesReportTitle = "كشف أرصدة الحسابات الجارية والآجل",
        receiptVoucherTitle = "سند قبض سداد حساب",
        paymentVoucherTitle = "سند صرف لمورد البضاعة",
        counterpartyLabel = "العميل / المشتري",
        inventorySectionTitle = "المخزون والمواد الغذائية والوزن",
        welcomeTagline = "حاسبة وزن سريعة، كسور دقيقة، وتحصيل آجل مرن"
    )
    ActivityType.PHARMACY -> ActivityBranding(
        badgeTag = "رعاية صيدلانية ودوائية",
        primaryHex = "#0F766E",
        secondaryHex = "#115E59",
        softTintHex = "#F0FDFA",
        receiptTitle = "إيصال صرف دواء ومستلزمات طبية",
        purchaseReceiptTitle = "فاتورة توريد مستودع أدوية",
        returnReceiptTitle = "إشعار استرجاع مستحضر دوائي",
        quotationTitle = "تسعيرة وصفة ومستلزمات طبية",
        statementTitle = "الملف المالي لحساب المريض / العميل",
        comprehensiveReportTitle = "التقرير الصيدلاني ورادار الصلاحية والتشغيلة",
        balancesReportTitle = "كشف الحسابات الدوائية وشركات الأدوية",
        receiptVoucherTitle = "سند استلام دفعة دوائية",
        paymentVoucherTitle = "سند سداد لشركة أدوية",
        counterpartyLabel = "المريض / العميل",
        inventorySectionTitle = "الأدوية والتشغيلات وتواريخ الصلاحية",
        welcomeTagline = "متابعة دقيقة للصلاحية، أرقام التشغيلات، والاسم العلمي"
    )
    ActivityType.BOOKSTORE -> ActivityBranding(
        badgeTag = "مكتبة وقرطاسية وخدمات",
        primaryHex = "#1D4ED8",
        secondaryHex = "#1E40AF",
        softTintHex = "#EFF6FF",
        receiptTitle = "إيصال قرطاسية وخدمات طباعة",
        purchaseReceiptTitle = "فاتورة تزويد كتب ومطبوعات",
        returnReceiptTitle = "إشعار مرتجع كتب وقرطاسية",
        quotationTitle = "عرض سعر طباعة وتجهيزات مكتبية",
        statementTitle = "كشف حساب المطبوعات والقرطاسية",
        comprehensiveReportTitle = "تقرير المبيعات المكتبية وخدمات الطباعة",
        balancesReportTitle = "كشف ذمم المكتبة ودور النشر",
        receiptVoucherTitle = "سند قبض حساب طباعة / كتب",
        paymentVoucherTitle = "سند دفع لدار نشر / مطبعة",
        counterpartyLabel = "العميل / المستفيد",
        inventorySectionTitle = "الكتب والأدوات وخدمات التصوير",
        welcomeTagline = "دمج سلس بين الكتب المخزنية وخدمات الطباعة الفورية"
    )
    ActivityType.SCHOOL -> ActivityBranding(
        badgeTag = "نظام مالي تعليمي وأكاديمي",
        primaryHex = "#1E3A8A",
        secondaryHex = "#312E81",
        softTintHex = "#EEF2FF",
        receiptTitle = "إيصال سداد رسوم وأقساط دراسية",
        purchaseReceiptTitle = "سند توريد مستلزمات وتجهيزات مدرسية",
        returnReceiptTitle = "إشعار تسوية / خصم رسوم طالب",
        quotationTitle = "بيان تقديري للرسوم والاشتراكات",
        statementTitle = "كشف الأقساط والرسوم المالية للطالب",
        comprehensiveReportTitle = "التقرير المالي للطلاب والأقساط والنقل",
        balancesReportTitle = "تقرير نسب سداد الطلاب والمتأخرات",
        receiptVoucherTitle = "سند قبض قسط / رسوم مدرسية",
        paymentVoucherTitle = "سند صرف / استرداد مصاريف",
        counterpartyLabel = "الطالب / ولي الأمر",
        inventorySectionTitle = "الرسوم والكتب واشتراكات الباص",
        welcomeTagline = "متابعة ذكية لنسب السداد، الأقساط الجماعية، واشتراكات النقل"
    )
    ActivityType.GENERAL -> ActivityBranding(
        badgeTag = "إدارة تجارية شاملة",
        primaryHex = "#334155",
        secondaryHex = "#1E293B",
        softTintHex = "#F8FAFC",
        receiptTitle = "فاتورة مبيعات تجارية معتمدة",
        purchaseReceiptTitle = "فاتورة مشتريات وتوريد مخزني",
        returnReceiptTitle = "إشعار دائن بمرتجع مبيعات",
        quotationTitle = "عرض أسعار تجاري رسمي",
        statementTitle = "كشف حساب تجاري تفصيلي",
        comprehensiveReportTitle = "التقرير المالي والتجاري العام",
        balancesReportTitle = "كشف أرصدة العملاء والموردين",
        receiptVoucherTitle = "سند قبض نقدي / بنكي",
        paymentVoucherTitle = "سند صرف لمورد / حساب",
        counterpartyLabel = "العميل / الحساب",
        inventorySectionTitle = "المستودع والأصناف والخدمات",
        welcomeTagline = "قيد مزدوج آلي، تعدد عملات، وتقارير مالية معتمدة"
    )
}

fun ActivityType.groupBroadcastOptions(thresholdPercent: Double = 50.0): List<GroupBroadcastOption> {
    val pctInt = thresholdPercent.toInt()
    return when (this) {
        ActivityType.GROCERY -> listOf(
            GroupBroadcastOption(
                id = "GROCERY_DEBTORS",
                title = "تذكير جميع عملاء الآجل",
                subtitle = "إرسال دفعة واحدة لكل من عليه رصيد مستحق",
                partyFilter = "CUSTOMER",
                balanceFilter = "DEBTORS",
                mode = "VARIABLE",
                body = "السلام عليكم {name}، نذكركم برصيد حسابكم لدى {businessName} البالغ {balance} {currency} حتى تاريخ {date}. أهلاً بكم دائماً."
            ),
            GroupBroadcastOption(
                id = "GROCERY_OFFERS",
                title = "بث عروض اليوم للجميع",
                subtitle = "إعلان جماعي موحد لكافة عملاء البقالة",
                partyFilter = "CUSTOMER",
                balanceFilter = "ALL",
                mode = "UNIFIED",
                body = "عروض اليوم الطازجة من {businessName}! خصومات مميزة على الخضار والفواكه والمواد الغذائية. يسعدنا تشريفكم اليوم."
            )
        )
        ActivityType.PHARMACY -> listOf(
            GroupBroadcastOption(
                id = "PHARMACY_DEBTORS",
                title = "تذكير حسابات العملاء الآجلة",
                subtitle = "إرسال إشعار لطيف للمرضى ذوي الرصيد المستحق",
                partyFilter = "CUSTOMER",
                balanceFilter = "DEBTORS",
                mode = "VARIABLE",
                body = "السلام عليكم {name}، نود تذكيركم بلطف بالرصيد المستحق لدى {businessName} بقيمة {balance} {currency}. مع أطيب التمنيات بدوام الصحة."
            ),
            GroupBroadcastOption(
                id = "PHARMACY_RX_ALL",
                title = "تذكير تجديد الوصفات الشهرية",
                subtitle = "تنبيه جماعي بموعد صرف العلاجات الشهرية",
                partyFilter = "CUSTOMER",
                balanceFilter = "ALL",
                mode = "UNIFIED",
                body = "تحية طيبة من {businessName}، نذكركم بموعد تجديد وصفاتكم الدوائية الشهرية وتوفر كافة المستلزمات الطبية. دمتم بصحة وعافية."
            )
        )
        ActivityType.BOOKSTORE -> listOf(
            GroupBroadcastOption(
                id = "BOOK_DEBTORS",
                title = "مطالبة أرصدة الطباعة والكتب",
                subtitle = "تذكير عملاء الآجل بمستحقاتهم المالية",
                partyFilter = "CUSTOMER",
                balanceFilter = "DEBTORS",
                mode = "VARIABLE",
                body = "السلام عليكم {name}، نفيدكم بوجود رصيد مستحق لحسابكم في {businessName} بقيمة {balance} {currency} حتى {date}. شكراً لتعاملكم."
            ),
            GroupBroadcastOption(
                id = "BOOK_NEW_ARRIVALS",
                title = "بث وصول الكتب والطباعة",
                subtitle = "رسالة جماعية موحدة لجميع عملاء المكتبة",
                partyFilter = "CUSTOMER",
                balanceFilter = "ALL",
                mode = "UNIFIED",
                body = "تتوفر الآن في {businessName} أحدث الملازم والكتب والقرطاسية مع خدمات الطباعة والتغليف السريع. نرحب بكم!"
            )
        )
        ActivityType.SCHOOL -> listOf(
            GroupBroadcastOption(
                id = "SCHOOL_BELOW_THRESHOLD",
                title = "تذكير الطلاب دون حد السداد (<$pctInt%)",
                subtitle = "إرسال جماعي لأولياء الأمور المتأخرين عن الحد المحدد",
                partyFilter = "CUSTOMER",
                balanceFilter = "BELOW_THRESHOLD",
                mode = "VARIABLE",
                body = "السلام عليكم ولي أمر الطالب/ة {name}، نسبة السداد الحالية هي {paidPercent} والمتبقي {balance} {currency} من أصل {totalFees} {currency} (الحد المطلوب {threshold}). نأمل المراجعة."
            ),
            GroupBroadcastOption(
                id = "SCHOOL_ALL_PARENTS",
                title = "تعميم جماعي لجميع أولياء الأمور",
                subtitle = "إشعار مدرسي موحد لكل الطلاب وأولياء الأمور",
                partyFilter = "CUSTOMER",
                balanceFilter = "ALL",
                mode = "UNIFIED",
                body = "إشعار هام من إدارة {businessName}: نأمل من أولياء الأمور متابعة الأقساط واشتراكات النقل المدرسي. نسعد بتواصلكم معنا."
            )
        )
        ActivityType.GENERAL -> listOf(
            GroupBroadcastOption(
                id = "GEN_DEBTORS",
                title = "تذكير جميع العملاء المدينين",
                subtitle = "إرسال فوري لكل حساب عليه رصيد مستحق",
                partyFilter = "CUSTOMER",
                balanceFilter = "DEBTORS",
                mode = "VARIABLE",
                body = "السلام عليكم {name}، نذكركم بالرصيد المستحق لحسابكم لدى {businessName} بمبلغ {balance} {currency} بتاريخ {date}. شاكرين تعاونكم."
            ),
            GroupBroadcastOption(
                id = "GEN_ANNOUNCEMENT",
                title = "إعلان جماعي لكافة العملاء",
                subtitle = "رسالة ترويجية أو إشعار موحد لجميع العملاء",
                partyFilter = "CUSTOMER",
                balanceFilter = "ALL",
                mode = "UNIFIED",
                body = "يسر {businessName} إبلاغكم بأحدث العروض والخدمات المتوفرة لدينا. أهلاً وسهلاً بكم في أي وقت."
            )
        )
    }
}

