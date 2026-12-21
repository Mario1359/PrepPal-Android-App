
package com.example.preppal

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Represents the current state of recipe searching
data class RecipeSearchUiState(
    val recipes: List<Meal> = emptyList(),
    val loading: Boolean = false,
    val searched: Boolean = false,
    val error: String? = null
)

class RecipeSearchViewModel : ViewModel() {

    private val repository = RecipeRepository()

    var uiState by mutableStateOf(RecipeSearchUiState())
        private set

    fun searchRecipes(searchText: String) {

        val query = searchText.trim()

        if (query.isBlank() || uiState.loading) {
            return
        }

        viewModelScope.launch {

            uiState = uiState.copy(
                loading = true,
                error = null
            )

            try {


                val results = repository.searchRecipes(query)

                uiState = uiState.copy(
                    recipes = results
                )


            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                uiState = uiState.copy(
                    recipes = emptyList(),
                    error = "Unable to load recipes. Check your connection."
                )

            } finally {

                uiState = uiState.copy(
                    loading = false,
                    searched = true
                )
            }
        }
    }
}
