package com.example.security

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.example.model.AppLanguage
import com.example.model.BilingualText

/**
 * Real device authentication for BanglaID v1.3, using only platform APIs
 * (no extra dependency, so the offline/local-maven build keeps working):
 *
 *  - API 30+ : BiometricPrompt with BIOMETRIC_STRONG | DEVICE_CREDENTIAL
 *              (fingerprint/face, with phone PIN/pattern/password fallback)
 *  - API 28-29: BiometricPrompt with setDeviceCredentialAllowed(true)
 *  - API 24-27: KeyguardManager confirm-device-credential screen
 *              (result delivered through [DeviceCredentialBridge])
 *
 * Nothing biometric ever leaves the phone or reaches this app — Android
 * only tells us success / failure / error.
 */
enum class BiometricCapability {
    /** Fingerprint or face is enrolled and ready. */
    BIOMETRIC_READY,

    /** No biometric enrolled, but a secure PIN/pattern/password exists. */
    DEVICE_CREDENTIAL_ONLY,

    /** Phone has no secure lock screen at all — set one up first. */
    NO_SECURE_LOCK,

    /** Biometric hardware present but nothing enrolled and no secure lock. */
    NONE_ENROLLED,

    /** No biometric hardware and no secure lock. */
    NO_HARDWARE,

    /** Temporarily unavailable (e.g. sensor busy / lockout at OS level). */
    UNAVAILABLE
}

object DeviceCredentialBridge {
    const val REQUEST_CODE = 4711
    var pendingResult: ((Boolean) -> Unit)? = null

    fun deliver(success: Boolean) {
        val callback = pendingResult
        pendingResult = null
        callback?.invoke(success)
    }
}

object BiometricAuth {

    fun capability(context: Context): BiometricCapability {
        val keyguard = context.getSystemService(KeyguardManager::class.java)
        val deviceSecure = keyguard?.isDeviceSecure == true

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val manager = context.getSystemService(BiometricManager::class.java)
                ?: return if (deviceSecure) BiometricCapability.DEVICE_CREDENTIAL_ONLY
                else BiometricCapability.NO_SECURE_LOCK
            return when (manager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )) {
                BiometricManager.BIOMETRIC_SUCCESS -> {
                    // SUCCESS here can mean credential-only; check biometric alone too.
                    if (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                        == BiometricManager.BIOMETRIC_SUCCESS
                    ) BiometricCapability.BIOMETRIC_READY
                    else BiometricCapability.DEVICE_CREDENTIAL_ONLY
                }
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                    if (deviceSecure) BiometricCapability.DEVICE_CREDENTIAL_ONLY
                    else BiometricCapability.NONE_ENROLLED
                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                    if (deviceSecure) BiometricCapability.DEVICE_CREDENTIAL_ONLY
                    else BiometricCapability.NO_HARDWARE
                BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                    if (deviceSecure) BiometricCapability.DEVICE_CREDENTIAL_ONLY
                    else BiometricCapability.UNAVAILABLE
                else -> if (deviceSecure) BiometricCapability.DEVICE_CREDENTIAL_ONLY
                else BiometricCapability.UNAVAILABLE
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val manager = context.getSystemService(BiometricManager::class.java)
            @Suppress("DEPRECATION")
            val result = manager?.canAuthenticate()
            return when (result) {
                BiometricManager.BIOMETRIC_SUCCESS -> BiometricCapability.BIOMETRIC_READY
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                    if (deviceSecure) BiometricCapability.DEVICE_CREDENTIAL_ONLY
                    else BiometricCapability.NONE_ENROLLED
                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                    if (deviceSecure) BiometricCapability.DEVICE_CREDENTIAL_ONLY
                    else BiometricCapability.NO_HARDWARE
                else -> if (deviceSecure) BiometricCapability.DEVICE_CREDENTIAL_ONLY
                else BiometricCapability.UNAVAILABLE
            }
        }

