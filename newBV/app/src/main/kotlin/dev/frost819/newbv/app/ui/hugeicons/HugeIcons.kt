package dev.frost819.newbv.app.ui.hugeicons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Hugeicons (MIT, Stroke Rounded) 图标集，替代 Material Icons。24x24 网格，圆头描边。 */
object HugeIcons {
    val HugeApps: ImageVector = ImageVector.Builder(
        name = "HugeApps",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(7.0f, 3.0f)
            verticalLineTo(21.0f)
            moveTo(17.0f, 3.0f)
            verticalLineTo(21.0f)
            moveTo(21.0f, 7.0f)
            lineTo(3.0f, 7.0f)
            moveTo(21.0f, 17.0f)
            lineTo(3.0f, 17.0f)
        }
    }.build()

    val HugeArrowDropDown: ImageVector = ImageVector.Builder(
        name = "HugeArrowDropDown",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(18.0f, 9.00005f)
            curveTo(18.0f, 9.00005f, 13.5811f, 15.0f, 12.0f, 15.0f)
            curveTo(10.4188f, 15.0f, 6.0f, 9.0f, 6.0f, 9.0f)
        }
    }.build()

    val HugeArrowDropUp: ImageVector = ImageVector.Builder(
        name = "HugeArrowDropUp",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(17.9998f, 15.0f)
            curveTo(17.9998f, 15.0f, 13.5809f, 9.00001f, 11.9998f, 9.0f)
            curveTo(10.4187f, 8.99999f, 5.99985f, 15.0f, 5.99985f, 15.0f)
        }
    }.build()

    val HugeBlock: ImageVector = ImageVector.Builder(
        name = "HugeBlock",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(22.0f, 12.0f)
            curveTo(22.0f, 17.5228f, 17.5228f, 22.0f, 12.0f, 22.0f)
            curveTo(6.47715f, 22.0f, 2.0f, 17.5228f, 2.0f, 12.0f)
            curveTo(2.0f, 6.47715f, 6.47715f, 2.0f, 12.0f, 2.0f)
            curveTo(17.5228f, 2.0f, 22.0f, 6.47715f, 22.0f, 12.0f)
            close()
            moveTo(19.0f, 5.0f)
            lineTo(5.0f, 19.0f)
        }
    }.build()

    val HugeBookmarkAdd: ImageVector = ImageVector.Builder(
        name = "HugeBookmarkAdd",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(4.5f, 18.212f)
            verticalLineTo(8.23515f)
            curveTo(4.5f, 5.53157f, 4.5f, 4.17979f, 5.32376f, 3.33989f)
            curveTo(6.14752f, 2.5f, 7.47335f, 2.5f, 10.125f, 2.5f)
            horizontalLineTo(13.875f)
            curveTo(16.5267f, 2.5f, 17.8525f, 2.5f, 18.6762f, 3.33989f)
            curveTo(19.5f, 4.17979f, 19.5f, 5.53158f, 19.5f, 8.23515f)
            verticalLineTo(18.212f)
            curveTo(19.5f, 20.1274f, 19.5f, 21.0852f, 18.8987f, 21.4076f)
            curveTo(18.2975f, 21.7301f, 17.5234f, 21.1875f, 15.9753f, 20.1024f)
            lineTo(14.1245f, 18.805f)
            curveTo(13.0964f, 18.0843f, 12.5824f, 17.724f, 12.0f, 17.724f)
            curveTo(11.4176f, 17.724f, 10.9036f, 18.0843f, 9.87552f, 18.805f)
            lineTo(8.02469f, 20.1024f)
            curveTo(6.47657f, 21.1875f, 5.70252f, 21.7301f, 5.10126f, 21.4076f)
            curveTo(4.5f, 21.0852f, 4.5f, 20.1274f, 4.5f, 18.212f)
            close()
            moveTo(12.0f, 7.0f)
            verticalLineTo(10.0f)
            moveTo(12.0f, 10.0f)
            verticalLineTo(13.0f)
            moveTo(12.0f, 10.0f)
            horizontalLineTo(9.0f)
            moveTo(12.0f, 10.0f)
            horizontalLineTo(15.0f)
        }
    }.build()

    val HugeBookmarkAdded: ImageVector = ImageVector.Builder(
        name = "HugeBookmarkAdded",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(4.5f, 18.212f)
            verticalLineTo(8.23515f)
            curveTo(4.5f, 5.53157f, 4.5f, 4.17979f, 5.32376f, 3.33989f)
            curveTo(6.14752f, 2.5f, 7.47335f, 2.5f, 10.125f, 2.5f)
            horizontalLineTo(13.875f)
            curveTo(16.5267f, 2.5f, 17.8525f, 2.5f, 18.6762f, 3.33989f)
            curveTo(19.5f, 4.17979f, 19.5f, 5.53158f, 19.5f, 8.23515f)
            verticalLineTo(18.212f)
            curveTo(19.5f, 20.1274f, 19.5f, 21.0852f, 18.8987f, 21.4076f)
            curveTo(18.2975f, 21.7301f, 17.5234f, 21.1875f, 15.9753f, 20.1024f)
            lineTo(14.1245f, 18.805f)
            curveTo(13.0964f, 18.0843f, 12.5824f, 17.724f, 12.0f, 17.724f)
            curveTo(11.4176f, 17.724f, 10.9036f, 18.0843f, 9.87552f, 18.805f)
            lineTo(8.02469f, 20.1024f)
            curveTo(6.47657f, 21.1875f, 5.70252f, 21.7301f, 5.10126f, 21.4076f)
            curveTo(4.5f, 21.0852f, 4.5f, 20.1274f, 4.5f, 18.212f)
            close()
            moveTo(9.0f, 10.0f)
            curveTo(9.86983f, 10.4962f, 10.5105f, 11.1484f, 11.0f, 12.0f)
            curveTo(11.0f, 12.0f, 12.5381f, 8.92075f, 15.0f, 7.5f)
        }
    }.build()

    val HugeBrightnessHigh: ImageVector = ImageVector.Builder(
        name = "HugeBrightnessHigh",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(16.9991f, 12.0f)
            curveTo(16.9991f, 14.7614f, 14.7605f, 17.0f, 11.9991f, 17.0f)
            curveTo(9.23766f, 17.0f, 6.99908f, 14.7614f, 6.99908f, 12.0f)
            curveTo(6.99908f, 9.23858f, 9.23766f, 7.0f, 11.9991f, 7.0f)
            curveTo(14.7605f, 7.0f, 16.9991f, 9.23858f, 16.9991f, 12.0f)
            close()
            moveTo(12.1247f, 3.25f)
            horizontalLineTo(11.9997f)
            moveTo(12.1242f, 20.75f)
            horizontalLineTo(11.9992f)
            moveTo(20.75f, 12.125f)
            verticalLineTo(12.0f)
            moveTo(3.25f, 12.125f)
            verticalLineTo(12.0f)
            moveTo(18.2752f, 5.90098f)
            lineTo(18.1868f, 5.81259f)
            moveTo(5.90051f, 18.275f)
            lineTo(5.81212f, 18.1866f)
            moveTo(18.0987f, 18.2756f)
            lineTo(18.187f, 18.1872f)
            moveTo(5.72429f, 5.9012f)
            lineTo(5.81267f, 5.81282f)
            moveTo(12.2497f, 3.25f)
            curveTo(12.2497f, 3.38807f, 12.1378f, 3.5f, 11.9997f, 3.5f)
            curveTo(11.8616f, 3.5f, 11.7497f, 3.38807f, 11.7497f, 3.25f)
            curveTo(11.7497f, 3.11193f, 11.8616f, 3.0f, 11.9997f, 3.0f)
            curveTo(12.1378f, 3.0f, 12.2497f, 3.11193f, 12.2497f, 3.25f)
            close()
            moveTo(12.2492f, 20.75f)
            curveTo(12.2492f, 20.8881f, 12.1373f, 21.0f, 11.9992f, 21.0f)
            curveTo(11.8611f, 21.0f, 11.7492f, 20.8881f, 11.7492f, 20.75f)
            curveTo(11.7492f, 20.6119f, 11.8611f, 20.5f, 11.9992f, 20.5f)
            curveTo(12.1373f, 20.5f, 12.2492f, 20.6119f, 12.2492f, 20.75f)
            close()
            moveTo(20.75f, 12.25f)
            curveTo(20.6119f, 12.25f, 20.5f, 12.1381f, 20.5f, 12.0f)
            curveTo(20.5f, 11.8619f, 20.6119f, 11.75f, 20.75f, 11.75f)
            curveTo(20.8881f, 11.75f, 21.0f, 11.8619f, 21.0f, 12.0f)
            curveTo(21.0f, 12.1381f, 20.8881f, 12.25f, 20.75f, 12.25f)
            close()
            moveTo(3.25f, 12.25f)
            curveTo(3.11193f, 12.25f, 3.0f, 12.1381f, 3.0f, 12.0f)
            curveTo(3.0f, 11.8619f, 3.11193f, 11.75f, 3.25f, 11.75f)
            curveTo(3.38807f, 11.75f, 3.5f, 11.8619f, 3.5f, 12.0f)
            curveTo(3.5f, 12.1381f, 3.38807f, 12.25f, 3.25f, 12.25f)
            close()
            moveTo(18.3636f, 5.98937f)
            curveTo(18.266f, 6.087f, 18.1077f, 6.087f, 18.01f, 5.98937f)
            curveTo(17.9124f, 5.89174f, 17.9124f, 5.73345f, 18.01f, 5.63582f)
            curveTo(18.1077f, 5.53819f, 18.266f, 5.53819f, 18.3636f, 5.63582f)
            curveTo(18.4612f, 5.73345f, 18.4612f, 5.89174f, 18.3636f, 5.98937f)
            close()
            moveTo(5.9889f, 18.3634f)
            curveTo(5.89127f, 18.461f, 5.73297f, 18.461f, 5.63534f, 18.3634f)
            curveTo(5.53771f, 18.2658f, 5.53771f, 18.1075f, 5.63534f, 18.0099f)
            curveTo(5.73297f, 17.9122f, 5.89127f, 17.9122f, 5.9889f, 18.0099f)
            curveTo(6.08653f, 18.1075f, 6.08653f, 18.2658f, 5.9889f, 18.3634f)
            close()
            moveTo(18.0103f, 18.364f)
            curveTo(17.9126f, 18.2663f, 17.9126f, 18.108f, 18.0103f, 18.0104f)
            curveTo(18.1079f, 17.9128f, 18.2662f, 17.9128f, 18.3638f, 18.0104f)
            curveTo(18.4614f, 18.108f, 18.4614f, 18.2663f, 18.3638f, 18.364f)
            curveTo(18.2662f, 18.4616f, 18.1079f, 18.4616f, 18.0103f, 18.364f)
            close()
            moveTo(5.6359f, 5.98959f)
            curveTo(5.53827f, 5.89196f, 5.53827f, 5.73367f, 5.6359f, 5.63604f)
            curveTo(5.73353f, 5.53841f, 5.89182f, 5.53841f, 5.98945f, 5.63604f)
            curveTo(6.08708f, 5.73367f, 6.08708f, 5.89196f, 5.98945f, 5.98959f)
            curveTo(5.89182f, 6.08722f, 5.73353f, 6.08722f, 5.6359f, 5.98959f)
            close()
        }
    }.build()

    val HugeCheck: ImageVector = ImageVector.Builder(
        name = "HugeCheck",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(5.0f, 14.5f)
            curveTo(5.0f, 14.5f, 6.5f, 14.5f, 8.5f, 18.0f)
            curveTo(8.5f, 18.0f, 14.0588f, 8.83333f, 19.0f, 7.0f)
        }
    }.build()

    val HugeClearAll: ImageVector = ImageVector.Builder(
        name = "HugeClearAll",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(22.0f, 12.0f)
            curveTo(22.0f, 6.47715f, 17.5228f, 2.0f, 12.0f, 2.0f)
            curveTo(6.47715f, 2.0f, 2.0f, 6.47715f, 2.0f, 12.0f)
            curveTo(2.0f, 17.5228f, 6.47715f, 22.0f, 12.0f, 22.0f)
            curveTo(17.5228f, 22.0f, 22.0f, 17.5228f, 22.0f, 12.0f)
            close()
            moveTo(14.9994f, 15.0f)
            lineTo(12.0f, 12.0003f)
            moveTo(12.0f, 12.0003f)
            lineTo(9.0f, 9.0f)
            moveTo(12.0f, 12.0003f)
            lineTo(9.00064f, 15.0f)
            moveTo(12.0f, 12.0003f)
            lineTo(15.0f, 9.0f)
        }
    }.build()

    val HugeClosedCaption: ImageVector = ImageVector.Builder(
        name = "HugeClosedCaption",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(2.0f, 12.0f)
            curveTo(2.0f, 8.02033f, 2.0f, 6.03049f, 3.0528f, 4.70201f)
            curveTo(3.22119f, 4.48953f, 3.40678f, 4.29302f, 3.60746f, 4.11473f)
            curveTo(4.86213f, 3.0f, 6.74142f, 3.0f, 10.5f, 3.0f)
            horizontalLineTo(13.5f)
            curveTo(17.2586f, 3.0f, 19.1379f, 3.0f, 20.3925f, 4.11473f)
            curveTo(20.5932f, 4.29302f, 20.7788f, 4.48953f, 20.9472f, 4.70201f)
            curveTo(22.0f, 6.03049f, 22.0f, 8.02033f, 22.0f, 12.0f)
            curveTo(22.0f, 15.9797f, 22.0f, 17.9695f, 20.9472f, 19.298f)
            curveTo(20.7788f, 19.5105f, 20.5932f, 19.707f, 20.3925f, 19.8853f)
            curveTo(19.1379f, 21.0f, 17.2586f, 21.0f, 13.5f, 21.0f)
            horizontalLineTo(10.5f)
            curveTo(6.74142f, 21.0f, 4.86213f, 21.0f, 3.60746f, 19.8853f)
            curveTo(3.40678f, 19.707f, 3.22119f, 19.5105f, 3.0528f, 19.298f)
            curveTo(2.0f, 17.9695f, 2.0f, 15.9797f, 2.0f, 12.0f)
            close()
            moveTo(10.5f, 9.0f)
            horizontalLineTo(10.0f)
            curveTo(9.06812f, 9.0f, 8.60218f, 9.0f, 8.23463f, 9.15224f)
            curveTo(7.74458f, 9.35523f, 7.35523f, 9.74458f, 7.15224f, 10.2346f)
            curveTo(7.0f, 10.6022f, 7.0f, 11.0681f, 7.0f, 12.0f)
            curveTo(7.0f, 12.9319f, 7.0f, 13.3978f, 7.15224f, 13.7654f)
            curveTo(7.35523f, 14.2554f, 7.74458f, 14.6448f, 8.23463f, 14.8478f)
            curveTo(8.60218f, 15.0f, 9.06812f, 15.0f, 10.0f, 15.0f)
            horizontalLineTo(10.5f)
            moveTo(17.0f, 9.0f)
            horizontalLineTo(16.5f)
            curveTo(15.5681f, 9.0f, 15.1022f, 9.0f, 14.7346f, 9.15224f)
            curveTo(14.2446f, 9.35523f, 13.8552f, 9.74458f, 13.6522f, 10.2346f)
            curveTo(13.5f, 10.6022f, 13.5f, 11.0681f, 13.5f, 12.0f)
            curveTo(13.5f, 12.9319f, 13.5f, 13.3978f, 13.6522f, 13.7654f)
            curveTo(13.8552f, 14.2554f, 14.2446f, 14.6448f, 14.7346f, 14.8478f)
            curveTo(15.1022f, 15.0f, 15.5681f, 15.0f, 16.5f, 15.0f)
            horizontalLineTo(17.0f)
        }
    }.build()

    val HugeExpandLess: ImageVector = ImageVector.Builder(
        name = "HugeExpandLess",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(17.9998f, 15.0f)
            curveTo(17.9998f, 15.0f, 13.5809f, 9.00001f, 11.9998f, 9.0f)
            curveTo(10.4187f, 8.99999f, 5.99985f, 15.0f, 5.99985f, 15.0f)
        }
    }.build()

    val HugeExpandMore: ImageVector = ImageVector.Builder(
        name = "HugeExpandMore",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(18.0f, 9.00005f)
            curveTo(18.0f, 9.00005f, 13.5811f, 15.0f, 12.0f, 15.0f)
            curveTo(10.4188f, 15.0f, 6.0f, 9.0f, 6.0f, 9.0f)
        }
    }.build()

    val HugeFilterList: ImageVector = ImageVector.Builder(
        name = "HugeFilterList",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(8.85746f, 12.5061f)
            curveTo(6.36901f, 10.6456f, 4.59564f, 8.59915f, 3.62734f, 7.44867f)
            curveTo(3.3276f, 7.09253f, 3.22938f, 6.8319f, 3.17033f, 6.3728f)
            curveTo(2.96811f, 4.8008f, 2.86701f, 4.0148f, 3.32795f, 3.5074f)
            curveTo(3.7889f, 3.0f, 4.60404f, 3.0f, 6.23433f, 3.0f)
            horizontalLineTo(17.7657f)
            curveTo(19.396f, 3.0f, 20.2111f, 3.0f, 20.672f, 3.5074f)
            curveTo(21.133f, 4.0148f, 21.0319f, 4.8008f, 20.8297f, 6.37281f)
            curveTo(20.7706f, 6.83191f, 20.6724f, 7.09254f, 20.3726f, 7.44867f)
            curveTo(19.403f, 8.60062f, 17.6261f, 10.6507f, 15.1326f, 12.5135f)
            curveTo(14.907f, 12.6821f, 14.7583f, 12.9567f, 14.7307f, 13.2614f)
            curveTo(14.4837f, 15.992f, 14.2559f, 17.4876f, 14.1141f, 18.2442f)
            curveTo(13.8853f, 19.4657f, 12.1532f, 20.2006f, 11.226f, 20.8563f)
            curveTo(10.6741f, 21.2466f, 10.0043f, 20.782f, 9.93278f, 20.1778f)
            curveTo(9.79643f, 19.0261f, 9.53961f, 16.6864f, 9.25927f, 13.2614f)
            curveTo(9.23409f, 12.9539f, 9.08486f, 12.6761f, 8.85746f, 12.5061f)
            close()
        }
    }.build()

    val HugeHistory: ImageVector = ImageVector.Builder(
        name = "HugeHistory",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(3.49902f, 14.9656f)
            curveTo(4.72475f, 18.4791f, 8.06749f, 21.0f, 11.999f, 21.0f)
            curveTo(16.9696f, 21.0f, 20.999f, 16.9706f, 20.999f, 12.0f)
            curveTo(20.999f, 7.02944f, 16.9696f, 3.0f, 11.999f, 3.0f)
            curveTo(8.29827f, 3.0f, 4.8984f, 5.6756f, 3.68943f, 8.5f)
            moveTo(11.999f, 7.0f)
            verticalLineTo(12.0f)
            lineTo(14.999f, 14.0f)
            moveTo(7.49751f, 8.74363f)
            curveTo(7.49751f, 8.74363f, 3.81388f, 9.3026f, 3.25487f, 8.7436f)
            curveTo(2.69585f, 8.1846f, 3.25488f, 4.50098f, 3.25488f, 4.50098f)
        }
    }.build()

    val HugeImage: ImageVector = ImageVector.Builder(
        name = "HugeImage",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(2.5f, 12.0f)
            curveTo(2.5f, 7.52166f, 2.5f, 5.28249f, 3.89124f, 3.89124f)
            curveTo(5.28249f, 2.5f, 7.52166f, 2.5f, 12.0f, 2.5f)
            curveTo(16.4783f, 2.5f, 18.7175f, 2.5f, 20.1088f, 3.89124f)
            curveTo(21.5f, 5.28249f, 21.5f, 7.52166f, 21.5f, 12.0f)
            curveTo(21.5f, 16.4783f, 21.5f, 18.7175f, 20.1088f, 20.1088f)
            curveTo(18.7175f, 21.5f, 16.4783f, 21.5f, 12.0f, 21.5f)
            curveTo(7.52166f, 21.5f, 5.28249f, 21.5f, 3.89124f, 20.1088f)
            curveTo(2.5f, 18.7175f, 2.5f, 16.4783f, 2.5f, 12.0f)
            close()
            moveTo(5.0f, 21.0f)
            curveTo(9.37246f, 15.775f, 14.2741f, 8.88406f, 21.4975f, 13.5424f)
            moveTo(7.5f, 6.0f)
            curveTo(8.3284f, 6.0f, 9.0f, 6.6716f, 9.0f, 7.5f)
            curveTo(9.0f, 8.3284f, 8.3284f, 9.0f, 7.5f, 9.0f)
            curveTo(6.6716f, 9.0f, 6.0f, 8.3284f, 6.0f, 7.5f)
            curveTo(6.0f, 6.6716f, 6.6716f, 6.0f, 7.5f, 6.0f)
            close()
        }
    }.build()

    val HugeInfo: ImageVector = ImageVector.Builder(
        name = "HugeInfo",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12.0f, 15.9999f)
            lineTo(12.0f, 11.9999f)
            moveTo(11.875f, 8.24994f)
            lineTo(12.0f, 8.24994f)
            moveTo(11.75f, 8.24994f)
            curveTo(11.75f, 8.11187f, 11.8619f, 7.99994f, 12.0f, 7.99994f)
            curveTo(12.1381f, 7.99994f, 12.25f, 8.11187f, 12.25f, 8.24994f)
            curveTo(12.25f, 8.38801f, 12.1381f, 8.49994f, 12.0f, 8.49994f)
            curveTo(11.8619f, 8.49994f, 11.75f, 8.38801f, 11.75f, 8.24994f)
            close()
            moveTo(12.0f, 1.9999f)
            curveTo(17.5228f, 1.9999f, 22.0f, 6.4771f, 22.0f, 11.9999f)
            curveTo(22.0f, 17.5227f, 17.5228f, 21.9999f, 12.0f, 21.9999f)
            curveTo(6.4772f, 21.9999f, 2.0f, 17.5227f, 2.0f, 11.9999f)
            curveTo(2.0f, 6.4771f, 6.4772f, 1.9999f, 12.0f, 1.9999f)
            close()
        }
    }.build()

    val HugePaid: ImageVector = ImageVector.Builder(
        name = "HugePaid",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(5.92089f, 5.92089f)
            curveTo(8.15836f, 3.68342f, 9.2771f, 2.56468f, 10.5857f, 2.19562f)
            curveTo(11.5105f, 1.93479f, 12.4895f, 1.93479f, 13.4143f, 2.19562f)
            curveTo(14.7229f, 2.56468f, 15.8416f, 3.68342f, 18.0791f, 5.92089f)
            curveTo(20.3166f, 8.15836f, 21.4353f, 9.2771f, 21.8044f, 10.5857f)
            curveTo(22.0652f, 11.5105f, 22.0652f, 12.4895f, 21.8044f, 13.4143f)
            curveTo(21.4353f, 14.7229f, 20.3166f, 15.8416f, 18.0791f, 18.0791f)
            curveTo(15.8416f, 20.3166f, 14.7229f, 21.4353f, 13.4143f, 21.8044f)
            curveTo(12.4895f, 22.0652f, 11.5105f, 22.0652f, 10.5857f, 21.8044f)
            curveTo(9.2771f, 21.4353f, 8.15836f, 20.3166f, 5.92089f, 18.0791f)
            curveTo(3.68342f, 15.8416f, 2.56468f, 14.7229f, 2.19562f, 13.4143f)
            curveTo(1.93479f, 12.4895f, 1.93479f, 11.5105f, 2.19562f, 10.5857f)
            curveTo(2.56468f, 9.2771f, 3.68342f, 8.15836f, 5.92089f, 5.92089f)
            close()
        }
    }.build()

    val HugePause: ImageVector = ImageVector.Builder(
        name = "HugePause",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(4.0f, 7.0f)
            curveTo(4.0f, 5.58579f, 4.0f, 4.87868f, 4.43934f, 4.43934f)
            curveTo(4.87868f, 4.0f, 5.58579f, 4.0f, 7.0f, 4.0f)
            curveTo(8.41421f, 4.0f, 9.12132f, 4.0f, 9.56066f, 4.43934f)
            curveTo(10.0f, 4.87868f, 10.0f, 5.58579f, 10.0f, 7.0f)
            verticalLineTo(17.0f)
            curveTo(10.0f, 18.4142f, 10.0f, 19.1213f, 9.56066f, 19.5607f)
            curveTo(9.12132f, 20.0f, 8.41421f, 20.0f, 7.0f, 20.0f)
            curveTo(5.58579f, 20.0f, 4.87868f, 20.0f, 4.43934f, 19.5607f)
            curveTo(4.0f, 19.1213f, 4.0f, 18.4142f, 4.0f, 17.0f)
            verticalLineTo(7.0f)
            close()
            moveTo(14.0f, 7.0f)
            curveTo(14.0f, 5.58579f, 14.0f, 4.87868f, 14.4393f, 4.43934f)
            curveTo(14.8787f, 4.0f, 15.5858f, 4.0f, 17.0f, 4.0f)
            curveTo(18.4142f, 4.0f, 19.1213f, 4.0f, 19.5607f, 4.43934f)
            curveTo(20.0f, 4.87868f, 20.0f, 5.58579f, 20.0f, 7.0f)
            verticalLineTo(17.0f)
            curveTo(20.0f, 18.4142f, 20.0f, 19.1213f, 19.5607f, 19.5607f)
            curveTo(19.1213f, 20.0f, 18.4142f, 20.0f, 17.0f, 20.0f)
            curveTo(15.5858f, 20.0f, 14.8787f, 20.0f, 14.4393f, 19.5607f)
            curveTo(14.0f, 19.1213f, 14.0f, 18.4142f, 14.0f, 17.0f)
            verticalLineTo(7.0f)
            close()
        }
    }.build()

    val HugePersonAdd: ImageVector = ImageVector.Builder(
        name = "HugePersonAdd",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(13.0f, 13.5028f)
            curveTo(11.9287f, 13.1795f, 10.7448f, 13.0f, 9.5f, 13.0f)
            curveTo(7.72212f, 13.0f, 6.0685f, 13.3661f, 4.68968f, 13.9946f)
            curveTo(3.55927f, 14.5099f, 3.0f, 15.7281f, 3.0f, 16.9704f)
            verticalLineTo(19.0f)
            moveTo(17.5f, 21.0f)
            lineTo(17.5f, 14.0f)
            moveTo(14.0f, 17.5f)
            horizontalLineTo(21.0f)
            moveTo(9.5f, 3.0f)
            curveTo(11.433f, 3.0f, 13.0f, 4.567f, 13.0f, 6.5f)
            curveTo(13.0f, 8.433f, 11.433f, 10.0f, 9.5f, 10.0f)
            curveTo(7.567f, 10.0f, 6.0f, 8.433f, 6.0f, 6.5f)
            curveTo(6.0f, 4.567f, 7.567f, 3.0f, 9.5f, 3.0f)
            close()
        }
    }.build()

    val HugePlayArrow: ImageVector = ImageVector.Builder(
        name = "HugePlayArrow",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(18.8906f, 12.846f)
            curveTo(18.5371f, 14.189f, 16.8667f, 15.138f, 13.5257f, 17.0361f)
            curveTo(10.296f, 18.8709f, 8.6812f, 19.7884f, 7.37983f, 19.4196f)
            curveTo(6.8418f, 19.2671f, 6.35159f, 18.9776f, 5.95624f, 18.5787f)
            curveTo(5.0f, 17.6139f, 5.0f, 15.7426f, 5.0f, 12.0f)
            curveTo(5.0f, 8.2574f, 5.0f, 6.3861f, 5.95624f, 5.42132f)
            curveTo(6.35159f, 5.02245f, 6.8418f, 4.73288f, 7.37983f, 4.58042f)
            curveTo(8.6812f, 4.21165f, 10.296f, 5.12907f, 13.5257f, 6.96393f)
            curveTo(16.8667f, 8.86197f, 18.5371f, 9.811f, 18.8906f, 11.154f)
            curveTo(19.0365f, 11.7084f, 19.0365f, 12.2916f, 18.8906f, 12.846f)
            close()
        }
    }.build()

    val HugeRefresh: ImageVector = ImageVector.Builder(
        name = "HugeRefresh",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(20.0092f, 2.0f)
            verticalLineTo(5.13219f)
            curveTo(20.0092f, 5.42605f, 19.6418f, 5.55908f, 19.4537f, 5.33333f)
            curveTo(17.6226f, 3.2875f, 14.9617f, 2.0f, 12.0f, 2.0f)
            curveTo(6.47715f, 2.0f, 2.0f, 6.47715f, 2.0f, 12.0f)
            curveTo(2.0f, 17.5228f, 6.47715f, 22.0f, 12.0f, 22.0f)
            curveTo(17.5228f, 22.0f, 22.0f, 17.5228f, 22.0f, 12.0f)
        }
    }.build()

    val HugeReplay: ImageVector = ImageVector.Builder(
        name = "HugeReplay",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(16.3884f, 3.0f)
            lineTo(17.3913f, 3.97574f)
            curveTo(17.8393f, 4.41165f, 18.0633f, 4.62961f, 17.9844f, 4.81481f)
            curveTo(17.9056f, 5.0f, 17.5888f, 5.0f, 16.9552f, 5.0f)
            horizontalLineTo(9.19422f)
            curveTo(5.22096f, 5.0f, 2.0f, 8.13401f, 2.0f, 12.0f)
            curveTo(2.0f, 13.4872f, 2.47668f, 14.8662f, 3.2895f, 16.0f)
            moveTo(7.61156f, 21.0f)
            lineTo(6.60875f, 20.0243f)
            curveTo(6.16074f, 19.5883f, 5.93673f, 19.3704f, 6.01557f, 19.1852f)
            curveTo(6.09441f, 19.0f, 6.4112f, 19.0f, 7.04478f, 19.0f)
            horizontalLineTo(14.8058f)
            curveTo(18.779f, 19.0f, 22.0f, 15.866f, 22.0f, 12.0f)
            curveTo(22.0f, 10.5128f, 21.5233f, 9.13383f, 20.7105f, 8.0f)
        }
    }.build()

    val HugeSearch: ImageVector = ImageVector.Builder(
        name = "HugeSearch",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(17.0f, 17.0f)
            lineTo(21.0f, 21.0f)
            moveTo(19.0f, 11.0f)
            curveTo(19.0f, 6.58172f, 15.4183f, 3.0f, 11.0f, 3.0f)
            curveTo(6.58172f, 3.0f, 3.0f, 6.58172f, 3.0f, 11.0f)
            curveTo(3.0f, 15.4183f, 6.58172f, 19.0f, 11.0f, 19.0f)
            curveTo(15.4183f, 19.0f, 19.0f, 15.4183f, 19.0f, 11.0f)
            close()
        }
    }.build()

    val HugeSettings: ImageVector = ImageVector.Builder(
        name = "HugeSettings",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(15.5f, 12.0f)
            curveTo(15.5f, 13.933f, 13.933f, 15.5f, 12.0f, 15.5f)
            curveTo(10.067f, 15.5f, 8.5f, 13.933f, 8.5f, 12.0f)
            curveTo(8.5f, 10.067f, 10.067f, 8.5f, 12.0f, 8.5f)
            curveTo(13.933f, 8.5f, 15.5f, 10.067f, 15.5f, 12.0f)
            close()
            moveTo(21.011f, 14.0965f)
            curveTo(21.5329f, 13.9558f, 21.7939f, 13.8854f, 21.8969f, 13.7508f)
            curveTo(22.0f, 13.6163f, 22.0f, 13.3998f, 22.0f, 12.9669f)
            verticalLineTo(11.0332f)
            curveTo(22.0f, 10.6003f, 22.0f, 10.3838f, 21.8969f, 10.2493f)
            curveTo(21.7938f, 10.1147f, 21.5329f, 10.0443f, 21.011f, 9.90358f)
            curveTo(19.0606f, 9.37759f, 17.8399f, 7.33851f, 18.3433f, 5.40087f)
            curveTo(18.4817f, 4.86799f, 18.5509f, 4.60156f, 18.4848f, 4.44529f)
            curveTo(18.4187f, 4.28902f, 18.2291f, 4.18134f, 17.8497f, 3.96596f)
            lineTo(16.125f, 2.98673f)
            curveTo(15.7528f, 2.77539f, 15.5667f, 2.66972f, 15.3997f, 2.69222f)
            curveTo(15.2326f, 2.71472f, 15.0442f, 2.90273f, 14.6672f, 3.27873f)
            curveTo(13.208f, 4.73448f, 10.7936f, 4.73442f, 9.33434f, 3.27864f)
            curveTo(8.95743f, 2.90263f, 8.76898f, 2.71463f, 8.60193f, 2.69212f)
            curveTo(8.43489f, 2.66962f, 8.24877f, 2.77529f, 7.87653f, 2.98663f)
            lineTo(6.15184f, 3.96587f)
            curveTo(5.77253f, 4.18123f, 5.58287f, 4.28891f, 5.51678f, 4.44515f)
            curveTo(5.45068f, 4.6014f, 5.51987f, 4.86787f, 5.65825f, 5.4008f)
            curveTo(6.16137f, 7.3385f, 4.93972f, 9.37763f, 2.98902f, 9.9036f)
            curveTo(2.46712f, 10.0443f, 2.20617f, 10.1147f, 2.10308f, 10.2492f)
            curveTo(2.0f, 10.3838f, 2.0f, 10.6003f, 2.0f, 11.0332f)
            verticalLineTo(12.9669f)
            curveTo(2.0f, 13.3998f, 2.0f, 13.6163f, 2.10308f, 13.7508f)
            curveTo(2.20615f, 13.8854f, 2.46711f, 13.9558f, 2.98902f, 14.0965f)
            curveTo(4.9394f, 14.6225f, 6.16008f, 16.6616f, 5.65672f, 18.5992f)
            curveTo(5.51829f, 19.1321f, 5.44907f, 19.3985f, 5.51516f, 19.5548f)
            curveTo(5.58126f, 19.7111f, 5.77092f, 19.8188f, 6.15025f, 20.0341f)
            lineTo(7.87495f, 21.0134f)
            curveTo(8.24721f, 21.2247f, 8.43334f, 21.3304f, 8.6004f, 21.3079f)
            curveTo(8.76746f, 21.2854f, 8.95588f, 21.0973f, 9.33271f, 20.7213f)
            curveTo(10.7927f, 19.2644f, 13.2088f, 19.2643f, 14.6689f, 20.7212f)
            curveTo(15.0457f, 21.0973f, 15.2341f, 21.2853f, 15.4012f, 21.3078f)
            curveTo(15.5682f, 21.3303f, 15.7544f, 21.2246f, 16.1266f, 21.0133f)
            lineTo(17.8513f, 20.034f)
            curveTo(18.2307f, 19.8187f, 18.4204f, 19.711f, 18.4864f, 19.5547f)
            curveTo(18.5525f, 19.3984f, 18.4833f, 19.132f, 18.3448f, 18.5991f)
            curveTo(17.8412f, 16.6616f, 19.0609f, 14.6226f, 21.011f, 14.0965f)
            close()
        }
    }.build()

    val HugeSettingsRemote: ImageVector = ImageVector.Builder(
        name = "HugeSettingsRemote",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(15.5f, 12.0f)
            curveTo(15.5f, 13.933f, 13.933f, 15.5f, 12.0f, 15.5f)
            curveTo(10.067f, 15.5f, 8.5f, 13.933f, 8.5f, 12.0f)
            curveTo(8.5f, 10.067f, 10.067f, 8.5f, 12.0f, 8.5f)
            curveTo(13.933f, 8.5f, 15.5f, 10.067f, 15.5f, 12.0f)
            close()
            moveTo(21.011f, 14.0965f)
            curveTo(21.5329f, 13.9558f, 21.7939f, 13.8854f, 21.8969f, 13.7508f)
            curveTo(22.0f, 13.6163f, 22.0f, 13.3998f, 22.0f, 12.9669f)
            verticalLineTo(11.0332f)
            curveTo(22.0f, 10.6003f, 22.0f, 10.3838f, 21.8969f, 10.2493f)
            curveTo(21.7938f, 10.1147f, 21.5329f, 10.0443f, 21.011f, 9.90358f)
            curveTo(19.0606f, 9.37759f, 17.8399f, 7.33851f, 18.3433f, 5.40087f)
            curveTo(18.4817f, 4.86799f, 18.5509f, 4.60156f, 18.4848f, 4.44529f)
            curveTo(18.4187f, 4.28902f, 18.2291f, 4.18134f, 17.8497f, 3.96596f)
            lineTo(16.125f, 2.98673f)
            curveTo(15.7528f, 2.77539f, 15.5667f, 2.66972f, 15.3997f, 2.69222f)
            curveTo(15.2326f, 2.71472f, 15.0442f, 2.90273f, 14.6672f, 3.27873f)
            curveTo(13.208f, 4.73448f, 10.7936f, 4.73442f, 9.33434f, 3.27864f)
            curveTo(8.95743f, 2.90263f, 8.76898f, 2.71463f, 8.60193f, 2.69212f)
            curveTo(8.43489f, 2.66962f, 8.24877f, 2.77529f, 7.87653f, 2.98663f)
            lineTo(6.15184f, 3.96587f)
            curveTo(5.77253f, 4.18123f, 5.58287f, 4.28891f, 5.51678f, 4.44515f)
            curveTo(5.45068f, 4.6014f, 5.51987f, 4.86787f, 5.65825f, 5.4008f)
            curveTo(6.16137f, 7.3385f, 4.93972f, 9.37763f, 2.98902f, 9.9036f)
            curveTo(2.46712f, 10.0443f, 2.20617f, 10.1147f, 2.10308f, 10.2492f)
            curveTo(2.0f, 10.3838f, 2.0f, 10.6003f, 2.0f, 11.0332f)
            verticalLineTo(12.9669f)
            curveTo(2.0f, 13.3998f, 2.0f, 13.6163f, 2.10308f, 13.7508f)
            curveTo(2.20615f, 13.8854f, 2.46711f, 13.9558f, 2.98902f, 14.0965f)
            curveTo(4.9394f, 14.6225f, 6.16008f, 16.6616f, 5.65672f, 18.5992f)
            curveTo(5.51829f, 19.1321f, 5.44907f, 19.3985f, 5.51516f, 19.5548f)
            curveTo(5.58126f, 19.7111f, 5.77092f, 19.8188f, 6.15025f, 20.0341f)
            lineTo(7.87495f, 21.0134f)
            curveTo(8.24721f, 21.2247f, 8.43334f, 21.3304f, 8.6004f, 21.3079f)
            curveTo(8.76746f, 21.2854f, 8.95588f, 21.0973f, 9.33271f, 20.7213f)
            curveTo(10.7927f, 19.2644f, 13.2088f, 19.2643f, 14.6689f, 20.7212f)
            curveTo(15.0457f, 21.0973f, 15.2341f, 21.2853f, 15.4012f, 21.3078f)
            curveTo(15.5682f, 21.3303f, 15.7544f, 21.2246f, 16.1266f, 21.0133f)
            lineTo(17.8513f, 20.034f)
            curveTo(18.2307f, 19.8187f, 18.4204f, 19.711f, 18.4864f, 19.5547f)
            curveTo(18.5525f, 19.3984f, 18.4833f, 19.132f, 18.3448f, 18.5991f)
            curveTo(17.8412f, 16.6616f, 19.0609f, 14.6226f, 21.011f, 14.0965f)
            close()
        }
    }.build()

    val HugeSkipNext: ImageVector = ImageVector.Builder(
        name = "HugeSkipNext",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(9.00005f, 6.0f)
            curveTo(9.00005f, 6.0f, 15.0f, 10.4189f, 15.0f, 12.0f)
            curveTo(15.0f, 13.5812f, 9.0f, 18.0f, 9.0f, 18.0f)
        }
    }.build()

    val HugeSpeed: ImageVector = ImageVector.Builder(
        name = "HugeSpeed",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(18.0f, 12.0f)
            curveTo(18.0f, 8.68629f, 15.3137f, 6.0f, 12.0f, 6.0f)
            curveTo(8.68629f, 6.0f, 6.0f, 8.68629f, 6.0f, 12.0f)
            moveTo(12.0f, 14.0f)
            verticalLineTo(10.0f)
            moveTo(12.0f, 2.0f)
            curveTo(17.5228f, 2.0f, 22.0f, 6.4772f, 22.0f, 12.0f)
            curveTo(22.0f, 17.5228f, 17.5228f, 22.0f, 12.0f, 22.0f)
            curveTo(6.4772f, 22.0f, 2.0f, 17.5228f, 2.0f, 12.0f)
            curveTo(2.0f, 6.4772f, 6.4772f, 2.0f, 12.0f, 2.0f)
            close()
            moveTo(12.0f, 14.0f)
            curveTo(13.1046f, 14.0f, 14.0f, 14.8954f, 14.0f, 16.0f)
            curveTo(14.0f, 17.1046f, 13.1046f, 18.0f, 12.0f, 18.0f)
            curveTo(10.8954f, 18.0f, 10.0f, 17.1046f, 10.0f, 16.0f)
            curveTo(10.0f, 14.8954f, 10.8954f, 14.0f, 12.0f, 14.0f)
            close()
        }
    }.build()

    val HugeStar: ImageVector = ImageVector.Builder(
        name = "HugeStar",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12.7972f, 2.90494f)
            curveTo(13.2554f, 3.57043f, 13.9479f, 4.70769f, 14.6514f, 6.04507f)
            curveTo(15.1942f, 7.07701f, 15.4657f, 7.59298f, 15.8551f, 7.86959f)
            curveTo(16.2444f, 8.14621f, 16.812f, 8.2313f, 17.9472f, 8.40149f)
            curveTo(19.5204f, 8.63736f, 20.6806f, 8.89214f, 21.3467f, 9.05516f)
            curveTo(21.735f, 9.15017f, 21.9976f, 9.50036f, 21.9976f, 9.9001f)
            curveTo(21.9976f, 10.1262f, 21.9127f, 10.344f, 21.7606f, 10.5113f)
            curveTo(21.0637f, 11.2777f, 20.3487f, 12.0836f, 19.4701f, 12.961f)
            curveTo(18.605f, 13.8249f, 18.1724f, 14.2569f, 18.0253f, 14.7261f)
            curveTo(17.8781f, 15.1954f, 17.9834f, 15.7792f, 18.1939f, 16.9469f)
            curveTo(18.3735f, 17.9433f, 18.5569f, 19.1306f, 18.6921f, 20.4219f)
            curveTo(18.7528f, 21.0024f, 18.2921f, 21.5f, 17.7085f, 21.5f)
            curveTo(17.6522f, 21.5f, 17.5967f, 21.4962f, 17.542f, 21.4824f)
            curveTo(17.0502f, 21.3578f, 15.919f, 20.7845f, 14.1246f, 19.7243f)
            curveTo(13.0722f, 19.1025f, 12.5461f, 18.7917f, 11.9993f, 18.7917f)
            curveTo(11.4526f, 18.7917f, 10.9265f, 19.1026f, 9.87427f, 19.7244f)
            curveTo(8.08025f, 20.7845f, 6.94977f, 21.3578f, 6.45797f, 21.4824f)
            curveTo(6.40334f, 21.4962f, 6.34784f, 21.5f, 6.29148f, 21.5f)
            curveTo(5.70788f, 21.5f, 5.24716f, 21.0024f, 5.30793f, 20.4219f)
            curveTo(5.44314f, 19.1306f, 5.6265f, 17.9433f, 5.80612f, 16.9469f)
            curveTo(6.01661f, 15.7792f, 6.12186f, 15.1954f, 5.97471f, 14.7261f)
            curveTo(5.82756f, 14.2569f, 5.395f, 13.8249f, 4.52987f, 12.961f)
            curveTo(3.65132f, 12.0836f, 2.93633f, 11.2777f, 2.23944f, 10.5113f)
            curveTo(2.08729f, 10.344f, 2.00244f, 10.1262f, 2.00244f, 9.9001f)
            curveTo(2.00244f, 9.50036f, 2.265f, 9.15017f, 2.65328f, 9.05516f)
            curveTo(3.31945f, 8.89214f, 4.4796f, 8.63736f, 6.05284f, 8.40149f)
            curveTo(7.18801f, 8.2313f, 7.75559f, 8.14621f, 8.14498f, 7.86958f)
            curveTo(8.53437f, 7.59295f, 8.80577f, 7.07698f, 9.34859f, 6.04505f)
            curveTo(10.0521f, 4.70768f, 10.7445f, 3.57044f, 11.2026f, 2.90495f)
            curveTo(11.3825f, 2.64364f, 11.6827f, 2.5f, 11.9999f, 2.5f)
            curveTo(12.3171f, 2.5f, 12.6173f, 2.64364f, 12.7972f, 2.90494f)
            close()
        }
    }.build()

    val HugeStarBorder: ImageVector = ImageVector.Builder(
        name = "HugeStarBorder",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12.7972f, 2.90494f)
            curveTo(13.2554f, 3.57043f, 13.9479f, 4.70769f, 14.6514f, 6.04507f)
            curveTo(15.1942f, 7.07701f, 15.4657f, 7.59298f, 15.8551f, 7.86959f)
            curveTo(16.2444f, 8.14621f, 16.812f, 8.2313f, 17.9472f, 8.40149f)
            curveTo(19.5204f, 8.63736f, 20.6806f, 8.89214f, 21.3467f, 9.05516f)
            curveTo(21.735f, 9.15017f, 21.9976f, 9.50036f, 21.9976f, 9.9001f)
            curveTo(21.9976f, 10.1262f, 21.9127f, 10.344f, 21.7606f, 10.5113f)
            curveTo(21.0637f, 11.2777f, 20.3487f, 12.0836f, 19.4701f, 12.961f)
            curveTo(18.605f, 13.8249f, 18.1724f, 14.2569f, 18.0253f, 14.7261f)
            curveTo(17.8781f, 15.1954f, 17.9834f, 15.7792f, 18.1939f, 16.9469f)
            curveTo(18.3735f, 17.9433f, 18.5569f, 19.1306f, 18.6921f, 20.4219f)
            curveTo(18.7528f, 21.0024f, 18.2921f, 21.5f, 17.7085f, 21.5f)
            curveTo(17.6522f, 21.5f, 17.5967f, 21.4962f, 17.542f, 21.4824f)
            curveTo(17.0502f, 21.3578f, 15.919f, 20.7845f, 14.1246f, 19.7243f)
            curveTo(13.0722f, 19.1025f, 12.5461f, 18.7917f, 11.9993f, 18.7917f)
            curveTo(11.4526f, 18.7917f, 10.9265f, 19.1026f, 9.87427f, 19.7244f)
            curveTo(8.08025f, 20.7845f, 6.94977f, 21.3578f, 6.45797f, 21.4824f)
            curveTo(6.40334f, 21.4962f, 6.34784f, 21.5f, 6.29148f, 21.5f)
            curveTo(5.70788f, 21.5f, 5.24716f, 21.0024f, 5.30793f, 20.4219f)
            curveTo(5.44314f, 19.1306f, 5.6265f, 17.9433f, 5.80612f, 16.9469f)
            curveTo(6.01661f, 15.7792f, 6.12186f, 15.1954f, 5.97471f, 14.7261f)
            curveTo(5.82756f, 14.2569f, 5.395f, 13.8249f, 4.52987f, 12.961f)
            curveTo(3.65132f, 12.0836f, 2.93633f, 11.2777f, 2.23944f, 10.5113f)
            curveTo(2.08729f, 10.344f, 2.00244f, 10.1262f, 2.00244f, 9.9001f)
            curveTo(2.00244f, 9.50036f, 2.265f, 9.15017f, 2.65328f, 9.05516f)
            curveTo(3.31945f, 8.89214f, 4.4796f, 8.63736f, 6.05284f, 8.40149f)
            curveTo(7.18801f, 8.2313f, 7.75559f, 8.14621f, 8.14498f, 7.86958f)
            curveTo(8.53437f, 7.59295f, 8.80577f, 7.07698f, 9.34859f, 6.04505f)
            curveTo(10.0521f, 4.70768f, 10.7445f, 3.57044f, 11.2026f, 2.90495f)
            curveTo(11.3825f, 2.64364f, 11.6827f, 2.5f, 11.9999f, 2.5f)
            curveTo(12.3171f, 2.5f, 12.6173f, 2.64364f, 12.7972f, 2.90494f)
            close()
        }
    }.build()

    val HugeThumbUp: ImageVector = ImageVector.Builder(
        name = "HugeThumbUp",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(2.0f, 12.5f)
            verticalLineTo(18.5f)
            curveTo(2.0f, 18.9647f, 2.0f, 19.197f, 2.03843f, 19.3902f)
            curveTo(2.19624f, 20.1836f, 2.81644f, 20.8038f, 3.60982f, 20.9616f)
            curveTo(3.80302f, 21.0f, 4.03534f, 21.0f, 4.5f, 21.0f)
            curveTo(4.96466f, 21.0f, 5.19698f, 21.0f, 5.39018f, 20.9616f)
            curveTo(6.18356f, 20.8038f, 6.80376f, 20.1836f, 6.96157f, 19.3902f)
            curveTo(7.0f, 19.197f, 7.0f, 18.9647f, 7.0f, 18.5f)
            verticalLineTo(12.5f)
            curveTo(7.0f, 12.0353f, 7.0f, 11.803f, 6.96157f, 11.6098f)
            curveTo(6.80376f, 10.8164f, 6.18356f, 10.1962f, 5.39018f, 10.0384f)
            curveTo(5.19698f, 10.0f, 4.96466f, 10.0f, 4.5f, 10.0f)
            curveTo(4.03534f, 10.0f, 3.80302f, 10.0f, 3.60982f, 10.0384f)
            curveTo(2.81644f, 10.1962f, 2.19624f, 10.8164f, 2.03843f, 11.6098f)
            curveTo(2.0f, 11.803f, 2.0f, 12.0353f, 2.0f, 12.5f)
            close()
            moveTo(14.0f, 10.0f)
            horizontalLineTo(19.5107f)
            curveTo(20.8855f, 10.0f, 22.0f, 11.1145f, 22.0f, 12.4893f)
            curveTo(22.0f, 13.4915f, 21.8603f, 14.4889f, 21.585f, 15.4526f)
            lineTo(20.9325f, 17.7362f)
            curveTo(20.3805f, 19.6681f, 18.6148f, 21.0f, 16.6056f, 21.0f)
            horizontalLineTo(13.5f)
            curveTo(10.7f, 21.0f, 7.83333f, 19.8333f, 7.0f, 19.0f)
            verticalLineTo(12.0f)
            curveTo(7.0f, 11.0f, 8.23223f, 9.26777f, 10.0f, 7.5f)
            curveTo(11.3849f, 6.1151f, 11.7309f, 4.89002f, 11.8681f, 3.99079f)
            curveTo(11.9558f, 3.41598f, 12.4185f, 3.0f, 13.0f, 3.0f)
            curveTo(14.0f, 3.0f, 15.5f, 4.0f, 15.5f, 6.0f)
            curveTo(15.5f, 8.0f, 14.5f, 9.0f, 14.0f, 10.0f)
            close()
        }
    }.build()

    val HugeWifi: ImageVector = ImageVector.Builder(
        name = "HugeWifi",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(8.25f, 14.5f)
            curveTo(10.25f, 12.5f, 13.75f, 12.5f, 15.75f, 14.5f)
            moveTo(18.5f, 11.5f)
            curveTo(14.7324f, 8.16667f, 9.5f, 8.16667f, 5.5f, 11.5f)
            moveTo(2.0f, 8.5f)
            curveTo(8.31579f, 3.16669f, 15.6842f, 3.16668f, 22.0f, 8.49989f)
            moveTo(12.0f, 16.5f)
            curveTo(12.8284f, 16.5f, 13.5f, 17.1716f, 13.5f, 18.0f)
            curveTo(13.5f, 18.8284f, 12.8284f, 19.5f, 12.0f, 19.5f)
            curveTo(11.1716f, 19.5f, 10.5f, 18.8284f, 10.5f, 18.0f)
            curveTo(10.5f, 17.1716f, 11.1716f, 16.5f, 12.0f, 16.5f)
            close()
        }
    }.build()

    val HugeVolumeUp: ImageVector = ImageVector.Builder(
        name = "HugeVolumeUp",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(14.0f, 14.8135f)
            verticalLineTo(9.18646f)
            curveTo(14.0f, 6.04126f, 14.0f, 4.46866f, 13.0747f, 4.0773f)
            curveTo(12.1494f, 3.68593f, 11.0603f, 4.79793f, 8.88232f, 7.02192f)
            curveTo(7.75439f, 8.17365f, 7.11085f, 8.42869f, 5.50604f, 8.42869f)
            curveTo(4.10257f, 8.42869f, 3.40084f, 8.42869f, 2.89675f, 8.77262f)
            curveTo(1.85035f, 9.48655f, 2.00852f, 10.882f, 2.00852f, 12.0f)
            curveTo(2.00852f, 13.118f, 1.85035f, 14.5134f, 2.89675f, 15.2274f)
            curveTo(3.40084f, 15.5713f, 4.10257f, 15.5713f, 5.50604f, 15.5713f)
            curveTo(7.11085f, 15.5713f, 7.75439f, 15.8264f, 8.88232f, 16.9781f)
            curveTo(11.0603f, 19.2021f, 12.1494f, 20.3141f, 13.0747f, 19.9227f)
            curveTo(14.0f, 19.5313f, 14.0f, 17.9587f, 14.0f, 14.8135f)
            close()
            moveTo(17.0f, 9.0f)
            curveTo(17.6254f, 9.81968f, 18.0f, 10.8634f, 18.0f, 12.0f)
            curveTo(18.0f, 13.1366f, 17.6254f, 14.1803f, 17.0f, 15.0f)
            moveTo(20.0f, 7.0f)
            curveTo(21.2508f, 8.36613f, 22.0f, 10.1057f, 22.0f, 12.0f)
            curveTo(22.0f, 13.8943f, 21.2508f, 15.6339f, 20.0f, 17.0f)
        }
    }.build()

    val HugeMenu: ImageVector = ImageVector.Builder(
        name = "HugeMenu",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(4.0f, 5.0f)
            lineTo(20.0f, 5.0f)
            moveTo(4.0f, 12.0f)
            lineTo(20.0f, 12.0f)
            moveTo(4.0f, 19.0f)
            lineTo(20.0f, 19.0f)
        }
    }.build()

    val HugeHome: ImageVector = ImageVector.Builder(
        name = "HugeHome",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(3.0f, 11.9896f)
            verticalLineTo(14.5f)
            curveTo(3.0f, 17.7998f, 3.0f, 19.4497f, 4.02513f, 20.4749f)
            curveTo(5.05025f, 21.5f, 6.70017f, 21.5f, 10.0f, 21.5f)
            horizontalLineTo(14.0f)
            curveTo(17.2998f, 21.5f, 18.9497f, 21.5f, 19.9749f, 20.4749f)
            curveTo(21.0f, 19.4497f, 21.0f, 17.7998f, 21.0f, 14.5f)
            verticalLineTo(11.9896f)
            curveTo(21.0f, 10.3083f, 21.0f, 9.46773f, 20.6441f, 8.74005f)
            curveTo(20.2882f, 8.01237f, 19.6247f, 7.49628f, 18.2976f, 6.46411f)
            lineTo(16.2976f, 4.90855f)
            curveTo(14.2331f, 3.30285f, 13.2009f, 2.5f, 12.0f, 2.5f)
            curveTo(10.7991f, 2.5f, 9.76689f, 3.30285f, 7.70242f, 4.90855f)
            lineTo(5.70241f, 6.46411f)
            curveTo(4.37533f, 7.49628f, 3.71179f, 8.01237f, 3.3559f, 8.74005f)
            curveTo(3.0f, 9.46773f, 3.0f, 10.3083f, 3.0f, 11.9896f)
            close()
        }
    }.build()

    val HugeArrowBack: ImageVector = ImageVector.Builder(
        name = "HugeArrowBack",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(15.0f, 6.0f)
            curveTo(15.0f, 6.0f, 9.00001f, 10.4189f, 9.0f, 12.0f)
            curveTo(8.99999f, 13.5812f, 15.0f, 18.0f, 15.0f, 18.0f)
        }
    }.build()

    val HugeComment: ImageVector = ImageVector.Builder(
        name = "HugeComment",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(8.0f, 13.0012f)
            horizontalLineTo(16.0f)
            moveTo(8.0f, 8.00122f)
            horizontalLineTo(12.0f)
            moveTo(12.0f, 18.0012f)
            horizontalLineTo(15.0f)
            curveTo(18.2998f, 18.0012f, 19.9497f, 18.0012f, 20.9749f, 16.9761f)
            curveTo(22.0f, 15.951f, 22.0f, 14.3011f, 22.0f, 11.0012f)
            verticalLineTo(9.50122f)
            curveTo(22.0f, 6.20139f, 22.0f, 4.55147f, 20.9749f, 3.52635f)
            curveTo(19.9497f, 2.50122f, 18.2998f, 2.50122f, 15.0f, 2.50122f)
            horizontalLineTo(9.0f)
            curveTo(5.70017f, 2.50122f, 4.05025f, 2.50122f, 3.02513f, 3.52635f)
            curveTo(2.0f, 4.55147f, 2.0f, 6.20139f, 2.0f, 9.50122f)
            verticalLineTo(14.0012f)
            curveTo(2.0f, 14.4656f, 2.0f, 14.6978f, 2.02201f, 14.8931f)
            curveTo(2.20484f, 16.5158f, 3.48545f, 17.7964f, 5.10812f, 17.9792f)
            curveTo(5.30344f, 18.0012f, 5.53563f, 18.0012f, 6.0f, 18.0012f)
            verticalLineTo(20.0819f)
            curveTo(6.0f, 20.9044f, 6.0f, 21.3157f, 6.26407f, 21.457f)
            curveTo(6.52814f, 21.5983f, 6.87033f, 21.3702f, 7.5547f, 20.914f)
            lineTo(12.0f, 18.0012f)
            close()
        }
    }.build()

    val HugeVideo: ImageVector = ImageVector.Builder(
        name = "HugeVideo",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(2.0f, 11.0f)
            curveTo(2.0f, 7.70017f, 2.0f, 6.05025f, 3.02513f, 5.02513f)
            curveTo(4.05025f, 4.0f, 5.70017f, 4.0f, 9.0f, 4.0f)
            horizontalLineTo(10.0f)
            curveTo(13.2998f, 4.0f, 14.9497f, 4.0f, 15.9749f, 5.02513f)
            curveTo(17.0f, 6.05025f, 17.0f, 7.70017f, 17.0f, 11.0f)
            verticalLineTo(13.0f)
            curveTo(17.0f, 16.2998f, 17.0f, 17.9497f, 15.9749f, 18.9749f)
            curveTo(14.9497f, 20.0f, 13.2998f, 20.0f, 10.0f, 20.0f)
            horizontalLineTo(9.0f)
            curveTo(5.70017f, 20.0f, 4.05025f, 20.0f, 3.02513f, 18.9749f)
            curveTo(2.0f, 17.9497f, 2.0f, 16.2998f, 2.0f, 13.0f)
            verticalLineTo(11.0f)
            close()
            moveTo(17.0f, 8.90585f)
            lineTo(17.1259f, 8.80196f)
            curveTo(19.2417f, 7.05623f, 20.2996f, 6.18336f, 21.1498f, 6.60482f)
            curveTo(22.0f, 7.02628f, 22.0f, 8.42355f, 22.0f, 11.2181f)
            verticalLineTo(12.7819f)
            curveTo(22.0f, 15.5765f, 22.0f, 16.9737f, 21.1498f, 17.3952f)
            curveTo(20.2996f, 17.8166f, 19.2417f, 16.9438f, 17.1259f, 15.198f)
            lineTo(17.0f, 15.0941f)
            moveTo(11.5f, 8.0f)
            curveTo(12.3284f, 8.0f, 13.0f, 8.6716f, 13.0f, 9.5f)
            curveTo(13.0f, 10.3284f, 12.3284f, 11.0f, 11.5f, 11.0f)
            curveTo(10.6716f, 11.0f, 10.0f, 10.3284f, 10.0f, 9.5f)
            curveTo(10.0f, 8.6716f, 10.6716f, 8.0f, 11.5f, 8.0f)
            close()
        }
    }.build()

    val HugeArrowForwardIos: ImageVector = ImageVector.Builder(
        name = "HugeArrowForwardIos",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(18.5f, 12.0f)
            lineTo(4.99997f, 12.0f)
            moveTo(13.0f, 18.0f)
            curveTo(13.0f, 18.0f, 19.0f, 13.5811f, 19.0f, 12.0f)
            curveTo(19.0f, 10.4188f, 13.0f, 6.0f, 13.0f, 6.0f)
        }
    }.build()

    val HugeAccountCircle: ImageVector = ImageVector.Builder(
        name = "HugeAccountCircle",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(18.4984f, 19.1511f)
            curveTo(17.3377f, 17.4018f, 15.2947f, 16.2009f, 12.9313f, 16.0569f)
            lineTo(11.9984f, 16.0f)
            curveTo(11.6652f, 16.0083f, 11.3547f, 16.0194f, 11.0617f, 16.0325f)
            curveTo(8.71722f, 16.1376f, 6.66598f, 17.3796f, 5.5f, 19.1511f)
            moveTo(14.9961f, 10.0f)
            curveTo(14.9961f, 11.6569f, 13.6529f, 13.0f, 11.9961f, 13.0f)
            curveTo(10.3392f, 13.0f, 8.99609f, 11.6569f, 8.99609f, 10.0f)
            curveTo(8.99609f, 8.34315f, 10.3392f, 7.0f, 11.9961f, 7.0f)
            curveTo(13.6529f, 7.0f, 14.9961f, 8.34315f, 14.9961f, 10.0f)
            close()
            moveTo(22.0f, 12.0f)
            curveTo(22.0f, 17.5228f, 17.5228f, 22.0f, 12.0f, 22.0f)
            curveTo(6.47715f, 22.0f, 2.0f, 17.5228f, 2.0f, 12.0f)
            curveTo(2.0f, 6.47715f, 6.47715f, 2.0f, 12.0f, 2.0f)
            curveTo(17.5228f, 2.0f, 22.0f, 6.47715f, 22.0f, 12.0f)
            close()
        }
    }.build()

    val HugeAdd: ImageVector = ImageVector.Builder(
        name = "HugeAdd",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12.001f, 4.00101f)
            verticalLineTo(20.001f)
            moveTo(20.001f, 12.001f)
            lineTo(4.00098f, 12.001f)
        }
    }.build()

    val HugeAudiotrack: ImageVector = ImageVector.Builder(
        name = "HugeAudiotrack",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(13.4922f, 17.0f)
            verticalLineTo(3.0f)
            curveTo(13.4922f, 5.76142f, 15.7308f, 8.0f, 18.4922f, 8.0f)
            moveTo(9.4922f, 13.0f)
            curveTo(11.7013f, 13.0f, 13.4922f, 14.7909f, 13.4922f, 17.0f)
            curveTo(13.4922f, 19.2091f, 11.7013f, 21.0f, 9.4922f, 21.0f)
            curveTo(7.2831f, 21.0f, 5.4922f, 19.2091f, 5.4922f, 17.0f)
            curveTo(5.4922f, 14.7909f, 7.2831f, 13.0f, 9.4922f, 13.0f)
            close()
        }
    }.build()

    val HugeDelete: ImageVector = ImageVector.Builder(
        name = "HugeDelete",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(18.8516f, 16.3743f)
            lineTo(19.5f, 6.0f)
            horizontalLineTo(4.5f)
            lineTo(5.14839f, 16.3743f)
            curveTo(5.315f, 19.0401f, 5.39831f, 20.373f, 6.26426f, 21.1865f)
            curveTo(7.13021f, 22.0f, 8.46571f, 22.0f, 11.1367f, 22.0f)
            horizontalLineTo(12.8633f)
            curveTo(15.5343f, 22.0f, 16.8698f, 22.0f, 17.7357f, 21.1865f)
            curveTo(18.6017f, 20.373f, 18.685f, 19.0401f, 18.8516f, 16.3743f)
            close()
            moveTo(16.0f, 6.0f)
            horizontalLineTo(21.0f)
            moveTo(16.0f, 6.0f)
            lineTo(15.3778f, 4.34082f)
            curveTo(15.0007f, 3.33524f, 14.8122f, 2.83245f, 14.4402f, 2.50292f)
            curveTo(14.3213f, 2.39765f, 14.1904f, 2.3069f, 14.0501f, 2.2326f)
            curveTo(13.6109f, 2.0f, 13.074f, 2.0f, 12.0f, 2.0f)
            curveTo(10.926f, 2.0f, 10.3891f, 2.0f, 9.9499f, 2.2326f)
            curveTo(9.8096f, 2.3069f, 9.67865f, 2.39765f, 9.55982f, 2.50292f)
            curveTo(9.18783f, 2.83245f, 8.99928f, 3.33524f, 8.62219f, 4.34082f)
            lineTo(8.0f, 6.0f)
            moveTo(16.0f, 6.0f)
            horizontalLineTo(8.0f)
            moveTo(3.0f, 6.0f)
            horizontalLineTo(8.0f)
        }
    }.build()

    val HugeKeyboardArrowDown: ImageVector = ImageVector.Builder(
        name = "HugeKeyboardArrowDown",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(18.0f, 9.00005f)
            curveTo(18.0f, 9.00005f, 13.5811f, 15.0f, 12.0f, 15.0f)
            curveTo(10.4188f, 15.0f, 6.0f, 9.0f, 6.0f, 9.0f)
        }
    }.build()

    val HugeKeyboardArrowUp: ImageVector = ImageVector.Builder(
        name = "HugeKeyboardArrowUp",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(17.9998f, 15.0f)
            curveTo(17.9998f, 15.0f, 13.5809f, 9.00001f, 11.9998f, 9.0f)
            curveTo(10.4187f, 8.99999f, 5.99985f, 15.0f, 5.99985f, 15.0f)
        }
    }.build()

    val HugeLiveTv: ImageVector = ImageVector.Builder(
        name = "HugeLiveTv",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(2.0f, 14.0f)
            curveTo(2.0f, 10.2288f, 2.0f, 8.34315f, 3.17157f, 7.17157f)
            curveTo(4.34315f, 6.0f, 6.22876f, 6.0f, 10.0f, 6.0f)
            horizontalLineTo(14.0f)
            curveTo(17.7712f, 6.0f, 19.6569f, 6.0f, 20.8284f, 7.17157f)
            curveTo(22.0f, 8.34315f, 22.0f, 10.2288f, 22.0f, 14.0f)
            curveTo(22.0f, 17.7712f, 22.0f, 19.6569f, 20.8284f, 20.8284f)
            curveTo(19.6569f, 22.0f, 17.7712f, 22.0f, 14.0f, 22.0f)
            horizontalLineTo(10.0f)
            curveTo(6.22876f, 22.0f, 4.34315f, 22.0f, 3.17157f, 20.8284f)
            curveTo(2.0f, 19.6569f, 2.0f, 17.7712f, 2.0f, 14.0f)
            close()
            moveTo(9.0f, 3.0f)
            lineTo(12.0f, 6.0f)
            lineTo(16.0f, 2.0f)
        }
    }.build()

    val HugeMovie: ImageVector = ImageVector.Builder(
        name = "HugeMovie",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(2.5f, 12.0f)
            curveTo(2.5f, 7.52166f, 2.5f, 5.28249f, 3.89124f, 3.89124f)
            curveTo(5.28249f, 2.5f, 7.52166f, 2.5f, 12.0f, 2.5f)
            curveTo(16.4783f, 2.5f, 18.7175f, 2.5f, 20.1088f, 3.89124f)
            curveTo(21.5f, 5.28249f, 21.5f, 7.52166f, 21.5f, 12.0f)
            curveTo(21.5f, 16.4783f, 21.5f, 18.7175f, 20.1088f, 20.1088f)
            curveTo(18.7175f, 21.5f, 16.4783f, 21.5f, 12.0f, 21.5f)
            curveTo(7.52166f, 21.5f, 5.28249f, 21.5f, 3.89124f, 20.1088f)
            curveTo(2.5f, 18.7175f, 2.5f, 16.4783f, 2.5f, 12.0f)
            close()
            moveTo(2.5f, 7.0f)
            horizontalLineTo(21.5f)
            moveTo(2.5f, 17.0f)
            horizontalLineTo(21.5f)
            moveTo(12.0f, 17.0f)
            lineTo(12.0f, 7.0f)
            moveTo(8.0f, 7.0f)
            lineTo(8.0f, 3.0f)
            moveTo(16.0f, 7.0f)
            lineTo(16.0f, 3.0f)
            moveTo(8.0f, 21.0f)
            lineTo(8.0f, 17.0f)
            moveTo(16.0f, 21.0f)
            lineTo(16.0f, 17.0f)
        }
    }.build()

    val HugeOndemandVideo: ImageVector = ImageVector.Builder(
        name = "HugeOndemandVideo",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(2.0f, 11.0f)
            curveTo(2.0f, 7.70017f, 2.0f, 6.05025f, 3.02513f, 5.02513f)
            curveTo(4.05025f, 4.0f, 5.70017f, 4.0f, 9.0f, 4.0f)
            horizontalLineTo(10.0f)
            curveTo(13.2998f, 4.0f, 14.9497f, 4.0f, 15.9749f, 5.02513f)
            curveTo(17.0f, 6.05025f, 17.0f, 7.70017f, 17.0f, 11.0f)
            verticalLineTo(13.0f)
            curveTo(17.0f, 16.2998f, 17.0f, 17.9497f, 15.9749f, 18.9749f)
            curveTo(14.9497f, 20.0f, 13.2998f, 20.0f, 10.0f, 20.0f)
            horizontalLineTo(9.0f)
            curveTo(5.70017f, 20.0f, 4.05025f, 20.0f, 3.02513f, 18.9749f)
            curveTo(2.0f, 17.9497f, 2.0f, 16.2998f, 2.0f, 13.0f)
            verticalLineTo(11.0f)
            close()
            moveTo(17.0f, 8.90585f)
            lineTo(17.1259f, 8.80196f)
            curveTo(19.2417f, 7.05623f, 20.2996f, 6.18336f, 21.1498f, 6.60482f)
            curveTo(22.0f, 7.02628f, 22.0f, 8.42355f, 22.0f, 11.2181f)
            verticalLineTo(12.7819f)
            curveTo(22.0f, 15.5765f, 22.0f, 16.9737f, 21.1498f, 17.3952f)
            curveTo(20.2996f, 17.8166f, 19.2417f, 16.9438f, 17.1259f, 15.198f)
            lineTo(17.0f, 15.0941f)
            moveTo(11.5f, 8.0f)
            curveTo(12.3284f, 8.0f, 13.0f, 8.6716f, 13.0f, 9.5f)
            curveTo(13.0f, 10.3284f, 12.3284f, 11.0f, 11.5f, 11.0f)
            curveTo(10.6716f, 11.0f, 10.0f, 10.3284f, 10.0f, 9.5f)
            curveTo(10.0f, 8.6716f, 10.6716f, 8.0f, 11.5f, 8.0f)
            close()
        }
    }.build()

    val HugePerson: ImageVector = ImageVector.Builder(
        name = "HugePerson",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(20.0f, 21.0001f)
            curveTo(19.713f, 17.269f, 16.7289f, 14.3151f, 12.995f, 14.0662f)
            lineTo(12.0f, 13.9999f)
            curveTo(11.6446f, 14.0096f, 11.3134f, 14.0225f, 11.0008f, 14.0378f)
            curveTo(7.3f, 14.2192f, 4.28417f, 17.3057f, 4.0f, 21.0001f)
            moveTo(12.0f, 2.9999f)
            curveTo(14.2091f, 2.9999f, 16.0f, 4.7907f, 16.0f, 6.9999f)
            curveTo(16.0f, 9.209f, 14.2091f, 10.9999f, 12.0f, 10.9999f)
            curveTo(9.7909f, 10.9999f, 8.0f, 9.209f, 8.0f, 6.9999f)
            curveTo(8.0f, 4.7907f, 9.7909f, 2.9999f, 12.0f, 2.9999f)
            close()
        }
    }.build()

    val HugeVideocam: ImageVector = ImageVector.Builder(
        name = "HugeVideocam",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(2.0f, 11.0f)
            curveTo(2.0f, 7.70017f, 2.0f, 6.05025f, 3.02513f, 5.02513f)
            curveTo(4.05025f, 4.0f, 5.70017f, 4.0f, 9.0f, 4.0f)
            horizontalLineTo(10.0f)
            curveTo(13.2998f, 4.0f, 14.9497f, 4.0f, 15.9749f, 5.02513f)
            curveTo(17.0f, 6.05025f, 17.0f, 7.70017f, 17.0f, 11.0f)
            verticalLineTo(13.0f)
            curveTo(17.0f, 16.2998f, 17.0f, 17.9497f, 15.9749f, 18.9749f)
            curveTo(14.9497f, 20.0f, 13.2998f, 20.0f, 10.0f, 20.0f)
            horizontalLineTo(9.0f)
            curveTo(5.70017f, 20.0f, 4.05025f, 20.0f, 3.02513f, 18.9749f)
            curveTo(2.0f, 17.9497f, 2.0f, 16.2998f, 2.0f, 13.0f)
            verticalLineTo(11.0f)
            close()
            moveTo(17.0f, 8.90585f)
            lineTo(17.1259f, 8.80196f)
            curveTo(19.2417f, 7.05623f, 20.2996f, 6.18336f, 21.1498f, 6.60482f)
            curveTo(22.0f, 7.02628f, 22.0f, 8.42355f, 22.0f, 11.2181f)
            verticalLineTo(12.7819f)
            curveTo(22.0f, 15.5765f, 22.0f, 16.9737f, 21.1498f, 17.3952f)
            curveTo(20.2996f, 17.8166f, 19.2417f, 16.9438f, 17.1259f, 15.198f)
            lineTo(17.0f, 15.0941f)
            moveTo(11.5f, 8.0f)
            curveTo(12.3284f, 8.0f, 13.0f, 8.6716f, 13.0f, 9.5f)
            curveTo(13.0f, 10.3284f, 12.3284f, 11.0f, 11.5f, 11.0f)
            curveTo(10.6716f, 11.0f, 10.0f, 10.3284f, 10.0f, 9.5f)
            curveTo(10.0f, 8.6716f, 10.6716f, 8.0f, 11.5f, 8.0f)
            close()
        }
    }.build()


    // ---- 天气状态图标（Hugeicons，供顶栏天气显示）----
    val HugeWeatherClearDay: ImageVector = ImageVector.Builder(
        name = "HugeWeatherClearDay",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(16.9991f, 12.0f)
            curveTo(16.9991f, 14.7614f, 14.7605f, 17.0f, 11.9991f, 17.0f)
            curveTo(9.23766f, 17.0f, 6.99908f, 14.7614f, 6.99908f, 12.0f)
            curveTo(6.99908f, 9.23858f, 9.23766f, 7.0f, 11.9991f, 7.0f)
            curveTo(14.7605f, 7.0f, 16.9991f, 9.23858f, 16.9991f, 12.0f)
            close()
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12.1247f, 3.25f)
            horizontalLineTo(11.9997f)
            moveTo(12.1242f, 20.75f)
            horizontalLineTo(11.9992f)
            moveTo(20.75f, 12.125f)
            verticalLineTo(12.0f)
            moveTo(3.25f, 12.125f)
            verticalLineTo(12.0f)
            moveTo(18.2752f, 5.90098f)
            lineTo(18.1868f, 5.81259f)
            moveTo(5.90051f, 18.275f)
            lineTo(5.81212f, 18.1866f)
            moveTo(18.0987f, 18.2756f)
            lineTo(18.187f, 18.1872f)
            moveTo(5.72429f, 5.9012f)
            lineTo(5.81267f, 5.81282f)
            moveTo(12.2497f, 3.25f)
            curveTo(12.2497f, 3.38807f, 12.1378f, 3.5f, 11.9997f, 3.5f)
            curveTo(11.8616f, 3.5f, 11.7497f, 3.38807f, 11.7497f, 3.25f)
            curveTo(11.7497f, 3.11193f, 11.8616f, 3.0f, 11.9997f, 3.0f)
            curveTo(12.1378f, 3.0f, 12.2497f, 3.11193f, 12.2497f, 3.25f)
            close()
            moveTo(12.2492f, 20.75f)
            curveTo(12.2492f, 20.8881f, 12.1373f, 21.0f, 11.9992f, 21.0f)
            curveTo(11.8611f, 21.0f, 11.7492f, 20.8881f, 11.7492f, 20.75f)
            curveTo(11.7492f, 20.6119f, 11.8611f, 20.5f, 11.9992f, 20.5f)
            curveTo(12.1373f, 20.5f, 12.2492f, 20.6119f, 12.2492f, 20.75f)
            close()
            moveTo(20.75f, 12.25f)
            curveTo(20.6119f, 12.25f, 20.5f, 12.1381f, 20.5f, 12.0f)
            curveTo(20.5f, 11.8619f, 20.6119f, 11.75f, 20.75f, 11.75f)
            curveTo(20.8881f, 11.75f, 21.0f, 11.8619f, 21.0f, 12.0f)
            curveTo(21.0f, 12.1381f, 20.8881f, 12.25f, 20.75f, 12.25f)
            close()
            moveTo(3.25f, 12.25f)
            curveTo(3.11193f, 12.25f, 3.0f, 12.1381f, 3.0f, 12.0f)
            curveTo(3.0f, 11.8619f, 3.11193f, 11.75f, 3.25f, 11.75f)
            curveTo(3.38807f, 11.75f, 3.5f, 11.8619f, 3.5f, 12.0f)
            curveTo(3.5f, 12.1381f, 3.38807f, 12.25f, 3.25f, 12.25f)
            close()
            moveTo(18.3636f, 5.98937f)
            curveTo(18.266f, 6.087f, 18.1077f, 6.087f, 18.01f, 5.98937f)
            curveTo(17.9124f, 5.89174f, 17.9124f, 5.73345f, 18.01f, 5.63582f)
            curveTo(18.1077f, 5.53819f, 18.266f, 5.53819f, 18.3636f, 5.63582f)
            curveTo(18.4612f, 5.73345f, 18.4612f, 5.89174f, 18.3636f, 5.98937f)
            close()
            moveTo(5.9889f, 18.3634f)
            curveTo(5.89127f, 18.461f, 5.73297f, 18.461f, 5.63534f, 18.3634f)
            curveTo(5.53771f, 18.2658f, 5.53771f, 18.1075f, 5.63534f, 18.0099f)
            curveTo(5.73297f, 17.9122f, 5.89127f, 17.9122f, 5.9889f, 18.0099f)
            curveTo(6.08653f, 18.1075f, 6.08653f, 18.2658f, 5.9889f, 18.3634f)
            close()
            moveTo(18.0103f, 18.364f)
            curveTo(17.9126f, 18.2663f, 17.9126f, 18.108f, 18.0103f, 18.0104f)
            curveTo(18.1079f, 17.9128f, 18.2662f, 17.9128f, 18.3638f, 18.0104f)
            curveTo(18.4614f, 18.108f, 18.4614f, 18.2663f, 18.3638f, 18.364f)
            curveTo(18.2662f, 18.4616f, 18.1079f, 18.4616f, 18.0103f, 18.364f)
            close()
            moveTo(5.6359f, 5.98959f)
            curveTo(5.53827f, 5.89196f, 5.53827f, 5.73367f, 5.6359f, 5.63604f)
            curveTo(5.73353f, 5.53841f, 5.89182f, 5.53841f, 5.98945f, 5.63604f)
            curveTo(6.08708f, 5.73367f, 6.08708f, 5.89196f, 5.98945f, 5.98959f)
            curveTo(5.89182f, 6.08722f, 5.73353f, 6.08722f, 5.6359f, 5.98959f)
            close()
        }
    }.build()

    val HugeWeatherClearNight: ImageVector = ImageVector.Builder(
        name = "HugeWeatherClearNight",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(21.0985f, 7.84477f)
            curveTo(20.458f, 8.55417f, 19.5311f, 9.0f, 18.5f, 9.0f)
            curveTo(16.567f, 9.0f, 15.0f, 7.433f, 15.0f, 5.5f)
            curveTo(15.0f, 4.46895f, 15.4458f, 3.54203f, 16.1552f, 2.90149f)
            moveTo(16.1552f, 2.90149f)
            curveTo(18.3384f, 3.90018f, 20.0998f, 5.66155f, 21.0985f, 7.84477f)
            curveTo(21.6774f, 9.11025f, 22.0f, 10.5174f, 22.0f, 12.0f)
            curveTo(22.0f, 17.5228f, 17.5228f, 22.0f, 12.0f, 22.0f)
            curveTo(6.47715f, 22.0f, 2.0f, 17.5228f, 2.0f, 12.0f)
            curveTo(2.0f, 6.47715f, 6.47715f, 2.0f, 12.0f, 2.0f)
            curveTo(13.4826f, 2.0f, 14.8898f, 2.32262f, 16.1552f, 2.90149f)
            close()
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(16.0f, 16.0f)
            curveTo(16.0f, 17.1046f, 15.1046f, 18.0f, 14.0f, 18.0f)
            curveTo(12.8954f, 18.0f, 12.0f, 17.1046f, 12.0f, 16.0f)
            curveTo(12.0f, 14.8954f, 12.8954f, 14.0f, 14.0f, 14.0f)
            curveTo(15.1046f, 14.0f, 16.0f, 14.8954f, 16.0f, 16.0f)
            close()
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(7.13086f, 14.0f)
            horizontalLineTo(7.00586f)
            moveTo(7.25586f, 14.0f)
            curveTo(7.25586f, 14.1381f, 7.14393f, 14.25f, 7.00586f, 14.25f)
            curveTo(6.86779f, 14.25f, 6.75586f, 14.1381f, 6.75586f, 14.0f)
            curveTo(6.75586f, 13.8619f, 6.86779f, 13.75f, 7.00586f, 13.75f)
            curveTo(7.14393f, 13.75f, 7.25586f, 13.8619f, 7.25586f, 14.0f)
            close()
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(10.1309f, 8.0f)
            horizontalLineTo(10.0059f)
            moveTo(10.2559f, 8.0f)
            curveTo(10.2559f, 8.13807f, 10.1439f, 8.25f, 10.0059f, 8.25f)
            curveTo(9.86779f, 8.25f, 9.75586f, 8.13807f, 9.75586f, 8.0f)
            curveTo(9.75586f, 7.86193f, 9.86779f, 7.75f, 10.0059f, 7.75f)
            curveTo(10.1439f, 7.75f, 10.2559f, 7.86193f, 10.2559f, 8.0f)
            close()
        }
    }.build()

    val HugeWeatherPartlyCloudyDay: ImageVector = ImageVector.Builder(
        name = "HugeWeatherPartlyCloudyDay",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(17.4776f, 11.0001f)
            curveTo(17.485f, 11.0f, 17.4925f, 11.0f, 17.5f, 11.0f)
            curveTo(19.9853f, 11.0f, 22.0f, 13.0147f, 22.0f, 15.5f)
            curveTo(22.0f, 17.9853f, 19.9853f, 20.0f, 17.5f, 20.0f)
            horizontalLineTo(7.0f)
            curveTo(4.23858f, 20.0f, 2.0f, 17.7614f, 2.0f, 15.0f)
            curveTo(2.0f, 12.4003f, 3.98398f, 10.2641f, 6.52042f, 10.0227f)
            moveTo(17.4776f, 11.0001f)
            curveTo(17.4924f, 10.8354f, 17.5f, 10.6686f, 17.5f, 10.5f)
            curveTo(17.5f, 7.46243f, 15.0376f, 5.0f, 12.0f, 5.0f)
            curveTo(9.12324f, 5.0f, 6.76233f, 7.20862f, 6.52042f, 10.0227f)
            moveTo(17.4776f, 11.0001f)
            curveTo(17.3753f, 12.1345f, 16.9286f, 13.1696f, 16.2428f, 14.0f)
            moveTo(6.52042f, 10.0227f)
            curveTo(6.67826f, 10.0077f, 6.83823f, 10.0f, 7.0f, 10.0f)
            curveTo(8.12582f, 10.0f, 9.16474f, 10.3721f, 10.0005f, 11.0f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(9.0f, 5.65468f)
            curveTo(8.30552f, 4.65451f, 7.15088f, 4.0f, 5.84388f, 4.0f)
            curveTo(3.72096f, 4.0f, 2.0f, 5.72674f, 2.0f, 7.85679f)
            curveTo(2.0f, 9.15354f, 2.63783f, 10.3008f, 3.61588f, 11.0f)
        }
    }.build()

    val HugeWeatherPartlyCloudyNight: ImageVector = ImageVector.Builder(
        name = "HugeWeatherPartlyCloudyNight",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(17.4776f, 12.0001f)
            curveTo(17.485f, 12.0f, 17.4925f, 12.0f, 17.5f, 12.0f)
            curveTo(19.9853f, 12.0f, 22.0f, 14.0147f, 22.0f, 16.5f)
            curveTo(22.0f, 18.9853f, 19.9853f, 21.0f, 17.5f, 21.0f)
            horizontalLineTo(7.0f)
            curveTo(4.23858f, 21.0f, 2.0f, 18.7614f, 2.0f, 16.0f)
            curveTo(2.0f, 13.4003f, 3.98398f, 11.2641f, 6.52042f, 11.0227f)
            moveTo(17.4776f, 12.0001f)
            curveTo(17.4924f, 11.8354f, 17.5f, 11.6686f, 17.5f, 11.5f)
            curveTo(17.5f, 8.46243f, 15.0376f, 6.0f, 12.0f, 6.0f)
            curveTo(9.12324f, 6.0f, 6.76233f, 8.20862f, 6.52042f, 11.0227f)
            moveTo(17.4776f, 12.0001f)
            curveTo(17.3753f, 13.1345f, 16.9286f, 14.1696f, 16.2428f, 15.0f)
            moveTo(6.52042f, 11.0227f)
            curveTo(6.67826f, 11.0077f, 6.83823f, 11.0f, 7.0f, 11.0f)
            curveTo(8.12582f, 11.0f, 9.16474f, 11.3721f, 10.0005f, 12.0f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(11.0f, 5.53058f)
            curveTo(10.9061f, 5.04705f, 10.7328f, 4.5707f, 10.4752f, 4.12013f)
            curveTo(9.85932f, 3.04292f, 8.87603f, 2.31347f, 7.77746f, 2.0f)
            curveTo(7.94723f, 3.37965f, 7.30486f, 4.79173f, 6.03759f, 5.53058f)
            curveTo(4.77033f, 6.26942f, 3.23814f, 6.12516f, 2.13984f, 5.28687f)
            curveTo(1.85939f, 6.40434f, 1.99332f, 7.62899f, 2.6092f, 8.7062f)
            curveTo(3.44206f, 10.1629f, 4.94685f, 10.9839f, 6.5f, 11.0f)
        }
    }.build()

    val HugeWeatherCloudy: ImageVector = ImageVector.Builder(
        name = "HugeWeatherCloudy",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(17.4776f, 10.0001f)
            curveTo(17.485f, 10.0f, 17.4925f, 10.0f, 17.5f, 10.0f)
            curveTo(19.9853f, 10.0f, 22.0f, 12.0147f, 22.0f, 14.5f)
            curveTo(22.0f, 16.9853f, 19.9853f, 19.0f, 17.5f, 19.0f)
            horizontalLineTo(7.0f)
            curveTo(4.23858f, 19.0f, 2.0f, 16.7614f, 2.0f, 14.0f)
            curveTo(2.0f, 11.4003f, 3.98398f, 9.26407f, 6.52042f, 9.0227f)
            moveTo(17.4776f, 10.0001f)
            curveTo(17.4924f, 9.83536f, 17.5f, 9.66856f, 17.5f, 9.5f)
            curveTo(17.5f, 6.46243f, 15.0376f, 4.0f, 12.0f, 4.0f)
            curveTo(9.12324f, 4.0f, 6.76233f, 6.20862f, 6.52042f, 9.0227f)
            moveTo(17.4776f, 10.0001f)
            curveTo(17.3753f, 11.1345f, 16.9286f, 12.1696f, 16.2428f, 13.0f)
            moveTo(6.52042f, 9.0227f)
            curveTo(6.67826f, 9.00768f, 6.83823f, 9.0f, 7.0f, 9.0f)
            curveTo(8.12582f, 9.0f, 9.16474f, 9.37209f, 10.0005f, 10.0f)
        }
    }.build()

    val HugeWeatherFog: ImageVector = ImageVector.Builder(
        name = "HugeWeatherFog",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(4.0f, 17.0004f)
            curveTo(2.78555f, 16.0882f, 2.0f, 14.6358f, 2.0f, 13.0f)
            curveTo(2.0f, 10.4003f, 3.98398f, 8.26407f, 6.52042f, 8.0227f)
            moveTo(9.0f, 8.41604f)
            curveTo(8.38754f, 8.14845f, 7.7111f, 8.0f, 7.0f, 8.0f)
            curveTo(6.83823f, 8.0f, 6.67826f, 8.00768f, 6.52042f, 8.0227f)
            moveTo(16.9003f, 11.0f)
            curveTo(17.2119f, 10.3904f, 17.4131f, 9.71494f, 17.4776f, 9.00005f)
            curveTo(17.4924f, 8.83536f, 17.5f, 8.66856f, 17.5f, 8.5f)
            curveTo(17.5f, 5.46243f, 15.0376f, 3.0f, 12.0f, 3.0f)
            curveTo(9.12324f, 3.0f, 6.76233f, 5.20862f, 6.52042f, 8.0227f)
            moveTo(17.4776f, 9.00005f)
            curveTo(17.485f, 9.00002f, 17.4925f, 9.0f, 17.5f, 9.0f)
            curveTo(19.9853f, 9.0f, 22.0f, 11.0147f, 22.0f, 13.5f)
            curveTo(22.0f, 14.9136f, 21.3482f, 16.175f, 20.3287f, 17.0f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(17.0f, 17.0f)
            horizontalLineTo(11.0f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(11.0f, 21.0f)
            horizontalLineTo(5.0f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(8.0f, 17.0f)
            horizontalLineTo(7.0f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(15.0f, 21.0f)
            horizontalLineTo(14.0f)
        }
    }.build()

    val HugeWeatherRain: ImageVector = ImageVector.Builder(
        name = "HugeWeatherRain",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(17.4776f, 9.00005f)
            curveTo(17.485f, 9.00002f, 17.4925f, 9.0f, 17.5f, 9.0f)
            curveTo(19.9853f, 9.0f, 22.0f, 11.0147f, 22.0f, 13.5f)
            curveTo(22.0f, 15.0602f, 21.206f, 16.435f, 20.0f, 17.2422f)
            moveTo(17.1251f, 10.5f)
            curveTo(17.3093f, 10.0282f, 17.4303f, 9.52476f, 17.4776f, 9.00005f)
            curveTo(17.4924f, 8.83536f, 17.5f, 8.66856f, 17.5f, 8.5f)
            curveTo(17.5f, 5.46243f, 15.0376f, 3.0f, 12.0f, 3.0f)
            curveTo(9.12324f, 3.0f, 6.76233f, 5.20862f, 6.52042f, 8.0227f)
            moveTo(6.52042f, 8.0227f)
            curveTo(3.98398f, 8.26407f, 2.0f, 10.4003f, 2.0f, 13.0f)
            curveTo(2.0f, 14.6358f, 2.78555f, 16.0882f, 4.0f, 17.0004f)
            moveTo(6.52042f, 8.0227f)
            curveTo(6.67826f, 8.00768f, 6.83823f, 8.0f, 7.0f, 8.0f)
            curveTo(7.7111f, 8.0f, 8.38754f, 8.14845f, 9.0f, 8.41604f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(16.0f, 14.0f)
            verticalLineTo(19.0f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(8.0f, 14.0f)
            verticalLineTo(19.0f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12.0f, 16.0f)
            verticalLineTo(21.0f)
        }
    }.build()

    val HugeWeatherSnow: ImageVector = ImageVector.Builder(
        name = "HugeWeatherSnow",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(17.4776f, 8.7803f)
            lineTo(17.5f, 8.78025f)
            curveTo(19.9853f, 8.78025f, 22.0f, 10.7212f, 22.0f, 13.1154f)
            curveTo(22.0f, 14.8176f, 20.9817f, 16.2906f, 19.5f, 17.0f)
            moveTo(17.4776f, 8.7803f)
            curveTo(17.4924f, 8.62164f, 17.5f, 8.46095f, 17.5f, 8.29856f)
            curveTo(17.5f, 5.37225f, 15.0376f, 3.0f, 12.0f, 3.0f)
            curveTo(9.12324f, 3.0f, 6.76233f, 5.12773f, 6.52042f, 7.83875f)
            moveTo(17.4776f, 8.7803f)
            curveTo(17.3753f, 9.8732f, 16.9286f, 10.8704f, 16.2428f, 11.6704f)
            moveTo(6.52042f, 7.83875f)
            curveTo(3.98398f, 8.07128f, 2.0f, 10.1293f, 2.0f, 12.6338f)
            curveTo(2.0f, 14.566f, 3.18102f, 16.2326f, 4.88559f, 17.0f)
            moveTo(6.52042f, 7.83875f)
            curveTo(6.67826f, 7.82428f, 6.83823f, 7.81688f, 7.0f, 7.81688f)
            curveTo(8.12582f, 7.81688f, 9.16474f, 8.17534f, 10.0005f, 8.78025f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(8.125f, 14.75f)
            horizontalLineTo(8.0f)
            moveTo(12.125f, 16.75f)
            horizontalLineTo(12.0f)
            moveTo(16.125f, 14.75f)
            horizontalLineTo(16.0f)
            moveTo(16.125f, 18.75f)
            horizontalLineTo(16.0f)
            moveTo(12.125f, 20.75f)
            horizontalLineTo(12.0f)
            moveTo(8.125f, 18.75f)
            horizontalLineTo(8.0f)
            moveTo(8.25f, 14.75f)
            curveTo(8.25f, 14.8881f, 8.13807f, 15.0f, 8.0f, 15.0f)
            curveTo(7.86193f, 15.0f, 7.75f, 14.8881f, 7.75f, 14.75f)
            curveTo(7.75f, 14.6119f, 7.86193f, 14.5f, 8.0f, 14.5f)
            curveTo(8.13807f, 14.5f, 8.25f, 14.6119f, 8.25f, 14.75f)
            close()
            moveTo(12.25f, 16.75f)
            curveTo(12.25f, 16.8881f, 12.1381f, 17.0f, 12.0f, 17.0f)
            curveTo(11.8619f, 17.0f, 11.75f, 16.8881f, 11.75f, 16.75f)
            curveTo(11.75f, 16.6119f, 11.8619f, 16.5f, 12.0f, 16.5f)
            curveTo(12.1381f, 16.5f, 12.25f, 16.6119f, 12.25f, 16.75f)
            close()
            moveTo(16.25f, 14.75f)
            curveTo(16.25f, 14.8881f, 16.1381f, 15.0f, 16.0f, 15.0f)
            curveTo(15.8619f, 15.0f, 15.75f, 14.8881f, 15.75f, 14.75f)
            curveTo(15.75f, 14.6119f, 15.8619f, 14.5f, 16.0f, 14.5f)
            curveTo(16.1381f, 14.5f, 16.25f, 14.6119f, 16.25f, 14.75f)
            close()
            moveTo(16.25f, 18.75f)
            curveTo(16.25f, 18.8881f, 16.1381f, 19.0f, 16.0f, 19.0f)
            curveTo(15.8619f, 19.0f, 15.75f, 18.8881f, 15.75f, 18.75f)
            curveTo(15.75f, 18.6119f, 15.8619f, 18.5f, 16.0f, 18.5f)
            curveTo(16.1381f, 18.5f, 16.25f, 18.6119f, 16.25f, 18.75f)
            close()
            moveTo(12.25f, 20.75f)
            curveTo(12.25f, 20.8881f, 12.1381f, 21.0f, 12.0f, 21.0f)
            curveTo(11.8619f, 21.0f, 11.75f, 20.8881f, 11.75f, 20.75f)
            curveTo(11.75f, 20.6119f, 11.8619f, 20.5f, 12.0f, 20.5f)
            curveTo(12.1381f, 20.5f, 12.25f, 20.6119f, 12.25f, 20.75f)
            close()
            moveTo(8.25f, 18.75f)
            curveTo(8.25f, 18.8881f, 8.13807f, 19.0f, 8.0f, 19.0f)
            curveTo(7.86193f, 19.0f, 7.75f, 18.8881f, 7.75f, 18.75f)
            curveTo(7.75f, 18.6119f, 7.86193f, 18.5f, 8.0f, 18.5f)
            curveTo(8.13807f, 18.5f, 8.25f, 18.6119f, 8.25f, 18.75f)
            close()
        }
    }.build()

    val HugeWeatherThunder: ImageVector = ImageVector.Builder(
        name = "HugeWeatherThunder",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(7.0f, 18.0f)
            curveTo(4.23858f, 18.0f, 2.0f, 15.7614f, 2.0f, 13.0f)
            curveTo(2.0f, 10.4003f, 3.98398f, 8.26407f, 6.52042f, 8.0227f)
            moveTo(17.5f, 18.0f)
            curveTo(19.9853f, 18.0f, 22.0f, 15.9853f, 22.0f, 13.5f)
            curveTo(22.0f, 11.0147f, 19.9853f, 9.0f, 17.5f, 9.0f)
            curveTo(17.4925f, 9.0f, 17.485f, 9.00002f, 17.4776f, 9.00005f)
            moveTo(16.9003f, 11.0f)
            curveTo(17.2119f, 10.3904f, 17.4131f, 9.71494f, 17.4776f, 9.00005f)
            curveTo(17.4924f, 8.83536f, 17.5f, 8.66856f, 17.5f, 8.5f)
            curveTo(17.5f, 5.46243f, 15.0376f, 3.0f, 12.0f, 3.0f)
            curveTo(9.12324f, 3.0f, 6.76233f, 5.20862f, 6.52042f, 8.0227f)
            moveTo(6.52042f, 8.0227f)
            curveTo(6.67826f, 8.00768f, 6.83823f, 8.0f, 7.0f, 8.0f)
            curveTo(7.7111f, 8.0f, 8.38754f, 8.14845f, 9.0f, 8.41604f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12.9994f, 13.0f)
            lineTo(11.1994f, 15.4f)
            curveTo(10.6758f, 16.0981f, 10.414f, 16.4472f, 10.5522f, 16.7236f)
            curveTo(10.6904f, 17.0f, 11.1267f, 17.0f, 11.9994f, 17.0f)
            curveTo(12.8721f, 17.0f, 13.3084f, 17.0f, 13.4466f, 17.2764f)
            curveTo(13.5848f, 17.5528f, 13.323f, 17.9019f, 12.7994f, 18.6f)
            lineTo(10.9994f, 21.0f)
        }
    }.build()
}