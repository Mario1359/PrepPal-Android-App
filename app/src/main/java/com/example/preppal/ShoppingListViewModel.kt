
package com.example.preppal

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ShoppingListViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database =
        PrepPalDatabase.getDatabase(application)

    private val repository = ShoppingListRepository(
        shoppingDao = database.shoppingListDao(),
        mealPlanDao = database.mealPlanDao()
    )

    val shoppingItems = repository.shoppingItems

    val weeklyPlan = repository.weeklyPlan

    var generating by mutableStateOf(false)
        private set

    var message by mutableStateOf<String?>(null)
        private set

    fun generateFromWeeklyPlan(
        plans: List<PlannedMeal>
    ) {
        if (generating) return

        viewModelScope.launch {
            generating = true
            message = null

            try {
                val count = repository.generateList(plans)

                message = if (count == 0) {
                    "No ingredients found in your planned recipes."
                } else {
                    "Shopping list generated successfully!"
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                message =
                    "Unable to generate the shopping list."

            } finally {
                generating = false
            }
        }
    }

    fun updateGroupPurchased(
        items: List<ShoppingItem>,
        purchased: Boolean
    ) {
        viewModelScope.launch {
            repository.updateGroupPurchased(
                items,
                purchased
            )
        }
    }
}
