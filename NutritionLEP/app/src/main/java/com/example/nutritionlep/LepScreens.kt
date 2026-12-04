package com.example.nutritionlep

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import java.io.File
import java.util.Calendar

private val mint = Color(0xFFE8F5EE)
private val green = Color(0xFF2E7D5B)
private val teal = Color(0xFF106D56)
private val ink = Color(0xFF0D3919)
private val soft = Color(0xFFF8FAF9)
private val amber = Color(0xFFE9A63D)
private val orange = Color(0xFFD85B30)
private val muted = Color(0xFF495970)

@Composable
private fun Label(value: String, size: Int, color: Color = Color.Black, bold: Boolean = false,
                  center: Boolean = false, @SuppressLint("ModifierParameter") modifier: Modifier = Modifier) {
    BasicText(value, modifier, style = TextStyle(color = color, fontSize = size.sp,
        lineHeight = (size * 1.18f).sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        textAlign = if (center) TextAlign.Center else TextAlign.Start))
}

private fun Modifier.panel(fill: Color, edge: Color, radius: Int): Modifier {
    val shape = RoundedCornerShape(radius.dp)
    return clip(shape).background(fill).border(1.dp, edge, shape)
}

@Composable
fun BackButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.ArrowBack,
            contentDescription = "Back",
            tint = teal
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "Back", fontSize = 16.sp, color = teal, fontWeight = FontWeight.Medium)
    }
}

private enum class Mark(val path: String) {
    Person("M3 21C3 13 21 13 21 21 M16 8A4 4 0 1 1 8 8A4 4 0 1 1 16 8Z"),
    Breakfast("M3 8H18V14C18 23 3 23 3 14Z M18 9H20C24 9 24 15 18 15 M2 22H20 M7 5L8 2 M11 5L12 2 M15 5L16 2"),
    Lunch("M5 7L7 3H17L19 7Z M6 8L8 21H16L18 8 M7 13H17 M7 15H17"),
    Dinner("M4 13C1 12 2 8 5 8C5 3 11 2 14 5C17 4 19 6 19 8C23 8 24 13 20 14H4Z M5 14L6 21H18L20 14 M10 14V21 M14 14V21"),
    Camera("M2 7H7L9 4H15L17 7H22V21H2Z M16 13A4 4 0 1 1 8 13A4 4 0 1 1 16 13Z"),
    Home("M2 10L12 2L22 10V22H2Z"),
    History("M2 10H9L11 12H18V22H2Z M6 9V4H12L14 6H23V17H19"),
    Profile("M2 2H22V22H2Z M4 21C5 14 19 14 20 21 M15 9A3 3 0 1 1 9 9A3 3 0 1 1 15 9Z"),
    Globe("M22 12A10 10 0 1 1 2 12A10 10 0 1 1 22 12Z M2 12H22 M12 2C5 5 5 19 12 22C19 19 19 5 12 2Z"),
    Lines("M2 5H22 M2 10H22 M2 15H22 M2 20H22"),
    Bell("M2 19H22L20 15V11C20 0 4 0 4 11V15Z M8 22Q12 25 16 22"),
    Lock("M4 10H20V23H4Z M7 10V7A5 5 0 0 1 17 7V10 M14 16A2 2 0 1 1 10 16A2 2 0 1 1 14 16Z"),
    Share("M15 3H3V22H21V13 M4 20L12 12L20 20 M19 10V2 M15 6L19 2L23 6"),
    Pill("M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 15c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"),
    Drop("M12 2.69l5.66 5.66a8 8 0 1 1-11.31 0z")
}

@Composable
private fun Glyph(mark: Mark, color: Color, size: Int) {
    val path = remember(mark) { PathParser().parsePathString(mark.path).toPath() }
    Canvas(Modifier.size(size.dp)) {
        val scaleFactor = this.size.minDimension / 24f
        withTransform({ scale(scaleFactor, scaleFactor, androidx.compose.ui.geometry.Offset.Zero) }) {
            drawPath(path, color, style = Stroke(1.4f, cap = androidx.compose.ui.graphics.StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round))
        }
    }
}

