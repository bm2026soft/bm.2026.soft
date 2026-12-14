package com.example

import com.example.domain.ActivityType
import com.example.domain.ActivityUiConfig
import com.example.domain.AppFeatureKey
import com.example.domain.AppPaletteTheme
import com.example.domain.AppSectionKey
import com.example.domain.FeaturePlacement
import com.example.domain.HiddenMenuShortcut
import com.example.domain.HomeTileGroup
import com.example.domain.HomeTileKey
import com.example.domain.MoneyMath
import com.example.domain.PdfColorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class HomeConfigAndDateFilterTest {

    @Test
    fun homeTiles_orderedAndVisibilityToggleRoundTrip() {
        val ordered = HomeTileKey.orderedEntries
        assertEquals(16, ordered.size)
        assertEquals(HomeTileKey.NEW_SALE, ordered.first())
        assertEquals(HomeTileKey.SETTINGS, ordered.last())

        val initial = ActivityUiConfig()
        assertTrue(ordered.all { initial.isHomeTileVisible(it) })

        val hiddenSome = initial
            .withHomeTileVisible(HomeTileKey.CASH_EXPENSE, false)
            .toggleHomeTile(HomeTileKey.REPORTS)
            .withPlacement(AppFeatureKey.POS_WEIGHT_TOOLS, FeaturePlacement.HIDDEN)
            .toggleShortcutInSection(AppSectionKey.POS, HiddenMenuShortcut.OPEN_SETTINGS)

        assertFalse(hiddenSome.isHomeTileVisible(HomeTileKey.CASH_EXPENSE))
        assertFalse(hiddenSome.isHomeTileVisible(HomeTileKey.REPORTS))
        assertTrue(hiddenSome.isHomeTileVisible(HomeTileKey.NEW_SALE))

        val json = hiddenSome.toJson()
        val parsed = ActivityUiConfig.fromJson(json, ActivityType.GROCERY)

        assertFalse(parsed.isHomeTileVisible(HomeTileKey.CASH_EXPENSE))
        assertFalse(parsed.isHomeTileVisible(HomeTileKey.REPORTS))
        assertTrue(parsed.isHomeTileVisible(HomeTileKey.NEW_SALE))
        assertEquals(FeaturePlacement.HIDDEN, parsed.placementOf(AppFeatureKey.POS_WEIGHT_TOOLS, ActivityType.GROCERY))
        assertTrue(parsed.hasShortcutInSection(AppSectionKey.POS, HiddenMenuShortcut.OPEN_SETTINGS))

        val restoredAll = parsed.copy(hiddenHomeTiles = emptySet())
        assertTrue(ordered.all { restoredAll.isHomeTileVisible(it) })
    }

    @Test
    fun homeTileGroups_coverAllSixteenTilesCleanly() {
        val groups = HomeTileGroup.orderedEntries
        assertEquals(5, groups.size)
        val groupedCount = groups.sumOf { g -> HomeTileKey.orderedEntries.count { it.group == g } }
        assertEquals(HomeTileKey.entries.size, groupedCount)
        assertTrue(groups.all { g -> HomeTileKey.orderedEntries.any { it.group == g } })
    }

    @Test
    fun bottomBarAndPdfTheme_persistThroughJsonIncludingEmptyBottomBar() {
        val base = ActivityUiConfig()
        assertTrue(base.resolvedBottomBarTiles().isNotEmpty())
        assertEquals(PdfColorTheme.ACTIVITY_DEFAULT, base.pdfColorTheme())

        val customized = base
            .toggleBottomBarTile(HomeTileKey.OPERATIONS_LOG)
            .withPdfColorTheme(PdfColorTheme.ROYAL_PURPLE)

        assertTrue(customized.hasBottomBarTile(HomeTileKey.OPERATIONS_LOG))
        val parsedCustom = ActivityUiConfig.fromJson(customized.toJson(), ActivityType.GENERAL)
        assertTrue(parsedCustom.hasBottomBarTile(HomeTileKey.OPERATIONS_LOG))
        assertEquals(PdfColorTheme.ROYAL_PURPLE, parsedCustom.pdfColorTheme())

        val clearedBar = base.copy(bottomBarTiles = emptyList())
        val parsedCleared = ActivityUiConfig.fromJson(clearedBar.toJson(), ActivityType.GENERAL)
        assertTrue(parsedCleared.resolvedBottomBarTiles().isEmpty())

        val restoredBar = parsedCleared.withDefaultBottomBar()
        assertEquals(ActivityUiConfig.DEFAULT_BOTTOM_BAR_TILES.size, restoredBar.resolvedBottomBarTiles().size)
    }

    @Test
    fun appPalettesAndPdfThemes_allCodesResolveProperly() {
        assertEquals(10, AppPaletteTheme.entries.size)
        assertEquals(7, PdfColorTheme.entries.size)
        AppPaletteTheme.entries.forEach { pal ->
            assertEquals(pal, AppPaletteTheme.fromCode(pal.code))
        }
        PdfColorTheme.entries.forEach { pt ->
            assertEquals(pt, PdfColorTheme.fromCode(pt.code))
        }
        assertEquals(AppPaletteTheme.EMERALD, AppPaletteTheme.fromCode("UNKNOWN"))
        assertEquals(PdfColorTheme.ACTIVITY_DEFAULT, PdfColorTheme.fromCode("UNKNOWN"))
    }

    @Test
    fun dateBounds_startOfYearAndCustomRange_areAccurate() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 15, 14, 32, 10)
            set(Calendar.MILLISECOND, 450)
        }
        val sampleMillis = cal.timeInMillis

        val dayStart = MoneyMath.startOfDayMillis(sampleMillis)
        val dayEnd = MoneyMath.endOfDayMillis(sampleMillis)

        assertTrue(dayStart <= sampleMillis)
        assertTrue(sampleMillis <= dayEnd)
        assertEquals(24L * 60L * 60L * 1000L - 1L, dayEnd - dayStart)

        val calEnd = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 20, 9, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val rangeStart = MoneyMath.startOfDayMillis(minOf(sampleMillis, calEnd.timeInMillis))
        val rangeEnd = MoneyMath.endOfDayMillis(maxOf(sampleMillis, calEnd.timeInMillis))
        assertTrue(rangeStart < rangeEnd)
        assertTrue(sampleMillis in rangeStart..rangeEnd)
        assertTrue(calEnd.timeInMillis in rangeStart..rangeEnd)

        val yearStart = MoneyMath.startOfYearMillis()
        val nowCal = Calendar.getInstance()
        val yearCal = Calendar.getInstance().apply { timeInMillis = yearStart }
        assertEquals(nowCal.get(Calendar.YEAR), yearCal.get(Calendar.YEAR))
        assertEquals(Calendar.JANUARY, yearCal.get(Calendar.MONTH))
        assertEquals(1, yearCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, yearCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, yearCal.get(Calendar.MINUTE))
        assertEquals(0, yearCal.get(Calendar.SECOND))
    }
}