        // API 24-27: device credential only.
        return if (deviceSecure) BiometricCapability.DEVICE_CREDENTIAL_ONLY
        else BiometricCapability.NO_SECURE_LOCK
    }

    fun capabilityLabel(capability: BiometricCapability): BilingualText = when (capability) {
        BiometricCapability.BIOMETRIC_READY -> BilingualText(
            "ফিঙ্গারপ্রিন্ট/ফেস তৈরি আছে — লক চালু করা যাবে",
            "Fingerprint/face is ready — lock can be turned on"
        )
        BiometricCapability.DEVICE_CREDENTIAL_ONLY -> BilingualText(
            "ফিঙ্গারপ্রিন্ট সেট করা নেই, ফোনের PIN/প্যাটার্ন দিয়ে লক চলবে",
            "No fingerprint enrolled — lock will use your phone PIN/pattern"
        )
        BiometricCapability.NO_SECURE_LOCK -> BilingualText(
            "আগে ফোনের Settings থেকে স্ক্রিন লক (PIN/প্যাটার্ন/ফিঙ্গারপ্রিন্ট) সেট করুন",
            "First set a screen lock (PIN/pattern/fingerprint) in phone Settings"
        )
        BiometricCapability.NONE_ENROLLED -> BilingualText(
            "ফিঙ্গারপ্রিন্ট যোগ করা হয়নি — Settings থেকে যোগ করুন",
            "No fingerprint enrolled yet — add one in Settings"
        )
        BiometricCapability.NO_HARDWARE -> BilingualText(
            "এই ফোনে ফিঙ্গারপ্রিন্ট সেন্সর নেই; স্ক্রিন লক সেট করলে PIN দিয়ে চলবে",
            "No fingerprint sensor on this phone; set a screen lock to use PIN"
        )
        BiometricCapability.UNAVAILABLE -> BilingualText(
            "বায়োমেট্রিক এখন পাওয়া যাচ্ছে না, একটু পরে আবার চেষ্টা করুন",
            "Biometrics unavailable right now, try again shortly"
        )
    }

    fun canUseLock(capability: BiometricCapability): Boolean =
        capability == BiometricCapability.BIOMETRIC_READY ||
            capability == BiometricCapability.DEVICE_CREDENTIAL_ONLY

    /**
     * Show the system authentication prompt.
     * [onError] receives a bilingual, user-readable message; user cancellation
     * is reported as an error with [isCancellation] = true so callers can stay quiet.
     */
    fun authenticate(
        activity: Activity,
        language: AppLanguage,
        title: BilingualText,
        subtitle: BilingualText,
        onSuccess: () -> Unit,
        onFailedAttempt: () -> Unit = {},
        onError: (message: BilingualText, isCancellation: Boolean) -> Unit
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            authenticateWithDeviceCredential(activity, language, title, onSuccess, onError)
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt.Builder(activity)
            .setTitle(title.primary(language))
            .setSubtitle(subtitle.primary(language))
            .apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    setConfirmationRequired(false)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                            BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    )
                } else {
                    @Suppress("DEPRECATION")
                    setDeviceCredentialAllowed(true)
                }
            }
            .build()

        prompt.authenticate(
            CancellationSignal(),
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult?
                ) {
                    onSuccess()
                }

                override fun onAuthenticationFailed() {
                    // One bad finger/face try; system prompt stays open.
                    onFailedAttempt()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    val cancelled = errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                    onError(errorMessage(errorCode, errString), cancelled)
                }
            }
        )
    }

    private fun authenticateWithDeviceCredential(
        activity: Activity,
        language: AppLanguage,
        title: BilingualText,
        onSuccess: () -> Unit,
        onError: (message: BilingualText, isCancellation: Boolean) -> Unit
    ) {
        val keyguard = activity.getSystemService(KeyguardManager::class.java)
        val intent = keyguard?.createConfirmDeviceCredentialIntent(
            title.primary(language),
            BilingualText(
                "BanglaID খুলতে ফোনের PIN/প্যাটার্ন দিন",
                "Enter your phone PIN/pattern to open BanglaID"
            ).primary(language)
        )
        if (intent == null) {
            onError(
                BilingualText(
                    "ফোনে স্ক্রিন লক সেট করা নেই",
                    "No screen lock is set on this phone"
                ),
                false
            )
            return
        }
        DeviceCredentialBridge.pendingResult = { success ->
            if (success) onSuccess()
            else onError(
                BilingualText("যাচাই বাতিল হয়েছে", "Verification was cancelled"),
                true
            )
        }
        @Suppress("DEPRECATION")
        activity.startActivityForResult(intent, DeviceCredentialBridge.REQUEST_CODE)
    }

    private fun errorMessage(errorCode: Int, errString: CharSequence?): BilingualText =
        when (errorCode) {
            BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT,
            BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT_PERMANENT -> BilingualText(
                "অনেকবার ভুল চেষ্টা হয়েছে — কিছুক্ষণ অপেক্ষা করে PIN দিয়ে খুলুন",
                "Too many failed attempts — wait a bit, then unlock with PIN"
            )
            BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS -> BilingualText(
                "ফিঙ্গারপ্রিন্ট সেট করা নেই — Settings থেকে যোগ করুন বা PIN সেট করুন",
                "No fingerprint enrolled — add one in Settings or set a PIN"
            )
            BiometricPrompt.BIOMETRIC_ERROR_HW_NOT_PRESENT,
            BiometricPrompt.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BilingualText(
                "ফিঙ্গারপ্রিন্ট সেন্সর এখন কাজ করছে না — PIN দিয়ে খুলুন",
                "Fingerprint sensor unavailable — unlock with PIN"
            )
            BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED,
            BiometricPrompt.BIOMETRIC_ERROR_CANCELED -> BilingualText(
                "যাচাই বাতিল হয়েছে",
                "Verification was cancelled"
            )
            else -> BilingualText(
                "যাচাই হয়নি${errString?.let { " — $it" } ?: ""}",
                "Verification failed${errString?.let { " — $it" } ?: ""}"
            )
        }
}
