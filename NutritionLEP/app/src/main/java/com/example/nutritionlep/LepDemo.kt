package com.example.nutritionlep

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
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import java.text.DateFormat
import java.util.Date

@Composable
fun LepDemo(initialLanguage: String, onExit: () -> Unit) {
    val nav = rememberNavController()
    var entries by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var name by rememberSaveable { mutableStateOf("Anush Pradhan") }
    var dialog by rememberSaveable { mutableStateOf("") }
    var meal by rememberSaveable { mutableStateOf("Meal") }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            photo = bitmap
            nav.navigate("photo")
        }
    }
    NavHost(nav, startDestination = "home") {
        composable("home") {
            LepHomeScreen(onPhoto = { selected ->
                meal = selected ?: "Meal"
                try { camera.launch(null) } catch (_: ActivityNotFoundException) { dialog = "Camera unavailable" }
            }, onHistory = { nav.navigate("history") }, onProfile = { nav.navigate("profile") },
                onLanguage = { dialog = "Language" }, languageCode = when (initialLanguage) {
                    "Español" -> "ES"; "한국인" -> "KO"; "Français" -> "FR"; "Deutsch" -> "DE"; else -> "EN"
                })
        }
        composable("photo") {
            DemoPage(meal) {
                photo?.let { Image(it.asImageBitmap(), "Food photo preview", Modifier.fillMaxWidth().height(240.dp)) }
                Button(onClick = { nav.navigate("log") }) { Text("Add optional blood sugar reading") }
                TextButton(onClick = { nav.popBackStack("home", false) }) { Text("Done") }
            }
        }
        composable("history") {
            DemoPage("History") {
                Button(onClick = { nav.navigate("log") }) { Text("Add blood sugar reading") }
                if (entries.isEmpty()) Text("No readings in this demo session.")
                entries.forEach { Text(it); HorizontalDivider() }
                TextButton(onClick = { nav.popBackStack() }) { Text("Back to Home") }
            }
        }
        composable("log") {
            LepBloodSugarScreen { reading, timing, time ->
                val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(time))
                entries = ArrayList(listOf("$reading mg/dL · $timing\n$date") + entries)
                nav.navigate("history") { popUpTo("home"); launchSingleTop = true }
            }
        }
        composable("profile") {
            LepProfileScreen(name, "VCU School of Business", initialLanguage, "Large", "3 times a day",
                onEdit = { dialog = "Edit Profile" }, onShare = { dialog = "Share log with the Clinic" },
                onSetting = { dialog = when (it) {
                    LepSetting.Privacy -> "Privacy & what we share"
                    LepSetting.TextSize -> "Text Size"
                    LepSetting.Reminders -> "Reminders"
                    LepSetting.Language -> "Language"
                } }, onSignOut = onExit)
        }
    }
    if (dialog.isNotEmpty()) {
        var draft by rememberSaveable(dialog) { mutableStateOf(name) }
        AlertDialog(onDismissRequest = { dialog = "" }, title = { Text(dialog) }, text = {
            if (dialog == "Edit Profile") {
                OutlinedTextField(draft, { draft = it }, label = { Text("Display name") }, singleLine = true)
            } else Text(when (dialog) {
                "Camera unavailable" -> "This device has no camera app available."
                "Share log with the Clinic" -> "Clinic sharing is unavailable in the demo."
                "Privacy & what we share" -> "Demo readings stay in this session. Signing out clears them."
                "Language" -> "Your welcome-screen selection is $initialLanguage. These demo screens use English."
                "Text Size" -> "Text follows the device font size setting."
                else -> "The profile shows a sample schedule. Demo reminders are off."
            })
        }, confirmButton = {
            TextButton(enabled = dialog != "Edit Profile" || draft.isNotBlank(), onClick = {
                if (dialog == "Edit Profile") name = draft.trim()
                dialog = ""
            }) { Text(if (dialog == "Edit Profile") "Save" else "OK") }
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