@Composable
fun LepHomeScreen(
    onPhoto: (meal: String?) -> Unit,
    onHistory: () -> Unit,
    onMedication: () -> Unit,
    onSugar: () -> Unit,
    onProfile: () -> Unit,
    onLanguage: () -> Unit,
    languageCode: String = "EN"
) {
    var meal by rememberSaveable { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().background(mint).systemBarsPadding()) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val homeHeight = maxHeight
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(CircleShape).clickable(onClickLabel = "Open profile", onClick = onProfile)
                        .semantics { contentDescription = "Profile" }, contentAlignment = Alignment.Center) {
                        Box(Modifier.size(38.dp).background(Color(0xFFCDD8DF), CircleShape), contentAlignment = Alignment.Center) {
                            Glyph(Mark.Person, teal, 30)
                        }
                    }
                    Box(Modifier.panel(Color.White, teal, 30).clickable(onClick = onLanguage).padding(horizontal = 16.dp, vertical = 7.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) { Glyph(Mark.Globe, teal, 16)
                            Spacer(Modifier.width(10.dp)); Label(languageCode, 15) }
                    }
                }
                Spacer(Modifier.height((homeHeight * .075f).coerceIn(18.dp, 60.dp)))
                Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    for ((name, icon) in listOf("Breakfast" to Mark.Breakfast, "Lunch" to Mark.Lunch, "Dinner" to Mark.Dinner)) {
                        Column(Modifier.weight(1f).panel(if (meal == name) Color(0xFFD2EADF) else soft,
                            if (meal == name) teal else Color(0xFF54AF88), 9)
                            .selectable(meal == name, role = Role.RadioButton) { meal = name }
                            .padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Glyph(icon, amber, 34); Spacer(Modifier.height(6.dp)); Label(name, 15)
                        }
                    }
                }
                Spacer(Modifier.height(26.dp))
                Column(Modifier.fillMaxWidth().heightIn(min = (homeHeight * .63f).coerceAtLeast(270.dp))
                    .clip(RoundedCornerShape(13.dp)).background(green).clickable { onPhoto(meal) }
                    .padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Box(Modifier.size(116.dp).background(amber, CircleShape), contentAlignment = Alignment.Center) {
                        Glyph(Mark.Camera, Color(0xFF222222), 43)
                    }
                    Spacer(Modifier.height(38.dp))
                    Label("Take a photo of your\nfood", 19, Color.White, bold = true, center = true)
                    Label("Tap to start", 15, Color.White)
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        Row(Modifier.fillMaxWidth().background(Color.White).padding(vertical = 8.dp)) {
            for ((name, icon) in listOf(
                "Home" to Mark.Home,
                "History" to Mark.History,
                "Medicine" to Mark.Pill,
                "Blood Sugar" to Mark.Drop,
                "Profile" to Mark.Profile
            )) {
                Column(
                    Modifier.weight(1f).clickable {
                        when (name) {
                            "History" -> onHistory()
                            "Medicine" -> onMedication()
                            "Blood Sugar" -> onSugar()
                            "Profile" -> onProfile()
                            else -> Unit
                        }
                    },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Glyph(icon, teal, 30)
                    Spacer(Modifier.height(4.dp))
                    Label(name, 10, center = true)
                }
            }
        }
    }
}

