package com.stand.hypnosis

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

// Sample only when an emoji is confirmed. Transparent edges and white highlights
// should not outweigh the colored parts of a glyph.
internal fun emojiThemeColor(emoji: String): Int {
    val size = 96
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 72f
    }
    val baseline = (size - paint.ascent() - paint.descent()) / 2f
    Canvas(bitmap).drawText(emoji, size / 2f, baseline, paint)
    val pixels = IntArray(size * size)
    bitmap.getPixels(pixels, 0, size, 0, 0, size, size)
    bitmap.recycle()

    // Group similar shades by hue, then average the winning group's actual RGB.
    val weight = FloatArray(24)
    val red = FloatArray(24)
    val green = FloatArray(24)
    val blue = FloatArray(24)
    val hsv = FloatArray(3)
    var graySum = 0
    var count = 0
    for (pixel in pixels) {
        if (Color.alpha(pixel) < 128) continue
        count++
        graySum += Color.green(pixel)
        Color.colorToHSV(pixel, hsv)
        if (hsv[1] < 0.12f || hsv[2] < 0.15f) continue
        val bin = ((hsv[0] + 7.5f) / 15f).toInt() % weight.size
        val score = hsv[1] * hsv[2]
        weight[bin] += score
        red[bin] += Color.red(pixel) * score
        green[bin] += Color.green(pixel) * score
        blue[bin] += Color.blue(pixel) * score
    }
    val best = weight.indices.maxBy { weight[it] }
    val total = weight[best]
    if (total <= count * 0.01f) {
        val gray = (graySum / count.coerceAtLeast(1)).coerceIn(48, 170)
        return Color.rgb(gray, gray, gray)
    }
    return Color.rgb((red[best] / total).toInt(), (green[best] / total).toInt(), (blue[best] / total).toInt())
}
