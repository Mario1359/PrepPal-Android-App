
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel

private val ShoppingGreen = Color(0xFF256B4D)

@Composable
fun ShoppingListScreen(
    onBack: () -> Unit
) {

    val shoppingViewModel: ShoppingListViewModel = viewModel()

    val shoppingItems by shoppingViewModel.shoppingItems
        .collectAsState(initial = emptyList())

    val plannedMeals by shoppingViewModel.weeklyPlan
        .collectAsState(initial = emptyList())

    val generating = shoppingViewModel.generating

    val message = shoppingViewModel.message

    var showRegenerateDialog by remember {
        mutableStateOf(false)
    }


    val purchasedCount = shoppingItems.count {
        it.purchased
    }

    val groupedItems = remember(shoppingItems) {
        groupShoppingItems(shoppingItems)
    }

    val purchasedGroupCount = groupedItems.count {
        it.allPurchased
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Spacer(Modifier.height(12.dp))


        Text(
            text = "My Shopping List",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = ShoppingGreen
        )

        Text(
            text = "Generate a grocery list from your weekly meal plan."
        )

        Text(
            text = "${plannedMeals.size} meals planned this week",
            style = MaterialTheme.typography.bodyMedium
        )


        Button(

            onClick = {
                if (shoppingItems.isNotEmpty()) {
                    showRegenerateDialog = true
                } else {
                    shoppingViewModel.generateFromWeeklyPlan(
                        plannedMeals
                    )
                }
            },

            ) {
            Text(
                if (generating)
                    "Generating..."
                else
                    "Generate from Weekly Plan"
            )
        }

        if (showRegenerateDialog) {
            AlertDialog(
                onDismissRequest = {
                    showRegenerateDialog = false
                },
                title = {
                    Text("Regenerate Shopping List?")
                },
                text = {
                    Text(
                        "This will replace your current shopping list " +
                                "and reset all purchased items. Continue?"
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showRegenerateDialog = false
                            shoppingViewModel.generateFromWeeklyPlan(
                                plannedMeals
                            )
                        }
                    ) {
                        Text("Regenerate")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showRegenerateDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }


        if (message != null) {
            Text(
                text = message!!,
                color = ShoppingGreen
            )
        }

        HorizontalDivider()

        Text(
            text = "Shopping Items",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(

            text = "$purchasedGroupCount of ${groupedItems.size} ingredients purchased",
            style = MaterialTheme.typography.bodyMedium
        )

        if (shoppingItems.isEmpty()) {

            Text(
                text = "Your shopping list is empty. " +
                        "Plan some meals and generate a list."
            )

        } else {


            groupedItems.forEach { group ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Checkbox(
                            checked = group.allPurchased,

                            onCheckedChange = { checked ->
                                shoppingViewModel.updateGroupPurchased(
                                    items = group.entries,
                                    purchased = checked
                                )
                            }

                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )

                            group.entries.forEach { item ->

                                Text(
                                    text = "${
                                        item.quantity.ifBlank {
                                            "Quantity not specified"
                                        }
                                    } — ${item.mealName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }

                            if (group.entries.size > 1) {
                                Text(
                                    text = "${group.entries.size} recipe entries",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ShoppingGreen
                                )
                            }
                        }
                    }
                }
            }

        }
    }
}