@Composable
fun LepBloodSugarScreen(onSave: (mgDl: Int, timing: String, timestampMillis: Long) -> Unit, onBack: () -> Unit) {
    val options = listOf("Fasting (Before Breakfast)", "Before a meal", "1–2 hrs after a meal", "Bedtime")
    var value by rememberSaveable { mutableStateOf("") }
    var timing by rememberSaveable { mutableStateOf(options[1]) }
    var timestamp by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    val context = LocalContext.current
    val date = Calendar.getInstance().apply { timeInMillis = timestamp }
    val today = android.text.format.DateUtils.isToday(timestamp)
    val dateText = if (today) "Today" else DateFormat.getDateFormat(context).format(date.time)
    val reading = value.toIntOrNull()?.takeIf { it > 0 }

    Column(Modifier.fillMaxSize().background(mint).systemBarsPadding().verticalScroll(rememberScrollState())
        .padding(horizontal = 26.dp, vertical = 32.dp)) {

        BackButton(onClick = onBack)
        Spacer(Modifier.height(16.dp))

        Label("Blood Sugar Log", 23, bold = true)
        Label("OPTIONAL", 13, ink, center = true, modifier = Modifier.panel(Color.White, teal, 20)
            .padding(horizontal = 20.dp, vertical = 3.dp))
        Spacer(Modifier.height(28.dp))
        Column(Modifier.fillMaxWidth().panel(soft, Color(0xFF54AF88), 10).padding(vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            BasicTextField(value, { if (it.length <= 4 && it.all { ch -> ch in '0'..'9' }) value = it },
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Blood sugar in milligrams per deciliter" },
                textStyle = TextStyle(color = ink, fontSize = 54.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                cursorBrush = SolidColor(teal), decorationBox = { field ->
                    Box(contentAlignment = Alignment.Center) {
                        if (value.isEmpty()) Label("000", 54, ink.copy(alpha = .45f), true)
                        field()
                    }
                })
            Label("mg/dL", 15)
        }
        Spacer(Modifier.height(14.dp)); Label("WHEN", 15, ink); Spacer(Modifier.height(6.dp))
        Column(Modifier.fillMaxWidth().panel(Color.White, teal, 16).selectableGroup().padding(12.dp)) {
            options.forEach { option ->
                Box(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (option == timing) mint else Color.White)
                    .selectable(option == timing, role = Role.RadioButton) { timing = option }
                    .heightIn(min = 48.dp).padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.CenterStart) {
                    Label(option, 18, teal)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Column(Modifier.fillMaxWidth().panel(Color.White, ink, 14).clickable {
            DatePickerDialog(context, { _, year, month, day ->
                val chosen = Calendar.getInstance().apply { timeInMillis = timestamp; set(year, month, day) }
                TimePickerDialog(context, { _, h, m ->
                    chosen.set(Calendar.HOUR_OF_DAY, h); chosen.set(Calendar.MINUTE, m)
                    chosen.set(Calendar.SECOND, 0); chosen.set(Calendar.MILLISECOND, 0)
                    timestamp = chosen.timeInMillis
                }, chosen.get(Calendar.HOUR_OF_DAY), chosen.get(Calendar.MINUTE), DateFormat.is24HourFormat(context)).show()
            }, date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH)).show()
        }.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Label("Date & time", 16, muted, modifier = Modifier.weight(1f))
                Label("$dateText, ${DateFormat.getTimeFormat(context).format(date.time)}", 16, ink)
            }
        }
        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (reading == null) green else teal)
            .clickable(enabled = reading != null, role = Role.Button) { reading?.let { onSave(it, timing, timestamp) } }
            .padding(18.dp), contentAlignment = Alignment.Center) { Label("Save reading", 18, Color.White, true) }
    }
}

enum class LepSetting { Language, TextSize, Reminders, Privacy }

