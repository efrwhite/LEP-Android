package com.example.nutritionlep

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

data class MealEntry(val mealType: String, val bitmap: Bitmap)
data class MedicationEntry(val name: String, val bitmap: Bitmap)

@SuppressLint("MutableCollectionMutableState")
@Composable
fun LepDemo(initialLanguage: String, currentUser: User?, onExit: () -> Unit) {
    val nav = rememberNavController()
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()

    var entries by rememberSaveable { mutableStateOf(arrayListOf<String>()) }

    // State for the User
    var user by remember { mutableStateOf(currentUser) }
    if (user == null) {
        LaunchedEffect(Unit) {
            user = db.userDao().getFirstUser()
        }
    }

    var dialog by rememberSaveable { mutableStateOf("") }
    var meal by rememberSaveable { mutableStateOf("Meal") }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var mealHistory by remember { mutableStateOf(listOf<MealEntry>()) }
    var medicationHistory by remember { mutableStateOf(listOf<MedicationEntry>()) }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            photo = bitmap
            mealHistory = mealHistory + MealEntry(meal, bitmap)
            nav.navigate("photo")
        }
    }

    NavHost(nav, startDestination = "home") {
        composable("home") {
            LepHomeScreen(
                onPhoto = { selected ->
                    meal = selected ?: "Meal"
                    try { camera.launch(null) } catch (_: ActivityNotFoundException) { dialog = "Camera unavailable" }
                },
                onHistory = { nav.navigate("history") },
                onMedication = { nav.navigate("medication") },
                onSugar = { nav.navigate("sugar") },
                onProfile = { nav.navigate("profile") },
                onLanguage = { dialog = "Language" },
                languageCode = when (initialLanguage) {
                    "Español" -> "ES"; "한국인" -> "KO"; "Français" -> "FR"; "Deutsch" -> "DE"; else -> "EN"
                }
            )
        }

        composable("photo") {
            DemoPage(meal) {
                photo?.let { Image(it.asImageBitmap(), "Food photo preview", Modifier.fillMaxWidth().height(240.dp)) }
                Button(onClick = { nav.navigate("log") }) { Text("Add optional blood sugar reading") }
                TextButton(onClick = { nav.popBackStack("home", false) }) { Text("Done") }
            }
        }

        composable("history") {
            HistoryHubScreen(
                mealHistory = mealHistory,
                onAddMeal = { nav.popBackStack("home", false) },
                onBack = { nav.popBackStack("home", false) }
            )
        }

        composable("medication") {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                MedicationHistoryScreen(
                    medicationEntries = medicationHistory,
                    onSave = { newName, newBitmap ->
                        medicationHistory = medicationHistory + MedicationEntry(newName, newBitmap)
                    },
                    onBack = { nav.popBackStack("home", false) }
                )
            }
        }

        composable("sugar") {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                LepBloodSugarScreen(
                    onSave = { reading, timing, time ->
                        val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(time))
                        entries = ArrayList(listOf("$reading mg/dL · $timing\n$date") + entries)
                        nav.navigate("home")
                    },
                    onBack = { nav.popBackStack("home", false) }
                )
            }
        }

        composable("log") {
            LepBloodSugarScreen(
                onSave = { reading, timing, time ->
                    val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(time))
                    entries = ArrayList(listOf("$reading mg/dL · $timing\n$date") + entries)
                    nav.navigate("history") { popUpTo("home"); launchSingleTop = true }
                },
                onBack = { nav.popBackStack("home", false) }
            )
        }

        composable("profile") {
            LepProfileScreen(
                user = user,
                onUpdateUser = { updatedUser ->
                    scope.launch {
                        db.userDao().updateUser(updatedUser)
                        user = updatedUser
                    }
                },
                onShare = { dialog = "Share log with the Clinic" },
                onSetting = { setting ->
                    dialog = when (setting) {
                        LepSetting.Privacy -> "Privacy & what we share"
                        LepSetting.TextSize -> "Text Size"
                        LepSetting.Reminders -> "Reminders"
                        LepSetting.Language -> "Language"
                    }
                },
                onSignOut = onExit,
                onBack = { nav.popBackStack("home", false) }
            )
        }
    }

    if (dialog.isNotEmpty() && dialog != "Edit Profile") {
        AlertDialog(onDismissRequest = { dialog = "" }, title = { Text(dialog) }, text = {
            Text(when (dialog) {
                "Camera unavailable" -> "This device has no camera app available."
                "Share log with the Clinic" -> "Clinic sharing is unavailable in the demo."
                "Privacy & what we share" -> "Demo readings stay in this session. Signing out clears them."
                "Language" -> "Your welcome-screen selection is $initialLanguage. These demo screens use English."
                "Text Size" -> "Text follows the device font size setting."
                else -> "The profile shows a sample schedule. Demo reminders are off."
            })
        }, confirmButton = {
            TextButton(onClick = { dialog = "" }) { Text("OK") }
        })
    }
}

@Composable
private fun DemoPage(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = Color(0xFFE8F5EE), modifier = Modifier.fillMaxSize()) {
        Column(Modifier.systemBarsPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            content()
        }
    }
}