package com.example.nutritionlep

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutritionlep.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import androidx.core.graphics.scale

private enum class ScanResult {
    NONE, SUCCESS, FAILED
}

@Composable
fun MedicationHistoryScreen(
    medicationEntries: List<MedicationEntry>,
    onSave: (String, Bitmap) -> Unit,
    onBack: () -> Unit
) {
    var isScanning by remember { mutableStateOf(false) }
    var isMedication by remember { mutableStateOf(true) }
    var capturedImage by remember { mutableStateOf<Bitmap?>(null) }
    var medicationName by remember { mutableStateOf("") }

    var statusMessage by remember { mutableStateOf("Take a photo of the label") }
    var scanResult by remember { mutableStateOf(ScanResult.NONE) }

    var selectedMedicationForView by remember { mutableStateOf<MedicationEntry?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedImage = bitmap
            isScanning = true
            statusMessage = "Scanning..."
            scanResult = ScanResult.NONE
            medicationName = ""
        }
    }

    LaunchedEffect(isScanning) {
        if (isScanning && capturedImage != null) {
            delay(1500.milliseconds)
            val hasText = withContext(Dispatchers.Default) {
                analyzeImageForText(capturedImage!!)
            }
            isScanning = false
            if (hasText) {
                scanResult = ScanResult.SUCCESS
                statusMessage = "Label looks Clear"
            } else {
                scanResult = ScanResult.FAILED
                statusMessage = "⚠ Unclear / No Text Found"
            }
        }
    }

    val canSave = capturedImage != null && medicationName.isNotBlank()

    if (selectedMedicationForView != null) {
        AlertDialog(
            onDismissRequest = { selectedMedicationForView = null },
            title = { Text(selectedMedicationForView!!.name, fontWeight = FontWeight.Bold) },
            text = {
                Image(
                    bitmap = selectedMedicationForView!!.bitmap.asImageBitmap(),
                    contentDescription = "Saved Medication Label",
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    contentScale = ContentScale.Fit
                )
            },
            confirmButton = {
                TextButton(onClick = { selectedMedicationForView = null }) {
                    Text("Close")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BackButton(onClick = onBack)
        Spacer(Modifier.height(16.dp))

        Text(
            text = "Medicine History",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        )

        val pillColor = when {
            isScanning -> Color.Gray
            scanResult == ScanResult.SUCCESS -> DarkGreen
            scanResult == ScanResult.FAILED -> Color(0xFFD85B30)
            else -> Color.LightGray
        }

        Box(
            modifier = Modifier
                .background(pillColor, RoundedCornerShape(20.dp))
                .clickable(enabled = !isScanning) { cameraLauncher.launch(null) }
                .padding(horizontal = 24.dp, vertical = 10.dp)
        ) {
            Text(
                text = if (scanResult == ScanResult.SUCCESS) "✓ $statusMessage" else statusMessage,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(Color.White, RoundedCornerShape(12.dp))
                .border(1.dp, if (scanResult == ScanResult.SUCCESS) DarkGreen else if (scanResult == ScanResult.FAILED) Color(0xFFD85B30) else Color.Gray, RoundedCornerShape(12.dp))
                .clickable { cameraLauncher.launch(null) },
            contentAlignment = Alignment.Center
        ) {
            if (capturedImage != null) {
                Image(
                    bitmap = capturedImage!!.asImageBitmap(),
                    contentDescription = "Captured Label",
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "Tap to take photo",
                    modifier = Modifier.size(50.dp),
                    tint = Color.Gray
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = medicationName,
                onValueChange = { medicationName = it },
                label = { Text("Medication Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DarkGreen,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = DarkGreen
                )
            )
            Spacer(Modifier.height(4.dp))

            val helperText = when (scanResult) {
                ScanResult.SUCCESS -> "We detected text. Please type the name exactly as shown."
                ScanResult.FAILED -> "We couldn't read the text. Please type it manually to save."
                else -> "Take a photo, then type the name of the medication."
            }

            Text(
                text = helperText,
                fontSize = 14.sp,
                color = if (scanResult == ScanResult.FAILED) Color(0xFFD85B30) else Color.Gray
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .border(1.dp, if (isMedication) Color(0xFFD85B30) else DarkGreen, RoundedCornerShape(8.dp))
                    .clickable { isMedication = true }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("❖", fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Text("Medication", fontSize = 14.sp, color = Color.Black)
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .border(1.dp, if (!isMedication) Color(0xFFD85B30) else DarkGreen, RoundedCornerShape(8.dp))
                    .clickable { isMedication = false }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✦", fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Text("Supplement", fontSize = 14.sp, color = Color.Black)
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                onSave(medicationName, capturedImage!!)

                medicationName = ""
                capturedImage = null
                scanResult = ScanResult.NONE
                statusMessage = "Take a photo of the label"
                isMedication = true
            },
            enabled = canSave,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkGreen,
                disabledContainerColor = DarkGreen.copy(alpha = 0.4f),
                disabledContentColor = Color.White.copy(alpha = 0.6f)
            )
        ) {
            Text("Save reading", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))

        if (medicationEntries.isNotEmpty()) {
            Text(
                "Saved Medications",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            medicationEntries.forEach { med ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { selectedMedicationForView = med },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = med.name,
                        modifier = Modifier.padding(16.dp),
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

private fun analyzeImageForText(bitmap: Bitmap): Boolean {
    val smallBitmap = bitmap.scale(100, 100, false)
    var totalDifference = 0L
    var pixelCount = 0

    val pixels = IntArray(100 * 100)
    smallBitmap.getPixels(pixels, 0, 100, 0, 0, 100, 100)

    for (i in 0 until pixels.size - 1) {
        val brightness1 = (AndroidColor.red(pixels[i]) + AndroidColor.green(pixels[i]) + AndroidColor.blue(pixels[i])) / 3
        val brightness2 = (AndroidColor.red(pixels[i + 1]) + AndroidColor.green(pixels[i + 1]) + AndroidColor.blue(pixels[i + 1])) / 3

        totalDifference += abs(brightness1 - brightness2)
        pixelCount++
    }

    val averageDifference = if (pixelCount > 0) totalDifference / pixelCount else 0
    return averageDifference > 12
}