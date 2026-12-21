
package com.example.preppal

class RecipeRepository(
    private val api: MealApi = MealApiClient.api
) {

    suspend fun searchRecipes(query: String): List<Meal> {

        val response = api.searchRecipes(query)

        return response.meals.orEmpty()
    }
}
