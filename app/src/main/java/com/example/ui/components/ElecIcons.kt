package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight bundled Material-style icons replacing the 14+ MB material-icons-extended artifact.
 * Each vector is built lazily and cached once.
 */
object ElecIcons {

    private fun icon(
        name: String,
        build: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(build).build()

    val Mail: ImageVector by lazy {
        icon("Mail") {
            path(fill = SolidColor(Color.White)) {
                moveTo(20f, 4f); horizontalLineTo(4f); curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                verticalLineToRelative(12f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                horizontalLineToRelative(16f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                verticalLineTo(6f); curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
                moveTo(20f, 8f); lineToRelative(-8f, 5f); lineTo(4f, 8f); verticalLineTo(6f)
                lineToRelative(8f, 5f); lineToRelative(8f, -5f); verticalLineToRelative(2f); close()
            }
        }
    }

    val VolumeUp: ImageVector by lazy {
        icon("VolumeUp") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 9f); verticalLineToRelative(6f); horizontalLineToRelative(4f)
                lineToRelative(5f, 5f); verticalLineTo(4f); lineTo(7f, 9f); horizontalLineTo(3f); close()
                moveTo(16.5f, 12f); curveToRelative(0f, -1.77f, -1.02f, -3.29f, -2.5f, -4.03f)
                verticalLineToRelative(8.05f); curveToRelative(1.48f, -0.73f, 2.5f, -2.25f, 2.5f, -4.02f); close()
                moveTo(14f, 3.23f); verticalLineToRelative(2.06f)
                curveToRelative(2.89f, 0.86f, 5f, 3.54f, 5f, 6.71f)
                reflectiveCurveToRelative(-2.11f, 5.85f, -5f, 6.71f)
                verticalLineToRelative(2.06f); curveToRelative(4.01f, -0.91f, 7f, -4.49f, 7f, -8.77f)
                reflectiveCurveToRelative(-2.99f, -7.86f, -7f, -8.77f); close()
            }
        }
    }

    val VolumeMute: ImageVector by lazy {
        icon("VolumeMute") {
            path(fill = SolidColor(Color.White)) {
                moveTo(7f, 9f); verticalLineToRelative(6f); horizontalLineToRelative(4f)
                lineToRelative(5f, 5f); verticalLineTo(4f); lineToRelative(-5f, 5f); horizontalLineTo(7f); close()
            }
        }
    }

