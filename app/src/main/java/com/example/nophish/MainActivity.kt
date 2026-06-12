package com.example.nophish

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()
        setContent {
            MaterialTheme {
                VpnScreen()
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val hasPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                NOTIFICATION_PERMISSION_REQUEST_CODE
            )
        }
    }

    private companion object {
        const val NOTIFICATION_PERMISSION_REQUEST_CODE = 2001
    }
}

private val ColorBackground  = Color(0xFFDDE4FC)
private val ColorPanel       = Color(0xFF010F56)
private val ColorAccent      = Color(0xFFE8651A)
private val ColorTextPrimary = Color.White
private val ColorConnected   = Color(0xFF4ADE80)

@Composable
fun VpnScreen() {
    var isConnected by remember { mutableStateOf(false) }
    var timerSeconds by remember { mutableStateOf(0) }

    LaunchedEffect(isConnected) {
        if (isConnected) {
            timerSeconds = 0
            while (isConnected) {
                delay(1000L)
                timerSeconds++
            }
        }
    }

    // Tampilkan ConnectedScreen saat VPN aktif
    if (isConnected) {
        ConnectedScreen(
            timerSeconds = timerSeconds,
            onDisconnect = { isConnected = false }
        )
        return
    }

    val hours   = timerSeconds / 3600
    val minutes = (timerSeconds % 3600) / 60
    val seconds = timerSeconds % 60
    val timerText = String.format("%02d:%02d:%02d", hours, minutes, seconds)

    Column(modifier = Modifier.fillMaxSize()) {

        // ── App bar ───────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ColorAccent)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_logo),
                contentDescription = "Menu",
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Turbo VPN",
                color = ColorTextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                painter = painterResource(id = R.drawable.ic_server),
                contentDescription = "Servers",
                tint = ColorTextPrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_crown),
                contentDescription = "Premium",
                tint = ColorTextPrimary,
                modifier = Modifier.size(24.dp)
            )
        }

        // ── Top dark area: rabbit mascot ──────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(ColorBackground),
            contentAlignment = Alignment.BottomCenter
        ) {
            RabbitMascot(
                isConnected = isConnected,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // ── Bottom blue panel: status + button ────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(if (isConnected) Color(0xFF2A4BC7) else ColorPanel)
                .padding(top = 32.dp, bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isConnected) "TERHUBUNG" else "KETUK UNTUK MENGHUBUNGKAN",
                    color = if (isConnected) ColorConnected else ColorTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )
                if (isConnected) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = timerText,
                        color = ColorConnected,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 2.sp
                    )
                }
            }

            CarrotButton(
                isConnected = isConnected,
                onClick = { isConnected = !isConnected }
            )
        }
    }
}

@Composable
private fun RabbitMascot(isConnected: Boolean, modifier: Modifier = Modifier) {
    val floatAnim = rememberInfiniteTransition(label = "rabbit_float")
    val offsetY by floatAnim.animateFloat(
        initialValue = 0f,
        targetValue  = -12f,
        animationSpec = infiniteRepeatable(
            animation  = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rabbit_y"
    )

    val scale by animateFloatAsState(
        targetValue   = if (isConnected) 1.1f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label         = "rabbit_scale"
    )

    Icon(
        painter           = painterResource(id = R.drawable.ic_fox),
        contentDescription = "Mascot",
        tint              = ColorAccent,
        modifier          = modifier
            .size(120.dp)
            .offset(y = offsetY.dp)
            .scale(scale)
    )
}

@Composable
private fun CarrotButton(isConnected: Boolean, onClick: () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        if (isConnected) {
            PulseRing(delayMs = 0,   color = ColorConnected)
            PulseRing(delayMs = 700, color = ColorConnected)
        }

        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(ColorAccent)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication        = null,
                    onClick           = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            val (iconRes, iconSize) = if (isConnected) {
                R.drawable.ic_shield to 36.dp
            } else {
                R.drawable.paw to 144.dp
            }

            Icon(
                painter            = painterResource(id = iconRes),
                contentDescription = if (isConnected) "Putuskan" else "Hubungkan",
                tint               = ColorTextPrimary,
                modifier           = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun PulseRing(delayMs: Int, color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_$delayMs")

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue  = 2.2f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1800, delayMillis = delayMs, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale_$delayMs"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue  = 0f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1800, delayMillis = delayMs, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha_$delayMs"
    )

    Box(
        modifier = Modifier
            .size(72.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}
