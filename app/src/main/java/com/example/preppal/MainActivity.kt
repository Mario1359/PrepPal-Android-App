package com.example.preppal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import com.google.gson.Gson
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.BackHandler
import android.content.Intent



private val PrepPalGreen = Color(0xFF256B4D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PrepPalHomeScreen()
        }
    }
}

@Composable
fun PrepPalHomeScreen() {

    val recipeViewModel: RecipeSearchViewModel = viewModel()

    val recipes = recipeViewModel.uiState.recipes
    val loading = recipeViewModel.uiState.loading
    val searched = recipeViewModel.uiState.searched
    val error = recipeViewModel.uiState.error

    var searchText by rememberSaveable {
        mutableStateOf("")
    }


    var selectedMeal by remember {
        mutableStateOf<Meal?>(null)
    }

    var showFavourites by rememberSaveable {
        mutableStateOf(false)
    }

    var showPlanner by rememberSaveable {
        mutableStateOf(false)
    }

    var showShoppingList by rememberSaveable {
        mutableStateOf(false)
    }

    BackHandler(
        enabled = selectedMeal != null ||
                showFavourites ||
                showPlanner ||
                showShoppingList
    ) {
        if (selectedMeal != null) {
            selectedMeal = null
        } else {
            showFavourites = false
            showPlanner = false
            showShoppingList = false
        }
    }


    PrepPalColorTheme {

        Scaffold(
            bottomBar = {

                if (selectedMeal == null) {

                    PrepPalBottomNavigation(
                        selectedTab = when {
                            showFavourites -> 1
                            showPlanner -> 2
                            showShoppingList -> 3
                            else -> 0
                        },
                        onSelectTab = { tab ->

                            selectedMeal = null

                            showFavourites = tab == 1
                            showPlanner = tab == 2
                            showShoppingList = tab == 3
                        }
                    )
                }
            }
        ) { innerPadding ->

            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                color = Color(0xFFF7FAF7)
            ) {


                if (selectedMeal != null) {

                    RecipeDetailScreen(
                        meal = selectedMeal!!,
                        onBack = { selectedMeal = null }
                    )

                } else if (showFavourites) {

                    FavouriteRecipesScreen(
                        onBack = { showFavourites = false },
                        onOpenRecipe = { meal ->
                            selectedMeal = meal
                        }
                    )

                } else if (showPlanner) {

                    WeeklyPlannerScreen(
                        onBack = {
                            showPlanner = false
                        },
                        onOpenRecipe = { meal ->
                            selectedMeal = meal
                        }
                    )


                } else if (showShoppingList) {

                    ShoppingListScreen(
                        onBack = {
                            showShoppingList = false
                        }
                    )

                } else {


                    // Keep your existing search screen here


                    // Display the search screen
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Spacer(Modifier.height(16.dp))

                        Text(
                            text = "PrepPal",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = PrepPalGreen
                        )


                        Text(
                            text = "Discover recipes. Plan your meals.",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        OutlinedTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            label = { Text("Search recipes") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )


                        Button(
                            onClick = {
                                recipeViewModel.searchRecipes(searchText)
                            },
                            enabled = searchText.isNotBlank() && !loading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Search Recipes")
                        }

                        Text(
                            text = "Recipe Results",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        if (loading) {
                            CircularProgressIndicator()

                        } else if (error != null) {
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error
                            )

                        } else if (searched && recipes.isEmpty()) {
                            Text("No recipes found. Try another search.")

                        } else {

                            recipes.forEach { meal ->

                                Card(
                                    onClick = {
                                        selectedMeal = meal
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement =
                                            Arrangement.spacedBy(12.dp)
                                    ) {

                                        AsyncImage(
                                            model = meal.strMealThumb,
                                            contentDescription =
                                                "Photo of ${meal.strMeal}",
                                            modifier = Modifier.size(95.dp),
                                            contentScale = ContentScale.Crop
                                        )

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement =
                                                Arrangement.spacedBy(6.dp)
                                        ) {

                                            Text(
                                                text = meal.strMeal,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Text(
                                                text = meal.strCategory ?: "Other",
                                                style = MaterialTheme.typography.bodyMedium
                                            )

                                            Text(
                                                text = "Tap to view recipe",
                                                color = PrepPalGreen,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
// Separate recipe details screen

@Composable
fun RecipeDetailScreen(
    meal: Meal,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    // Connect to the local Room database

    val favouritesViewModel: FavouritesViewModel = viewModel()

    val favouriteFlow = remember(
        meal.idMeal,
        favouritesViewModel
    ) {
        favouritesViewModel.isFavourite(meal.idMeal)
    }

    val isFavourite by favouriteFlow.collectAsState(
        initial = false
    )




    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Spacer(Modifier.height(12.dp))

        TextButton(onClick = onBack) {
            Text("← Back to recipes")
        }

        AsyncImage(
            model = meal.strMealThumb,
            contentDescription = "Photo of ${meal.strMeal}",
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp),
            contentScale = ContentScale.Crop
        )

        Text(
            text = meal.strMeal,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PrepPalGreen
        )

        Text(
            text = "Category: ${meal.strCategory ?: "Other"}",
            style = MaterialTheme.typography.bodyLarge
        )


        Button(
            onClick = {
                if (isFavourite) {
                    favouritesViewModel.removeFavourite(meal.idMeal)
                } else {
                    favouritesViewModel.saveFavourite(meal)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isFavourite)
                    "Remove from Favourites"
                else
                    "Save to Favourites"
            )
        }

        OutlinedButton(
            onClick = {

                // Prepare ingredients for sharing
                val ingredientsText = meal.getIngredients()
                    .joinToString("\n") { ingredient ->
                        "• ${ingredient.name} - ${ingredient.measure}"
                    }

                // Create the recipe message
                val recipeText = buildString {
                    appendLine("Recipe: ${meal.strMeal}")
                    appendLine()

                    appendLine("Ingredients:")
                    appendLine(ingredientsText)
                    appendLine()

                    appendLine("Cooking Instructions:")
                    appendLine(
                        meal.strInstructions
                            ?.takeIf { it.isNotBlank() }
                            ?: "No instructions available."
                    )
                    appendLine()
                    appendLine("Shared from PrepPal")
                }

                // Open Android sharing menu
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, recipeText)
                }

                context.startActivity(
                    Intent.createChooser(
                        shareIntent,
                        "Share Recipe"
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Share Recipe")
        }

        HorizontalDivider()
// Ingredients section
        Text(
            text = "Ingredients",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = PrepPalGreen
        )

        val ingredients = remember(meal.idMeal) {
            meal.getIngredients()
        }

        if (ingredients.isEmpty()) {

            Text("No ingredients available.")

        } else {

            ingredients.forEach { ingredient ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "• ${ingredient.name}",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge
                    )

                    if (ingredient.measure.isNotBlank()) {
                        Text(
                            text = ingredient.measure,
                            modifier = Modifier.padding(start = 12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }
        Text(
            text = "Cooking Instructions",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = meal.strInstructions
                ?.takeIf { it.isNotBlank() }
                ?: "No cooking instructions available.",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun FavouriteRecipesScreen(
    onBack: () -> Unit,
    onOpenRecipe: (Meal) -> Unit
) {

    val favouritesViewModel: FavouritesViewModel = viewModel()

    val favourites by favouritesViewModel.favourites.collectAsState(
        initial = emptyList()
    )


    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){

        Text(
            text = "My Favourites",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = PrepPalGreen
        )

        Text(
            text = "Your saved recipes",
            style = MaterialTheme.typography.bodyLarge
        )

        if (favourites.isEmpty()) {

            Text(
                text = "No favourites saved yet. " +
                        "Search for a recipe and save it!"
            )

        } else {

            favourites.forEach { favourite ->

                Card(
                    onClick = {
                        val meal = runCatching {
                            Gson().fromJson(
                                favourite.mealJson,
                                Meal::class.java
                            )
                        }.getOrNull()

                        if (meal != null) {
                            onOpenRecipe(meal)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        AsyncImage(
                            model = favourite.strMealThumb,
                            contentDescription =
                                "Photo of ${favourite.strMeal}",
                            modifier = Modifier.size(90.dp),
                            contentScale = ContentScale.Crop
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = favourite.strMeal,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = favourite.strCategory
                                    ?: "Other"
                            )

                            Text(
                                text = "Tap to view recipe",
                                color = PrepPalGreen,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}