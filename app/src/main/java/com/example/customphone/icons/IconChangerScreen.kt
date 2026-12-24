package com.example.customphone.icons

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.customphone.launcher.AppInfo
import com.example.customphone.launcher.AppRepository

private val palette = listOf(
    0xFFFF5252, 0xFFFF4081, 0xFFE040FB, 0xFF7C4DFF,
    0xFF536DFE, 0xFF448AFF, 0xFF40C4FF, 0xFF18FFFF,
    0xFF64FFDA, 0xFF69F0AE, 0xFF00E676, 0xFFEEFF41,
    0xFFFFD740, 0xFFFFAB40, 0xFFFF6E40, 0xFF8D6E63
).map { it.toInt() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconChangerScreen() {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<AppInfo?>(null) }
    var label by remember { mutableStateOf("") }
    var imageFile by remember { mutableStateOf<String?>(null) }
    var color by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        apps = AppRepository.loadApps(context)
        IconChangerSession.preselectedPackage?.let { pkg ->
            selected = apps.firstOrNull { it.packageName == pkg }
            IconChangerSession.preselectedPackage = null
        }
    }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            imageFile = IconStore.importImage(context, it)
            color = null
        }
    }

    val filtered = apps.filter {
        it.label.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true)
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Смена иконок") }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text("Поиск приложения") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )

            selected?.let { sel ->
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val preview = remember(sel.packageName, imageFile, color, label) {
                                imageFile?.let { f ->
                                    android.graphics.BitmapFactory.decodeFile(
                                        java.io.File(context.filesDir, f).absolutePath
                                    )?.asImageBitmap()
                                } ?: color?.let {
                                    IconFactory.coloredIcon(label.ifBlank { sel.label }, it).asImageBitmap()
                                } ?: sel.icon.toBitmap(192, 192).asImageBitmap()
                            }
                            Image(
                                bitmap = preview,
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp))
                            )
                            Text(
                                text = label.ifBlank { sel.label }.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedTextField(
                            value = label,
                            onValueChange = { label = it },
                            label = { Text("Новое название (пусто = стандартное)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { pickImage.launch("image/*") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (imageFile != null) "Картинка выбрана (нажмите, чтобы заменить)" else "Выбрать картинку из галереи")
                        }
                        Text("Или цветная иконка с буквой:", style = MaterialTheme.typography.labelLarge)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            palette.chunked(8).forEach { rowColors ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowColors.forEach { c ->
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color(c))
                                                .clickable {
                                                    color = c
                                                    imageFile = null
                                                }
                                                .then(
                                                    if (color == c) {
                                                        Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                        )
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = {
                                    IconStore.put(
                                        context,
                                        IconOverride(sel.packageName, label.trim().ifEmpty { null }, imageFile, color)
                                    )
                                    Toast.makeText(context, "Иконка сохранена", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Применить") }
                            OutlinedButton(
                                onClick = {
                                    IconStore.remove(context, sel.packageName)
                                    label = ""
                                    imageFile = null
                                    color = null
                                    Toast.makeText(context, "Сброшено", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Сбросить") }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selected = app
                                label = ""
                                imageFile = null
                                color = null
                            }
                            .padding(8.dp)
                    ) {
                        val icon = remember(app.packageName) { app.icon.toBitmap(96, 96).asImageBitmap() }
                        Image(
                            bitmap = icon,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Column {
                            Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                app.packageName,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
