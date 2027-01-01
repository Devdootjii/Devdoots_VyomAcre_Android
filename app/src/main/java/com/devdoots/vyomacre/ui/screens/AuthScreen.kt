package com.devdoots.vyomacre.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devdoots.vyomacre.ui.APP_VERSION
import com.devdoots.vyomacre.ui.VersionTag
import com.devdoots.vyomacre.ui.VyomLogo
import com.devdoots.vyomacre.ui.theme.*
import com.devdoots.vyomacre.vm.MainViewModel

@Composable
fun AuthScreen(
    vm: MainViewModel,
    snackbar: SnackbarHostState,
    startInSignup: Boolean,
    onBack: () -> Unit
) {
    var isLogin by remember { mutableStateOf(!startInSignup) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("seeker") }
    var showForgot by remember { mutableStateOf(false) }
    var showPrivacy by remember { mutableStateOf(false) }
    var consent by remember { mutableStateOf(false) }
    val busy by vm.busy.collectAsState()

    Scaffold(
        containerColor = Bg,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VyomLogo(34.dp)
                Spacer(Modifier.width(9.dp))
                Text("Vyom", color = TextMain, fontFamily = SpaceGrotesk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Acre", color = Green, fontFamily = SpaceGrotesk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Green.copy(alpha = 0.12f))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(APP_VERSION, color = Green, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.width(10.dp))
                Text("Back", color = Muted, fontSize = 13.sp, modifier = Modifier.clickable { onBack() })
            }

            Spacer(Modifier.height(30.dp))
            Text(
                if (isLogin) "Welcome back" else "Create your account",
                color = TextMain,
                fontFamily = SpaceGrotesk,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (isLogin) "Sign in to list rooftops or send lease requests."
                else "It's free for owners and businesses. Choose how you want to use VyomAcre.",
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(24.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(Panel2)
                    .border(1.dp, Line, RoundedCornerShape(15.dp))
                    .padding(4.dp)
            ) {
                ToggleChip("Sign in", isLogin, Modifier.weight(1f)) { isLogin = true }
                ToggleChip("Sign up", !isLogin, Modifier.weight(1f)) { isLogin = false }
            }

            Spacer(Modifier.height(22.dp))

            if (!isLogin) {
                Field("Full name", name, KeyboardType.Text) { name = it }
                Field("Email", email, KeyboardType.Email) { email = it }
                Field("Phone (10 digits)", phone, KeyboardType.Phone) { phone = it }
                Field("Password (min 6 characters)", password, KeyboardType.Password, true) { password = it }

                Spacer(Modifier.height(4.dp))
                Text("I am a", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RoleChip("Property owner", "List my rooftop", role == "owner", Modifier.weight(1f)) { role = "owner" }
                    RoleChip("Business", "Lease space", role == "seeker", Modifier.weight(1f)) { role = "seeker" }
                }

                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = consent,
                        onCheckedChange = { consent = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Green,
                            uncheckedColor = Line2,
                            checkmarkColor = GreenDark
                        )
                    )
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text("I agree to the privacy policy", color = Text2, fontSize = 12.5.sp)
                        Text(
                            "Tap to read what VyomAcre keeps",
                            color = Green,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { showPrivacy = true }
                        )
                    }
                }
            } else {
                Field("Email", email, KeyboardType.Email) { email = it }
                Field("Password", password, KeyboardType.Password, true) { password = it }
                Text(
                    "Forgot password?",
                    color = Green,
                    fontSize = 12.5.sp,
                    modifier = Modifier.clickable { showForgot = true }
                )
            }

            Spacer(Modifier.height(26.dp))

            Button(
                onClick = {
                    if (isLogin) vm.login(email, password)
                    else vm.signup(name, email, phone, password, role, consent)
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = GreenDark)
            ) {
                if (busy) {
                    CircularProgressIndicator(color = GreenDark, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text(if (isLogin) "Sign in" else "Create account", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "Heads up: the backend runs on free hosting, so the very first request can take 30–60 seconds while it wakes up.",
                color = Muted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
            Spacer(Modifier.height(12.dp))
            VersionTag()
            Spacer(Modifier.height(28.dp))
        }
    }

    if (showForgot) {
        ForgotPasswordScreen(vm) { showForgot = false }
        return
    }
    if (showPrivacy) {
        PrivacyScreen { showPrivacy = false }
        return
    }
}

@Composable
private fun ToggleChip(label: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) Green else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (active) GreenDark else Muted,
            fontFamily = SpaceGrotesk,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun RoleChip(label: String, hint: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) Green.copy(alpha = 0.14f) else Panel)
            .border(1.dp, if (active) Green.copy(alpha = 0.6f) else Line2, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = if (active) Green else Text2, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(hint, color = Muted, fontSize = 10.5.sp)
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    keyboard: KeyboardType,
    isPassword: Boolean = false,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Green,
            unfocusedBorderColor = Line2,
            focusedLabelColor = Green,
            unfocusedLabelColor = Muted,
            focusedTextColor = TextMain,
            unfocusedTextColor = TextMain,
            cursorColor = Green,
            focusedContainerColor = Panel2,
            unfocusedContainerColor = Panel2
        ),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    )
}
