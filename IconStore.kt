package com.mc88.vela.data

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

object IconStore {
    private const val SIZE = 144
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    fun peek(id: String): ImageBitmap? = cache[id]

    fun removePackage(pkg: String) {
        cache.keys.filter { it.startsWith("$pkg/") }.forEach { cache.remove(it) }
    }

    suspend fun mask(context: Context, app: AppInfo): ImageBitmap? {
        cache[app.id]?.let { return it }
        return withContext(Dispatchers.Default) {
            runCatching { build(context, app) }.getOrNull()?.also { cache[app.id] = it }
        }
    }

    private fun glyphOf(drawable: Drawable): Drawable {
        if (drawable is AdaptiveIconDrawable) {
            if (Build.VERSION.SDK_INT >= 33) {
                val mono = drawable.monochrome
                if (mono != null) return mono
            }
            return drawable.foreground ?: drawable
        }
        return drawable
    }

    private fun build(context: Context, app: AppInfo): ImageBitmap {
        val pm = context.packageManager
        val drawable = pm.getActivityIcon(ComponentName(app.packageName, app.className))
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val glyph = glyphOf(drawable).mutate()
        if (drawable is AdaptiveIconDrawable) {
            glyph.setBounds(0, 0, SIZE, SIZE)
        } else {
            val inset = (SIZE * 0.2f).toInt()
            glyph.setBounds(inset, inset, SIZE - inset, SIZE - inset)
        }
        glyph.draw(canvas)
        val px = IntArray(SIZE * SIZE)
        bmp.getPixels(px, 0, SIZE, 0, 0, SIZE, SIZE)
        convert(px)
        bmp.setPixels(px, 0, SIZE, 0, 0, SIZE, SIZE)
        return bmp.asImageBitmap()
    }

    private fun lum(p: Int): Float {
        val r = (p shr 16) and 0xFF
        val g = (p shr 8) and 0xFF
        val b = p and 0xFF
        return (0.299f * r + 0.587f * g + 0.114f * b) / 255f
    }

    private fun convert(px: IntArray) {
        val lo = SIZE / 6
        val hi = SIZE - lo
        var covered = 0
        var total = 0
        var min = 1f
        var max = 0f
        var sum = 0f
        var n = 0
        for (y in 0 until SIZE) {
            for (x in 0 until SIZE) {
                val p = px[y * SIZE + x]
                val a = p ushr 24
                if (a > 8) {
                    val l = lum(p)
                    if (l < min) min = l
                    if (l > max) max = l
                    sum += l
                    n++
                }
                if (x in lo until hi && y in lo until hi) {
                    total++
                    if (a > 200) covered++
                }
            }
        }
        if (n == 0) return
        val full = covered.toFloat() / total > 0.9f
        val mean = sum / n
        val lightStrong = if (full) mean < 0.5f else mean >= 0.5f
        val range = max - min
        for (i in px.indices) {
            val p = px[i]
            val a = p ushr 24
            if (a == 0) {
                px[i] = 0
                continue
            }
            val l = lum(p)
            val norm = if (range < 0.05f) 1f else {
                val v = if (lightStrong) (l - min) / range else (max - l) / range
                v.coerceIn(0f, 1f)
            }
            val factor = if (full) norm else 0.45f + 0.55f * norm
            val na = (a * factor).toInt().coerceIn(0, 255)
            px[i] = (na shl 24) or 0x00FFFFFF
        }
    }
}
