
package com.example.preppal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MealPlanDao {

    @Query("SELECT * FROM meal_plan ORDER BY dayOfWeek ASC")
    fun getWeeklyPlan(): Flow<List<PlannedMeal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlannedMeal(meal: PlannedMeal)

    @Query("DELETE FROM meal_plan WHERE dayOfWeek = :day")
    suspend fun removePlannedMeal(day: Int)
}
