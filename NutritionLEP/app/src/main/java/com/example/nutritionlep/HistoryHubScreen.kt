package com.example.nutritionlep

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutritionlep.ui.theme.*

@Composable
fun HistoryHubScreen(
    mealHistory: List<MealEntry>,
    onAddMeal: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightMint)
            .padding(24.dp)
    ) {
        BackButton(onClick = onBack)
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Meal History",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Box(modifier = Modifier.weight(1f)) {
            MealHistoryScreen(mealHistory = mealHistory, onAddMealClick = onAddMeal)
        }
    }
}