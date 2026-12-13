package dev.frost819.newbv.app.ui.glass

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import dev.frost819.newbv.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 栏目与设置页共用的模糊海报背景。
 *
 * 设计稿 .bg-blur 规则：海报 blur(120px) saturate(1.35) brightness(.82) + scale(1.6)，
 * 再覆一层暗色 veils。模糊后看不出原海报内容，只留色彩氛围，
 * 这样低分辨率封面也能作为玻璃面板的折射底。
 *
 * 性能要点（与原实现的关键差异）：
 * 原实现用 `Modifier.blur(120.dp)` 叠 `scale(1.6f)`，会在**每一帧**对整屏做高斯模糊，
 * 并产生一张约 3000×1700 的离屏纹理。电视 GPU 较弱，这个开销会稳定拖垮帧率，
 * 而且背景是**静态本地资源**，每帧重算纯属浪费。
 *
 * 现在改为：首次组合时把资源图降采样到 [BLUR_BASE_WIDTH] 宽并做一次盒式模糊，
 * 结果缓存为 [ImageBitmap]，之后每帧只是一次便宜的纹理绘制。
 * 附带好处：不再依赖 API 31 的 RenderEffect，低版本系统也能得到同样的模糊效果。
 */
@Composable
fun GlassBackdrop(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val backdrop by
        produceState<ImageBitmap?>(initialValue = null) {
            value =
                withContext(Dispatchers.Default) {
                    // 与当前 Mikufans 应用图标同源的横幅（2233 + 品牌粉），
                    // 旧 ic_banner 是上游图标样式，已移除。
                    runCatching { buildBlurredBackdrop(context, R.drawable.ic_launcher_banner) }.getOrNull()
                }
        }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF05070A))) {
        backdrop?.let {
            // 图已在生成时把 55% 黑色遮罩烘焙进去（见 bakeBackdrop），
            // 这里直接不透明绘制，避免再叠一层全屏 alpha 混合。
            Image(
                bitmap = it,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

/** 模糊底图的基准宽度：足够保留大块色彩，又便宜到可以忽略。 */
private const val BLUR_BASE_WIDTH = 128

/** 盒式模糊半径（作用于 [BLUR_BASE_WIDTH] 宽的小图上，等效于整屏重模糊）。 */
private const val BLUR_RADIUS = 6

/**
 * 把资源图缩到很小再模糊，得到"只有颜色、没有细节"的氛围底图。
 *
 * 先在解码阶段用 [BitmapFactory.Options.inSampleSize] 直接降采样，避免解码原始大图；
 * 再缩放到 [BLUR_BASE_WIDTH]，最后做几轮盒式模糊抹掉残留轮廓。
 */
private fun buildBlurredBackdrop(
    context: android.content.Context,
    resId: Int,
): ImageBitmap? {
    val bounds =
        BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeResource(context.resources, resId, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    // 解码时就按目标宽度采样，避免整张大图进内存。
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= BLUR_BASE_WIDTH) sample *= 2
    val decoded =
        BitmapFactory.decodeResource(
            context.resources,
            resId,
            BitmapFactory.Options().apply { inSampleSize = sample },
        ) ?: return null

    val targetHeight =
        (decoded.height.toFloat() * BLUR_BASE_WIDTH / decoded.width)
            .toInt()
            .coerceAtLeast(1)
    val small = Bitmap.createScaledBitmap(decoded, BLUR_BASE_WIDTH, targetHeight, true)
    if (small !== decoded) decoded.recycle()

    return bakeBackdrop(boxBlur(small, BLUR_RADIUS)).asImageBitmap()
}

/**
 * 把「图片 55% alpha + 黑色 55% 遮罩」的混合结果直接烘焙进 RGB。
 *
 * 原实现是两层全屏 alpha 混合（模糊图 alpha=.55 叠在 #05070A 上，再叠一层 black alpha=.55），
 * 在弱 GPU 电视上整屏混合是实打实的填充率开销。这里按同样的数学预先算好：
 *   out = 0.45 × (0.55 × src + 0.45 × #05070A) = 0.2475 × src + 0.2025 × #05070A
 * 之后运行期只需一次不透明位图绘制。
 */
private fun bakeBackdrop(source: Bitmap): Bitmap {
    val width = source.width
    val height = source.height
    val pixels = IntArray(width * height)
    source.getPixels(pixels, 0, width, 0, 0, width, height)

    // 底色 #05070A 的各通道值 × 0.2025
    val baseR = 0x05 * 0.2025f
    val baseG = 0x07 * 0.2025f
    val baseB = 0x0A * 0.2025f

    for (i in pixels.indices) {
        val p = pixels[i]
        val r = ((p shr 16 and 0xFF) * 0.2475f + baseR).toInt().coerceIn(0, 255)
        val g = ((p shr 8 and 0xFF) * 0.2475f + baseG).toInt().coerceIn(0, 255)
        val b = ((p and 0xFF) * 0.2475f + baseB).toInt().coerceIn(0, 255)
        pixels[i] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    result.setPixels(pixels, 0, width, 0, 0, width, height)
    if (result !== source) source.recycle()
    return result
}

/**
 * 简易盒式模糊：对小图做两次一维滑动平均（横 + 纵各一轮），实现接近高斯的柔化。
 *
 * 作用于 128px 宽的小图，像素量只有整屏的 1/200，耗时在毫秒级且只执行一次。
 */
private fun boxBlur(source: Bitmap, radius: Int): Bitmap {
    val width = source.width
    val height = source.height
    if (width <= 0 || height <= 0) return source

    val pixels = IntArray(width * height)
    source.getPixels(pixels, 0, width, 0, 0, width, height)

    fun blurPass(input: IntArray, horizontal: Boolean): IntArray {
        val output = IntArray(input.size)
        val window = radius * 2 + 1
        val outer = if (horizontal) height else width
        val inner = if (horizontal) width else height
        for (o in 0 until outer) {
            var sumA = 0
            var sumR = 0
            var sumG = 0
            var sumB = 0
            // 预热窗口
            for (k in -radius..radius) {
                val i = k.coerceIn(0, inner - 1)
                val p = if (horizontal) input[o * width + i] else input[i * width + o]
                sumA += p ushr 24 and 0xFF
                sumR += p shr 16 and 0xFF
                sumG += p shr 8 and 0xFF
                sumB += p and 0xFF
            }
            for (i in 0 until inner) {
                val color =
                    ((sumA / window) shl 24) or
                        ((sumR / window) shl 16) or
                        ((sumG / window) shl 8) or
                        (sumB / window)
                val index = if (horizontal) o * width + i else i * width + o
                output[index] = color
                // 窗口滑动：移出左侧，移入右侧
                val outIdx = (i - radius).coerceIn(0, inner - 1)
                val inIdx = (i + radius + 1).coerceIn(0, inner - 1)
                val pOut = if (horizontal) input[o * width + outIdx] else input[outIdx * width + o]
                val pIn = if (horizontal) input[o * width + inIdx] else input[inIdx * width + o]
                sumA += ((pIn ushr 24 and 0xFF) - (pOut ushr 24 and 0xFF))
                sumR += ((pIn shr 16 and 0xFF) - (pOut shr 16 and 0xFF))
                sumG += ((pIn shr 8 and 0xFF) - (pOut shr 8 and 0xFF))
                sumB += ((pIn and 0xFF) - (pOut and 0xFF))
            }
        }
        return output
    }

    val horizontal = blurPass(pixels, true)
    val vertical = blurPass(horizontal, false)
    val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    result.setPixels(vertical, 0, width, 0, 0, width, height)
    if (result !== source) source.recycle()
    return result
}
