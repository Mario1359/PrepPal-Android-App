
package com.example.preppal

import kotlinx.coroutines.flow.Flow

class MealPlannerRepository(
    private val dao: MealPlanDao
) {

    // Get all planned meals
    val weeklyPlan: Flow<List<PlannedMeal>> =
        dao.getWeeklyPlan()

    // Assign a favourite recipe to a day
    suspend fun saveMeal(
        day: Int,
        favourite: FavouriteRecipe
    ) {
        dao.savePlannedMeal(
            PlannedMeal(
                dayOfWeek = day,
                mealId = favourite.idMeal,
                mealName = favourite.strMeal,
                mealJson = favourite.mealJson
            )
        )
    }

    // Remove a meal from a day
    suspend fun removeMeal(day: Int) {
        dao.removePlannedMeal(day)
    }
}
