package com.aistudio.toonflow.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.aistudio.toonflow.data.model.TrumanTerrain
import com.aistudio.toonflow.data.model.TrumanTimeOfDay
import com.aistudio.toonflow.data.model.TrumanWeather
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

private data class Vec3(val x: Float, val y: Float, val z: Float)
private data class Vec2(val x: Float, val y: Float)

private enum class StageTone { CLAY, ROAD, PAINT, GLASS, RAIL, LAMP, ACCENT }

private data class StageBox(
    val x: Float,
    val y: Float,
    val z: Float = 0f,
    val w: Float,
    val d: Float,
    val h: Float,
    val tone: StageTone = StageTone.CLAY,
    val layer: Int = 2,
    val windows: Boolean = false
)

private fun sub(a: Vec3, b: Vec3) = Vec3(a.x - b.x, a.y - b.y, a.z - b.z)
private fun dot(a: Vec3, b: Vec3) = a.x * b.x + a.y * b.y + a.z * b.z
private fun cross(a: Vec3, b: Vec3) = Vec3(
    a.y * b.z - a.z * b.y,
    a.z * b.x - a.x * b.z,
    a.x * b.y - a.y * b.x
)

private fun normalize(v: Vec3): Vec3 {
    val len = sqrt(v.x * v.x + v.y * v.y + v.z * v.z).coerceAtLeast(1e-5f)
    return Vec3(v.x / len, v.y / len, v.z / len)
}

private fun convexHull(points: List<Vec2>): List<Vec2> {
    if (points.size <= 3) return points
    val sorted = points.sortedWith(compareBy<Vec2> { it.x }.thenBy { it.y })
    fun turn(o: Vec2, a: Vec2, b: Vec2) = (a.x - o.x) * (b.y - o.y) - (a.y - o.y) * (b.x - o.x)
    fun chain(list: List<Vec2>): List<Vec2> {
        val result = mutableListOf<Vec2>()
        for (p in list) {
            while (result.size >= 2 && turn(result[result.size - 2], result[result.size - 1], p) <= 0f) {
                result.removeAt(result.size - 1)
            }
            result.add(p)
        }
        return result
    }
    val lower = chain(sorted)
    val upper = chain(sorted.reversed())
    return lower.dropLast(1) + upper.dropLast(1)
}

private fun personBoxes(x: Float, y: Float, z: Float, shouldersX: Boolean, tone: StageTone = StageTone.CLAY): List<StageBox> {
    val parts = listOf(
        listOf(-3f, -1.3f, 0f, 2.6f, 2.6f, 9f),
        listOf(0.4f, -1.3f, 0f, 2.6f, 2.6f, 9f),
        listOf(-3.2f, -1.8f, 9f, 6.4f, 3.6f, 7.5f),
        listOf(-5.2f, -1f, 9.6f, 1.8f, 2f, 7f),
        listOf(3.4f, -1f, 9.6f, 1.8f, 2f, 7f),
        listOf(-1.8f, -1.8f, 16.8f, 3.6f, 3.6f, 3.6f)
    )
    return parts.map { p ->
        if (shouldersX) StageBox(x + p[0], y + p[1], z + p[2], p[3], p[4], p[5], tone)
        else StageBox(x + p[1], y + p[0], z + p[2], p[4], p[3], p[5], tone)
    }
}

private fun streetLampBoxes(x: Float, y: Float): List<StageBox> = listOf(
    StageBox(x - 1.2f, y - 1.2f, 4f, 2.4f, 2.4f, 62f, StageTone.RAIL),
    StageBox(x - 1f, y - 1f, 64f, 2f, 18f, 2f, StageTone.RAIL),
    StageBox(x - 3f, y + 12f, 60f, 6f, 7f, 4f, StageTone.LAMP)
)

private fun treeBoxes(x: Float, y: Float): List<StageBox> = listOf(
    StageBox(x - 1.5f, y - 1.5f, 4f, 3f, 3f, 16f),
    StageBox(x - 10f, y - 10f, 18f, 20f, 20f, 14f),
    StageBox(x - 6f, y - 6f, 32f, 12f, 12f, 9f)
)

private fun carBoxes(x: Float, y: Float): List<StageBox> = listOf(
    StageBox(x, y, 2f, 46f, 19f, 9f),
    StageBox(x + 10f, y + 1f, 11f, 24f, 17f, 7f, StageTone.GLASS)
)

