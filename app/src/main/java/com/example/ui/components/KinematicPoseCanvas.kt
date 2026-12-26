package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MuscleTerracotta
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private val InkBody = Color(0xFF18201C)
private val InkTorso = Color(0xFF1D2420)
private val InkMuted = Color(0xFF3B4540)
private val EquipDark = Color(0xFF525D57)
private val EquipMid = Color(0xFF7A847E)
private val EquipLight = Color(0xFF98A29C)
private val GridLine = Color(0xFFDDE3DC)
private val FloorLine = Color(0xFFB8C2BC)
private val CanvasBg = Color(0xFFF3F6F3)

@Composable
fun KinematicPoseCanvas(
    animType: String,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val e = if (progress < 0.5f) {
        2f * progress * progress
    } else {
        1f - (-2f * progress + 2f).pow(2) / 2f
    }

    Canvas(modifier = modifier) {
        drawRect(color = CanvasBg)
        val sx = size.width / 240f
        val sy = size.height / 160f
        val u = minOf(sx, sy)

        fun pt(x: Float, y: Float) = Offset(x * sx, y * sy)
        fun lp(x1: Float, y1: Float, x2: Float, y2: Float, t: Float) =
            Offset((x1 + (x2 - x1) * t) * sx, (y1 + (y2 - y1) * t) * sy)

        fun drawGridAndFloor() {
            val dash = PathEffect.dashPathEffect(floatArrayOf(4f * u, 4f * u), 0f)
            drawLine(GridLine, pt(18f, 52f), pt(222f, 52f), 1f * u, pathEffect = dash)
            drawLine(GridLine, pt(18f, 100f), pt(222f, 100f), 1f * u, pathEffect = dash)
            drawRoundRect(
                color = Color(0xFFE4E9E4),
                topLeft = pt(16f, 148f),
                size = Size(208f * sx, 6f * sy),
                cornerRadius = CornerRadius(3f * u, 3f * u),
            )
            drawLine(FloorLine, pt(16f, 148f), pt(224f, 148f), 2f * u, cap = StrokeCap.Round)
        }

        fun limb(a: Offset, b: Offset, w: Float = 10f, col: Color = InkBody, hi: Boolean = false, op: Float = 0f) {
            drawLine(Color.White.copy(alpha = 0.78f), a, b, (w + 2.2f) * u, cap = StrokeCap.Round)
            drawLine(col, a, b, (w + 0.6f) * u, cap = StrokeCap.Round)
            if (hi) {
                drawLine(
                    color = MuscleTerracotta.copy(alpha = (0.34f + op * 0.62f).coerceIn(0f, 1f)),
                    start = a,
                    end = b,
                    strokeWidth = (w * 0.66f) * u,
                    cap = StrokeCap.Round,
                )
            }
        }

        fun head(center: Offset, r: Float = 9f) {
            drawCircle(InkBody, r * u, center)
        }

        fun dumbbell(p: Offset, r: Float = 5.5f) {
            drawRoundRect(Color(0xFF37403B), Offset(p.x - 10f * u, p.y - 2f * u), Size(20f * u, 4f * u), CornerRadius(2f * u))
            drawRoundRect(Color(0xFF121614), Offset(p.x - 12f * u, p.y - r * u), Size(5f * u, r * 2f * u), CornerRadius(2f * u))
            drawRoundRect(Color(0xFF121614), Offset(p.x + 7f * u, p.y - r * u), Size(5f * u, r * 2f * u), CornerRadius(2f * u))
        }

        fun drawBenchRect(x: Float, y: Float, w: Float, h: Float, col: Color = EquipMid) {
            drawRoundRect(col, pt(x, y), Size(w * sx, h * sy), CornerRadius(2.5f * u))
        }

        when (animType) {
            "incline_db_press" -> {
                drawGridAndFloor()
                val elb = lp(84f, 108f, 88f, 60f, e)
                val hnd = lp(96f, 82f, 96f, 38f, e)
                drawLine(EquipMid, pt(68f, 76f), pt(122f, 125f), 7f * u, cap = StrokeCap.Round)
                limb(pt(118f, 118f), pt(152f, 118f), 11f)
                limb(pt(152f, 118f), pt(156f, 146f), 10f)
                limb(pt(118f, 118f), pt(88f, 86f), 15f, InkTorso, true, e * 0.7f)
                head(pt(76f, 71f))
                limb(pt(88f, 86f), elb, 10f, InkTorso, true, e)
                limb(elb, hnd, 8.5f)
                dumbbell(hnd)
            }
            "bench_press" -> {
                drawGridAndFloor()
                val elb = lp(86f, 122f, 86f, 74f, e)
                val hnd = lp(86f, 90f, 86f, 46f, e)
                drawBenchRect(54f, 108f, 96f, 7f)
                limb(pt(132f, 104f), pt(164f, 112f), 11f)
                limb(pt(164f, 112f), pt(164f, 146f), 10f)
                limb(pt(132f, 104f), pt(84f, 102f), 15f, InkTorso, true, e)
                head(pt(64f, 100f))
                limb(pt(84f, 102f), elb, 10f)
                limb(elb, hnd, 8.5f)
                drawCircle(Color(0xFF1E2521), 11f * u, hnd)
                drawCircle(EquipDark, 11f * u, hnd, style = Stroke(width = 2f * u))
            }
            "chest_supported_row" -> {
                drawGridAndFloor()
                val elb = lp(136f, 112f, 112f, 78f, e)
                val hnd = lp(136f, 138f, 116f, 100f, e)
                drawLine(EquipMid, pt(104f, 128f), pt(146f, 82f), 7f * u, cap = StrokeCap.Round)
                limb(pt(96f, 122f), pt(76f, 136f), 11f)
                limb(pt(76f, 136f), pt(58f, 146f), 10f)
                limb(pt(96f, 122f), pt(132f, 80f), 15f, InkTorso, true, e)
                head(pt(144f, 66f))
                limb(pt(132f, 80f), elb, 10f, InkTorso, true, e * 0.7f)
                limb(elb, hnd, 8.5f)
                dumbbell(hnd)
            }
            "lat_pulldown" -> {
                drawGridAndFloor()
                val sh = lp(118f, 66f, 110f, 70f, e)
                val hnd = lp(122f, 26f, 122f, 64f, e)
                val elb = lp(126f, 44f, 116f, 84f, e)
                drawLine(EquipLight, pt(168f, 18f), pt(168f, 148f), 4f * u)
                drawLine(EquipLight, pt(122f, 18f), pt(168f, 18f), 4f * u)
                drawLine(Color(0xFF4C5651), pt(122f, 18f), hnd, 2f * u)
                drawBenchRect(104f, 114f, 44f, 6f)
                limb(pt(118f, 106f), pt(148f, 106f), 11f)
                limb(pt(148f, 106f), pt(148f, 146f), 10f)
                limb(pt(118f, 106f), sh, 15f, InkTorso, true, e)
                head(Offset(sh.x - 2f * sx, sh.y - 16f * sy))
                limb(sh, elb, 10f)
                limb(elb, hnd, 8.5f)
                drawLine(Color(0xFF121614), Offset(hnd.x - 18f * sx, hnd.y), Offset(hnd.x + 18f * sx, hnd.y), 4f * u, cap = StrokeCap.Round)
            }
            "lateral_raise" -> {
                drawGridAndFloor()
                val ang = 1.35f * (1f - e) + 0.1f * e
                val eL = pt(102f - cos(ang) * 24f, 58f + sin(ang) * 24f)
                val eR = pt(138f + cos(ang) * 24f, 58f + sin(ang) * 24f)
                val hL = Offset(eL.x - cos(ang) * 22f * sx, eL.y + sin(ang) * 22f * sy)
                val hR = Offset(eR.x + cos(ang) * 22f * sx, eR.y + sin(ang) * 22f * sy)
                val torso = Path().apply {
                    moveTo(pt(102f, 58f).x, pt(102f, 58f).y)
                    lineTo(pt(138f, 58f).x, pt(138f, 58f).y)
                    lineTo(pt(132f, 92f).x, pt(132f, 92f).y)
                    lineTo(pt(108f, 92f).x, pt(108f, 92f).y)
                    close()
                }
                drawPath(torso, InkTorso)
                limb(pt(112f, 92f), pt(110f, 146f), 11f)
                limb(pt(128f, 92f), pt(130f, 146f), 11f)
                head(pt(120f, 38f), 9.5f)
                drawCircle(MuscleTerracotta.copy(alpha = 0.3f + e * 0.65f), 7f * u, pt(102f, 58f))
                drawCircle(MuscleTerracotta.copy(alpha = 0.3f + e * 0.65f), 7f * u, pt(138f, 58f))
                limb(pt(102f, 58f), eL, 9f); limb(eL, hL, 8f)
                limb(pt(138f, 58f), eR, 9f); limb(eR, hR, 8f)
                dumbbell(hL, 4.5f); dumbbell(hR, 4.5f)
            }
            "face_pull", "band_pull_apart" -> {
                drawGridAndFloor()
                val elb = lp(132f, 64f, 84f, 58f, e)
                val hnd = lp(162f, 60f, 108f, 46f, e)
                if (animType == "face_pull") {
                    drawLine(EquipLight, pt(194f, 20f), pt(194f, 148f), 4f * u)
                    drawLine(Color(0xFF4C5651), pt(194f, 52f), hnd, 2f * u)
                } else {
                    drawLine(EmeraldPrimary, hnd, Offset(176f * sx, hnd.y), 3f * u)
                }
                limb(pt(98f, 100f), pt(90f, 146f), 11f)
                limb(pt(98f, 100f), pt(112f, 146f), 11f)
                limb(pt(98f, 100f), pt(100f, 66f), 15f)
                head(pt(100f, 46f))
                drawCircle(MuscleTerracotta.copy(alpha = 0.3f + e * 0.65f), 7.5f * u, pt(96f, 66f))
                limb(pt(100f, 66f), elb, 9.5f, InkTorso, true, e)
                limb(elb, hnd, 8f)
            }
            "leg_press" -> {
                drawGridAndFloor()
                val kn = lp(118f, 88f, 146f, 82f, e)
                val ft = lp(148f, 92f, 180f, 64f, e)
                drawLine(EquipLight, pt(120f, 134f), pt(208f, 48f), 5f * u)
                drawLine(EquipMid, pt(52f, 96f), pt(98f, 132f), 7f * u)
                limb(pt(98f, 124f), pt(66f, 106f), 14f)
                head(pt(56f, 92f), 8.5f)
                limb(pt(98f, 124f), kn, 12f, InkTorso, true, e)
                limb(kn, ft, 10f)
                drawCircle(Color(0xFF1E2521), 11f * u, Offset(ft.x + 14f * sx, ft.y - 10f * sy))
            }
            "squat" -> {
                drawGridAndFloor()
                val kn = lp(142f, 108f, 124f, 102f, e)
                val hp = lp(96f, 112f, 112f, 74f, e)
                val sh = lp(126f, 74f, 120f, 44f, e)
                val wedge = Path().apply {
                    moveTo(pt(104f, 148f).x, pt(104f, 148f).y)
                    lineTo(pt(122f, 148f).x, pt(122f, 148f).y)
                    lineTo(pt(104f, 140f).x, pt(104f, 140f).y)
                    close()
                }
                drawPath(wedge, EmeraldPrimary)
                limb(pt(118f, 138f), kn, 11f)
                limb(kn, hp, 13f, InkTorso, true, e)
                limb(hp, sh, 15f)
                head(Offset(sh.x + 4f * sx, sh.y - 16f * sy))
                val hnd = Offset(sh.x + 14f * sx, sh.y + 12f * sy)
                limb(sh, hnd, 9f)
                dumbbell(hnd, 5f)
            }
            "rdl" -> {
                drawGridAndFloor()
                val kn = lp(112f, 112f, 116f, 110f, e)
                val hp = lp(88f, 80f, 112f, 78f, e)
                val sh = lp(142f, 72f, 116f, 42f, e)
                val hnd = lp(136f, 114f, 122f, 84f, e)
                limb(pt(116f, 146f), kn, 11f)
                limb(kn, hp, 13f, InkTorso, true, e)
                limb(hp, sh, 15f)
                head(Offset(sh.x + (1f - e) * 12f * sx, sh.y - 14f * sy))
                limb(sh, hnd, 9f)
                dumbbell(hnd)
            }
            "calf_raise" -> {
                drawGridAndFloor()
                val lift = 14f * e
                drawBenchRect(110f, 134f, 44f, 14f)
                limb(pt(102f, 138f - lift), pt(118f, 94f - lift), 11f, InkTorso, true, e)
                limb(pt(118f, 94f - lift), pt(118f, 60f - lift), 12f)
                limb(pt(118f, 60f - lift), pt(118f, 34f - lift * 0.6f), 14f)
                head(pt(118f, 18f - lift * 0.6f), 8.5f)
            }
            "seated_leg_curl", "leg_extension" -> {
                drawGridAndFloor()
                val isExt = animType == "leg_extension"
                val ft = if (isExt) lp(134f, 136f, 180f, 94f, e) else lp(178f, 102f, 130f, 136f, e)
                drawBenchRect(80f, 98f, 66f, 7f)
                limb(pt(98f, 92f), pt(90f, 54f), 14f)
                head(pt(90f, 36f), 8.5f)
                limb(pt(98f, 92f), pt(140f, 94f), 12f, InkTorso, true, e)
                limb(pt(140f, 94f), ft, 10f)
                drawCircle(Color(0xFF37403B), 6.5f * u, ft)
            }
            "lying_leg_curl" -> {
                drawGridAndFloor()
                val ft = lp(192f, 116f, 150f, 68f, e)
                drawBenchRect(54f, 114f, 116f, 7f)
                limb(pt(74f, 106f), pt(118f, 108f), 14f)
                head(pt(56f, 98f), 8.5f)
                limb(pt(118f, 108f), pt(158f, 110f), 12f, InkTorso, true, e)
                limb(pt(158f, 110f), ft, 10f)
                drawCircle(Color(0xFF37403B), 6.5f * u, Offset(ft.x + 4f * sx, ft.y))
            }
            "seated_cable_row" -> {
                drawGridAndFloor()
                val sh = lp(108f, 78f, 90f, 78f, e)
                val elb = lp(132f, 92f, 74f, 92f, e)
                val hnd = lp(158f, 92f, 106f, 92f, e)
                drawLine(EquipLight, pt(194f, 48f), pt(194f, 148f), 4f * u)
                drawLine(Color(0xFF4C5651), pt(194f, 92f), hnd, 2f * u)
                drawBenchRect(78f, 122f, 54f, 6f)
                limb(pt(96f, 116f), pt(132f, 112f), 11f)
                limb(pt(132f, 112f), pt(162f, 118f), 10f)
                limb(pt(96f, 116f), sh, 15f, InkTorso, true, e)
                head(Offset(sh.x, sh.y - 17f * sy))
                limb(sh, elb, 9.5f); limb(elb, hnd, 8f)
            }
            "shoulder_press" -> {
                drawGridAndFloor()
                val elb = lp(118f, 74f, 114f, 42f, e)
                val hnd = lp(122f, 48f, 116f, 18f, e)
                drawLine(EquipMid, pt(96f, 62f), pt(102f, 114f), 6f * u)
                drawBenchRect(98f, 114f, 44f, 6f)
                limb(pt(114f, 108f), pt(146f, 108f), 11f)
                limb(pt(146f, 108f), pt(148f, 146f), 10f)
                limb(pt(114f, 108f), pt(110f, 70f), 15f)
                head(pt(110f, 50f))
                drawCircle(MuscleTerracotta.copy(alpha = 0.35f + e * 0.6f), 7f * u, pt(110f, 70f))
                limb(pt(110f, 70f), elb, 10f); limb(elb, hnd, 8.5f)
                dumbbell(hnd)
            }
            "chest_fly", "reverse_fly" -> {
                val isR = animType == "reverse_fly"
                val sp = if (isR) 0.25f + e * 1.1f else 1.35f - e * 1.1f
                val baseY = if (isR) 92f else 76f
                val hL = pt(94f - sin(sp) * 34f, baseY + if (isR) -cos(sp) * 36f else cos(sp) * 36f)
                val hR = pt(146f + sin(sp) * 34f, baseY + if (isR) -cos(sp) * 36f else cos(sp) * 36f)
                drawRoundRect(Color(0xFFB8C0BC).copy(alpha = 0.55f), pt(106f, 36f), Size(28f * sx, 82f * sy), CornerRadius(6f * u))
                drawRoundRect(InkTorso, pt(92f, if (isR) 82f else 66f), Size(56f * sx, 22f * sy), CornerRadius(10f * u))
                drawOval(MuscleTerracotta.copy(alpha = 0.3f + e * 0.65f), pt(98f, 78f), Size(44f * sx, 12f * sy))
                head(pt(120f, if (isR) 108f else 60f), 10f)
                limb(pt(94f, baseY), hL, 9.5f)
                limb(pt(146f, baseY), hR, 9.5f)
            }
            "incline_curl" -> {
                drawGridAndFloor()
                val hnd = lp(84f, 132f, 112f, 84f, e)
                drawLine(EquipMid, pt(68f, 62f), pt(122f, 122f), 7f * u)
                limb(pt(118f, 114f), pt(152f, 116f), 11f)
                limb(pt(152f, 116f), pt(156f, 146f), 10f)
                limb(pt(118f, 114f), pt(88f, 74f), 15f)
                head(pt(76f, 58f))
                limb(pt(88f, 74f), pt(84f, 102f), 10f, InkTorso, true, e)
                limb(pt(84f, 102f), hnd, 8.5f)
                dumbbell(hnd)
            }
            "tricep_pushdown", "oh_tricep_ext" -> {
                drawGridAndFloor()
                val isOH = animType == "oh_tricep_ext"
                val elb = if (isOH) pt(118f, 38f) else pt(116f, 90f)
                val hnd = if (isOH) lp(92f, 44f, 146f, 30f, e) else lp(140f, 74f, 120f, 120f, e)
                drawLine(EquipLight, pt(if (isOH) 52f else 164f, 18f), pt(if (isOH) 52f else 164f, 148f), 4f * u)
                drawLine(Color(0xFF4C5651), pt(if (isOH) 52f else 142f, if (isOH) 72f else 18f), hnd, 2f * u)
                limb(pt(104f, 102f), pt(92f, 146f), 11f)
                limb(pt(104f, 102f), pt(118f, 146f), 11f)
                limb(pt(104f, 102f), pt(108f, 64f), 15f)
                head(pt(110f, 45f))
                limb(pt(108f, 64f), elb, 10f, InkTorso, true, e)
                limb(elb, hnd, 8.5f)
            }
            "split_squat" -> {
                drawGridAndFloor()
                val knF = lp(148f, 112f, 146f, 104f, e)
                val hp = lp(110f, 114f, 114f, 76f, e)
                val sh = lp(122f, 76f, 118f, 40f, e)
                val knB = lp(104f, 138f, 88f, 108f, e)
                drawRoundRect(EquipLight.copy(alpha = 0.65f), pt(46f, 120f), Size(34f * sx, 28f * sy), CornerRadius(3f * u))
                limb(hp, knB, 10f, InkMuted)
                limb(knB, pt(64f, 118f), 9f, InkMuted)
                limb(hp, knF, 12f, InkTorso, true, e)
                limb(knF, pt(148f, 146f), 10f)
                limb(hp, sh, 15f)
                head(Offset(sh.x + 2f * sx, sh.y - 16f * sy))
                val hnd = Offset(sh.x + 2f * sx, sh.y + 38f * sy)
                limb(sh, hnd, 8.5f)
                dumbbell(hnd, 5f)
            }
            "hanging_knee_raise" -> {
                val hp = lp(116f, 92f, 122f, 84f, e)
                val kn = lp(118f, 122f, 152f, 80f, e)
                val ft = lp(116f, 144f, 146f, 108f, e)
                drawLine(EquipDark, pt(70f, 18f), pt(162f, 18f), 5f * u, cap = StrokeCap.Round)
                limb(pt(116f, 54f), pt(116f, 20f), 9.5f)
                limb(pt(116f, 54f), hp, 15f, InkTorso, true, e)
                head(pt(116f, 38f), 8.5f)
                limb(hp, kn, 11.5f); limb(kn, ft, 10f)
            }
            "plank" -> {
                drawGridAndFloor()
                limb(pt(176f, 138f), pt(128f, 112f), 12f)
                limb(pt(128f, 112f), pt(78f, 108f), 14f, InkTorso, true, 0.4f + e * 0.5f)
                limb(pt(78f, 108f), pt(74f, 138f), 9.5f)
                limb(pt(74f, 138f), pt(58f, 140f), 8f)
                head(pt(58f, 98f), 8.5f)
            }
            else -> {
                drawGridAndFloor()
                val hnd = lp(118f, 118f, 116f, 36f, e)
                limb(pt(110f, 112f), pt(148f, 110f), 12f)
                limb(pt(148f, 110f), pt(148f, 146f), 10f)
                limb(pt(110f, 112f), pt(84f, 142f), 10f, InkMuted)
                limb(pt(110f, 112f), pt(118f, 74f), 14f)
                head(pt(118f, 56f), 8.5f)
                limb(pt(118f, 74f), hnd, 8.5f, InkTorso, true, e)
            }
        }
    }
}