    val VolumeOff: ImageVector by lazy {
        icon("VolumeOff") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 9f); verticalLineToRelative(6f); horizontalLineToRelative(4f)
                lineToRelative(5f, 5f); verticalLineTo(4f); lineTo(7f, 9f); horizontalLineTo(3f); close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(16f, 9f); lineTo(21f, 14f)
                moveTo(21f, 9f); lineTo(16f, 14f)
            }
        }
    }

    val Pause: ImageVector by lazy {
        icon("Pause") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 5f); horizontalLineToRelative(4f); verticalLineToRelative(14f); horizontalLineTo(6f); close()
                moveTo(14f, 5f); horizontalLineToRelative(4f); verticalLineToRelative(14f); horizontalLineToRelative(-4f); close()
            }
        }
    }

    val Remove: ImageVector by lazy {
        icon("Remove") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    val MoreHoriz: ImageVector by lazy {
        icon("MoreHoriz") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 10f); arcToRelative(2f, 2f, 0f, true, false, 0f, 4f); arcToRelative(2f, 2f, 0f, true, false, 0f, -4f); close()
                moveTo(12f, 10f); arcToRelative(2f, 2f, 0f, true, false, 0f, 4f); arcToRelative(2f, 2f, 0f, true, false, 0f, -4f); close()
                moveTo(18f, 10f); arcToRelative(2f, 2f, 0f, true, false, 0f, 4f); arcToRelative(2f, 2f, 0f, true, false, 0f, -4f); close()
            }
        }
    }

    val AutoAwesome: ImageVector by lazy {
        icon("AutoAwesome") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 2f); lineTo(14.3f, 8.2f); lineTo(20.5f, 10.5f); lineTo(14.3f, 12.8f)
                lineTo(12f, 19f); lineTo(9.7f, 12.8f); lineTo(3.5f, 10.5f); lineTo(9.7f, 8.2f); close()
                moveTo(18.5f, 15.5f); lineTo(19.4f, 17.6f); lineTo(21.5f, 18.5f); lineTo(19.4f, 19.4f)
                lineTo(18.5f, 21.5f); lineTo(17.6f, 19.4f); lineTo(15.5f, 18.5f); lineTo(17.6f, 17.6f); close()
            }
        }
    }

    val BrightnessHigh: ImageVector by lazy {
        icon("BrightnessHigh") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 7f); arcToRelative(5f, 5f, 0f, true, false, 0f, 10f); arcToRelative(5f, 5f, 0f, true, false, 0f, -10f); close()
            }
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 2f); lineTo(12f, 4f)
                moveTo(12f, 20f); lineTo(12f, 22f)
                moveTo(2f, 12f); lineTo(4f, 12f)
                moveTo(20f, 12f); lineTo(22f, 12f)
                moveTo(4.93f, 4.93f); lineTo(6.34f, 6.34f)
                moveTo(17.66f, 17.66f); lineTo(19.07f, 19.07f)
                moveTo(19.07f, 4.93f); lineTo(17.66f, 6.34f)
                moveTo(6.34f, 17.66f); lineTo(4.93f, 19.07f)
            }
        }
    }

    val WbSunny: ImageVector by lazy { BrightnessHigh }

    val WbTwilight: ImageVector by lazy {
        icon("WbTwilight") {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(3f, 18f); lineTo(21f, 18f)
                moveTo(12f, 5f); lineTo(12f, 8f)
                moveTo(5.64f, 8.64f); lineTo(7.76f, 10.76f)
                moveTo(18.36f, 8.64f); lineTo(16.24f, 10.76f)
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(7f, 16f); arcToRelative(5f, 5f, 0f, false, true, 10f, 0f); close()
            }
        }
    }

    val NightsStay: ImageVector by lazy {
        icon("NightsStay") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12.4f, 3f); curveToRelative(-4.97f, 0.21f, -8.9f, 4.3f, -8.9f, 9.3f)
                curveToRelative(0f, 5.14f, 4.16f, 9.3f, 9.3f, 9.3f)
                curveToRelative(3.6f, 0f, 6.73f, -2.05f, 8.27f, -5.05f)
                curveToRelative(-0.9f, 0.3f, -1.86f, 0.45f, -2.87f, 0.45f)
                curveToRelative(-4.97f, 0f, -9f, -4.03f, -9f, -9f)
                curveToRelative(0f, -1.85f, 0.56f, -3.57f, 1.52f, -5f); close()
            }
        }
    }

    val Contrast: ImageVector by lazy {
        icon("Contrast") {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f) {
                moveTo(12f, 3f); arcToRelative(9f, 9f, 0f, true, false, 0f, 18f); arcToRelative(9f, 9f, 0f, true, false, 0f, -18f); close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 4f); arcToRelative(8f, 8f, 0f, false, true, 0f, 16f); close()
            }
        }
    }

    val GridView: ImageVector by lazy {
        icon("GridView") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 3f); horizontalLineToRelative(8f); verticalLineToRelative(8f); horizontalLineTo(3f); close()
                moveTo(13f, 3f); horizontalLineToRelative(8f); verticalLineToRelative(8f); horizontalLineToRelative(-8f); close()
                moveTo(3f, 13f); horizontalLineToRelative(8f); verticalLineToRelative(8f); horizontalLineTo(3f); close()
                moveTo(13f, 13f); horizontalLineToRelative(8f); verticalLineToRelative(8f); horizontalLineToRelative(-8f); close()
            }
        }
    }

    val ViewAgenda: ImageVector by lazy {
        icon("ViewAgenda") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 4f); horizontalLineToRelative(18f); verticalLineToRelative(7f); horizontalLineTo(3f); close()
                moveTo(3f, 13f); horizontalLineToRelative(18f); verticalLineToRelative(7f); horizontalLineTo(3f); close()
            }
        }
    }

    val Tune: ImageVector by lazy {
        icon("Tune") {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(3f, 7f); lineTo(14f, 7f)
                moveTo(18f, 7f); lineTo(21f, 7f)
                moveTo(16f, 5f); lineTo(16f, 9f)
                moveTo(3f, 12f); lineTo(7f, 12f)
                moveTo(11f, 12f); lineTo(21f, 12f)
                moveTo(9f, 10f); lineTo(9f, 14f)
                moveTo(3f, 17f); lineTo(12f, 17f)
                moveTo(16f, 17f); lineTo(21f, 17f)
                moveTo(14f, 15f); lineTo(14f, 19f)
            }
        }
    }

    val Timer: ImageVector by lazy {
        icon("Timer") {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(9f, 2f); lineTo(15f, 2f)
                moveTo(12f, 9f); lineTo(12f, 13f); lineTo(15f, 15f)
                moveTo(12f, 5f); arcToRelative(8f, 8f, 0f, true, false, 0f, 16f); arcToRelative(8f, 8f, 0f, true, false, 0f, -16f); close()
            }
        }
    }

    val Alarm: ImageVector by lazy {
        icon("Alarm") {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(5f, 3f); lineTo(2f, 6f)
                moveTo(19f, 3f); lineTo(22f, 6f)
                moveTo(12f, 9f); lineTo(12f, 13f); lineTo(15f, 15f)
                moveTo(12f, 5f); arcToRelative(8f, 8f, 0f, true, false, 0f, 16f); arcToRelative(8f, 8f, 0f, true, false, 0f, -16f); close()
            }
        }
    }

    val PushPin: ImageVector by lazy {
        icon("PushPin") {
            path(fill = SolidColor(Color.White)) {
                moveTo(16f, 9f); verticalLineTo(4f); horizontalLineToRelative(1f); verticalLineTo(2f)
                horizontalLineTo(7f); verticalLineToRelative(2f); horizontalLineToRelative(1f)
                verticalLineToRelative(5f); lineToRelative(-2f, 2f); verticalLineToRelative(2f)
                horizontalLineToRelative(5f); verticalLineToRelative(7f); lineToRelative(1f, 2f)
                lineToRelative(1f, -2f); verticalLineToRelative(-7f); horizontalLineToRelative(5f)
                verticalLineToRelative(-2f); close()
            }
        }
    }

    val VisibilityOff: ImageVector by lazy {
        icon("VisibilityOff") {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(3f, 3f); lineTo(21f, 21f)
                moveTo(2.5f, 12f); curveToRelative(2.2f, -4.2f, 5.7f, -6.5f, 9.5f, -6.5f)
                curveToRelative(3.8f, 0f, 7.3f, 2.3f, 9.5f, 6.5f)
                curveToRelative(-2.2f, 4.2f, -5.7f, 6.5f, -9.5f, 6.5f)
                curveToRelative(-3.8f, 0f, -7.3f, -2.3f, -9.5f, -6.5f); close()
            }
        }
    }

    val PhotoLibrary: ImageVector by lazy {
        icon("PhotoLibrary") {
            path(fill = SolidColor(Color.White)) {
                moveTo(4f, 4f); horizontalLineToRelative(16f); verticalLineToRelative(16f); horizontalLineTo(4f); close()
            }
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 17f); lineTo(10f, 12f); lineTo(13.5f, 15.5f); lineTo(16f, 13f); lineTo(18.5f, 17f)
            }
        }
    }

    val TabletMac: ImageVector by lazy {
        icon("TabletMac") {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 3f); horizontalLineToRelative(14f); verticalLineToRelative(18f); horizontalLineTo(5f); close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(11f, 18f); horizontalLineToRelative(2f); verticalLineToRelative(1.5f); horizontalLineToRelative(-2f); close()
            }
        }
    }

    val PhoneInTalk: ImageVector by lazy {
        icon("PhoneInTalk") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6.62f, 10.79f); curveToRelative(1.44f, 2.83f, 3.76f, 5.14f, 6.59f, 6.59f)
                lineToRelative(2.2f, -2.2f); curveToRelative(0.27f, -0.27f, 0.67f, -0.36f, 1.02f, -0.24f)
                curveToRelative(1.12f, 0.37f, 2.33f, 0.57f, 3.57f, 0.57f)
                curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f); verticalLineTo(20f)
                curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
                curveToRelative(-9.39f, 0f, -17f, -7.61f, -17f, -17f)
                curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f); horizontalLineToRelative(3.5f)
                curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
                curveToRelative(0f, 1.25f, 0.2f, 2.45f, 0.57f, 3.57f)
                curveToRelative(0.11f, 0.35f, 0.03f, 0.74f, -0.25f, 1.02f); close()
            }
        }
    }

    val Vibration: ImageVector by lazy {
        icon("Vibration") {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(8f, 5f); horizontalLineToRelative(8f); verticalLineToRelative(14f); horizontalLineTo(8f); close()
                moveTo(4f, 8f); lineTo(4f, 16f)
                moveTo(20f, 8f); lineTo(20f, 16f)
            }
        }
    }

    val TouchApp: ImageVector by lazy {
        icon("TouchApp") {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f); lineTo(12f, 13f)
                moveTo(9f, 13f); verticalLineTo(10f); arcToRelative(3f, 3f, 0f, false, true, 6f, 0f); verticalLineToRelative(4f)
                lineTo(18f, 14f); lineTo(18f, 19f); lineTo(15f, 21f); lineTo(9f, 21f); lineTo(6f, 17f); lineTo(8f, 15f); close()
            }
        }
    }

    val Videocam: ImageVector by lazy {
        icon("Videocam") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 6f); horizontalLineToRelative(13f); verticalLineToRelative(12f); horizontalLineTo(3f); close()
                moveTo(17f, 10f); lineTo(22f, 6.5f); verticalLineToRelative(11f); lineTo(17f, 14f); close()
            }
        }
    }

    val ChatBubble: ImageVector by lazy {
        icon("ChatBubble") {
            path(fill = SolidColor(Color.White)) {
                moveTo(4f, 3f); horizontalLineToRelative(16f); curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
                verticalLineToRelative(11f); curveToRelative(0f, 1.1f, -0.9f, 2f, -2f, 2f)
                horizontalLineTo(7f); lineTo(2f, 22f); verticalLineTo(5f)
                curveToRelative(0f, -1.1f, 0.9f, -2f, 2f, -2f); close()
            }
        }
    }

    val Description: ImageVector by lazy {
        icon("Description") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 2f); horizontalLineToRelative(9f); lineToRelative(5f, 5f); verticalLineToRelative(15f)
                horizontalLineTo(6f); close()
            }
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f, strokeLineCap = StrokeCap.Round) {
                moveTo(9f, 12f); lineTo(17f, 12f)
                moveTo(9f, 16f); lineTo(15f, 16f)
            }
        }
    }

    val Calculate: ImageVector by lazy {
        icon("Calculate") {
            path(fill = SolidColor(Color.White)) {
                moveTo(4f, 3f); horizontalLineToRelative(16f); verticalLineToRelative(18f); horizontalLineTo(4f); close()
            }
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f, strokeLineCap = StrokeCap.Round) {
                moveTo(8f, 8f); lineTo(11f, 8f)
                moveTo(9.5f, 6.5f); lineTo(9.5f, 9.5f)
                moveTo(14f, 8f); lineTo(16.5f, 8f)
                moveTo(8f, 15f); lineTo(11f, 15f)
                moveTo(14f, 14f); lineTo(16.5f, 14f)
                moveTo(14f, 16.5f); lineTo(16.5f, 16.5f)
            }
        }
    }

    val Folder: ImageVector by lazy {
        icon("Folder") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 5f); horizontalLineToRelative(7f); lineToRelative(2f, 2f); horizontalLineToRelative(9f)
                verticalLineToRelative(12f); horizontalLineTo(3f); close()
            }
        }
    }

    val Contacts: ImageVector by lazy {
        icon("Contacts") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 6f); arcToRelative(3.5f, 3.5f, 0f, true, false, 0f, 7f); arcToRelative(3.5f, 3.5f, 0f, true, false, 0f, -7f); close()
                moveTo(5f, 19f); curveToRelative(0f, -3.5f, 3.5f, -5.5f, 7f, -5.5f)
                reflectiveCurveToRelative(7f, 2f, 7f, 5.5f); close()
            }
        }
    }

    val ShoppingBag: ImageVector by lazy {
        icon("ShoppingBag") {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 8f); horizontalLineToRelative(14f); lineToRelative(1f, 13f); horizontalLineTo(4f); close()
                moveTo(9f, 8f); verticalLineTo(6f); arcToRelative(3f, 3f, 0f, false, true, 6f, 0f); verticalLineToRelative(2f)
            }
        }
    }

    val Explore: ImageVector by lazy {
        icon("Explore") {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f) {
                moveTo(12f, 3f); arcToRelative(9f, 9f, 0f, true, false, 0f, 18f); arcToRelative(9f, 9f, 0f, true, false, 0f, -18f); close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(15.5f, 8.5f); lineTo(13.5f, 13.5f); lineTo(8.5f, 15.5f); lineTo(10.5f, 10.5f); close()
            }
        }
    }

    val MusicNote: ImageVector by lazy {
        icon("MusicNote") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 4f); verticalLineToRelative(10.55f)
                curveToRelative(-0.59f, -0.34f, -1.27f, -0.55f, -2f, -0.55f)
                curveToRelative(-2.21f, 0f, -4f, 1.79f, -4f, 4f)
                reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
                reflectiveCurveToRelative(4f, -1.79f, 4f, -4f)
                verticalLineTo(8f); horizontalLineToRelative(4f); verticalLineTo(4f); close()
            }
        }
    }
}
