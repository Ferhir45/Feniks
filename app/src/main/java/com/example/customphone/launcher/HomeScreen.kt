package com.example.customphone.launcher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.customphone.icons.IconFactory
import com.example.customphone.icons.IconOverride
import com.example.customphone.icons.IconStore
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onCustomizeIcon: (String) -> Unit = {}) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var overrides by remember { mutableStateOf<Map<String, IconOverride>>(emptyMap()) }
    val prefs = remember { context.getSharedPreferences("launcher_settings", android.content.Context.MODE_PRIVATE) }
    var columns by remember { mutableIntStateOf(prefs.getInt("columns", 4)) }
    var iconScale by remember { mutableFloatStateOf(prefs.getFloat("icon_scale", 1f)) }
    var hideLabels by remember { mutableStateOf(prefs.getBoolean("hide_labels", false)) }
    var showSettings by remember { mutableStateOf(false) }
    var dialogApp by remember { mutableStateOf<AppInfo?>(null) }

    fun reload() {
        apps = AppRepository.loadApps(context)
        overrides = IconStore.load(context)
    }

    LaunchedEffect(Unit) { reload() }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) reload()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(columns, iconScale, hideLabels) {
        prefs.edit()
            .putInt("columns", columns)
            .putFloat("icon_scale", iconScale)
            .putBoolean("hide_labels", hideLabels)
            .apply()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мой рабочий стол") },
                actions = {
                    IconButton(onClick = { showSettings = !showSettings }) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Настройки")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            AnimatedVisibility(visible = showSettings) {
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Столбцов: $columns")
                        Slider(
                            value = columns.toFloat(),
                            onValueChange = { columns = it.roundToInt().coerceIn(3, 6) },
                            valueRange = 3f..6f
                        )
                        Text("Размер иконок: ${(iconScale * 100).toInt()}%")
                        Slider(
                            value = iconScale,
                            onValueChange = { iconScale = it.coerceIn(0.6f, 1.5f) },
                            valueRange = 0.6f..1.5f
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Скрыть названия", modifier = Modifier.weight(1f))
                            Switch(checked = hideLabels, onCheckedChange = { hideLabels = it })
                        }
                    }
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(apps, key = { it.packageName }) { app ->
                    AppCell(
                        app = app,
                        override = overrides[app.packageName],
                        iconScale = iconScale,
                        hideLabels = hideLabels,
                        onClick = { AppRepository.launch(context, app) },
                        onLongClick = { dialogApp = app }
                    )
                }
            }
        }
    }

    dialogApp?.let { app ->
        AlertDialog(
            onDismissRequest = { dialogApp = null },
            title = { Text(app.label) },
            text = { Text("Настроить иконку и название для этого приложения?") },
            confirmButton = {
                TextButton(onClick = {
                    dialogApp = null
                    onCustomizeIcon(app.packageName)
                }) { Text("Настроить") }
            },
            dismissButton = {
                TextButton(onClick = { dialogApp = null }) { Text("Отмена") }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppCell(
    app: AppInfo,
    override: IconOverride?,
    iconScale: Float,
    hideLabels: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val context = LocalContext.current
    val icon: ImageBitmap = remember(app.packageName, override) {
        override?.iconFile?.let { file ->
            android.graphics.BitmapFactory.decodeFile(File(context.filesDir, file).absolutePath)
                ?.asImageBitmap()
        } ?: override?.builtinColor?.let { color ->
            IconFactory.coloredIcon(app.label, color).asImageBitmap()
        } ?: app.icon.toBitmap(192, 192).asImageBitmap()
    }
    val label = override?.label?.takeIf { it.isNotBlank() } ?: app.label
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(6.dp)
    ) {
        Image(
            bitmap = icon,
            contentDescription = app.label,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size((56 * iconScale).dp)
                .clip(RoundedCornerShape(14.dp))
        )
        if (!hideLabels) {
            Text(
                text = label,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
