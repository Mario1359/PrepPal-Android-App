
package com.example.preppal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class MealPlannerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = MealPlannerRepository(
        PrepPalDatabase.getDatabase(application)
            .mealPlanDao()
    )

    // Observe the saved weekly plan
    val weeklyPlan = repository.weeklyPlan

    // Assign or change a recipe
    fun saveMeal(
        day: Int,
        favourite: FavouriteRecipe
    ) {
        viewModelScope.launch {
            repository.saveMeal(day, favourite)
        }
    }

    // Remove a recipe from the plan
    fun removeMeal(day: Int) {
        viewModelScope.launch {
            repository.removeMeal(day)
        }
    }
}
