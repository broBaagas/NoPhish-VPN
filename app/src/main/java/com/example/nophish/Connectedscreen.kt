package com.example.nophish

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val ColorBackground  = Color(0xFFDDE4FC)
private val ColorPanel       = Color(0xFF010F56)
private val ColorAccent      = Color(0xFFE8651A)
private val ColorCard        = Color(0xFF01185E)
private val ColorTextPrimary = Color.White
private val ColorTextMuted   = Color.White.copy(alpha = 0.55f)
private val ColorConnected   = Color(0xFF4ADE80)
private val ColorDivider     = Color.White.copy(alpha = 0.08f)
private val ColorDanger      = Color(0xFFEF4444)
private val ColorDangerBg    = Color(0xFF7F1D1D)

// ── Data class untuk deteksi phishing ────────────────────────────────────────
data class PhishingAlert(
    val url: String,
    val siteName: String,
    val reason: String,
    val riskLevel: RiskLevel
)

enum class RiskLevel { HIGH, MEDIUM, LOW }

// ── Daftar website yang ditandai sebagai phishing (mockup) ───────────────────
val phishingDatabase = mapOf(
    normalizeDetectedUrl("https://m.youtube.com/") to PhishingAlert(
        url       = "https://m.youtube.com/",
        siteName  = "YouTube",
        reason    = "Website ini terdeteksi menyamar sebagai platform video resmi untuk mencuri kredensial akun Google Anda.",
        riskLevel = RiskLevel.HIGH
    ),
    normalizeDetectedUrl("youtube.com") to PhishingAlert(
        url       = "youtube.com",
        siteName  = "YouTube",
        reason    = "Website ini terdeteksi menyamar sebagai platform video resmi untuk mencuri kredensial akun Google Anda.",
        riskLevel = RiskLevel.HIGH
    )
)

/**
 * Screen shown after the user successfully connects to the VPN.
 *
 * @param timerSeconds      Elapsed seconds since connection (managed by parent).
 * @param onDisconnect      Called when the user taps the disconnect button.
 * @param currentUrl        URL yang sedang diakses pengguna (opsional, dari parent).
 */
