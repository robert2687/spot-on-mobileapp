package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ExpenseEvent
import java.util.Calendar

@Database(
    entities = [ExpenseEvent::class],
    version = 1,
    exportSchema = false
)
abstract class SpotOnDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: SpotOnDatabase? = null

        fun getDatabase(context: Context): SpotOnDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SpotOnDatabase::class.java,
                    "spoton_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }

        fun generateInitialSeedEvents(): List<ExpenseEvent> {
            val now = System.currentTimeMillis()
            val cal = Calendar.getInstance()

            fun timeDaysAgo(days: Int, hour: Int = 14, min: Int = 30): Long {
                cal.timeInMillis = now
                cal.add(Calendar.DAY_OF_YEAR, -days)
                cal.set(Calendar.HOUR_OF_DAY, hour)
                cal.set(Calendar.MINUTE, min)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                return cal.timeInMillis
            }

            return listOf(
                // Today
                ExpenseEvent(
                    timestamp = timeDaysAgo(0, 5, 25),
                    category = "alcohol",
                    subcategory = "Beer",
                    price = 2.50,
                    quantity = 1.0,
                    placeType = "bar",
                    note = null
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(0, 12, 15),
                    category = "alcohol",
                    subcategory = "Beer",
                    price = 3.50,
                    quantity = 1.0,
                    placeType = "bar",
                    note = "Afternoon break"
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(0, 9, 30),
                    category = "tobacco",
                    subcategory = "Pack",
                    price = 4.50,
                    quantity = 1.0,
                    placeType = "shop",
                    note = null
                ),
                // Yesterday / recent days
                ExpenseEvent(
                    timestamp = timeDaysAgo(1, 18, 45),
                    category = "alcohol",
                    subcategory = "Pint",
                    price = 5.00,
                    quantity = 2.0,
                    placeType = "bar",
                    note = "With coworkers"
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(1, 20, 10),
                    category = "alcohol",
                    subcategory = "Cocktail",
                    price = 9.00,
                    quantity = 1.0,
                    placeType = "bar",
                    note = "Old fashioned"
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(2, 15, 20),
                    category = "tobacco",
                    subcategory = "Pack",
                    price = 4.50,
                    quantity = 1.0,
                    placeType = "shop",
                    note = null
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(3, 17, 30),
                    category = "alcohol",
                    subcategory = "Wine Glass",
                    price = 5.00,
                    quantity = 2.0,
                    placeType = "restaurant",
                    note = "Dinner"
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(3, 20, 0),
                    category = "alcohol",
                    subcategory = "Beer",
                    price = 3.00,
                    quantity = 3.0,
                    placeType = "bar",
                    note = "Friday social"
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(4, 11, 0),
                    category = "tobacco",
                    subcategory = "Vape Pod",
                    price = 6.50,
                    quantity = 1.0,
                    placeType = "shop",
                    note = "Refill"
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(5, 16, 15),
                    category = "alcohol",
                    subcategory = "Bottle",
                    price = 12.00,
                    quantity = 1.0,
                    placeType = "shop",
                    note = "For weekend dinner"
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(6, 18, 0),
                    category = "alcohol",
                    subcategory = "Beer",
                    price = 3.50,
                    quantity = 2.0,
                    placeType = "bar",
                    note = "Pub trivia"
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(6, 10, 10),
                    category = "tobacco",
                    subcategory = "Pack",
                    price = 4.50,
                    quantity = 1.0,
                    placeType = "shop",
                    note = null
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(8, 17, 15),
                    category = "alcohol",
                    subcategory = "Cocktail",
                    price = 9.00,
                    quantity = 2.0,
                    placeType = "bar",
                    note = null
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(10, 14, 40),
                    category = "tobacco",
                    subcategory = "Rolling Tobacco",
                    price = 14.00,
                    quantity = 1.0,
                    placeType = "shop",
                    note = "Pouch"
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(12, 19, 30),
                    category = "alcohol",
                    subcategory = "Wine Glass",
                    price = 5.50,
                    quantity = 2.0,
                    placeType = "restaurant",
                    note = null
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(14, 16, 0),
                    category = "alcohol",
                    subcategory = "6-Pack Beer",
                    price = 8.50,
                    quantity = 1.0,
                    placeType = "shop",
                    note = "Home gathering"
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(16, 12, 20),
                    category = "tobacco",
                    subcategory = "Pack",
                    price = 4.50,
                    quantity = 1.0,
                    placeType = "shop",
                    note = null
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(16, 18, 45),
                    category = "alcohol",
                    subcategory = "Pint",
                    price = 5.00,
                    quantity = 2.0,
                    placeType = "bar",
                    note = null
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(20, 19, 10),
                    category = "alcohol",
                    subcategory = "Cocktail",
                    price = 9.00,
                    quantity = 1.0,
                    placeType = "bar",
                    note = null
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(22, 13, 30),
                    category = "tobacco",
                    subcategory = "Pack",
                    price = 4.50,
                    quantity = 1.0,
                    placeType = "gas_station",
                    note = null
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(22, 17, 50),
                    category = "alcohol",
                    subcategory = "Wine Glass",
                    price = 6.00,
                    quantity = 1.0,
                    placeType = "home",
                    note = "Relaxing"
                ),
                ExpenseEvent(
                    timestamp = timeDaysAgo(25, 18, 15),
                    category = "alcohol",
                    subcategory = "Beer",
                    price = 2.50,
                    quantity = 3.0,
                    placeType = "bar",
                    note = null
                )
            )
        }
    }
}
