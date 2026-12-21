
package com.example.preppal

import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow

class FavouritesRepository(
    private val dao: FavouriteRecipeDao
) {

    val favourites: Flow<List<FavouriteRecipe>> =
        dao.getAllFavourites()

    fun isFavourite(mealId: String): Flow<Boolean> {
        return dao.isFavourite(mealId)
    }

    suspend fun saveFavourite(meal: Meal) {
        dao.insertFavourite(
            FavouriteRecipe(
                idMeal = meal.idMeal,
                strMeal = meal.strMeal,
                strCategory = meal.strCategory,
                strMealThumb = meal.strMealThumb,
                mealJson = Gson().toJson(meal)
            )
        )
    }

    suspend fun removeFavourite(mealId: String) {
        dao.deleteFavourite(mealId)
    }
}
