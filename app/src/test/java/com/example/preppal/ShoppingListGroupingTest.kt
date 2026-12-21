
package com.example.preppal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ShoppingListGroupingTest {

    @Test
    fun duplicateIngredientsAreGrouped() {

        val items = listOf(
            ShoppingItem(
                id = 1,
                ingredientName = "Cumin Seeds",
                quantity = "1 tsp",
                mealName = "Lamb Biryani",
                dayOfWeek = 1
            ),
            ShoppingItem(
                id = 2,
                ingredientName = " cumin  seeds ",
                quantity = "2 tbsp",
                mealName = "Chicken Curry",
                dayOfWeek = 2
            )
        )

        val result = groupShoppingItems(items)

        assertEquals(1, result.size)
        assertEquals(2, result[0].entries.size)

        assertEquals(
            listOf("1 tsp", "2 tbsp"),
            result[0].entries.map { it.quantity }
        )

        assertFalse(result[0].allPurchased)
    }

    @Test
    fun differentIngredientsStaySeparate() {

        val items = listOf(
            ShoppingItem(
                id = 1,
                ingredientName = "Garlic",
                quantity = "2 cloves",
                mealName = "Chicken Curry",
                dayOfWeek = 1
            ),
            ShoppingItem(
                id = 2,
                ingredientName = "Onion",
                quantity = "1 large",
                mealName = "Chicken Curry",
                dayOfWeek = 1
            )
        )

        val result = groupShoppingItems(items)

        assertEquals(2, result.size)
    }

    @Test
    fun purchasedGroupRequiresAllItemsPurchased() {

        val items = listOf(
            ShoppingItem(
                id = 1,
                ingredientName = "Garlic",
                quantity = "2 cloves",
                mealName = "Recipe A",
                dayOfWeek = 1,
                purchased = true
            ),
            ShoppingItem(
                id = 2,
                ingredientName = "garlic",
                quantity = "3 cloves",
                mealName = "Recipe B",
                dayOfWeek = 2,
                purchased = false
            )
        )

        val result = groupShoppingItems(items)

        assertEquals(1, result.size)
        assertFalse(result[0].allPurchased)
    }

    @Test
    fun emptyShoppingListReturnsNoGroups() {

        val result = groupShoppingItems(emptyList())

        assertEquals(0, result.size)
    }

}
