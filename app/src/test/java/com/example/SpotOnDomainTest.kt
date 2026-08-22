package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SpotOnDatabase
import com.example.data.model.AchievementCategory
import com.example.data.model.AchievementTier
import com.example.data.model.ExpenseEvent
import com.example.data.repository.ExpenseRepository
import com.example.ui.util.SpotOnStrings
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SpotOnDomainTest {

    @Test
    fun testExpenseEventTotalCostCalculation() {
        val event1 = ExpenseEvent(
            category = "alcohol",
            subcategory = "Beer",
            price = 2.50,
            quantity = 3.0,
            placeType = "bar"
        )
        assertEquals(7.50, event1.totalCost, 0.001)

        val event2 = ExpenseEvent(
            category = "tobacco",
            subcategory = "Cigarettes",
            price = 4.50,
            quantity = 2.0,
            placeType = "shop"
        )
        assertEquals(9.00, event2.totalCost, 0.001)
    }

    @Test
    fun testCsvExportFormat() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = SpotOnDatabase.getDatabase(context)
        val repo = ExpenseRepository(db.expenseDao(), context)

        val sampleEvents = listOf(
            ExpenseEvent(
                id = "test-1",
                category = "alcohol",
                subcategory = "Craft Beer, IPA",
                price = 5.00,
                quantity = 2.0,
                placeType = "bar",
                note = "Friday \"Happy Hour\" fun",
                timestamp = 1692700000000L
            ),
            ExpenseEvent(
                id = "test-2",
                category = "tobacco",
                subcategory = "Pack",
                price = 4.50,
                quantity = 1.0,
                placeType = "shop",
                note = "Normal purchase",
                timestamp = 1692710000000L
            )
        )

        val csv = repo.generateCsv(sampleEvents)

        // Check header
        assertTrue(csv.contains("id,timestamp,category,subcategory,price,quantity,total_cost,place_type,note"))
        // Check escaping of comma in item name "Craft Beer, IPA" -> "\"Craft Beer, IPA\""
        assertTrue(csv.contains("\"Craft Beer, IPA\""))
        // Check escaping of quotes in note -> "\"\"Happy Hour\"\""
        assertTrue(csv.contains("\"Friday \"\"Happy Hour\"\" fun\""))
    }

    @Test
    fun testAchievementsComputation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = SpotOnDatabase.getDatabase(context)
        val repo = ExpenseRepository(db.expenseDao(), context)

        val events = listOf(
            ExpenseEvent(category = "alcohol", subcategory = "Beer", price = 2.50, quantity = 1.0, placeType = "bar"),
            ExpenseEvent(category = "tobacco", subcategory = "Pack", price = 4.50, quantity = 1.0, placeType = "shop")
        )

        val achievements = repo.computeAchievements(events, monthlyBudget = 120.0)

        // "First Entry" should be unlocked since events.isNotEmpty()
        val firstEntry = achievements.find { it.id == "first_entry" }
        assertNotNull(firstEntry)
        assertTrue(firstEntry!!.isUnlocked)

        // "Under Budget" should be unlocked since 7.00 <= 120.00
        val underBudget = achievements.find { it.id == "budget_under" }
        assertNotNull(underBudget)
        assertTrue(underBudget!!.isUnlocked)
    }

    @Test
    fun testMultiLanguageStrings() {
        assertEquals("SpotOn", SpotOnStrings.get("app_title", "en"))
        assertEquals("SpotOn", SpotOnStrings.get("app_title", "sk"))
        assertEquals("SpotOn", SpotOnStrings.get("app_title", "de"))

        assertEquals("THIS MONTH", SpotOnStrings.get("this_month", "en"))
        assertEquals("TENTO MESIAC", SpotOnStrings.get("this_month", "sk"))
        assertEquals("DIESER MONAT", SpotOnStrings.get("this_month", "de"))
        assertEquals("ESTE MES", SpotOnStrings.get("this_month", "es"))
    }

    @Test
    fun testDatabaseOperations() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = SpotOnDatabase.getDatabase(context)
        val dao = db.expenseDao()

        val event = ExpenseEvent(
            category = "alcohol",
            subcategory = "Wine",
            price = 6.00,
            quantity = 1.0,
            placeType = "restaurant"
        )
        dao.insertEvent(event)

        val retrieved = dao.getEventById(event.id)
        assertNotNull(retrieved)
        assertEquals("Wine", retrieved?.subcategory)
        assertEquals(6.00, retrieved?.price ?: 0.0, 0.001)

        // Test soft delete
        val now = System.currentTimeMillis()
        dao.softDelete(event.id, now)

        val afterSoftDelete = dao.getEventById(event.id)
        assertEquals(now, afterSoftDelete?.deletedAt)
    }

    @Test
    fun testGoogleAiReceiptServiceParsing() = runBlocking {
        val sampleReceiptText = """
            THE LOCAL TAVERN
            12 Main Street, City Centre
            Date: 2026-08-22 21:00
            --------------------------------
            2x Craft Pint IPA            €12.40
            --------------------------------
            TOTAL: €12.40
        """.trimIndent()

        val parsed = com.example.data.util.GoogleAiReceiptService.parseReceiptFromText(sampleReceiptText)
        assertNotNull(parsed)
        assertEquals("The Local Tavern", parsed.merchantName.trim())
        assertEquals(12.40, parsed.totalAmount, 0.01)
        assertEquals("alcohol", parsed.category)
        assertEquals("bar", parsed.placeType)
        assertTrue(parsed.isAlcoholDetected)
    }
}
