package com.example.nutritionlep

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutritionlep.ui.theme.*

@Composable
fun HistoryHubScreen(
    mealHistory: List<MealEntry>,
    bloodSugarEntries: List<String>,
    medicationEntries: List<MedicationEntry>,
    onAddMeal: () -> Unit,
    onAddSugar: () -> Unit,
    onSaveMedication: (String, Bitmap) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightMint)
            .padding(24.dp)
    ) {
        Text(
            text = "History",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .background(if (selectedTab == 0) DarkGreen else Color.White, RoundedCornerShape(20.dp))
                    .clickable { selectedTab = 0 },
                contentAlignment = Alignment.Center
            ) {
                Text("Meals", color = if (selectedTab == 0) Color.White else Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .background(if (selectedTab == 1) DarkGreen else Color.White, RoundedCornerShape(20.dp))
                    .clickable { selectedTab = 1 },
                contentAlignment = Alignment.Center
            ) {
                Text("Meds", color = if (selectedTab == 1) Color.White else Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .background(if (selectedTab == 2) DarkGreen else Color.White, RoundedCornerShape(20.dp))
                    .clickable { selectedTab = 2 },
                contentAlignment = Alignment.Center
            ) {
                Text("Sugar", color = if (selectedTab == 2) Color.White else Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(24.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> MealHistoryScreen(mealHistory = mealHistory, onAddMealClick = onAddMeal)
                1 -> MedicationHistoryScreen(
                    medicationEntries = medicationEntries,
                    onSave = onSaveMedication
                )
                2 -> BloodSugarHistoryContent(entries = bloodSugarEntries, onAddSugar = onAddSugar)
            }
        }
    }
}

@Composable
private fun BloodSugarHistoryContent(entries: List<String>, onAddSugar: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("No blood sugar readings saved yet.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(entries) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Text(
                            text = entry,
                            modifier = Modifier.padding(16.dp),
                            fontSize = 16.sp,
                            color = Color.Black
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onAddSugar,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrightMint)
        ) {
            Text("Add Blood Sugar Reading", fontSize = 16.sp, color = Color.White)
        }
    }
}