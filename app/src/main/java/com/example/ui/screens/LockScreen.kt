package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.BilingualText
import com.example.security.BiometricAuth
import com.example.ui.theme.*

/**
 * v1.3 app lock. Shown on cold start (and after the auto-lock timeout)
 * when the user has turned the biometric lock on in Profile.
 * The system prompt itself offers PIN/pattern/password fallback.
 */
@Composable
fun LockScreen(
    language: AppLanguage,
    citizenNameBn: String,
    citizenNameEn: String,
    onUnlocked: () -> Unit,
    onAuthInProgressChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    var errorMessage by remember { mutableStateOf<BilingualText?>(null) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var promptRunning by remember { mutableStateOf(false) }

    fun startPrompt() {
        val activity = context as? Activity ?: return
        if (promptRunning) return
        promptRunning = true
        onAuthInProgressChange(true)
        errorMessage = null
        BiometricAuth.authenticate(
            activity = activity,
            language = language,
            title = BilingualText("BanglaID আনলক করুন", "Unlock BanglaID"),
            subtitle = BilingualText(
                "ফিঙ্গারপ্রিন্ট/ফেস দিন, অথবা ফোনের PIN ব্যবহার করুন",
                "Use fingerprint/face, or your phone PIN"
            ),
            onSuccess = {
                promptRunning = false
                onAuthInProgressChange(false)
                onUnlocked()
            },
            onFailedAttempt = { failedAttempts += 1 },
            onError = { message, isCancellation ->
                promptRunning = false
                onAuthInProgressChange(false)
                errorMessage = if (isCancellation) {
                    BilingualText(
                        "আনলক বাতিল হয়েছে — আবার চেষ্টা করতে বোতাম চাপুন",
                        "Unlock cancelled — tap the button to try again"
                    )
                } else {
                    message
                }
            }
        )
    }

    // Ask once automatically when the lock screen appears.
    LaunchedEffect(Unit) { startPrompt() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BottleGreenDeep)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.img_banglaid_icon_1797193508703),
            contentDescription = "BanglaID",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(24.dp))
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "BanglaID",
            style = MaterialTheme.typography.headlineLarge,
            color = PureWhite,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = BilingualText(
                "আপনার ডিজিটাল পরিচয় সুরক্ষিত আছে",
                "Your digital identity is protected"
            ).primary(language),
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFA7F3D0),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (language == AppLanguage.BENGALI) citizenNameBn else citizenNameEn,
            style = MaterialTheme.typography.titleMedium,
            color = SovereignGoldLight,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(34.dp))
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Fingerprint,
                contentDescription = null,
                tint = EmeraldMint,
                modifier = Modifier.size(54.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = BilingualText(
                "ফিঙ্গারপ্রিন্ট সেন্সরে আঙুল রাখুন",
                "Place your finger on the fingerprint sensor"
            ).primary(language),
            style = MaterialTheme.typography.bodyMedium,
            color = PureWhite,
            textAlign = TextAlign.Center
        )
        Text(
            text = BilingualText(
                "ফিঙ্গারপ্রিন্ট না মিললে ফোনের PIN/প্যাটার্ন দিয়েও খোলা যাবে",
                "If fingerprint doesn't match, your phone PIN/pattern also works"
            ).primary(language),
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFA7F3D0),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )

        if (failedAttempts > 0) {
            Text(
                text = BilingualText(
                    "ভুল চেষ্টা: $failedAttempts বার",
                    "Failed attempts: $failedAttempts"
                ).primary(language),
                style = MaterialTheme.typography.labelMedium,
                color = SovereignGoldLight,
                modifier = Modifier.padding(top = 14.dp)
            )
        }
        errorMessage?.let { message ->
            Text(
                text = message.primary(language),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFECDD3),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 14.dp)
            )
        }

        Spacer(modifier = Modifier.height(30.dp))
        Button(
            onClick = { startPrompt() },
            enabled = !promptRunning,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldMint,
                contentColor = BottleGreenDeep
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("lock_unlock_button")
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = BilingualText("আনলক করুন", "Unlock").primary(language),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
