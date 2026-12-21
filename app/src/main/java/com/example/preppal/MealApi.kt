
package com.example.preppal

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class Meal(
    val idMeal: String,
    val strMeal: String,
    val strMealThumb: String?,
    val strCategory: String?,
    val strInstructions: String?,

    // Ingredients
    val strIngredient1: String? = null,
    val strIngredient2: String? = null,
    val strIngredient3: String? = null,
    val strIngredient4: String? = null,
    val strIngredient5: String? = null,
    val strIngredient6: String? = null,
    val strIngredient7: String? = null,
    val strIngredient8: String? = null,
    val strIngredient9: String? = null,
    val strIngredient10: String? = null,
    val strIngredient11: String? = null,
    val strIngredient12: String? = null,
    val strIngredient13: String? = null,
    val strIngredient14: String? = null,
    val strIngredient15: String? = null,
    val strIngredient16: String? = null,
    val strIngredient17: String? = null,
    val strIngredient18: String? = null,
    val strIngredient19: String? = null,
    val strIngredient20: String? = null,

    // Measurements
    val strMeasure1: String? = null,
    val strMeasure2: String? = null,
    val strMeasure3: String? = null,
    val strMeasure4: String? = null,
    val strMeasure5: String? = null,
    val strMeasure6: String? = null,
    val strMeasure7: String? = null,
    val strMeasure8: String? = null,
    val strMeasure9: String? = null,
    val strMeasure10: String? = null,
    val strMeasure11: String? = null,
    val strMeasure12: String? = null,
    val strMeasure13: String? = null,
    val strMeasure14: String? = null,
    val strMeasure15: String? = null,
    val strMeasure16: String? = null,
    val strMeasure17: String? = null,
    val strMeasure18: String? = null,
    val strMeasure19: String? = null,
    val strMeasure20: String? = null
)

data class RecipeIngredient(
    val name: String,
    val measure: String
)

// Convert API fields into a useful ingredient list
fun Meal.getIngredients(): List<RecipeIngredient> {

    val pairs = listOf(
        strIngredient1 to strMeasure1,
        strIngredient2 to strMeasure2,
        strIngredient3 to strMeasure3,
        strIngredient4 to strMeasure4,
        strIngredient5 to strMeasure5,
        strIngredient6 to strMeasure6,
        strIngredient7 to strMeasure7,
        strIngredient8 to strMeasure8,
        strIngredient9 to strMeasure9,
        strIngredient10 to strMeasure10,
        strIngredient11 to strMeasure11,
        strIngredient12 to strMeasure12,
        strIngredient13 to strMeasure13,
        strIngredient14 to strMeasure14,
        strIngredient15 to strMeasure15,
        strIngredient16 to strMeasure16,
        strIngredient17 to strMeasure17,
        strIngredient18 to strMeasure18,
        strIngredient19 to strMeasure19,
        strIngredient20 to strMeasure20
    )

    return pairs.mapNotNull { (name, measure) ->

        val ingredient = name?.trim().orEmpty()
        val quantity = measure?.trim().orEmpty()

        if (
            ingredient.isBlank() ||
            ingredient.equals("null", ignoreCase = true)
        ) {
            null
        } else {
            RecipeIngredient(
                name = ingredient,
                measure = if (
                    quantity.equals("null", ignoreCase = true)
                ) "" else quantity
            )
        }
    }
}

data class MealResponse(
    val meals: List<Meal>?
)

interface MealApi {

    @GET("search.php")
    suspend fun searchRecipes(
        @Query("s") name: String
    ): MealResponse
}

object MealApiClient {

    val api: MealApi by lazy {

        Retrofit.Builder()
            .baseUrl(
                "https://www.themealdb.com/api/json/v1/1/"
            )
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(MealApi::class.java)
    }
}
