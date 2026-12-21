
package com.example.preppal

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

@Database(
    entities = [
        FavouriteRecipe::class,
        PlannedMeal::class,
        ShoppingItem::class
    ],
    version = 3,
    exportSchema = false
)
abstract class PrepPalDatabase : RoomDatabase() {

    abstract fun favouriteDao(): FavouriteRecipeDao

    abstract fun mealPlanDao(): MealPlanDao

    abstract fun shoppingListDao(): ShoppingListDao

    companion object {

        @Volatile
        private var INSTANCE: PrepPalDatabase? = null

        // Preserve favourites when upgrading v1 to v2
        private val MIGRATION_1_2 =
            object : Migration(1, 2) {

                override fun migrate(
                    connection: SQLiteConnection
                ) {
                    connection.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `meal_plan` (
                            `dayOfWeek` INTEGER NOT NULL,
                            `mealId` TEXT NOT NULL,
                            `mealName` TEXT NOT NULL,
                            `mealJson` TEXT NOT NULL,
                            PRIMARY KEY(`dayOfWeek`)
                        )
                        """.trimIndent()
                    )
                }
            }

        // Add shopping list without deleting saved data
        private val MIGRATION_2_3 =
            object : Migration(2, 3) {

                override fun migrate(
                    connection: SQLiteConnection
                ) {
                    connection.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `shopping_items` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `ingredientName` TEXT NOT NULL,
                            `quantity` TEXT NOT NULL,
                            `mealName` TEXT NOT NULL,
                            `dayOfWeek` INTEGER NOT NULL,
                            `purchased` INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                }
            }

        fun getDatabase(context: Context): PrepPalDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PrepPalDatabase::class.java,
                    "preppal_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
