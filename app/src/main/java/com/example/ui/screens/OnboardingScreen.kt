package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.ui.components.BangladeshFlagBadge
import com.example.ui.components.GlassSurfaceBox
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun OnboardingScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onComplete: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(0) } // 0: NID, 1: Face Scan, 2: OTP, 3: PIN/Biometric
    var nidInput by remember { mutableStateOf("19922694851034721") }
    var dobInput by remember { mutableStateOf("14/03/1992") }
    var faceScanComplete by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("482916") }
    var pinCode by remember { mutableStateOf("2026") }
    var biometricArmed by remember { mutableStateOf(true) }

    val stepTitles = listOf(
        if (language == AppLanguage.BENGALI) "এনআইডি যাচাই" else "NID Verification",
        if (language == AppLanguage.BENGALI) "ফেস স্ক্যান" else "Face Liveness",
        if (language == AppLanguage.BENGALI) "ওটিপি নিশ্চিতকরণ" else "OTP Confirm",
        if (language == AppLanguage.BENGALI) "বায়োমেট্রিক ও পিন" else "Biometric & PIN"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BottleGreenDeep, BottleGreen, Color(0xFF04261B))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar: Brand + Language Switch + Skip Demo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BangladeshFlagBadge()
                    Column {
                        Text(
                            text = "BanglaID",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (language == AppLanguage.BENGALI) "জাতীয় ডিজিটাল পরিচয়" else "National Digital Identity",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA7F3D0)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onToggleLanguage,
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("onboarding_lang_toggle")
                    ) {
                        Text(
                            text = if (language == AppLanguage.BENGALI) "EN" else "বাংলা",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    TextButton(
                        onClick = onComplete,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("skip_demo_button")
                    ) {
                        Text(
                            text = if (language == AppLanguage.BENGALI) "ডেমো দেখুন" else "Skip Demo",
                            color = Color(0xFF6EE7B7),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Hero Artwork Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_onboarding_hero_1797193510156),
                    contentDescription = stringResource(R.string.cd_onboarding_hero),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    BottleGreenDeep.copy(alpha = 0.78f),
                                    Color.Transparent,
                                    BottleGreenDeep.copy(alpha = 0.55f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.BENGALI) "এক পরিচয় • সকল নাগরিক সেবা" else "One Identity • All Citizen Services",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (language == AppLanguage.BENGALI) "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার • ডিজিটাল কেওয়াইসি" else "Govt. of the People's Republic of Bangladesh • e-KYC",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD1FAE5)
                    )
                }
            }

            // Progress Step Indicator
            GlassSurfaceBox(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                fillAlpha = 0.11f
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (language == AppLanguage.BENGALI) {
                                "ধাপ ${currentStep + 1}/৪ • ${stepTitles[currentStep]}"
                            } else {
                                "Step ${currentStep + 1}/4 • ${stepTitles[currentStep]}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${(currentStep + 1) * 25}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF6EE7B7),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (i in 0..3) {
                            val active = i <= currentStep
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        when {
                                            i < currentStep -> EmeraldMint
                                            i == currentStep -> BangladeshCrimson
                                            else -> Color.White.copy(alpha = 0.2f)
                                        }
                                    )
                            )
                        }
                    }
                }
            }

            // Step Content Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 4 } + fadeOut())
                    },
                    label = "kyc_step_transition"
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (step) {
                            0 -> NidEntryStep(
                                language = language,
                                nidInput = nidInput,
                                onNidChange = { nidInput = it },
                                dobInput = dobInput,
                                onDobChange = { dobInput = it }
                            )
                            1 -> FaceScanStep(
                                language = language,
                                isComplete = faceScanComplete,
                                onScanComplete = { faceScanComplete = true }
                            )
                            2 -> OtpVerifyStep(
                                language = language,
                                otpCode = otpCode,
                                onOtpChange = { if (it.length <= 6) otpCode = it }
                            )
                            3 -> SecuritySetupStep(
                                language = language,
                                pinCode = pinCode,
                                onPinChange = { if (it.length <= 4) pinCode = it },
                                biometricArmed = biometricArmed,
                                onToggleBiometric = { biometricArmed = !biometricArmed }
                            )
                        }

                        // Action Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (currentStep > 0) {
                                OutlinedButton(
                                    onClick = { currentStep-- },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("kyc_back_button")
                                ) {
                                    Text(if (language == AppLanguage.BENGALI) "পূর্ববর্তী" else "Back")
                                }
                            }
                            Button(
                                onClick = {
                                    if (currentStep < 3) {
                                        currentStep++
                                    } else {
                                        onComplete()
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BangladeshGreen,
                                    contentColor = PureWhite
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("kyc_continue_button")
                            ) {
                                Text(
                                    text = when (currentStep) {
                                        0 -> if (language == AppLanguage.BENGALI) "এনআইডি যাচাই করুন" else "Verify NID"
                                        1 -> if (language == AppLanguage.BENGALI) "পরবর্তী ধাপে যান" else "Continue to OTP"
                                        2 -> if (language == AppLanguage.BENGALI) "ওটিপি নিশ্চিত করুন" else "Confirm OTP"
                                        else -> if (language == AppLanguage.BENGALI) "বাংলাআইডি চালু করুন" else "Activate BanglaID"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Concept Prototype Disclaimer Pill
            Text(
                text = if (language == AppLanguage.BENGALI) {
                    "কনসেপ্ট প্রোটোটাইপ • সকল তথ্য ডেমো হিসেবে প্রদর্শিত"
                } else {
                    "Concept Prototype • Realistic Demo Citizen Data Only"
                },
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun NidEntryStep(
    language: AppLanguage,
    nidInput: String,
    onNidChange: (String) -> Unit,
    dobInput: String,
    onDobChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (language == AppLanguage.BENGALI) "জাতীয় পরিচয়পত্র নম্বর দিন" else "Enter National ID (NID)",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (language == AppLanguage.BENGALI) {
                "নির্বাচন কমিশনের ডেটাবেসের সাথে আপনার স্মার্ট এনআইডি ও জন্ম তারিখ যাচাই করা হবে।"
            } else {
                "Your 10-digit Smart NID or 17-digit NID number will be matched against Election Commission records."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = nidInput,
            onValueChange = onNidChange,
            label = {
                Text(if (language == AppLanguage.BENGALI) "এনআইডি নম্বর (NID Number)" else "NID Number")
            },
            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = BangladeshGreen) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("nid_input_field")
        )
        OutlinedTextField(
            value = dobInput,
            onValueChange = onDobChange,
            label = {
                Text(if (language == AppLanguage.BENGALI) "জন্ম তারিখ (DD/MM/YYYY)" else "Date of Birth (DD/MM/YYYY)")
            },
            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = BangladeshGreen) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dob_input_field")
        )
        Surface(
            color = EmeraldTintSurface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = BangladeshGreen, modifier = Modifier.size(18.dp))
                Text(
                    text = if (language == AppLanguage.BENGALI) {
                        "এন্ড-টু-এন্ড এনক্রিপ্টেড সরকারি কেওয়াইসি চ্যানেল"
                    } else {
                        "End-to-end encrypted sovereign e-KYC channel"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = BottleGreenDeep
                )
            }
        }
    }
}

@Composable
private fun FaceScanStep(
    language: AppLanguage,
    isComplete: Boolean,
    onScanComplete: () -> Unit
) {
    LaunchedEffect(Unit) {
        if (!isComplete) {
            delay(2200)
            onScanComplete()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "face_scan")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLineY"
    )
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseRadius"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = if (language == AppLanguage.BENGALI) "বায়োমেট্রিক ফেস লাইভনেস স্ক্যান" else "Biometric Face Liveness Scan",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (language == AppLanguage.BENGALI) {
                "আপনার মুখমণ্ডল ফ্রেমের মাঝখানে রাখুন — এনআইডি ছবির সাথে মেলানো হচ্ছে"
            } else {
                "Center your face in the frame to verify liveness against your Smart NID record"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .size(210.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(BottleGreenDeep),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_citizen_photo_1797193529011),
                contentDescription = stringResource(R.string.cd_citizen_portrait),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(164.dp)
                    .clip(CircleShape)
                    .border(
                        width = 3.dp,
                        color = if (isComplete) EmeraldMint else SovereignGold,
                        shape = CircleShape
                    )
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 3.5.dp.toPx()
                val cornerLen = 28.dp.toPx()
                val pad = 14.dp.toPx()
                val bracketColor = if (isComplete) EmeraldMint else Color(0xFF6EE7B7)

                // Top-left bracket
                drawLine(bracketColor, Offset(pad, pad), Offset(pad + cornerLen, pad), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + cornerLen), stroke, StrokeCap.Round)
                // Top-right bracket
                drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad - cornerLen, pad), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + cornerLen), stroke, StrokeCap.Round)
                // Bottom-left bracket
                drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad + cornerLen, size.height - pad), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad, size.height - pad - cornerLen), stroke, StrokeCap.Round)
                // Bottom-right bracket
                drawLine(bracketColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - cornerLen, size.height - pad), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - cornerLen), stroke, StrokeCap.Round)

                if (!isComplete) {
                    val y = size.height * scanLineY
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, EmeraldMint, Color(0xFFA7F3D0), EmeraldMint, Color.Transparent)
                        ),
                        start = Offset(pad, y),
                        end = Offset(size.width - pad, y),
                        strokeWidth = 3.dp.toPx()
                    )
                    drawCircle(
                        color = EmeraldMint.copy(alpha = 0.25f),
                        radius = (size.minDimension * 0.39f) * pulseRadius,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }

            if (isComplete) {
                Surface(
                    shape = CircleShape,
                    color = EmeraldMint,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                        .size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = PureWhite)
                    }
                }
            }
        }

        Surface(
            color = if (isComplete) EmeraldSoftContainer else AmberSoft,
            shape = RoundedCornerShape(50)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isComplete) Icons.Default.Verified else Icons.Default.FaceRetouchingNatural,
                    contentDescription = null,
                    tint = if (isComplete) BangladeshGreen else AmberWarning,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isComplete) {
                        if (language == AppLanguage.BENGALI) "৯৯.৪% ফেস ম্যাচ সফল!" else "99.4% Biometric Match Verified!"
                    } else {
                        if (language == AppLanguage.BENGALI) "লাইভনেস স্ক্যান চলছে..." else "Analyzing facial biometrics..."
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isComplete) BottleGreenDeep else Color(0xFF92400E),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun OtpVerifyStep(
    language: AppLanguage,
    otpCode: String,
    onOtpChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = if (language == AppLanguage.BENGALI) "মোবাইল ওটিপি যাচাই করুন" else "Verify Mobile OTP",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (language == AppLanguage.BENGALI) {
                "এনআইডি নিবন্ধিত নম্বর +880 1711-****10 এ ৬-অঙ্কের কোড পাঠানো হয়েছে।"
            } else {
                "A 6-digit verification code has been sent to your NID-registered number +880 1711-****10."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Visual 6-box OTP display
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 0 until 6) {
                val digit = otpCode.getOrNull(i)?.toString() ?: ""
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (digit.isNotEmpty()) EmeraldTintSurface else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (digit.isNotEmpty()) BangladeshGreen else SoftBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = digit,
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = BottleGreenDeep
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = otpCode,
            onValueChange = { value -> onOtpChange(value.filter { it.isDigit() }) },
            label = { Text(if (language == AppLanguage.BENGALI) "৬-অঙ্কের কোড" else "6-Digit Code") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("otp_input_field")
        )
    }
}

