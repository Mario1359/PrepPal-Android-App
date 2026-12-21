
package com.example.preppal

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favourite_recipes")
data class FavouriteRecipe(

    @PrimaryKey
    val idMeal: String,

    val strMeal: String,

    val strCategory: String?,

    val strMealThumb: String?,

    val mealJson: String
)