@Composable
fun LepProfileScreen(
    user: User?,
    onUpdateUser: (User) -> Unit,
    onShare: () -> Unit,
    onSetting: (LepSetting) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    var editFirstName by remember { mutableStateOf("") }
    var editLastName by remember { mutableStateOf("") }
    var editEmail by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editPassword by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null && user != null) {
            val savedFile = ImageStorageHelper.saveImageToInternalStorage(context, uri)
            if (savedFile != null) {
                onUpdateUser(user.copy(profileImageUri = savedFile.absolutePath))
            }
        }
    }

    if (user != null && showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = editFirstName, onValueChange = { editFirstName = it },
                        label = { Text("First Name") }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = editLastName, onValueChange = { editLastName = it },
                        label = { Text("Last Name") }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = editEmail, onValueChange = { editEmail = it },
                        label = { Text("Email") }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = editPhone, onValueChange = { editPhone = it },
                        label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = editPassword, onValueChange = { editPassword = it },
                        label = { Text("Password") }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val updatedUser = user.copy(
                        firstName = editFirstName,
                        lastName = editLastName,
                        email = editEmail,
                        phone = editPhone,
                        password = editPassword
                    )
                    onUpdateUser(updatedUser)
                    showEditDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(mint).systemBarsPadding()) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
            .padding(horizontal = 24.dp, vertical = 22.dp)) {

            BackButton(onClick = onBack)
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(88.dp).panel(Color(0xFFE2E8EF), green, 48).clickable {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    contentAlignment = Alignment.Center
                ) {
                    if (user?.profileImageUri != null) {
                        AsyncImage(
                            model = File(user.profileImageUri),
                            contentDescription = "Profile Picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        Glyph(Mark.Person, Color.Black, 32)
                    }
                }
                Spacer(Modifier.width(20.dp))
                Column {
                    val displayName = if (user != null) "${user.firstName} ${user.lastName}" else "Loading..."
                    Label(displayName, 19, bold = true)

                    Spacer(Modifier.height(5.dp))
                    Label("Edit Profile", 13, Color.White, true, modifier = Modifier.background(orange)
                        .clickable {
                            if (user != null) {
                                editFirstName = user.firstName
                                editLastName = user.lastName
                                editEmail = user.email
                                editPhone = user.phone
                                editPassword = user.password
                                showEditDialog = true
                            }
                        }.padding(horizontal = 14.dp, vertical = 8.dp))
                }
            }
            Spacer(Modifier.height(34.dp))
            Row(Modifier.fillMaxWidth().panel(Color.White, orange, 0).clickable(onClick = onShare)
                .padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(66.dp).background(orange, CircleShape), contentAlignment = Alignment.Center) {
                    Glyph(Mark.Share, Color.Black, 27)
                }
                Spacer(Modifier.width(12.dp))
                Column { Label("Share log with the Clinic", 22); Spacer(Modifier.height(3.dp)); Label("Send photo to the doctor", 12) }
            }
            Spacer(Modifier.height(38.dp)); Label("SETTINGS", 15, muted); Spacer(Modifier.height(5.dp))
            val rows = listOf(Triple("Language", "English", Mark.Globe), Triple("Text Size", "Large", Mark.Lines),
                Triple("Reminders", "3 times a day", Mark.Bell), Triple("Privacy & what we share", "", Mark.Lock))
            Column(Modifier.fillMaxWidth().panel(Color.White, teal, 14)) {
                rows.forEachIndexed { i, (title, detail, icon) ->
                    if (i > 0) Spacer(Modifier.fillMaxWidth().height(1.dp).background(teal))
                    Row(Modifier.fillMaxWidth().clickable { onSetting(LepSetting.entries[i]) }
                        .padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(57.dp).background(mint, RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) {
                            Glyph(icon, teal, 26)
                        }
                        Spacer(Modifier.width(22.dp))
                        Column { Label(title, 17); if (detail.isNotEmpty()) Label(detail, 12, muted) }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth().padding(top = 32.dp).clickable(onClick = onSignOut).padding(12.dp),
                contentAlignment = Alignment.Center) { Label("Sign out", 16, orange, true) }
        }
    }
}

@Preview(name = "Home", widthDp = 390, heightDp = 844, showBackground = true)
@Composable private fun PreviewLepHome() { LepHomeScreen({}, {}, {}, {}, {}, {}) }

@Preview(name = "Blood Sugar Log", widthDp = 390, heightDp = 844, showBackground = true)
@Composable private fun PreviewLepLog() { LepBloodSugarScreen({ _, _, _ -> }, {}) }

@Preview(name = "Profile", widthDp = 390, heightDp = 844, showBackground = true)
@Composable private fun PreviewLepProfile() {
    LepProfileScreen(
        user = null,
        onUpdateUser = {},
        onShare = {},
        onSetting = {},
        onSignOut = {},
        onBack = {}
    )
}