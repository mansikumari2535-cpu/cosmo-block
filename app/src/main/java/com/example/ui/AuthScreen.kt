package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.AuthRepository
import com.example.ui.theme.CosmoCyan
import com.example.ui.theme.CosmoViolet
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.SpaceAbyss
import com.example.ui.theme.SpaceBorder
import com.example.ui.theme.SpacePanel
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private enum class AuthScreenMode {
    CHOICE,
    CREATE_ACCOUNT,
    LOGIN
}

@Composable
fun AuthScreen(
    authRepository: AuthRepository,
    onAuthenticated: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf(AuthScreenMode.CHOICE) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = mode != AuthScreenMode.CHOICE) {
        errorMessage = null
        password = ""
        confirmPassword = ""
        mode = AuthScreenMode.CHOICE
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_space_hero),
            contentDescription = "Cosmo Block deep space backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.42f
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            SpaceVoid.copy(alpha = 0.62f),
                            SpaceAbyss.copy(alpha = 0.86f),
                            SpaceVoid.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(CosmoCyan, CosmoViolet)),
                        shape = RoundedCornerShape(24.dp)
                    ),
                shape = RoundedCornerShape(24.dp),
                color = SpacePanel.copy(alpha = 0.94f),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (mode != AuthScreenMode.CHOICE) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    errorMessage = null
                                    password = ""
                                    confirmPassword = ""
                                    mode = AuthScreenMode.CHOICE
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("auth_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = CosmoCyan
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (mode == AuthScreenMode.CREATE_ACCOUNT) "CREATE ACCOUNT" else "COMMANDER LOGIN",
                                style = MaterialTheme.typography.headlineSmall,
                                color = CosmoCyan
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_cosmo_icon),
                            contentDescription = "Cosmo Block Emblem",
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(2.dp, CosmoCyan, RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "COSMO BLOCK",
                            style = MaterialTheme.typography.headlineLarge,
                            color = CosmoCyan,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "3D Voxel Solar System Adventure",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Create your explorer account or log in to resume your worlds, inventory, suits, and planetary progress.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            AuthFeaturePill(Icons.Default.Public, "10 Planets")
                            AuthFeaturePill(Icons.Default.Explore, "3D Engine")
                            AuthFeaturePill(Icons.Default.RocketLaunch, "10 Bosses")
                        }
                        Spacer(Modifier.height(24.dp))
                    }

                    when (mode) {
                        AuthScreenMode.CHOICE -> {
                            Button(
                                onClick = {
                                    errorMessage = null
                                    password = ""
                                    confirmPassword = ""
                                    mode = AuthScreenMode.CREATE_ACCOUNT
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("choice_create_account_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CosmoCyan,
                                    contentColor = SpaceVoid
                                )
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "CREATE ACCOUNT",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = {
                                    errorMessage = null
                                    password = ""
                                    confirmPassword = ""
                                    mode = AuthScreenMode.LOGIN
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("choice_login_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = CosmoViolet)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "LOGIN",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        AuthScreenMode.CREATE_ACCOUNT -> {
                            CosmoTextField(
                                value = username,
                                onValueChange = { username = it; errorMessage = null },
                                label = "Username (3-24 chars)",
                                icon = Icons.Default.Person,
                                testTag = "register_username_input"
                            )
                            Spacer(Modifier.height(12.dp))
                            CosmoPasswordField(
                                value = password,
                                onValueChange = { password = it; errorMessage = null },
                                label = "Password (min 6 chars)",
                                visible = showPassword,
                                onToggleVisible = { showPassword = !showPassword },
                                testTag = "register_password_input"
                            )
                            Spacer(Modifier.height(12.dp))
                            CosmoPasswordField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it; errorMessage = null },
                                label = "Confirm Password",
                                visible = showConfirmPassword,
                                onToggleVisible = { showConfirmPassword = !showConfirmPassword },
                                testTag = "register_confirm_password_input"
                            )

                            if (errorMessage != null) {
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = errorMessage!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CrimsonAlert,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(Modifier.height(20.dp))
                            Button(
                                onClick = {
                                    errorMessage = null
                                    isLoading = true
                                    scope.launch {
                                        val res = authRepository.register(username, password, confirmPassword)
                                        isLoading = false
                                        res.onSuccess {
                                            password = ""
                                            confirmPassword = ""
                                            onAuthenticated()
                                        }.onFailure { err ->
                                            errorMessage = err.message ?: "Account creation failed."
                                        }
                                    }
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("register_submit_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CosmoCyan,
                                    contentColor = SpaceVoid
                                )
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(Modifier.size(22.dp), color = SpaceVoid, strokeWidth = 2.5.dp)
                                } else {
                                    Text("CREATE ACCOUNT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            TextButton(
                                onClick = {
                                    errorMessage = null
                                    password = ""
                                    mode = AuthScreenMode.LOGIN
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("Already have an account? Login", color = CosmoCyan)
                            }
                        }

                        AuthScreenMode.LOGIN -> {
                            CosmoTextField(
                                value = username,
                                onValueChange = { username = it; errorMessage = null },
                                label = "Username",
                                icon = Icons.Default.Person,
                                testTag = "login_username_input"
                            )
                            Spacer(Modifier.height(12.dp))
                            CosmoPasswordField(
                                value = password,
                                onValueChange = { password = it; errorMessage = null },
                                label = "Password",
                                visible = showPassword,
                                onToggleVisible = { showPassword = !showPassword },
                                testTag = "login_password_input"
                            )

                            if (errorMessage != null) {
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = errorMessage!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CrimsonAlert,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(Modifier.height(20.dp))
                            Button(
                                onClick = {
                                    errorMessage = null
                                    isLoading = true
                                    scope.launch {
                                        val res = authRepository.login(username, password)
                                        isLoading = false
                                        res.onSuccess {
                                            password = ""
                                            confirmPassword = ""
                                            onAuthenticated()
                                        }.onFailure { err ->
                                            errorMessage = err.message ?: "Login failed."
                                        }
                                    }
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("login_submit_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CosmoViolet,
                                    contentColor = TextPrimary
                                )
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(Modifier.size(22.dp), color = TextPrimary, strokeWidth = 2.5.dp)
                                } else {
                                    Text("LOGIN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            TextButton(
                                onClick = {
                                    errorMessage = null
                                    password = ""
                                    confirmPassword = ""
                                    mode = AuthScreenMode.CREATE_ACCOUNT
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("New explorer? Create Account", color = CosmoCyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CosmoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = CosmoCyan) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CosmoCyan,
            unfocusedBorderColor = SpaceBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedLabelColor = CosmoCyan,
            unfocusedLabelColor = TextSecondary
        )
    )
}

@Composable
private fun CosmoPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = CosmoViolet) },
        trailingIcon = {
            IconButton(onClick = onToggleVisible, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(
                    imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (visible) "Hide password" else "Show password",
                    tint = TextSecondary
                )
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CosmoViolet,
            unfocusedBorderColor = SpaceBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedLabelColor = CosmoViolet,
            unfocusedLabelColor = TextSecondary
        )
    )
}

@Composable
private fun AuthFeaturePill(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(
        modifier = Modifier
            .background(SpaceAbyss, RoundedCornerShape(10.dp))
            .border(1.dp, SpaceBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = CosmoCyan, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White)
    }
}
