package com.example.customphone.icons

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import org.json.JSONObject
import java.io.File

data class IconOverride(
    val packageName: String,
    val label: String? = null,
    val iconFile: String? = null,
    val builtinColor: Int? = null
)

/** Пакет приложения, выбранного на рабочем столе для кастомизации. */
object IconChangerSession {
    var preselectedPackage: String? = null
}

/**
 * Хранение кастомных иконок: SharedPreferences + JSON.
 * Картинки из галереи копируются во внутреннюю память приложения,
 * поэтому настройки переживают перезагрузку устройства.
 */
object IconStore {
    private const val PREFS = "icon_overrides"
    private const val KEY = "overrides_json"

    fun load(context: Context): Map<String, IconOverride> {
        val json = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "{}") ?: "{}"
        val root = JSONObject(json)
        val result = mutableMapOf<String, IconOverride>()
        val keys = root.keys()
        while (keys.hasNext()) {
            val pkg = keys.next()
            val o = root.getJSONObject(pkg)
            result[pkg] = IconOverride(
                packageName = pkg,
                label = if (o.isNull("label")) null else o.getString("label"),
                iconFile = if (o.isNull("iconFile")) null else o.getString("iconFile"),
                builtinColor = if (o.isNull("color")) null else o.getInt("color")
            )
        }
        return result
    }

    fun put(context: Context, item: IconOverride) {
        val all = load(context).toMutableMap()
        all[item.packageName] = item
        save(context, all)
    }

    fun remove(context: Context, packageName: String) {
        val all = load(context).toMutableMap()
        all.remove(packageName)?.iconFile?.let { File(context.filesDir, it).delete() }
        save(context, all)
    }

    private fun save(context: Context, overrides: Map<String, IconOverride>) {
        val root = JSONObject()
        overrides.forEach { (pkg, o) ->
            val obj = JSONObject()
            obj.put("label", o.label)
            obj.put("iconFile", o.iconFile)
            obj.put("color", o.builtinColor)
            root.put(pkg, obj)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, root.toString())
            .apply()
    }

    /** Копирует картинку из галереи во внутреннее хранилище, возвращает имя файла. */
    fun importImage(context: Context, uri: Uri): String {
        val name = "icon_" + System.currentTimeMillis() + ".png"
        context.contentResolver.openInputStream(uri)?.use { input ->
            File(context.filesDir, name).outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return name
    }
}

/** Генератор встроенных цветных иконок (буква приложения на цветном фоне). */
object IconFactory {
    fun coloredIcon(label: String, color: Int, size: Int = 192): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = color
        val r = size * 0.24f
        canvas.drawRoundRect(0f, 0f, size.toFloat(), size.toFloat(), r, r, paint)
        paint.color = android.graphics.Color.WHITE
        paint.textSize = size * 0.46f
        paint.textAlign = Paint.Align.CENTER
        val y = size / 2f - (paint.descent() + paint.ascent()) / 2f
        canvas.drawText(label.first().uppercaseChar().toString(), size / 2f, y, paint)
        return bitmap
    }
}
