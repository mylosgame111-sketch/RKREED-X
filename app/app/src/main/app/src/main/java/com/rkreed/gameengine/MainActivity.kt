package com.rkreed.gameengine

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.os.StatFs
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

private val Bg = Color(0xFF080B12)
private val CardBg = Color(0xFF141B29)
private val Cyan = Color(0xFF00E5FF)
private val Green = Color(0xFF00E676)
private val Grey = Color(0xFF9AA8BA)
private val White = Color(0xFFF5F7FA)

private data class DeviceInfo(
    val battery: Int,
    val charging: Boolean,
    val ramUsed: Long,
    val ramTotal: Long,
    val freeStorage: Long,
    val totalStorage: Long,
    val thermal: String,
    val refreshRate: Float,
    val device: String,
    val android: String
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.rgb(8, 11, 18)
        window.navigationBarColor = android.graphics.Color.rgb(8, 11, 18)

        setContent {
            RKREEDDashboard(
                context = this,
                onModeSelected = { modeId ->
                    applyDisplayMode(modeId)
                }
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun applyDisplayMode(modeId: Int) {
        try {
            val params = window.attributes
            params.preferredDisplayModeId = modeId
            window.attributes = params
        } catch (_: Exception) {
            // Device does not allow this mode selection.
        }
    }
}

@Suppress("DEPRECATION")
private fun getDeviceInfo(context: Context): DeviceInfo {
    val batteryIntent = context.registerReceiver(
        null,
        IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    )

    val level = batteryIntent?.getIntExtra(
        BatteryManager.EXTRA_LEVEL, 0
    ) ?: 0

    val scale = batteryIntent?.getIntExtra(
        BatteryManager.EXTRA_SCALE, 100
    ) ?: 100

    val battery = if (scale > 0) {
        (level * 100 / scale).coerceIn(0, 100)
    } else {
        0
    }

    val status = batteryIntent?.getIntExtra(
        BatteryManager.EXTRA_STATUS, -1
    ) ?: -1

    val charging =
        status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL

    val activityManager =
        context.getSystemService(Context.ACTIVITY_SERVICE)
                as android.app.ActivityManager

    val memory = android.app.ActivityManager.MemoryInfo()
    activityManager.getMemoryInfo(memory)

    val totalRam = memory.totalMem / (1024 * 1024)
    val usedRam = (memory.totalMem - memory.availMem)
        .coerceAtLeast(0) / (1024 * 1024)

    val storage = StatFs(context.filesDir.absolutePath)
    val totalStorage = storage.totalBytes / (1024 * 1024 * 1024)
    val freeStorage = storage.availableBytes / (1024 * 1024 * 1024)

    val powerManager =
        context.getSystemService(Context.POWER_SERVICE)
                as PowerManager

    val thermal = if (Build.VERSION.SDK_INT >= 29) {
        when (powerManager.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> "Normal"
            PowerManager.THERMAL_STATUS_LIGHT -> "Light"
            PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
            PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
            PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
            PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
            else -> "Unknown"
        }
    } else {
        "Unavailable"
    }

    val wm = context.getSystemService(Context.WINDOW_SERVICE)
            as WindowManager

    val refresh = wm.defaultDisplay.refreshRate

    return DeviceInfo(
        battery = battery,
        charging = charging,
        ramUsed = usedRam,
        ramTotal = totalRam,
        freeStorage = freeStorage,
        totalStorage = totalStorage,
        thermal = thermal,
        refreshRate = refresh,
        device = "${Build.MANUFACTURER} ${Build.MODEL}",
        android = Build.VERSION.RELEASE
    )
}

@Suppress("DEPRECATION")
private fun getSupportedModes(context: Context): List<android.view.Display.Mode> {
    val wm = context.getSystemService(Context.WINDOW_SERVICE)
            as WindowManager

    return wm.defaultDisplay.supportedModes
        .distinctBy { it.modeId }
        .sortedBy { it.refreshRate }
}

@Composable
private fun RKREEDDashboard(
    context: Context,
    onModeSelected: (Int) -> Unit
) {
    var info by remember { mutableStateOf(getDeviceInfo(context)) }
    var fps by remember { mutableIntStateOf(120) }
    var profile by remember { mutableStateOf("Performance") }
    var selectedModeId by remember { mutableIntStateOf(-1) }

    val modes = remember { getSupportedModes(context) }
    val maxMode = modes.maxByOrNull { it.refreshRate }

    LaunchedEffect(Unit) {
        while (true) {
            info = getDeviceInfo(context)
            delay(3000)
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg,
            surface = CardBg,
            primary = Cyan
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Bg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {

            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "RKREED X",
                        color = White,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "GAMING ENGINE  •  V3.1",
                        color = Cyan,
                        fontSize = 10.sp,
                        letterSpacing = 2.sp
                    )
                }

                Text(
                    "● READY",
                    color = Green,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // FPS MAIN DISPLAY
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        CardBg,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "FPS TARGET",
                    color = Grey,
                    fontSize = 12.sp,
                    letterSpacing = 2.sp
                )

                Text(
                    "$fps",
                    color = Cyan,
                    fontSize = 65.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    "MAXIMUM TARGET: 120 FPS",
                    color = Green,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(30, 60, 90, 120).forEach { value ->
                        val selected = fps == value

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (selected) Cyan else Bg,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { fps = value }
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$value",
                                color = if (selected) Bg else White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    "FPS target is a preference, not a forced unlock for other games.",
                    color = Grey,
                    fontSize = 10.sp
                )
            }

            // DEVICE MONITOR
            SectionCard("DEVICE MONITOR") {
                DataRow("Device", info.device)
                DataRow("Android", info.android)
                DataRow("Battery", "${info.battery}%")
                DataRow(
                    "Charging",
                    if (info.charging) "Connected" else "Not charging"
                )
                DataRow(
                    "RAM",
                    "${info.ramUsed} / ${info.ramTotal} MB"
                )
                DataRow(
                    "App storage volume",
                    "${info.freeStorage} GB free / ${info.totalStorage} GB"
                )
                DataRow("Thermal status", info.thermal)
                DataRow(
                    "Current refresh rate",
                    "${info.refreshRate.toInt()} Hz"
                )
            }

            // REFRESH RATE
            SectionCard("DISPLAY REFRESH RATE") {
                Text(
                    "Supported display modes",
                    color = Grey,
                    fontSize = 12.sp
                )

                modes.forEach { mode ->
                    val selected = selectedModeId == mode.modeId
                    val hz = String.format(
                        Locale.US,
                        "%.0f Hz",
                        mode.refreshRate
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (selected) Color(0xFF12313B) else Bg,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                selectedModeId = mode.modeId
                                onModeSelected(mode.modeId)
                            }
                            .padding(13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(hz, color = White)

                        Text(
                            if (selected) "SELECTED" else "SELECT",
                            color = if (selected) Green else Cyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    "Maximum detected: ${
                        maxMode?.refreshRate?.toInt() ?: 0
                    } Hz",
                    color = Green,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Display selection affects this app's window where supported. It cannot change another game's FPS limit.",
                    color = Grey,
                    fontSize = 10.sp
                )
            }

            // PROFILES
            SectionCard("GAMING PROFILE") {
                listOf(
                    "Balanced",
                    "Performance",
                    "Battery Saver"
                ).forEach { item ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { profile = item }
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item, color = White)

                        RadioButton(
                            selected = profile == item,
                            onClick = { profile = item },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Cyan
                            )
                        )
                    }
                }

                Text(
                    "Profiles are dashboard preferences. They do not overclock CPU or GPU.",
                    color = Grey,
                    fontSize = 10.sp
                )
            }

            // FOOTER
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "RKREED X",
                    color = Cyan,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                Text(
                    "NO SIDEBAR  •  MAX 120 FPS TARGET",
                    color = Grey,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBg, RoundedCornerShape(16.dp))
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            title,
            color = Cyan,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        content()
    }
}

@Composable
private fun DataRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Grey, fontSize = 11.sp)
        Text(
            value,
            color = White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
