
package com.example.preppal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class FavouritesViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = FavouritesRepository(
        PrepPalDatabase.getDatabase(application)
            .favouriteDao()
    )

    // Retrieve all saved recipes
    val favourites = repository.favourites

    // Check if a recipe is already saved
    fun isFavourite(mealId: String): Flow<Boolean> {
        return repository.isFavourite(mealId)
    }

    // Save a recipe
    fun saveFavourite(meal: Meal) {
        viewModelScope.launch {
            repository.saveFavourite(meal)
        }
    }

    // Remove a favourite recipe
    fun removeFavourite(mealId: String) {
        viewModelScope.launch {
            repository.removeFavourite(mealId)
        }
    }
}
