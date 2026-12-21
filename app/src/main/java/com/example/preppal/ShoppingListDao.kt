
package com.example.preppal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingListDao {

    @Query(
        "SELECT * FROM shopping_items " +
                "ORDER BY purchased ASC, ingredientName ASC"
    )
    fun getShoppingList(): Flow<List<ShoppingItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ShoppingItem>)

    @Query(
        "UPDATE shopping_items " +
                "SET purchased = :purchased WHERE id = :id"
    )
    suspend fun updatePurchased(
        id: Long,
        purchased: Boolean
    )

    @Query("DELETE FROM shopping_items")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceShoppingList(
        items: List<ShoppingItem>
    ) {
        deleteAll()
        insertAll(items)
    }
}
