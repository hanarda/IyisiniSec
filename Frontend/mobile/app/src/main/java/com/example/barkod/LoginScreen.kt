package com.example.barkod

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.barkod.ui.theme.*
import com.example.barkod.viewmodel.AuthViewModel
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext

@Composable
fun LoginScreen(navController: NavController, authViewModel: AuthViewModel) {
    val context = LocalContext.current
    val syncResult by authViewModel.syncResult.collectAsState()
    val isSyncing by authViewModel.isSyncing.collectAsState()

    LaunchedEffect(syncResult) {
        if (syncResult == true) {
            navController.navigate("home") { popUpTo(0) }
            authViewModel.resetSyncResult()
        }
    }
    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            is com.example.barkod.util.Resource.Success -> {
                navController.navigate("home") { popUpTo(0) }
                authViewModel.resetAuthState()
            }
            is com.example.barkod.util.Resource.Error -> {
                android.widget.Toast.makeText(context, (authState as com.example.barkod.util.Resource.Error).message, android.widget.Toast.LENGTH_LONG).show()
                authViewModel.resetAuthState()
            }
            else -> {}
        }
    }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {
        // Simple Back Button
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Hoş Geldin!",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = "Hesabınıza giriş yaparak sağlıklı yaşam yolculuğunuza devam edin.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Reuse RegistrationTextField logic but adapted for Login
        LoginTextField(
            value = email,
            onValueChange = { email = it },
            label = "E-posta Adresi",
            placeholder = "ornek@email.com",
            leadingIcon = Icons.Default.Email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LoginTextField(
            value = password,
            onValueChange = { password = it },
            label = "Şifre",
            placeholder = "Şifrenizi girin",
            leadingIcon = Icons.Default.Lock,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color.Gray.copy(alpha = 0.5f)
                    )
                }
            }
        )

        Text(
            text = "Şifremi Unuttum",
            color = VibrantGreen,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = 8.dp)
                .clickable { /* Forgot Password Action */ }
        )

        Spacer(modifier = Modifier.height(48.dp))

        OnboardingButton(
            text = if (authState is com.example.barkod.util.Resource.Loading) "Giriş Yapılıyor..." else "Giriş Yap",
            onClick = { 
                if (email.isNotBlank() && password.isNotBlank()) {
                     authViewModel.login(email, password) 
                } else {
                     android.widget.Toast.makeText(context, "E-posta ve şifre gereklidir", android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            showArrow = false,
            enabled = authState !is com.example.barkod.util.Resource.Loading
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Divider(modifier = Modifier.weight(1f), color = Color.LightGray.copy(alpha = 0.5f))
            Text(
                text = "Veya",
                modifier = Modifier.padding(horizontal = 16.dp),
                color = Color.Gray,
                fontSize = 14.sp
            )
            Divider(modifier = Modifier.weight(1f), color = Color.LightGray.copy(alpha = 0.5f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = {
                val authUrl = authViewModel.getAuthUrlWithPkce()
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(authUrl))
                context.startActivity(intent)
            },
            enabled = !isSyncing,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(32.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Proper Google Icon Representation
                if (isSyncing) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = VibrantGreen)
                } else {
                    GoogleIcon()
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(if (isSyncing) "Senkronize ediliyor..." else "Google ile devam et", fontWeight = FontWeight.Medium, fontSize = 16.sp)
            }
        }

        if (syncResult == false && !isSyncing) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Senkronizasyon başarısız oldu.", color = Color.Red, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = { authViewModel.retrySync() }) {
                    Text("Tekrar Dene", color = VibrantGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hesabın yok mu? ", color = Color.Gray)
            Text(
                "Kayıt Ol",
                color = VibrantGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { navController.navigate("onboarding") }
            )
        }
    }
}

@Composable
fun LoginTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    label: String? = null,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (label != null) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            placeholder = { Text(placeholder, color = Color.Gray.copy(alpha = 0.5f)) },
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VibrantGreen,
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.3f),
                cursorColor = VibrantGreen
            ),
            leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = VibrantGreen) } },
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            singleLine = true
        )
    }
}