@Composable
fun ConnectedScreen(
    timerSeconds: Int,
    onDisconnect: () -> Unit,
    currentUrl: String = ""
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val hours     = timerSeconds / 3600
    val minutes   = (timerSeconds % 3600) / 60
    val seconds   = timerSeconds % 60
    val timerText = String.format("%02d:%02d:%02d", hours, minutes, seconds)

    var selectedRating    by remember { mutableStateOf(0) }
    var showPhishingAlert by remember { mutableStateOf(false) }
    var activeAlert       by remember { mutableStateOf<PhishingAlert?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            activeAlert?.let { context.showPhishingNotification(it) }
        }
    }

    LaunchedEffect(Unit) {
        context.createPhishingNotificationChannel()
    }

    // ── Cek URL setiap kali currentUrl berubah ────────────────────────────────
    LaunchedEffect(currentUrl) {
        val alert = findPhishingAlert(currentUrl)
        if (alert != null) {
            activeAlert       = alert
            showPhishingAlert = true
            if (context.canPostPhishingNotifications()) {
                context.showPhishingNotification(alert)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // ── Phishing Alert Dialog ─────────────────────────────────────────────────
    if (showPhishingAlert && activeAlert != null) {
        PhishingAlertDialog(
            alert    = activeAlert!!,
            onDismiss = {
                showPhishingAlert = false
                activeAlert       = null
            },
            onBlock  = {
                showPhishingAlert = false
                activeAlert       = null
                // TODO: blokir akses ke URL tersebut
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
    ) {
        // ── App bar ───────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ColorAccent)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter           = painterResource(id = R.drawable.ic_logo),
                contentDescription = "Menu",
                modifier          = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text       = "NoPhish VPN",
                color      = ColorTextPrimary,
                fontSize   = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                painter           = painterResource(id = R.drawable.ic_logo),
                contentDescription = "Filter",
                tint              = ColorTextPrimary,
                modifier          = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Icon(
                painter           = painterResource(id = R.drawable.ic_crown),
                contentDescription = "Premium",
                tint              = ColorTextPrimary,
                modifier          = Modifier.size(24.dp)
            )
        }

        // ── Mascot hero area ──────────────────────────────────────────────────
        Box(
            modifier           = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(ColorBackground),
            contentAlignment   = Alignment.Center
        ) {
            val floatAnim = rememberInfiniteTransition(label = "float")
            val offsetY by floatAnim.animateFloat(
                initialValue  = 0f,
                targetValue   = -10f,
                animationSpec = infiniteRepeatable(
                    animation  = tween(2800, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "float_y"
            )
            Icon(
                painter           = painterResource(id = R.drawable.ic_fox),
                contentDescription = "Mascot",
                tint              = ColorAccent,
                modifier          = Modifier
                    .size(110.dp)
                    .offset(y = offsetY.dp)
            )
        }

        // ── Content area ──────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(ColorBackground)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ServerInfoCard()
            SpeedCard()
            RatingCard(
                selectedRating   = selectedRating,
                onRatingSelected = { selectedRating = it }
            )
        }

        // ── Bottom: disconnect button + timer ─────────────────────────────────
        Column(
            modifier            = Modifier
                .fillMaxWidth()
                .background(ColorBackground)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DisconnectButton(
                onClick    = onDisconnect,
                timerText  = timerText
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Phishing Alert Dialog
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PhishingAlertDialog(
    alert: PhishingAlert,
    onDismiss: () -> Unit,
    onBlock: () -> Unit
) {
    val riskColor = when (alert.riskLevel) {
        RiskLevel.HIGH   -> Color(0xFFEF4444)
        RiskLevel.MEDIUM -> Color(0xFFF97316)
        RiskLevel.LOW    -> Color(0xFFEAB308)
    }
    val riskLabel = when (alert.riskLevel) {
        RiskLevel.HIGH   -> "RISIKO TINGGI"
        RiskLevel.MEDIUM -> "RISIKO SEDANG"
        RiskLevel.LOW    -> "RISIKO RENDAH"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties       = DialogProperties(
            dismissOnBackPress      = true,
            dismissOnClickOutside   = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(16.dp))
                .background(ColorPanel)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Ikon peringatan ───────────────────────────────────────────────
            Box(
                modifier         = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(riskColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter           = painterResource(id = R.drawable.ic_logo),
                    contentDescription = "Peringatan",
                    tint              = riskColor,
                    modifier          = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Badge risiko ──────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(riskColor.copy(alpha = 0.2f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text       = riskLabel,
                    color      = riskColor,
                    fontSize   = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── Judul ─────────────────────────────────────────────────────────
            Text(
                text       = "Website Phishing Terdeteksi!",
                color      = ColorTextPrimary,
                fontSize   = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign  = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            // ── URL ───────────────────────────────────────────────────────────
            Text(
                text      = alert.url,
                color     = riskColor,
                fontSize  = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ── Divider ───────────────────────────────────────────────────────
            Divider(color = ColorDivider)

            Spacer(modifier = Modifier.height(12.dp))

            // ── Alasan deteksi ────────────────────────────────────────────────
            Text(
                text      = alert.reason,
                color     = ColorTextMuted,
                fontSize  = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Tombol Blokir ─────────────────────────────────────────────────
            Button(
                onClick  = onBlock,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape    = RoundedCornerShape(10.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = riskColor
                )
            ) {
                Text(
                    text       = "Blokir Website Ini",
                    color      = ColorTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Tombol Abaikan ────────────────────────────────────────────────
            TextButton(
                onClick  = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text    = "Abaikan (Tidak Disarankan)",
                    color   = ColorTextMuted,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Server info card  (tidak berubah)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ServerInfoCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ColorCard)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier         = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0xFF3D5AFE)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🇮🇩", fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text       = "Indonesia",
                color      = ColorTextPrimary,
                fontSize   = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(text = "Jakarta", color = ColorTextMuted, fontSize = 12.sp)
        }
        Icon(
            painter           = painterResource(id = R.drawable.ic_arrow_right),
            contentDescription = "Ganti server",
            tint              = ColorTextMuted,
            modifier          = Modifier.size(20.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Speed & IP card  (tidak berubah)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SpeedCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ColorCard)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "IP", color = ColorTextMuted, fontSize = 11.sp)
            Text(
                text       = "192.168.1.***",
                color      = ColorConnected,
                fontSize   = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Divider(
            modifier = Modifier.height(32.dp).width(1.dp),
            color    = ColorDivider
        )
        Column(
            modifier            = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "▲ Upload", color = ColorTextMuted, fontSize = 11.sp)
            Text(
                text       = "32 b/s",
                color      = ColorTextPrimary,
                fontSize   = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Divider(
            modifier = Modifier.height(32.dp).width(1.dp),
            color    = ColorDivider
        )
        Column(
            modifier            = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "▼ Download", color = ColorTextMuted, fontSize = 11.sp)
            Text(
                text       = "0 b/s",
                color      = ColorTextPrimary,
                fontSize   = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Rating card  (tidak berubah)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun RatingCard(selectedRating: Int, onRatingSelected: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ColorCard)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text       = "Jika Anda menghargai ini, Berikan 5 Bintang\nagar layanan kami lebih baik.",
            color      = ColorConnected,
            fontSize   = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign  = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..5).forEach { star ->
                val isFilled = star <= selectedRating
                Icon(
                    painter           = painterResource(id = R.drawable.ic_logo),
                    contentDescription = "Bintang $star",
                    tint              = if (isFilled) ColorAccent else ColorTextMuted,
                    modifier          = Modifier
                        .size(36.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication        = null
                        ) { onRatingSelected(star) }
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Disconnect button  (tidak berubah)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DisconnectButton(
    onClick: () -> Unit,
    timerText: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(ColorAccent)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication        = null,
                    onClick           = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter            = painterResource(id = R.drawable.ic_logo),
                contentDescription = "Putuskan",
                tint               = ColorTextPrimary,
                modifier           = Modifier.size(28.dp)
            )
        }

        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(ColorConnected)
            )
            Text(
                text          = "Connected",
                color         = ColorConnected,
                fontSize      = 13.sp,
                fontWeight    = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            )
        }

        Text(
            text          = timerText,
            color         = ColorAccent,
            fontSize      = 13.sp,
            letterSpacing = 2.sp
        )
    }
}
