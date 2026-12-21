
package com.example.preppal

import java.util.Locale

data class ShoppingGroup(
    val name: String,
    val entries: List<ShoppingItem>
) {
    val allPurchased: Boolean
        get() = entries.isNotEmpty() &&
                entries.all { it.purchased }
}

fun groupShoppingItems(
    items: List<ShoppingItem>
): List<ShoppingGroup> {

    return items
        .groupBy { item ->
            item.ingredientName
                .trim()
                .replace(Regex("\\s+"), " ")
                .lowercase(Locale.ROOT)
        }
        .values
        .map { entries ->
            ShoppingGroup(
                name = entries.first()
                    .ingredientName.trim(),
                entries = entries
            )
        }
        .sortedWith(
            compareBy<ShoppingGroup> {
                it.allPurchased
            }.thenBy {
                it.name.lowercase(Locale.ROOT)
            }
        )
}
