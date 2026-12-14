package com.example.domain

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val isRtl: Boolean
) {
    AR("ar", "العربية", "Arabic", true),
    EN("en", "English", "English", false),
    FR("fr", "Français", "French", false),
    TR("tr", "Türkçe", "Turkish", false),
    UR("ur", "اردو", "Urdu", true),
    ES("es", "Español", "Spanish", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AR
    }
}

data class CurrencyPreset(
    val code: String,
    val symbol: String,
    val nameAr: String,
    val nameEn: String,
    val defaultRateToYemeniRial: Double
)

object CurrencyCatalog {
    const val DEFAULT_BASE_CURRENCY = "ر.ي"

    val presets = listOf(
        CurrencyPreset("YER", "ر.ي", "ريال يمني", "Yemeni Rial", 1.0),
        CurrencyPreset("SAR", "ر.س", "ريال سعودي", "Saudi Riyal", 140.0),
        CurrencyPreset("USD", "$", "دولار أمريكي", "US Dollar", 530.0),
        CurrencyPreset("AED", "د.إ", "درهم إماراتي", "UAE Dirham", 144.0),
        CurrencyPreset("EUR", "€", "يورو", "Euro", 570.0),
        CurrencyPreset("OMR", "ر.ع", "ريال عماني", "Omani Rial", 1375.0),
        CurrencyPreset("KWD", "د.ك", "دينار كويتي", "Kuwaiti Dinar", 1720.0),
        CurrencyPreset("EGP", "ج.م", "جنيه مصري", "Egyptian Pound", 10.6),
        CurrencyPreset("JOD", "د.أ", "دينار أردني", "Jordanian Dinar", 745.0),
        CurrencyPreset("TRY", "₺", "ليرة تركية", "Turkish Lira", 15.0)
    )

    fun findPresetBySymbol(symbol: String): CurrencyPreset? =
        presets.firstOrNull { it.symbol.equals(symbol.trim(), ignoreCase = true) }

    fun displayName(symbol: String, lang: AppLanguage): String {
        val preset = findPresetBySymbol(symbol)
        return when {
            preset != null && (lang == AppLanguage.AR || lang == AppLanguage.UR) -> preset.nameAr
            preset != null -> preset.nameEn
            else -> symbol
        }
    }
}
