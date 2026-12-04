package com.example.nutritionlep

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutritionlep.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }
    var agreedToTerms by remember { mutableStateOf(false) }
    var agreedToHealthData by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val passwordsMatch = password.isNotEmpty() && password == confirmPassword
    val showPasswordMismatch = confirmPassword.isNotEmpty() && !passwordsMatch

    Surface(modifier = Modifier.fillMaxSize(), color = LightMint) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Register", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkGreen)
            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FieldLabel("First Name", Modifier.weight(1f))
                FieldLabel("Last Name",  Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StandardField(value = firstName, onValueChange = { firstName = it }, placeholder = "John", modifier = Modifier.weight(1f))
                StandardField(value = lastName, onValueChange = { lastName = it }, placeholder = "Doe", modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(14.dp))
            FieldLabel("E-mail")
            StandardField(value = email, onValueChange = { email = it }, placeholder = "Enter your email", keyboardType = KeyboardType.Email)
            Spacer(modifier = Modifier.height(14.dp))
            FieldLabel("Phone Number")
            StandardField(value = phone, onValueChange = { phone = it }, placeholder = "Enter your phone number", keyboardType = KeyboardType.Phone)
            Spacer(modifier = Modifier.height(14.dp))

            FieldLabel("Password")
            PasswordField(value = password, onValueChange = { password = it }, placeholder = "Enter your password", visible = passwordVisible, onToggleVisibility = { passwordVisible = !passwordVisible })
            Text("must contain 8 characters", fontSize = 11.sp, color = DarkGreen.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth().padding(top = 4.dp))

            Spacer(modifier = Modifier.height(14.dp))
            FieldLabel("Confirm Password")
            PasswordField(value = confirmPassword, onValueChange = { confirmPassword = it }, placeholder = "Re-enter your password", visible = confirmVisible, onToggleVisibility = { confirmVisible = !confirmVisible })
            if (showPasswordMismatch) {
                Text("Passwords do not match", fontSize = 11.sp, color = Color(0xFFC62828), modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            }
            Spacer(modifier = Modifier.height(14.dp))

            FieldLabel("Date of Birth (optional)")
            StandardField(value = dateOfBirth, onValueChange = { dateOfBirth = it }, placeholder = "MM / DD / YYYY")

            Spacer(modifier = Modifier.height(20.dp))
            CheckboxRow(checked = agreedToTerms, onCheckedChange = { agreedToTerms = it }, label = "I agree to the Terms of Service and Privacy Policy")
            Spacer(modifier = Modifier.height(8.dp))
            CheckboxRow(checked = agreedToHealthData, onCheckedChange = { agreedToHealthData = it }, label = "I consent to NutriSnap processing my nutrition and health data")
            Spacer(modifier = Modifier.height(24.dp))

            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = Color.Red, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
            }

            val formReady = firstName.isNotBlank() && lastName.isNotBlank() && email.isNotBlank() && password.isNotBlank() && passwordsMatch && agreedToTerms

            Button(
                onClick = {
                    scope.launch {
                        isLoading = true
                        errorMessage = ""
                        val existingUser = db.userDao().getUserByEmail(email)
                        if (existingUser != null) {
                            errorMessage = "An account with this email already exists."
                            isLoading = false
                        } else {
                            db.userDao().insertUser(User(firstName = firstName, lastName = lastName, email = email, password = password, phone = phone))
                            isLoading = false
                            onRegisterSuccess()
                        }
                    }
                },
                enabled = formReady && !isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepForest, contentColor = Color.White)
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text("Create Account", fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("By continuing, you agree to our Terms of Service and Privacy Policy.", fontSize = 11.sp, color = DarkGreen.copy(alpha = 0.6f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(text = text, fontSize = 13.sp, color = DarkGreen, modifier = modifier.fillMaxWidth().padding(bottom = 6.dp))
}

@Composable
private fun StandardField(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier, keyboardType: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, placeholder = { Text(placeholder, fontSize = 14.sp) },
        modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, focusedBorderColor = BrightMint, unfocusedBorderColor = Color.Transparent)
    )
}

@Composable
private fun PasswordField(value: String, onValueChange: (String) -> Unit, placeholder: String, visible: Boolean, onToggleVisibility: () -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, placeholder = { Text(placeholder, fontSize = 14.sp) },
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true, visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onToggleVisibility) {
                Icon(imageVector = if (visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, contentDescription = "Toggle", tint = DarkGreen.copy(alpha = 0.6f))
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, focusedBorderColor = BrightMint, unfocusedBorderColor = Color.Transparent)
    )
}

@Composable
private fun CheckboxRow(checked: Boolean, onCheckedChange: (Boolean) -> Unit, label: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange, colors = CheckboxDefaults.colors(checkedColor = DeepForest, uncheckedColor = DarkGreen.copy(alpha = 0.5f), checkmarkColor = Color.White))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 12.sp, color = DarkGreen, lineHeight = 16.sp)
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun RegisterPreview() {
    RegisterScreen(onRegisterSuccess = {})
}