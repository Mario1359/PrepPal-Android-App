
package com.example.preppal

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_plan")
data class PlannedMeal(
    @PrimaryKey
    val dayOfWeek: Int,
    val mealId: String,
    val mealName: String,
    val mealJson: String
)