@Composable
private fun SecuritySetupStep(
    language: AppLanguage,
    pinCode: String,
    onPinChange: (String) -> Unit,
    biometricArmed: Boolean,
    onToggleBiometric: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = if (language == AppLanguage.BENGALI) "ফিঙ্গারপ্রিন্ট ও নিরাপত্তা পিন সেট করুন" else "Set Up Biometrics & Security PIN",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (language == AppLanguage.BENGALI) {
                "ডিজিটাল স্বাক্ষর ও তথ্য শেয়ার অনুমোদনের জন্য বায়োমেট্রিক লক সক্রিয় রাখুন।"
            } else {
                "Protect identity approvals and contactless NFC taps with hardware biometrics and a 4-digit PIN."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EmeraldTintSurface,
            border = BorderStroke(1.dp, BangladeshGreen.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleBiometric() }
                .testTag("kyc_biometric_toggle")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(BangladeshGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null, tint = PureWhite)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.BENGALI) "ফিঙ্গারপ্রিন্ট / ফেস আনলক" else "Fingerprint / Face Unlock",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BottleGreenDeep
                    )
                    Text(
                        text = if (language == AppLanguage.BENGALI) "অনুমোদনের সময় দ্রুত যাচাই" else "Instant verification for approvals",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMutedGreen
                    )
                }
                Switch(
                    checked = biometricArmed,
                    onCheckedChange = { onToggleBiometric() }
                )
            }
        }

        OutlinedTextField(
            value = pinCode,
            onValueChange = { value -> onPinChange(value.filter { it.isDigit() }) },
            label = { Text(if (language == AppLanguage.BENGALI) "৪-অঙ্কের ডিজিটাল আইডি পিন" else "4-Digit Digital ID PIN") },
            leadingIcon = { Icon(Icons.Default.Pin, contentDescription = null, tint = BangladeshGreen) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pin_input_field")
        )
    }
}