private val baseSceneBoxes: List<StageBox> = buildList {
    add(StageBox(100f, 760f, 0f, 1040f, 120f, 2f, StageTone.ROAD, layer = 0))
    add(StageBox(100f, 700f, 0f, 1040f, 60f, 4f, layer = 1))
    add(StageBox(100f, 880f, 0f, 1040f, 50f, 4f, layer = 1))
    repeat(6) { idx ->
        add(StageBox(612f, 765f + idx * 19f, 2f, 64f, 9f, 0.4f, StageTone.PAINT, layer = 1))
    }
    repeat(16) { idx ->
        val x = 116f + idx * 64f
        if (x < 572f || x > 690f) {
            add(StageBox(x, 818f, 2f, 32f, 3f, 0.3f, StageTone.PAINT, layer = 1))
        }
    }
    add(StageBox(250f, 520f, 0f, 160f, 170f, 180f, windows = true))
    add(StageBox(270f, 540f, 180f, 120f, 120f, 30f))
    add(StageBox(290f, 560f, 210f, 30f, 24f, 10f))
    add(StageBox(440f, 600f, 0f, 230f, 90f, 90f, windows = true))
    add(StageBox(452f, 690f, 34f, 206f, 14f, 2f))
    add(StageBox(700f, 560f, 0f, 90f, 110f, 240f, windows = true))
    add(StageBox(712f, 572f, 240f, 66f, 86f, 14f))
    add(StageBox(820f, 590f, 0f, 170f, 100f, 70f, windows = true))
    add(StageBox(160f, 950f, 0f, 300f, 10f, 14f))
    add(StageBox(820f, 940f, 0f, 50f, 40f, 28f))
    add(StageBox(814f, 934f, 28f, 62f, 52f, 3f))
    add(StageBox(836f, 706f, 4f, 12f, 12f, 10f))
    add(StageBox(851f, 709f, 4f, 9f, 9f, 7f))
    add(StageBox(596f, 740f, 4f, 26f, 6f, 4f))
    addAll(streetLampBoxes(540f, 744f))
    addAll(streetLampBoxes(900f, 744f))
    addAll(treeBoxes(420f, 728f))
    addAll(treeBoxes(1010f, 728f))
    addAll(carBoxes(830f, 774f))
    addAll(carBoxes(300f, 846f))
    addAll(personBoxes(632f, 812f, 2.4f, shouldersX = false, tone = StageTone.ACCENT))
    addAll(personBoxes(670f, 826f, 2.4f, shouldersX = false))
    addAll(personBoxes(482f, 730f, 4f, shouldersX = true))
    addAll(personBoxes(960f, 905f, 4f, shouldersX = true))
}

private val rigStageBoxes: List<StageBox> = listOf(
    StageBox(548f, 1000f, 0f, 130f, 1.6f, 1.2f, StageTone.RAIL, layer = 1),
    StageBox(548f, 1009f, 0f, 130f, 1.6f, 1.2f, StageTone.RAIL, layer = 1),
    StageBox(604f, 1001f, 1.2f, 14f, 10f, 3f, StageTone.RAIL),
    StageBox(610f, 1005f, 4.2f, 2f, 2f, 12f, StageTone.RAIL),
    StageBox(605f, 1000f, 16f, 12f, 8f, 7f, StageTone.ACCENT),
    StageBox(609f, 994f, 17f, 4f, 6f, 5f, StageTone.ACCENT)
)

