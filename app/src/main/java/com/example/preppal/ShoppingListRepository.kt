
package com.example.preppal

import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow

class ShoppingListRepository(
    private val shoppingDao: ShoppingListDao,
    private val mealPlanDao: MealPlanDao
) {

    val shoppingItems: Flow<List<ShoppingItem>> =
        shoppingDao.getShoppingList()

    val weeklyPlan: Flow<List<PlannedMeal>> =
        mealPlanDao.getWeeklyPlan()

    // Generate ingredients from the planned recipes
    suspend fun generateList(
        plans: List<PlannedMeal>
    ): Int {

        val gson = Gson()

        val generatedItems = plans.flatMap { plan ->

            val meal = runCatching {
                gson.fromJson(
                    plan.mealJson,
                    Meal::class.java
                )
            }.getOrNull()

            meal?.getIngredients()
                .orEmpty()
                .map { ingredient ->

                    ShoppingItem(
                        ingredientName = ingredient.name,
                        quantity = ingredient.measure,
                        mealName = plan.mealName,
                        dayOfWeek = plan.dayOfWeek
                    )
                }
        }

        if (generatedItems.isNotEmpty()) {
            shoppingDao.replaceShoppingList(
                generatedItems
            )
        }

        return generatedItems.size
    }

    // Mark all entries in an ingredient group
    suspend fun updateGroupPurchased(
        items: List<ShoppingItem>,
        purchased: Boolean
    ) {
        items.forEach { item ->
            shoppingDao.updatePurchased(
                id = item.id,
                purchased = purchased
            )
        }
    }
}
