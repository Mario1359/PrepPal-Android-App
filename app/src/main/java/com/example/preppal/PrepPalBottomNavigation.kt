
package com.example.preppal

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

@Composable
fun PrepPalBottomNavigation(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val labels = listOf(
        "Discover",
        "Favourites",
        "Planner",
        "Shopping"
    )

    val symbols = listOf(
        "🔎",
        "♥",
        "📅",
        "🛒"
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        labels.forEachIndexed { index, label ->

            NavigationBarItem(
                selected = selectedTab == index,
                onClick = {
                    onSelectTab(index)
                },
                icon = {
                    Text(
                        text = symbols[index],
                        fontSize = 20.sp
                    )
                },
                label = {
                    Text(
                        text = label,
                        maxLines = 1
                    )
                },
                alwaysShowLabel = true
            )
        }
    }
}
