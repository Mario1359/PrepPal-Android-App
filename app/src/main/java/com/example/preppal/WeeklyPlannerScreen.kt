
package com.example.preppal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel

private val PlannerGreen = Color(0xFF256B4D)

@Composable
fun WeeklyPlannerScreen(
    onBack: () -> Unit,
    onOpenRecipe: (Meal) -> Unit
) {

// Access the ViewModels
    val plannerViewModel: MealPlannerViewModel = viewModel()

    val favouritesViewModel: FavouritesViewModel = viewModel()

// Read favourites through FavouritesViewModel
    val favourites by favouritesViewModel.favourites.collectAsState(
        initial = emptyList()
    )

// Read weekly plan through MealPlannerViewModel
    val plannedMeals by plannerViewModel.weeklyPlan.collectAsState(
        initial = emptyList()
    )


    var expandedDay by remember {
        mutableIntStateOf(0)
    }

    val days = listOf(
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday",
        "Sunday"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Spacer(Modifier.height(12.dp))


        Text(
            text = "Weekly Meal Planner",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PlannerGreen
        )

        Text(
            text = "Plan your meals for the week using your saved recipes."
        )

        if (favourites.isEmpty()) {
            Text(
                text = "Save some favourite recipes first to start planning.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        days.forEachIndexed { index, day ->

            val dayNumber = index + 1

            val plannedMeal = plannedMeals.firstOrNull {
                it.dayOfWeek == dayNumber
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = day,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PlannerGreen
                    )

                    Text(
                        text = plannedMeal?.mealName
                            ?: "No meal planned"
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Box {

                            OutlinedButton(
                                onClick = {
                                    expandedDay = dayNumber
                                },
                                enabled = favourites.isNotEmpty()
                            ) {
                                Text(
                                    if (plannedMeal == null)
                                        "Choose recipe"
                                    else
                                        "Change recipe"
                                )
                            }

                            DropdownMenu(
                                expanded = expandedDay == dayNumber,
                                onDismissRequest = {
                                    expandedDay = 0
                                }
                            ) {

                                favourites.forEach { favourite ->

                                    DropdownMenuItem(
                                        text = {
                                            Text(favourite.strMeal)
                                        },

                                        onClick = {
                                            expandedDay = 0

                                            plannerViewModel.saveMeal(
                                                day = dayNumber,
                                                favourite = favourite
                                            )
                                        }

                                    )
                                }
                            }
                        }

                        if (plannedMeal != null) {

                            TextButton(

                                onClick = {
                                    plannerViewModel.removeMeal(dayNumber)
                                }

                            ) {
                                Text("Remove")
                            }
                        }
                    }

                    if (plannedMeal != null) {

                        TextButton(
                            onClick = {
                                val recipe = runCatching {
                                    Gson().fromJson(
                                        plannedMeal.mealJson,
                                        Meal::class.java
                                    )
                                }.getOrNull()

                                if (recipe != null) {
                                    onOpenRecipe(recipe)
                                }
                            }
                        ) {
                            Text("View recipe details")
                        }
                    }
                }
            }
        }
    }
}