@Composable
fun TrumanMapStageRenderer(
    targetX: Float,
    targetY: Float,
    targetZ: Float,
    distance: Float,
    elevation: Float,
    azimuth: Float,
    focal: Float,
    showRig: Boolean,
    weather: TrumanWeather,
    timeOfDay: TrumanTimeOfDay,
    terrain: TrumanTerrain,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onSurface
    val skyTop = when (timeOfDay) {
        TrumanTimeOfDay.DAWN -> Color(0xFF1F2A44)
        TrumanTimeOfDay.NOON -> Color(0xFF283446)
        TrumanTimeOfDay.DUSK -> Color(0xFF2A1E2F)
        TrumanTimeOfDay.NIGHT -> Color(0xFF0E1218)
    }
    val skyBottom = when (timeOfDay) {
        TrumanTimeOfDay.DAWN -> Color(0xFF42546E)
        TrumanTimeOfDay.NOON -> Color(0xFF4C596B)
        TrumanTimeOfDay.DUSK -> Color(0xFF4F384A)
        TrumanTimeOfDay.NIGHT -> Color(0xFF212630)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(skyTop, skyBottom)))
    ) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        val light = normalize(Vec3(-0.5f, 0.3f, 0.86f))
        val target = Vec3(targetX, targetY, targetZ)
        val pitch = (elevation * PI / 180.0).toFloat()
        val yaw = (azimuth * PI / 180.0).toFloat()
        val camera = Vec3(
            target.x + sin(yaw) * cos(pitch) * distance,
            target.y + cos(yaw) * cos(pitch) * distance,
            target.z + sin(pitch) * distance
        )
        val forward = normalize(sub(target, camera))
        val right = normalize(cross(Vec3(0f, 0f, 1f), forward))
        val up = cross(forward, right)
        val lens = focal * w / 2f

        fun toView(p: Vec3): Vec3 {
            val offset = sub(p, camera)
            return Vec3(dot(offset, right), dot(offset, up), dot(offset, forward))
        }

        fun toScreen(v: Vec3): Vec2 = Vec2(
            w / 2f + lens * v.x / v.z,
            h / 2f - lens * v.y / v.z
        )

        fun projectPoly(points: List<Vec3>): List<Vec2> {
            val view = points.map(::toView)
            val clipped = mutableListOf<Vec3>()
            view.forEachIndexed { idx, curr ->
                val prev = view[(idx + view.size - 1) % view.size]
                if ((curr.z >= 1f) != (prev.z >= 1f)) {
                    val t = (1f - prev.z) / (curr.z - prev.z)
                    clipped.add(
                        Vec3(
                            prev.x + (curr.x - prev.x) * t,
                            prev.y + (curr.y - prev.y) * t,
                            1f
                        )
                    )
                }
                if (curr.z >= 1f) clipped.add(curr)
            }
            return if (clipped.size >= 3) clipped.map(::toScreen) else emptyList()
        }

        fun toneColor(tone: StageTone, shade: Float): Color = when (tone) {
            StageTone.CLAY -> Color.hsl(220f, 0.08f, (0.30f + 0.64f * shade).coerceIn(0f, 1f))
            StageTone.ROAD -> Color.hsl(220f, 0.06f, (0.26f + 0.34f * shade).coerceIn(0f, 1f))
            StageTone.PAINT -> Color.hsl(0f, 0f, (0.62f + 0.36f * shade).coerceIn(0f, 1f))
            StageTone.GLASS -> Color.hsl(214f, 0.18f, (0.16f + 0.26f * shade).coerceIn(0f, 1f))
            StageTone.RAIL -> Color.hsl(220f, 0.06f, (0.20f + 0.30f * shade).coerceIn(0f, 1f))
            StageTone.LAMP -> Color.hsl(44f, 1f, 0.84f)
            StageTone.ACCENT -> accent.copy(alpha = (0.45f + 0.55f * shade).coerceIn(0f, 1f))
        }

        // Radial stage grid
        val centerX = 620f
        val centerY = 790f
        val radius = 560f
        var offset = -radius
        while (offset <= radius) {
            val half = sqrt((radius * radius - offset * offset).coerceAtLeast(0f))
            val lines = listOf(
                Vec3(centerX + offset, centerY - half, 0f) to Vec3(centerX + offset, centerY + half, 0f),
                Vec3(centerX - half, centerY + offset, 0f) to Vec3(centerX + half, centerY + offset, 0f)
            )
            val lineAlpha = 0.22f * (1f - kotlin.math.abs(offset) / radius)
            for ((a, b) in lines) {
                var s = toView(a)
                var e = toView(b)
                if (s.z < 1f && e.z < 1f) continue
                if (s.z < 1f) {
                    val t = (e.z - 1f) / (e.z - s.z)
                    s = Vec3(e.x + (s.x - e.x) * t, e.y + (s.y - e.y) * t, 1f)
                }
                if (e.z < 1f) {
                    val t = (s.z - 1f) / (s.z - e.z)
                    e = Vec3(s.x + (e.x - s.x) * t, s.y + (e.y - s.y) * t, 1f)
                }
                val p1 = toScreen(s)
                val p2 = toScreen(e)
                drawLine(
                    color = gridColor.copy(alpha = lineAlpha.coerceIn(0.02f, 0.25f)),
                    start = Offset(p1.x, p1.y),
                    end = Offset(p2.x, p2.y),
                    strokeWidth = 1f
                )
            }
            offset += 40f
        }

        val terrainExtra = when (terrain) {
            TrumanTerrain.CANAL_TOWN -> listOf(
                StageBox(100f, 770f, 0.4f, 1040f, 96f, 1.2f, StageTone.GLASS, layer = 0)
            )
            TrumanTerrain.SUBWAY_PLATFORM -> listOf(
                StageBox(140f, 690f, 120f, 920f, 220f, 8f, StageTone.RAIL, layer = 2)
            )
            TrumanTerrain.ROOFTOP -> listOf(
                StageBox(480f, 710f, 4f, 320f, 180f, 6f, StageTone.CLAY, layer = 1)
            )
            TrumanTerrain.URBAN_STREET -> emptyList()
        }

        val boxes = (if (showRig) baseSceneBoxes + rigStageBoxes else baseSceneBoxes) + terrainExtra
        fun reach(b: StageBox) = hypot((b.x + b.w / 2f - camera.x).toDouble(), (b.y + b.d / 2f - camera.y).toDouble())

        val ordered = boxes.withIndex().sortedWith { left, rightPair ->
            val lLayer = left.value.layer
            val rLayer = rightPair.value.layer
            if (lLayer != rLayer || lLayer < 2) {
                val c = lLayer.compareTo(rLayer)
                if (c != 0) c else left.index.compareTo(rightPair.index)
            } else {
                val d = reach(rightPair.value).compareTo(reach(left.value))
                if (d != 0) d else left.value.z.compareTo(rightPair.value.z)
            }
        }

        val groundFaces = mutableListOf<Pair<List<Vec2>, Color>>()
        val buildingFaces = mutableListOf<Triple<List<Vec2>, Color, Pair<List<List<Vec2>>, List<List<Vec2>>>>>()

        for ((boxIdx, box) in ordered) {
            val x0 = box.x
            val x1 = box.x + box.w
            val y0 = box.y
            val y1 = box.y + box.d
            val z0 = box.z
            val z1 = z0 + box.h
            val sides = listOf(
                Vec3(0f, 0f, 1f) to listOf(Vec3(x0, y0, z1), Vec3(x1, y0, z1), Vec3(x1, y1, z1), Vec3(x0, y1, z1)),
                Vec3(0f, 1f, 0f) to listOf(Vec3(x0, y1, z0), Vec3(x1, y1, z0), Vec3(x1, y1, z1), Vec3(x0, y1, z1)),
                Vec3(0f, -1f, 0f) to listOf(Vec3(x1, y0, z0), Vec3(x0, y0, z0), Vec3(x0, y0, z1), Vec3(x1, y0, z1)),
                Vec3(1f, 0f, 0f) to listOf(Vec3(x1, y1, z0), Vec3(x1, y0, z0), Vec3(x1, y0, z1), Vec3(x1, y1, z1)),
                Vec3(-1f, 0f, 0f) to listOf(Vec3(x0, y0, z0), Vec3(x0, y1, z0), Vec3(x0, y1, z1), Vec3(x0, y0, z1))
            )
            for ((normal, corners) in sides) {
                if (dot(normal, sub(camera, corners.first())) <= 0f) continue
                val poly = projectPoly(corners)
                if (poly.isEmpty()) continue
                val shade = 0.3f + 0.7f * max(0f, dot(normal, light))
                val fill = toneColor(box.tone, shade)
                if (box.layer < 2) {
                    groundFaces.add(poly to fill)
                } else {
                    val glassPanes = mutableListOf<List<Vec2>>()
                    val litPanes = mutableListOf<List<Vec2>>()
                    if (box.windows && normal.z == 0f) {
                        val origin = corners[0]
                        val along = sub(corners[1], origin)
                        val length = sqrt(along.x * along.x + along.y * along.y + along.z * along.z)
                        val dir = normalize(along)
                        val cols = floor((length - 8f) / 22f).toInt().coerceAtLeast(0)
                        val start = (length - (cols * 22f - 12f)) / 2f
                        var row = 0
                        var bottom = z0 + 9f
                        while (bottom + 12f <= z1 - 5f) {
                            for (c in 0 until cols) {
                                val uLeft = start + c * 22f
                                fun cornerAt(u: Float, zVal: Float) = Vec3(
                                    origin.x + dir.x * u + normal.x * 0.3f,
                                    origin.y + dir.y * u + normal.y * 0.3f,
                                    zVal
                                )
                                val pane = projectPoly(
                                    listOf(
                                        cornerAt(uLeft, bottom),
                                        cornerAt(uLeft + 10f, bottom),
                                        cornerAt(uLeft + 10f, bottom + 12f),
                                        cornerAt(uLeft, bottom + 12f)
                                    )
                                )
                                if (pane.isNotEmpty()) {
                                    if ((row * 7 + c * 13 + boxIdx * 5) % 17 == 0) {
                                        litPanes.add(pane)
                                    } else {
                                        glassPanes.add(pane)
                                    }
                                }
                            }
                            bottom += 30f
                            row++
                        }
                    }
                    buildingFaces.add(Triple(poly, fill, glassPanes to litPanes))
                }
            }
        }

        fun drawPolygon(pts: List<Vec2>, color: Color, strokeWidth: Float = 0.8f) {
            if (pts.size < 3) return
            val path = Path().apply {
                moveTo(pts[0].x, pts[0].y)
                for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                close()
            }
            drawPath(path, color = color, style = Fill)
            if (strokeWidth > 0f) {
                drawPath(path, color = color, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
            }
        }

        groundFaces.forEach { (pts, color) -> drawPolygon(pts, color) }

        val shadowStepX = -light.x / light.z
        val shadowStepY = -light.y / light.z
        ordered.filter { it.value.layer == 2 && it.value.h >= 2f }.forEach { (_, box) ->
            val z0 = box.z
            val fp = listOf(
                Vec2(box.x, box.y),
                Vec2(box.x + box.w, box.y),
                Vec2(box.x + box.w, box.y + box.d),
                Vec2(box.x, box.y + box.d)
            )
            val cast = listOf(z0, z0 + box.h).flatMap { z ->
                fp.map { Vec2(it.x + shadowStepX * z, it.y + shadowStepY * z) }
            }
            val shadowPoly = projectPoly(convexHull(cast).map { Vec3(it.x, it.y, 0.2f) })
            if (shadowPoly.isNotEmpty()) {
                drawPolygon(shadowPoly, Color(0xFF0B0D12).copy(alpha = 0.26f), strokeWidth = 0f)
            }
        }

        if (showRig) {
            val fovPoly = projectPoly(
                listOf(Vec3(611f, 994f, 2.4f), Vec3(540f, 790f, 2.4f), Vec3(720f, 790f, 2.4f))
            )
            if (fovPoly.isNotEmpty()) {
                drawPolygon(fovPoly, accent.copy(alpha = 0.24f), strokeWidth = 0f)
            }
        }

        val glassBaseColor = Color.hsl(214f, 0.18f, 0.22f)
        val litColor = Color.hsl(40f, 0.92f, 0.70f)
        buildingFaces.forEach { (pts, fill, windows) ->
            drawPolygon(pts, fill)
            windows.first.forEach { drawPolygon(it, glassBaseColor, strokeWidth = 0f) }
            windows.second.forEach { drawPolygon(it, litColor, strokeWidth = 0f) }
        }

        // Weather overlay cues (Rain streaks or Fog haze)
        if (weather == TrumanWeather.RAIN) {
            val rainColor = Color.White.copy(alpha = 0.18f)
            for (i in 0..28) {
                val rx = ((i * 53) % w.toInt().coerceAtLeast(10)).toFloat()
                val ry = ((i * 37) % h.toInt().coerceAtLeast(10)).toFloat()
                drawLine(rainColor, Offset(rx, ry), Offset(rx - 8f, ry + 22f), strokeWidth = 1.2f)
            }
        } else if (weather == TrumanWeather.FOG) {
            drawRect(Color.White.copy(alpha = 0.14f))
        } else if (weather == TrumanWeather.SNOW) {
            val snowColor = Color.White.copy(alpha = 0.35f)
            for (i in 0..24) {
                val sx = ((i * 61) % w.toInt().coerceAtLeast(10)).toFloat()
                val sy = ((i * 43) % h.toInt().coerceAtLeast(10)).toFloat()
                drawCircle(snowColor, radius = 2.2f, center = Offset(sx, sy))
            }
        }
    }
}
