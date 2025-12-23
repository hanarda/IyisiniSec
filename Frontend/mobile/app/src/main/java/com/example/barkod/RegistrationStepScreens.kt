package com.example.barkod

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.barkod.ui.theme.VibrantGreen
import com.example.barkod.viewmodel.AuthViewModel
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext

@Composable
fun RegistrationHeader(
    navController: NavController,
    stepText: String? = null,
    currentStep: Int = 0,
    totalSteps: Int = 4
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.weight(1f))
            if (stepText != null) {
                Text(
                    text = stepText,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            // Empty space to balance the back button
            Spacer(modifier = Modifier.width(48.dp))
        }
        
        // Progress Dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until totalSteps) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .width(if (i == currentStep) 32.dp else 8.dp)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(if (i == currentStep) VibrantGreen else Color.LightGray.copy(alpha = 0.5f))
                )
            }
        }
    }
}

@Composable
fun RegistrationTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    label: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isPassword: @Composable Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    prefix: @Composable (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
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
            prefix = prefix,
            singleLine = true
        )
    }
}

@Composable
fun UsernameInputScreen(navController: NavController, authViewModel: AuthViewModel, onNext: (String) -> Unit) {
    var username by remember { mutableStateOf("") }
    val context = LocalContext.current
    val syncResult by authViewModel.syncResult.collectAsState()
    val isSyncing by authViewModel.isSyncing.collectAsState()
    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(syncResult) {
        if (syncResult == true) {
            navController.navigate("home") { popUpTo(0) }
            authViewModel.resetSyncResult()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {
        RegistrationHeader(navController, stepText = "Adım 1/3", currentStep = 0, totalSteps = 3)
        
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Kendine bir isim seç",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Bu isim toplulukta görünecek.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(48.dp))

        RegistrationTextField(
            value = username,
            onValueChange = { username = it.lowercase().filter { c -> c.isLetterOrDigit() || c == '_' } },
            placeholder = "kullaniciadi",
            prefix = { Text("@ ", color = Color.Gray) },
            trailingIcon = if (username.length >= 3) {
                { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VibrantGreen) }
            } else null
        )

        Spacer(modifier = Modifier.height(32.dp))

        OnboardingButton(
            text = "Devam Et",
            onClick = { if (username.isNotEmpty()) onNext(username) },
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
    }
}

@Composable
fun NameInputScreen(navController: NavController, authViewModel: AuthViewModel, onNext: (String, String) -> Unit) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    val authState by authViewModel.authState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {
        RegistrationHeader(navController, stepText = "Adım 2/3", currentStep = 1, totalSteps = 3)
        
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Size nasıl hitap edelim?",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Beslenme planınızı kişiselleştirmek için bilgilerinize ihtiyacımız var.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(48.dp))

        RegistrationTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = "Adınız",
            placeholder = "Örn: Ahmet",
            leadingIcon = Icons.Default.Person
        )

        Spacer(modifier = Modifier.height(16.dp))

        RegistrationTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = "Soyadınız",
            placeholder = "Örn: Yılmaz",
            leadingIcon = Icons.Default.Badge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = VibrantGreen, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Bilgileriniz gizlidir ve sadece diyetisyeniniz ile paylaşılacaktır.",
                fontSize = 12.sp,
                color = Color.Gray.copy(alpha = 0.7f)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        OnboardingButton(
            text = "Devam Et",
            onClick = { if (firstName.isNotEmpty() && lastName.isNotEmpty()) onNext(firstName, lastName) },
            enabled = authState !is com.example.barkod.util.Resource.Loading
        )
    }
}

@Composable
fun EmailInputScreen(navController: NavController, authViewModel: AuthViewModel, onComplete: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(false) }
    val authState by authViewModel.authState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {
        RegistrationHeader(navController, stepText = "Adım 3/3", currentStep = 2, totalSteps = 3)
        
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Hesabını Oluştur",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Kişisel beslenme planını kaydetmek için son adım.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(48.dp))

        RegistrationTextField(
            value = email,
            onValueChange = { email = it },
            label = "E-posta Adresi",
            placeholder = "ornek@email.com",
            trailingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color.Gray.copy(alpha = 0.5f)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(16.dp))

        RegistrationTextField(
            value = password,
            onValueChange = { password = it },
            label = "Şifre",
            placeholder = "En az 8 karakter",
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

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Şifreniz en az 8 karakter uzunluğunda olmalı.",
                fontSize = 12.sp,
                color = Color.Gray.copy(alpha = 0.7f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = termsAccepted,
                onCheckedChange = { termsAccepted = it },
                colors = CheckboxDefaults.colors(checkedColor = VibrantGreen)
            )
            Text(
                text = "Hizmet Şartları ve Gizlilik Politikası'nı okudum ve kabul ediyorum.",
                fontSize = 13.sp,
                color = Color.Black,
                modifier = Modifier.clickable { termsAccepted = !termsAccepted }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        OnboardingButton(
            text = "Kaydı Tamamla",
            onClick = { if (email.isNotEmpty() && password.isNotEmpty() && termsAccepted) onComplete(email, password) },
            showArrow = false,
            enabled = authState !is com.example.barkod.util.Resource.Loading
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Zaten bir hesabın var mı? ", color = Color.Gray)
            Text(
                "Giriş Yap",
                color = VibrantGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { navController.navigate("login") }
            )
        }
    }
}
