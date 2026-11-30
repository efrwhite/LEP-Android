package com.example.nutritionlep

import android.app.DatePickerDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutritionlep.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MealHistoryScreen(
    mealHistory: List<MealEntry>,
    onAddMealClick: () -> Unit
) {
    val context = LocalContext.current
    var selectedMealType by remember { mutableStateOf("Breakfast") }
    var dateLabel by remember { mutableStateOf("Past 7 Days") }

    val filteredMeals = mealHistory.filter { it.mealType == selectedMealType }

    val datePicker = remember {
        val c = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply { set(year, month, day) }
                dateLabel = SimpleDateFormat("MMM d, yyyy", Locale.US).format(picked.time)
            },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightMint)
            .padding(24.dp)
    ) {
        Text(
            text = "Filter meals",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Text(
            text = "MEAL TYPE",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Breakfast", "Lunch", "Dinner").forEach { type ->
                val isSelected = selectedMealType == type
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .background(if (isSelected) DarkGreen else Color.White, RoundedCornerShape(20.dp))
                        .border(1.dp, DarkGreen, RoundedCornerShape(20.dp))
                        .clickable { selectedMealType = type },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = type,
                        color = if (isSelected) Color.White else Color.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Date Range",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White, RoundedCornerShape(28.dp))
                .border(1.dp, DarkGreen, RoundedCornerShape(28.dp))
                .clickable { datePicker.show() },
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("📅", fontSize = 20.sp)
                Spacer(Modifier.width(12.dp))
                Text(dateLabel, fontSize = 16.sp, color = Color.Black)
            }
        }

        Spacer(Modifier.height(32.dp))

        Text(
            text = "Today ${SimpleDateFormat("h:mm a", Locale.US).format(Date())}",
            fontSize = 20.sp,
            color = Color.Gray,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        if (filteredMeals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFBDBDBD), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("No photos saved yet", color = Color.DarkGray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredMeals.size) { index ->
                    val entry = filteredMeals[index]
                    Image(
                        bitmap = entry.bitmap.asImageBitmap(),
                        contentDescription = "Meal Photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onAddMealClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD85B30))
        ) {
            Text("Confirm", fontSize = 18.sp, color = Color.White)
        }
    }
}