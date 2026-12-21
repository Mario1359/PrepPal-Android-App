
package com.example.preppal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavouriteRecipeDao {

    // Retrieve all favourite recipes
    @Query(
        "SELECT * FROM favourite_recipes " +
                "ORDER BY strMeal COLLATE NOCASE ASC"
    )
    fun getAllFavourites(): Flow<List<FavouriteRecipe>>

    // Check whether a recipe is saved
    @Query(
        "SELECT EXISTS(SELECT 1 FROM favourite_recipes " +
                "WHERE idMeal = :mealId)"
    )
    fun isFavourite(mealId: String): Flow<Boolean>

    // Save a recipe
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavourite(recipe: FavouriteRecipe)

    // Remove a recipe
    @Query(
        "DELETE FROM favourite_recipes WHERE idMeal = :mealId"
    )
    suspend fun deleteFavourite(mealId: String)
}
