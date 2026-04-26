package com.example.labtest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.labtest.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()
        setContent {
            Surface(color = Color.White) {
                App(auth = auth)
            }
        }
    }
}

@Composable
fun App(auth: FirebaseAuth) {
    // Navigation state: which screen to show
    var isLoggedIn by remember { mutableStateOf(auth.currentUser != null) }
    var showSignUp by remember { mutableStateOf(false) }

    // If already logged in, go to HomeScreen
    if (isLoggedIn) {
        HomeScreen(
            auth = auth,
            onSignOut = {
                auth.signOut()
                isLoggedIn = false
            }
        )
        return
    }

    // Show either Login or SignUp screen
    if (showSignUp) {
        SignUpScreen(
            auth = auth,
            onSignUpSuccess = {
                showSignUp = false
                isLoggedIn = true
            },
            onNavigateToLogin = { showSignUp = false }
        )
    } else {
        LoginScreen(
            auth = auth,
            onLoginSuccess = {
                isLoggedIn = true
            },
            onNavigateToSignUp = { showSignUp = true }
        )
    }
}

@Composable
fun LoginScreen(
    auth: FirebaseAuth,
    onLoginSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit
) {
    var email by remember { mutableStateOf("alphainvent@gmail.com") }
    var password by remember { mutableStateOf("password") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        Text(
            text = "Sign In",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = BrandBlue
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "It was popularised in the 1960s with the release of letraset sheets containing lorem ipsum",
            fontSize = 14.sp,
            color = DescriptionGray,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(Modifier.height(32.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            SocialBtn(icon = R.drawable.facebook, label = "Facebook", modifier = Modifier.weight(1f))
            Spacer(Modifier.width(16.dp))
            SocialBtn(icon = R.drawable.google, label = "Google", modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(32.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = DividerGray)
            Text("Or", modifier = Modifier.padding(horizontal = 10.dp), color = DescriptionGray)
            HorizontalDivider(modifier = Modifier.weight(1f), color = DividerGray)
        }

        Spacer(Modifier.height(32.dp))

        TextField(
            value = email,
            onValueChange = { email = it; errorMessage = null },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SoftInputBg,
                unfocusedContainerColor = SoftInputBg,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            placeholder = { Text("Email Address") },
            isError = errorMessage != null
        )

        Spacer(Modifier.height(16.dp))

        TextField(
            value = password,
            onValueChange = { password = it; errorMessage = null },
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BrandBlue, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            trailingIcon = { Icon(Icons.Outlined.VisibilityOff, contentDescription = null, tint = DescriptionGray) },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SoftInputBg,
                unfocusedContainerColor = SoftInputBg,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            placeholder = { Text("Password") },
            isError = errorMessage != null
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Text(
            text = "Forgot Password?",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .clickable { /* TODO: send reset email */ },
            textAlign = TextAlign.End,
            color = DescriptionGray,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(40.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    errorMessage = "Email and password cannot be empty"
                    return@Button
                }
                isLoading = true
                errorMessage = null
                coroutineScope.launch {
                    auth.signInWithEmailAndPassword(email.trim(), password)
                        .addOnCompleteListener { task ->
                            isLoading = false
                            if (task.isSuccessful) {
                                onLoginSuccess()
                            } else {
                                errorMessage = task.exception?.message ?: "Login failed"
                            }
                        }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
            } else {
                Text("Log In", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Don't have an account? ", color = DescriptionGray)
            Text(
                text = "Sign Up",
                color = BrandBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigateToSignUp() }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun SignUpScreen(
    auth: FirebaseAuth,
    onSignUpSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        Text(
            text = "Create Account",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = BrandBlue
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Sign up to get started",
            fontSize = 14.sp,
            color = DescriptionGray,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        TextField(
            value = email,
            onValueChange = { email = it; errorMessage = null },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SoftInputBg,
                unfocusedContainerColor = SoftInputBg,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            placeholder = { Text("Email Address") },
            isError = errorMessage != null
        )

        Spacer(Modifier.height(16.dp))

        TextField(
            value = password,
            onValueChange = { password = it; errorMessage = null },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            trailingIcon = { Icon(Icons.Outlined.VisibilityOff, contentDescription = null, tint = DescriptionGray) },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SoftInputBg,
                unfocusedContainerColor = SoftInputBg,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            placeholder = { Text("Password") },
            isError = errorMessage != null
        )

        Spacer(Modifier.height(16.dp))

        TextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it; errorMessage = null },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            trailingIcon = { Icon(Icons.Outlined.VisibilityOff, contentDescription = null, tint = DescriptionGray) },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SoftInputBg,
                unfocusedContainerColor = SoftInputBg,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            placeholder = { Text("Confirm Password") },
            isError = errorMessage != null
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(Modifier.height(40.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            onClick = {
                when {
                    email.isBlank() -> errorMessage = "Email cannot be empty"
                    password.isBlank() -> errorMessage = "Password cannot be empty"
                    password != confirmPassword -> errorMessage = "Passwords do not match"
                    password.length < 6 -> errorMessage = "Password must be at least 6 characters"
                    else -> {
                        isLoading = true
                        errorMessage = null
                        coroutineScope.launch {
                            auth.createUserWithEmailAndPassword(email.trim(), password)
                                .addOnCompleteListener { task ->
                                    isLoading = false
                                    if (task.isSuccessful) {
                                        onSignUpSuccess()
                                    } else {
                                        errorMessage = task.exception?.message ?: "Sign-up failed"
                                    }
                                }
                        }
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
            } else {
                Text("Sign Up", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Already have an account? ", color = DescriptionGray)
            Text(
                text = "Log In",
                color = BrandBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun SocialBtn(icon: Int, label: String, modifier: Modifier) {
    OutlinedButton(
        onClick = { /* TODO: social login */ },
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DividerGray),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = SoftInputBg)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(label, color = Color.Black, fontSize = 14.sp)
        }
    }
}