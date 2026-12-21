
package com.example.preppal

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ingredientName: String,
    val quantity: String,
    val mealName: String,
    val dayOfWeek: Int,
    val purchased: Boolean = false
)
