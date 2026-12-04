package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RubyAlert
import com.example.ui.theme.RubyContainer
import com.example.ui.theme.SilverSlate

@Composable
fun AuthScreen(
    googleEmail: String,
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (String, String) -> Unit,
    onAdminDirectLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onClearError: () -> Unit,
    onSwitchGoogleAccount: () -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showAdminSecretDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianBlack, GoldContainer.copy(alpha = 0.25f), ObsidianBlack)
                )
            )
            .systemBarsPadding()
            .imePadding()
    ) {
        // Discreet Secret Admin Vault Icon in top-right
        IconButton(
            onClick = {
                onClearError()
                showAdminSecretDialog = true
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .testTag("admin_vault_trigger_button")
        ) {
            Icon(
                imageVector = Icons.Filled.AdminPanelSettings,
                contentDescription = "Admin Vault Login",
                tint = ChampagneGold.copy(alpha = 0.65f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(2.dp, ChampagneGold.copy(alpha = 0.7f)),
                        color = ObsidianBlack,
                        modifier = Modifier.size(84.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.toppay_app_icon_1796381677460),
                            contentDescription = "TopPay Emblem",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "TopPay",
                        style = MaterialTheme.typography.displayLarge,
                        color = RadiantGold
                    )
                    Text(
                        text = "Private Wealth • +10% Instant Deposit Bonus",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverSlate,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianElevated,
                        border = BorderStroke(1.dp, ObsidianCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            AuthModeTab(
                                label = "Mobile Login",
                                selected = !isRegisterMode,
                                onClick = {
                                    isRegisterMode = false
                                    onClearError()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_login")
                            )
                            AuthModeTab(
                                label = "Create Account",
                                selected = isRegisterMode,
                                onClick = {
                                    isRegisterMode = true
                                    onClearError()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_register")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    LuxuryCard(highlighted = true) {
                        AnimatedVisibility(visible = isRegisterMode) {
                            Column {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = {
                                        fullName = it
                                        onClearError()
                                    },
                                    label = { Text("Full Name") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Person, contentDescription = null, tint = ChampagneGold)
                                    },
                                    singleLine = true,
                                    colors = luxuryTextFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("fullname_input")
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                            }
                        }

                        OutlinedTextField(
                            value = mobileNumber,
                            onValueChange = { input ->
                                mobileNumber = input.filter { it.isDigit() }.take(10)
                                onClearError()
                            },
                            label = { Text("Mobile Number") },
                            placeholder = { Text("10-digit mobile number") },
                            prefix = {
                                Text(
                                    "+91 ",
                                    color = ChampagneGold,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = ChampagneGold)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = luxuryTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mobile_input")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                onClearError()
                            },
                            label = { Text("Password") },
                            placeholder = { Text("Enter password") },
                            leadingIcon = {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = ChampagneGold)
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = "Toggle password visibility",
                                        tint = SilverSlate
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            colors = luxuryTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_input")
                        )

                        AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                            Surface(
                                color = RubyContainer,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, RubyAlert.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp)
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RubyAlert,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = ChampagneGold, modifier = Modifier.size(28.dp))
                            }
                        } else {
                            GoldGradientButton(
                                text = if (isRegisterMode) "Create TopPay Account" else "Sign In to TopPay",
                                onClick = {
                                    if (isRegisterMode) {
                                        onRegister(fullName, mobileNumber, password)
                                    } else {
                                        onLogin(mobileNumber, password)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_submit_button")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        color = EmeraldContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Instant Demo Access",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldAccent
                                )
                                Text(
                                    text = "9876543210 • toppay123",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SilverSlate
                                )
                            }
                            TextButton(
                                onClick = {
                                    isRegisterMode = false
                                    mobileNumber = "9876543210"
                                    password = "toppay123"
                                    onLogin("9876543210", "toppay123")
                                },
                                modifier = Modifier.testTag("demo_login_button")
                            ) {
                                Text(
                                    text = "Auto Login",
                                    color = RadiantGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Cloud Sync: ${googleEmail.ifBlank { "Google Connected" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SilverSlate
                        )
                        TextButton(onClick = onSwitchGoogleAccount) {
                            Text("Switch", color = ChampagneGold, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }

    if (showAdminSecretDialog) {
        SecretAdminLoginDialog(
            errorMessage = errorMessage,
            onDismiss = {
                onClearError()
                showAdminSecretDialog = false
            },
            onSubmit = { secretNum, secretPass ->
                onAdminDirectLogin(secretNum, secretPass)
            }
        )
    }
}

@Composable
private fun SecretAdminLoginDialog(
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var secretNumber by remember { mutableStateOf("") }
    var secretPassword by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = RadiantGold,
        textContentColor = PearlWhite,
        title = { Text("Admin Vault Access") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter secret Admin number and password to view online user bio-data, credit accounts, and manage blocks.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverSlate
                )
                OutlinedTextField(
                    value = secretNumber,
                    onValueChange = { secretNumber = it.filter { ch -> ch.isDigit() }.take(10) },
                    label = { Text("Secret Admin Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = luxuryTextFieldColors(),
                    modifier = Modifier.testTag("admin_secret_number_input")
                )
                OutlinedTextField(
                    value = secretPassword,
                    onValueChange = { secretPassword = it },
                    label = { Text("Secret Admin Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = luxuryTextFieldColors(),
                    modifier = Modifier.testTag("admin_secret_password_input")
                )
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RubyAlert
                    )
                }
            }
        },
        confirmButton = {
            GoldGradientButton(
                text = "Unlock Admin",
                onClick = { onSubmit(secretNumber, secretPassword) },
                modifier = Modifier
                    .width(150.dp)
                    .testTag("admin_secret_submit_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverSlate)
            }
        }
    )
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) ChampagneGold else ObsidianElevated)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) ObsidianBlack else SilverSlate
        )
    }
}

@Composable
fun luxuryTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ChampagneGold,
    unfocusedBorderColor = ObsidianCardBorder,
    focusedLabelColor = RadiantGold,
    unfocusedLabelColor = SilverSlate,
    cursorColor = ChampagneGold,
    focusedTextColor = PearlWhite,
    unfocusedTextColor = PearlWhite,
    focusedContainerColor = ObsidianElevated,
    unfocusedContainerColor = ObsidianElevated
)
