package com.example.customphone.widgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.customphone.launcher.AppInfo
import com.example.customphone.launcher.AppRepository
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private fun readBatteryPercent(context: Context): Int {
    val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        ?: return 0
    val level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
    return if (level >= 0 && scale > 0) level * 100 / scale else 0
}

private val clockColors = listOf(
    0xFF80DEEA, 0xFFFFAB91, 0xFFCE93D8, 0xFFA5D6A7,
    0xFFFFF59D, 0xFF90CAF9, 0xFFEF9A9A, 0xFFFFFFFF
).map { it.toInt() }

private val clockFonts = listOf(
    "Обычный" to FontFamily.Default,
    "Моноширинный" to FontFamily.Monospace,
    "С засечками" to FontFamily.Serif
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetMakerScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE) }
    var clockColor by remember { mutableIntStateOf(prefs.getInt("clock_color", 0xFF80DEEA.toInt())) }
    var fontIndex by remember {
        mutableIntStateOf(prefs.getInt("clock_font", 0).coerceIn(0, clockFonts.lastIndex))
    }
    var fontMenu by remember { mutableStateOf(false) }

    LaunchedEffect(clockColor, fontIndex) {
        prefs.edit().putInt("clock_color", clockColor).putInt("clock_font", fontIndex).apply()
    }

    var now by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Calendar.getInstance()
            delay(1000)
        }
    }

    var battery by remember { mutableIntStateOf(readBatteryPercent(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            battery = readBatteryPercent(context)
            delay(5000)
        }
    }

    var favoriteApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    LaunchedEffect(Unit) { favoriteApps = AppRepository.loadApps(context).take(5) }

    fun pinWidget(provider: Class<*>) {
        val manager = AppWidgetManager.getInstance(context)
        if (manager.isRequestPinWidgetSupported) {
            manager.requestPinWidget(ComponentName(context, provider), null, null)
        } else {
            Toast.makeText(
                context,
                "Автозакрепление не поддерживается — добавьте виджет вручную с обычного рабочего стола.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now.time)
    val dateText = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        .format(now.time).replaceFirstChar { it.uppercase() }

    Scaffold(topBar = { TopAppBar(title = { Text("Конструктор виджетов") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Часы", style = MaterialTheme.typography.titleLarge)
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    timeText,
                                    fontSize = 56.sp,
                                    color = Color(clockColor),
                                    fontFamily = clockFonts[fontIndex].second
                                )
                                Text(
                                    dateText,
                                    color = Color(clockColor),
                                    fontFamily = clockFonts[fontIndex].second
                                )
                            }
                        }
                        Text("Цвет:")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            clockColors.forEach { c ->
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable { clockColor = c }
                                        .border(
                                            width = if (clockColor == c) 3.dp else 1.dp,
                                            color = if (clockColor == c) MaterialTheme.colorScheme.onSurface else Color.Gray,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                        Box {
                            OutlinedButton(
                                onClick = { fontMenu = true },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Шрифт: " + clockFonts[fontIndex].first) }
                            DropdownMenu(expanded = fontMenu, onDismissRequest = { fontMenu = false }) {
                                clockFonts.forEachIndexed { index, f ->
                                    DropdownMenuItem(
                                        text = { Text(f.first) },
                                        onClick = {
                                            fontIndex = index
                                            fontMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = { pinWidget(ClockWidgetProvider::class.java) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Закрепить виджет часов на рабочий стол") }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Индикатор батареи", style = MaterialTheme.typography.titleLarge)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("$battery%", fontSize = 32.sp)
                            LinearProgressIndicator(
                                progress = { battery / 100f },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text("Уровень заряда обновляется автоматически")
                        Button(
                            onClick = { pinWidget(BatteryWidgetProvider::class.java) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Закрепить индикатор батареи") }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Панель избранных приложений", style = MaterialTheme.typography.titleLarge)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            favoriteApps.forEach { app ->
                                val bmp = remember(app.packageName) {
                                    app.icon.toBitmap(96, 96).asImageBitmap()
                                }
                                Image(
                                    bitmap = bmp,
                                    contentDescription = app.label,
                                    modifier = Modifier.size(44.dp).clip(CircleShape)
                                )
                            }
                            if (favoriteApps.isEmpty()) Text("Загрузка...")
                        }
                        Text("Первые приложения из списка — так панель выглядит на рабочем столе.")
                    }
                }
            }
        }
    }
}
