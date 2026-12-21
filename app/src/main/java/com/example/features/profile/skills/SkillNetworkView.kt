package com.example.features.profile.skills

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.features.profile.AvatarView
import com.example.localization.AppLanguage
import com.example.models.Skill
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

internal const val SKILL_MAP_MIN_ZOOM = 0.55f
internal const val SKILL_MAP_DEFAULT_ZOOM = 1.15f
internal const val SKILL_MAP_MAX_ZOOM = 1.60f
internal const val SKILL_MAP_CORE_RADIUS_DP = 34f
internal const val SKILL_MAP_NODE_WIDTH_DP = 112f
internal const val SKILL_MAP_NODE_HEIGHT_DP = 124f
internal const val SKILL_MAP_BADGE_PROTRUSION_DP = 14f

internal data class SkillMapNodePlacement(
    val skill: Skill,
    val skillIndex: Int,
    val centerX: Float,
    val centerY: Float,
    val width: Float,
    val height: Float,
    val badgeProtrusion: Float,
    val depth: Int
) {
    val left: Float get() = centerX - width / 2f
    val right: Float get() = centerX + width / 2f
    val hexTop: Float get() = centerY - height / 2f
    val boundingTop: Float get() = hexTop - badgeProtrusion
    val bottom: Float get() = centerY + height / 2f
}

internal data class SkillMapEdge(
    val fromX: Float,
    val fromY: Float,
    val fromNodeRadius: Float,
    val toSkillIndex: Int,
    val colorHex: Long,
    val hasProgress: Boolean
)

internal data class SkillMapGraphSpec(
    val coreRadius: Float,
    val nodes: List<SkillMapNodePlacement>,
    val edges: List<SkillMapEdge>,
    val minX: Float,
    val maxX: Float,
    val minY: Float,
    val maxY: Float,
    val worldHalfWidth: Float,
    val worldHalfHeight: Float
)

private fun organicUnit(key: String, salt: Int): Float {
    var h = (0x811c9dc5.toInt()) xor salt
    for (ch in key) {
        h = (h xor ch.code) * 0x01000193
    }
    h = h xor (h ushr 16)
    return ((h and 0xFFFF) / 65535f).coerceIn(0f, 1f)
}

/**
 * Computes an expandable, non-shrinking organic Skill Network centered on Profile Core at (0f, 0f).
 * Roots spread asymmetrically at varied angles & distances without rigid circles or mirror symmetry,
 * and child skills form natural clusters around their parent skill. Adding new skills preserves
 * every existing node's coordinates while finding free space in any direction.
 */
internal fun computeSkillMapGraph(skills: List<Skill>): SkillMapGraphSpec {
    val coreRadius = SKILL_MAP_CORE_RADIUS_DP
    val nodeW = SKILL_MAP_NODE_WIDTH_DP
    val nodeH = SKILL_MAP_NODE_HEIGHT_DP
    val badge = SKILL_MAP_BADGE_PROTRUSION_DP

    if (skills.isEmpty()) {
        return SkillMapGraphSpec(
            coreRadius = coreRadius,
            nodes = emptyList(),
            edges = emptyList(),
            minX = -coreRadius,
            maxX = coreRadius,
            minY = -coreRadius,
            maxY = coreRadius,
            worldHalfWidth = 1400f,
            worldHalfHeight = 1500f
        )
    }

    val indexById = skills.mapIndexed { idx, s -> s.id to idx }.toMap()
    val placementsByIndex = arrayOfNulls<SkillMapNodePlacement>(skills.size)
    val edges = mutableListOf<SkillMapEdge>()

    fun effectiveParentId(skill: Skill): String? {
        val pid = skill.parentSkillId
        return if (!pid.isNullOrBlank() && pid != skill.id && indexById.containsKey(pid)) pid else null
    }

    fun segmentIntersectsCore(ax: Float, ay: Float, bx: Float, by: Float, guardRadius: Float): Boolean {
        val abx = bx - ax
        val aby = by - ay
        val lenSq = abx * abx + aby * aby
        if (lenSq <= 0.001f) return hypot(ax, ay) < guardRadius
        val t = (-(ax * abx + ay * aby) / lenSq).coerceIn(0f, 1f)
        val closestX = ax + abx * t
        val closestY = ay + aby * t
        return hypot(closestX, closestY) < guardRadius
    }

    fun overlapsExisting(candX: Float, candY: Float, placed: List<SkillMapNodePlacement>): Boolean {
        val candLeft = candX - nodeW / 2f
        val candRight = candX + nodeW / 2f
        val candTop = candY - nodeH / 2f - badge
        val candBot = candY + nodeH / 2f

        val coreGuard = coreRadius + 8f
        if (candRight > -coreGuard && candLeft < coreGuard && candBot > -coreGuard && candTop < coreGuard) {
            return true
        }
        val hMargin = 16f
        val vMargin = 14f
        val halfW = nodeW / 2f
        val halfH = nodeH / 2f
        for (other in placed) {
            if (candRight + hMargin > other.left &&
                candLeft - hMargin < other.right &&
                candBot + vMargin > other.boundingTop &&
                candTop - vMargin < other.bottom
            ) {
                // Pointed hexagons taper sharply in their top/bottom 23% zones, so diagonal pairs
                // whose horizontal & vertical center separations combine cleanly don't actually collide.
                val dx = abs(candX - other.centerX)
                val dy = abs(candY - other.centerY)
                val bevelClear = (dx / (halfW * 2f + hMargin) + dy / (halfH * 2f + vMargin)) >= 1.40f
                if (!bevelClear) {
                    return true
                }
            }
        }
        return false
    }

    fun resolveFreeSpot(
        baseAngleRad: Double,
        originX: Float,
        originY: Float,
        initialDist: Float,
        placed: List<SkillMapNodePlacement>,
        preferPositiveSweep: Boolean,
        avoidEdgeThroughCore: Boolean
    ): Pair<Float, Float> {
        val sgn = if (preferPositiveSweep) 1.0 else -1.0
        val angleSweeps = doubleArrayOf(
            0.0,
            16.0 * sgn, -18.0 * sgn,
            34.0 * sgn, -38.0 * sgn,
            58.0 * sgn, -62.0 * sgn,
            86.0 * sgn, -92.0 * sgn,
            118.0 * sgn, -124.0 * sgn,
            152.0 * sgn, 180.0
        )
        for (step in 0..32) {
            val d = initialDist + step * 38f
            val sweeps = if (step == 0) doubleArrayOf(0.0, 16.0 * sgn, -18.0 * sgn) else angleSweeps
            for (degOffset in sweeps) {
                val a = baseAngleRad + Math.toRadians(degOffset)
                val cx = originX + (cos(a) * d).toFloat()
                val cy = originY + (sin(a) * d).toFloat()
                if (avoidEdgeThroughCore &&
                    segmentIntersectsCore(originX, originY, cx, cy, coreRadius + 6f)
                ) {
                    continue
                }
                if (!overlapsExisting(cx, cy, placed)) {
                    return cx to cy
                }
            }
        }
        val fallbackDist = initialDist + 1320f
        return (originX + (cos(baseAngleRad) * fallbackDist).toFloat()) to
            (originY + (sin(baseAngleRad) * fallbackDist).toFloat())
    }

    // Organic asymmetric root positioning around Core (0, 0):
    // Golden-angle progression + per-skill jitter breaks circular rings & mirror symmetry.
    fun organicRootAnchor(rootOrdinal: Int, skill: Skill): Pair<Double, Float> {
        val uAngle = organicUnit(skill.id, 11)
        val uDist = organicUnit(skill.id, 23)
        val goldenStepDeg = 137.507764
        val angleDeg = -104.0 + rootOrdinal * goldenStepDeg + (uAngle - 0.5) * 26.0
        val baseDist = when (rootOrdinal) {
            0 -> 124f + (uDist - 0.5f) * 24f
            1 -> 142f + (uDist - 0.5f) * 28f
            2 -> 130f + (uDist - 0.5f) * 26f
            3 -> 168f + (uDist - 0.5f) * 30f
            else -> 90f + kotlin.math.sqrt(rootOrdinal + 0.35f) * 72f + (uDist - 0.5f) * 34f
        }
        return Math.toRadians(angleDeg) to baseDist.coerceAtLeast(110f)
    }

    val placedList = mutableListOf<SkillMapNodePlacement>()
    val placedChildCountByParent = HashMap<String, Int>()
    val deferredIndices = mutableListOf<Int>()
    var rootOrdinal = 0

    // Asymmetric cluster fan offsets (no mirrored +/- pairs)
    val asymmetricClusterArcs = doubleArrayOf(
        -38.0, 26.0, -78.0, 64.0, 4.0, -112.0, 98.0, -142.0, 134.0
    )

    fun placeRoot(skillIdx: Int) {
        val skill = skills[skillIdx]
        val (angleRad, dist) = organicRootAnchor(rootOrdinal++, skill)
        val preferPos = organicUnit(skill.id, 37) >= 0.5f
        val (cx, cy) = resolveFreeSpot(
            baseAngleRad = angleRad,
            originX = 0f,
            originY = 0f,
            initialDist = dist,
            placed = placedList,
            preferPositiveSweep = preferPos,
            avoidEdgeThroughCore = false
        )
        val placement = SkillMapNodePlacement(
            skill = skill,
            skillIndex = skillIdx,
            centerX = cx,
            centerY = cy,
            width = nodeW,
            height = nodeH,
            badgeProtrusion = badge,
            depth = 0
        )
        placementsByIndex[skillIdx] = placement
        placedList += placement
        edges += SkillMapEdge(
            fromX = 0f,
            fromY = 0f,
            fromNodeRadius = coreRadius + 2f,
            toSkillIndex = skillIdx,
            colorHex = skill.colorHex,
            hasProgress = skill.currentXp > 0 || skill.level > 1
        )
    }

    fun placeChild(skillIdx: Int, parentNode: SkillMapNodePlacement) {
        val skill = skills[skillIdx]
        val parentId = parentNode.skill.id
        val childOrd = placedChildCountByParent[parentId] ?: 0
        placedChildCountByParent[parentId] = childOrd + 1

        val parentOutAngle = atan2(parentNode.centerY.toDouble(), parentNode.centerX.toDouble())
        val clusterLeanDeg = (organicUnit(parentId, 7) - 0.5) * 40.0
        val arcDeg = asymmetricClusterArcs[childOrd % asymmetricClusterArcs.size]
        val childAngleJitter = (organicUnit(skill.id, 13) - 0.5) * 22.0
        val tierBoost = (childOrd / asymmetricClusterArcs.size) * 180f
        val distVariance = (organicUnit(skill.id, 19) - 0.35f) * 42f
        val baseDist = (if (parentNode.depth == 0) 172f else 164f) + tierBoost + distVariance

        val branchAngle = parentOutAngle + Math.toRadians(clusterLeanDeg + arcDeg + childAngleJitter)
        val preferPos = organicUnit(skill.id, 41) >= 0.5f

        val (cx, cy) = resolveFreeSpot(
            baseAngleRad = branchAngle,
            originX = parentNode.centerX,
            originY = parentNode.centerY,
            initialDist = baseDist.coerceAtLeast(148f),
            placed = placedList,
            preferPositiveSweep = preferPos,
            avoidEdgeThroughCore = true
        )
        val placement = SkillMapNodePlacement(
            skill = skill,
            skillIndex = skillIdx,
            centerX = cx,
            centerY = cy,
            width = nodeW,
            height = nodeH,
            badgeProtrusion = badge,
            depth = parentNode.depth + 1
        )
        placementsByIndex[skillIdx] = placement
        placedList += placement
        edges += SkillMapEdge(
            fromX = parentNode.centerX,
            fromY = parentNode.centerY,
            fromNodeRadius = 68f,
            toSkillIndex = skillIdx,
            colorHex = skill.colorHex,
            hasProgress = skill.currentXp > 0 || skill.level > 1
        )
    }

    // Pass 1: Place skills in list order whenever parent is already placed so new additions
    // at the end never alter existing roots OR existing child clusters.
    skills.indices.forEach { idx ->
        val pid = effectiveParentId(skills[idx])
        if (pid == null) {
            placeRoot(idx)
        } else {
            val pIdx = indexById[pid]
            val pNode = pIdx?.let { placementsByIndex[it] }
            if (pNode != null) {
                placeChild(idx, pNode)
            } else {
                deferredIndices += idx
            }
        }
    }

    // Pass 2: Place any children whose parent appeared later in the input list
    var progress = true
    while (deferredIndices.isNotEmpty() && progress) {
        progress = false
        val iter = deferredIndices.iterator()
        while (iter.hasNext()) {
            val idx = iter.next()
            val pid = effectiveParentId(skills[idx])
            val pNode = pid?.let { indexById[it] }?.let { placementsByIndex[it] }
            if (pNode != null) {
                placeChild(idx, pNode)
                iter.remove()
                progress = true
            }
        }
    }

    // Pass 3: Defensive fallback for any cyclic parent references
    deferredIndices.forEach { idx -> placeRoot(idx) }

    val finalNodes = placementsByIndex.filterNotNull()
    var minX = -coreRadius
    var maxX = coreRadius
    var minY = -coreRadius
    var maxY = coreRadius
    for (n in finalNodes) {
        minX = min(minX, n.left)
        maxX = max(maxX, n.right)
        minY = min(minY, n.boundingTop)
        maxY = max(maxY, n.bottom)
    }

    val halfW = max(abs(minX), abs(maxX)) + 1400f
    val halfH = max(abs(minY), abs(maxY)) + 1500f

    return SkillMapGraphSpec(
        coreRadius = coreRadius,
        nodes = finalNodes,
        edges = edges,
        minX = minX,
        maxX = maxX,
        minY = minY,
        maxY = maxY,
        worldHalfWidth = halfW,
        worldHalfHeight = halfH
    )
}

internal fun clampSkillMapPan(
    panX: Float,
    panY: Float,
    zoom: Float,
    graph: SkillMapGraphSpec,
    densityPx: Float
): Offset {
    val edgeReachDpX = max(abs(graph.minX), abs(graph.maxX)) + 80f
    val edgeReachDpY = max(abs(graph.minY), abs(graph.maxY)) + 80f
    val maxPanPxX = edgeReachDpX * densityPx * zoom
    val maxPanPxY = edgeReachDpY * densityPx * zoom
    return Offset(
        x = panX.coerceIn(-maxPanPxX, maxPanPxX),
        y = panY.coerceIn(-maxPanPxY, maxPanPxY)
    )
}

internal fun buildPointedHexagonPath(
    width: Float,
    height: Float,
    cornerBlend: Float = 0.12f
): Path {
    val vertices = listOf(
        Offset(width * 0.5f, 0f),
        Offset(width, height * 0.23f),
        Offset(width, height * 0.77f),
        Offset(width * 0.5f, height),
        Offset(0f, height * 0.77f),
        Offset(0f, height * 0.23f)
    )
    return Path().apply {
        val count = vertices.size
        for (i in 0 until count) {
            val prev = vertices[(i - 1 + count) % count]
            val curr = vertices[i]
            val next = vertices[(i + 1) % count]
            val p1 = Offset(
                curr.x + (prev.x - curr.x) * cornerBlend,
                curr.y + (prev.y - curr.y) * cornerBlend
            )
            val p2 = Offset(
                curr.x + (next.x - curr.x) * cornerBlend,
                curr.y + (next.y - curr.y) * cornerBlend
            )
            if (i == 0) moveTo(p1.x, p1.y) else lineTo(p1.x, p1.y)
            quadraticTo(curr.x, curr.y, p2.x, p2.y)
        }
        close()
    }
}

private fun hexagonComposeShape(cornerBlend: Float = 0.12f) = GenericShape { size, _ ->
    addPath(buildPointedHexagonPath(size.width, size.height, cornerBlend))
}

@Composable
fun SkillNetworkView(
    skills: List<Skill>,
    currentLang: AppLanguage,
    userAvatarId: Int,
    customAvatarUri: String?,
    skillCoreIcon: String,
    onOpenSkillDetail: (Skill) -> Unit,
    modifier: Modifier = Modifier,
    topStartOverlay: (@Composable BoxScope.() -> Unit)? = null
) {
    val isUk = currentLang == AppLanguage.UK
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var pressedSkillId by remember { mutableStateOf<String?>(null) }
    var viewportSizePx by remember { mutableStateOf(IntSize.Zero) }

    // Camera state: starts centered on Profile Core at ~115% zoom
    var zoom by remember { mutableFloatStateOf(SKILL_MAP_DEFAULT_ZOOM) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    val graph = remember(skills) { computeSkillMapGraph(skills) }
    val nodeBySkillIndex = remember(graph) { graph.nodes.associateBy { it.skillIndex } }

    // Initial entrance reveal
    val coreReveal = remember { Animatable(0f) }
    val beamReveal = remember { Animatable(0f) }
    val nodesReveal = remember { Animatable(0f) }

    // Track per-skill reveal for newly added skills without resetting existing nodes
    val initialIds = remember { skills.map { it.id }.toSet() }
    val nodeAppearAnim = remember { mutableStateMapOf<String, Animatable<Float, *>>() }

    LaunchedEffect(Unit) {
        coreReveal.snapTo(0f)
        beamReveal.snapTo(0f)
        nodesReveal.snapTo(0f)
        launch { coreReveal.animateTo(1f, tween(250, easing = FastOutSlowInEasing)) }
        launch {
            delay(65L)
            beamReveal.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
        }
        launch {
            delay(120L)
            nodesReveal.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(skills.map { it.id }) {
        skills.forEach { s ->
            if (!nodeAppearAnim.containsKey(s.id)) {
                if (s.id in initialIds) {
                    nodeAppearAnim[s.id] = Animatable(1f)
                } else {
                    val anim = Animatable(0f)
                    nodeAppearAnim[s.id] = anim
                    launch {
                        anim.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
                    }
                }
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "skill_core_pulse")
    val ambientGlow by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_glow_alpha"
    )
    val starShimmerPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_connection_shimmer"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds()
            .onSizeChanged { viewportSizePx = it }
            .pointerInput(graph, density.density) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var inTransform = false
                    var accumulatedPan = Offset.Zero
                    val touchSlop = viewConfiguration.touchSlop

                    do {
                        val event = awaitPointerEvent()
                        val canceled = event.changes.any { it.isConsumed }
                        if (!canceled) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val centroid = event.calculateCentroid(useCurrent = false)
                            val pointerCount = event.changes.count { it.pressed }

                            if (!inTransform) {
                                accumulatedPan += panChange
                                if (pointerCount > 1 ||
                                    abs(zoomChange - 1f) > 0.02f ||
                                    accumulatedPan.getDistance() > touchSlop
                                ) {
                                    inTransform = true
                                }
                            }

                            if (inTransform) {
                                val oldZoom = zoom
                                val newZoom = (oldZoom * zoomChange).coerceIn(
                                    SKILL_MAP_MIN_ZOOM,
                                    SKILL_MAP_MAX_ZOOM
                                )
                                val ratio = if (oldZoom > 0f) newZoom / oldZoom else 1f
                                val vw = viewportSizePx.width.toFloat()
                                val vh = viewportSizePx.height.toFloat()
                                val focalX = if (centroid != Offset.Unspecified) centroid.x - vw / 2f else 0f
                                val focalY = if (centroid != Offset.Unspecified) centroid.y - vh / 2f else 0f

                                val rawPanX = (focalX - (focalX - panX) * ratio) + panChange.x
                                val rawPanY = (focalY - (focalY - panY) * ratio) + panChange.y
                                val clamped = clampSkillMapPan(rawPanX, rawPanY, newZoom, graph, density.density)
                                zoom = newZoom
                                panX = clamped.x
                                panY = clamped.y

                                event.changes.forEach { if (it.pressed) it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .testTag("skill_network_container")
    ) {
        val worldW = (graph.worldHalfWidth * 2f).dp
        val worldH = (graph.worldHalfHeight * 2f).dp
        val originDpX = graph.worldHalfWidth
        val originDpY = graph.worldHalfHeight

        // Infinite / Pannable / Zoomable World Layer centered at Profile Core (0, 0)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .requiredSize(worldW, worldH)
                .graphicsLayer {
                    translationX = panX
                    translationY = panY
                    scaleX = zoom
                    scaleY = zoom
                }
                .testTag("skill_map_world_layer")
        ) {
            // 1. Single Unified Large Cosmic Background (Nebula Clouds, Stars, Silhouettes & Subtle Orbits)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("skill_map_extended_background")
            ) {
                val originPx = Offset(originDpX.dp.toPx(), originDpY.dp.toPx())
                drawRect(color = Color(0xFF05070D))

                // Soft central atmospheric glow behind Core & primary cluster
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1D1040).copy(alpha = 0.58f),
                            Color(0xFF0F0924).copy(alpha = 0.34f),
                            Color(0xFF05070D)
                        ),
                        center = originPx,
                        radius = max(size.width, size.height) * 0.55f
                    )
                )

                // Tiled soft purple/indigo nebula clouds across the whole extended canvas
                val cloudStepPx = 520.dp.toPx()
                val cols = ceil(size.width / cloudStepPx).toInt() + 1
                val rows = ceil(size.height / cloudStepPx).toInt() + 1
                val originGx = floor(originPx.x / cloudStepPx).toInt()
                val originGy = floor(originPx.y / cloudStepPx).toInt()
                val nebulaColors = listOf(
                    Color(0xFF4C1D95),
                    Color(0xFF311068),
                    Color(0xFF1E1B4B),
                    Color(0xFF581C87)
                )
                for (gy in -1..rows) {
                    for (gx in -1..cols) {
                        val wx = gx - originGx
                        val wy = gy - originGy
                        val h1 = ((wx * 73856093) xor (wy * 19349663))
                        val jx = ((h1 and 0xFF) / 255f - 0.5f) * cloudStepPx * 0.65f
                        val jy = (((h1 ushr 8) and 0xFF) / 255f - 0.5f) * cloudStepPx * 0.65f
                        val cloudCenter = Offset(gx * cloudStepPx + jx, gy * cloudStepPx + jy)
                        val cloudRadius = cloudStepPx * (0.68f + (((h1 ushr 16) and 0x7) / 16f))
                        val tint = nebulaColors[abs(h1 ushr 20) % nebulaColors.size]
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    tint.copy(alpha = 0.18f),
                                    tint.copy(alpha = 0.05f),
                                    Color.Transparent
                                ),
                                center = cloudCenter,
                                radius = cloudRadius
                            ),
                            center = cloudCenter,
                            radius = cloudRadius
                        )
                    }
                }

                // Deterministic subtle starfield & cosmic dust particles anchored in world coordinates
                val starStepPx = 82.dp.toPx()
                val starStartIx = floor(-originPx.x / starStepPx).toInt() - 1
                val starEndIx = ceil((size.width - originPx.x) / starStepPx).toInt() + 1
                val starStartIy = floor(-originPx.y / starStepPx).toInt() - 1
                val starEndIy = ceil((size.height - originPx.y) / starStepPx).toInt() + 1
                for (sy in starStartIy..starEndIy) {
                    for (sx in starStartIx..starEndIx) {
                        val seed = (sx * 374761393) xor (sy * 668265263)
                        val ox = ((seed and 0xFF) / 255f) * starStepPx
                        val oy = (((seed ushr 8) and 0xFF) / 255f) * starStepPx
                        val pos = Offset(originPx.x + sx * starStepPx + ox, originPx.y + sy * starStepPx + oy)
                        if (pos.x < 0f || pos.x > size.width || pos.y < 0f || pos.y > size.height) continue
                        val brightness = (((seed ushr 16) and 0xFF) / 255f)
                        val radius = (0.60f + brightness * 1.15f).dp.toPx()
                        val starColor = when (abs(seed ushr 24) % 4) {
                            0 -> Color(0xFFC4B5FD)
                            1 -> Color(0xFF93C5FD)
                            else -> Color(0xFFE2E8F0)
                        }
                        drawCircle(
                            color = starColor.copy(alpha = 0.14f + brightness * 0.28f),
                            radius = radius,
                            center = pos
                        )
                    }
                }

                // Subtle dark horizon mountain silhouettes spanning full extended width
                val ridgeBaseY = originPx.y + (graph.worldHalfHeight * 0.72f).dp.toPx()
                val ridgePeakSpan = 160.dp.toPx()
                val ridgePath = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, ridgeBaseY)
                    var rx = 0f
                    var step = 0
                    while (rx <= size.width + ridgePeakSpan) {
                        val hNoise = ((sin(step * 1.7) * 0.5 + 0.5) * 85f + (cos(step * 0.9) * 0.5 + 0.5) * 55f).dp.toPx()
                        lineTo(rx, ridgeBaseY - hNoise)
                        rx += ridgePeakSpan * 0.65f
                        step++
                    }
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(
                    path = ridgePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF2E1065).copy(alpha = 0.20f),
                            Color(0xFF080A14).copy(alpha = 0.92f),
                            Color(0xFF05070D)
                        ),
                        startY = ridgeBaseY - 140.dp.toPx(),
                        endY = size.height
                    )
                )

                // Expanding concentric cosmic radar rings anchored to Core across entire extended field
                val maxRingRadius = max(graph.worldHalfWidth, graph.worldHalfHeight) * 0.92f
                var orbitR = 168f
                while (orbitR <= maxRingRadius) {
                    drawCircle(
                        color = Color(0xFF8B3DFF).copy(alpha = 0.075f),
                        radius = orbitR.dp.toPx(),
                        center = originPx,
                        style = Stroke(width = 0.9.dp.toPx())
                    )
                    orbitR += 195f
                }
            }

            // 2. Central Core Glow + Starry Light-Particle Pathways between Skills (✦ · ✧ · · ✦)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val originPx = Offset(originDpX.dp.toPx(), originDpY.dp.toPx())
                val coreRadPx = graph.coreRadius.dp.toPx()

                // Central Core glow halo
                if (coreReveal.value > 0.05f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF8B3DFF).copy(alpha = 0.26f * ambientGlow * coreReveal.value),
                                Color(0xFF8B3DFF).copy(alpha = 0.06f * coreReveal.value),
                                Color.Transparent
                            ),
                            center = originPx,
                            radius = coreRadPx * 2.25f
                        ),
                        center = originPx,
                        radius = coreRadPx * 2.25f
                    )
                }

                // Starlight Connection Pathways (Core -> Root, Parent -> Child -> Grandchild)
                val baseBeamProgress = beamReveal.value
                val phaseRad = starShimmerPhase * 2f * PI.toFloat()
                graph.edges.sortedBy { it.hasProgress }.forEach { edge ->
                    val targetNode = nodeBySkillIndex[edge.toSkillIndex] ?: return@forEach
                    val nodeAnim = nodeAppearAnim[targetNode.skill.id]?.value ?: 1f
                    val reveal = min(baseBeamProgress, nodeAnim)
                    if (reveal <= 0.01f) return@forEach

                    val startCenter = Offset(
                        originPx.x + edge.fromX.dp.toPx(),
                        originPx.y + edge.fromY.dp.toPx()
                    )
                    val endCenter = Offset(
                        originPx.x + targetNode.centerX.dp.toPx(),
                        originPx.y + targetNode.centerY.dp.toPx()
                    )
                    val dx = endCenter.x - startCenter.x
                    val dy = endCenter.y - startCenter.y
                    val dist = hypot(dx, dy).coerceAtLeast(1f)
                    val ux = dx / dist
                    val uy = dy / dist
                    // Perpendicular vector for subtle organic stardust scatter
                    val px = -uy
                    val py = ux

                    val start = Offset(
                        startCenter.x + ux * edge.fromNodeRadius.dp.toPx(),
                        startCenter.y + uy * edge.fromNodeRadius.dp.toPx()
                    )
                    val endOffsetBack = if (abs(dx) > abs(dy)) {
                        (targetNode.width * 0.45f).dp.toPx()
                    } else {
                        (targetNode.height * 0.46f).dp.toPx()
                    }
                    val target = Offset(
                        endCenter.x - ux * endOffsetBack,
                        endCenter.y - uy * endOffsetBack
                    )

                    val pathDx = target.x - start.x
                    val pathDy = target.y - start.y
                    val pathLen = hypot(pathDx, pathDy).coerceAtLeast(1f)

                    val accent = Color(edge.colorHex)
                    val starTint = lerp(accent, Color(0xFFE9D5FF), 0.35f)
                    val baseIntensity = if (edge.hasProgress) 0.78f else 0.42f

                    // Distribute sparkling star particles & delicate short dashes along pathway
                    val stepSpacingPx = 7.5.dp.toPx()
                    val particleCount = (pathLen / stepSpacingPx).roundToInt().coerceIn(5, 24)
                    val edgeSeed = (edge.toSkillIndex * 1.37f)

                    for (i in 0 until particleCount) {
                        val t = (i + 0.5f) / particleCount.toFloat()
                        if (t > reveal) break

                        // Stronger luminescence near center of connection; gentle taper near endpoints
                        val centerBell = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                        val intensity = baseIntensity * (0.42f + 0.58f * centerBell)

                        // Subtle animated twinkle per particle
                        val twinkle = 0.68f + 0.32f * sin(phaseRad + edgeSeed + i * 1.45f)
                        val alpha = (intensity * twinkle).coerceIn(0.12f, 0.88f)

                        // Micro transverse drift for natural starlight trail
                        val jitter = sin(edgeSeed * 3.1f + i * 2.3f) * (if (i % 4 == 1) 1.4.dp.toPx() else 0.6.dp.toPx())
                        val pos = Offset(
                            start.x + pathDx * t + px * jitter,
                            start.y + pathDy * t + py * jitter
                        )

                        when (i % 4) {
                            0 -> {
                                // 4-point star sparkle ✦ with soft center glow
                                val haloRad = (3.4f + centerBell * 2.4f).dp.toPx()
                                drawCircle(
                                    color = accent.copy(alpha = alpha * 0.28f),
                                    radius = haloRad,
                                    center = pos
                                )
                                val armLen = (2.1f + centerBell * 1.4f).dp.toPx()
                                drawLine(
                                    color = starTint.copy(alpha = alpha * 0.85f),
                                    start = Offset(pos.x - armLen, pos.y),
                                    end = Offset(pos.x + armLen, pos.y),
                                    strokeWidth = 0.85.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = starTint.copy(alpha = alpha * 0.85f),
                                    start = Offset(pos.x, pos.y - armLen),
                                    end = Offset(pos.x, pos.y + armLen),
                                    strokeWidth = 0.85.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = (alpha * 0.95f).coerceAtMost(0.9f)),
                                    radius = 1.05.dp.toPx(),
                                    center = pos
                                )
                            }
                            1 -> {
                                // Subtle short directional light dash
                                val dashHalf = 1.7.dp.toPx()
                                drawLine(
                                    color = accent.copy(alpha = alpha * 0.65f),
                                    start = Offset(pos.x - ux * dashHalf, pos.y - uy * dashHalf),
                                    end = Offset(pos.x + ux * dashHalf, pos.y + uy * dashHalf),
                                    strokeWidth = 1.1.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                            2 -> {
                                // Secondary luminous starlet ✧
                                val dotRad = (1.35f + centerBell * 0.55f).dp.toPx()
                                drawCircle(
                                    color = accent.copy(alpha = alpha * 0.30f),
                                    radius = dotRad * 2.2f,
                                    center = pos
                                )
                                drawCircle(
                                    color = lerp(accent, Color.White, 0.55f).copy(alpha = alpha),
                                    radius = dotRad,
                                    center = pos
                                )
                            }
                            else -> {
                                // Tiny stardust mote ·
                                drawCircle(
                                    color = starTint.copy(alpha = alpha * 0.72f),
                                    radius = 0.95.dp.toPx(),
                                    center = pos
                                )
                            }
                        }
                    }

                    // Gentle soft star anchors at endpoints (never stark solid orbs)
                    if (reveal > 0.15f) {
                        drawCircle(
                            color = accent.copy(alpha = baseIntensity * 0.35f),
                            radius = 2.8.dp.toPx(),
                            center = start
                        )
                        drawCircle(
                            color = starTint.copy(alpha = baseIntensity * 0.75f),
                            radius = 1.2.dp.toPx(),
                            center = start
                        )
                    }
                    if (reveal > 0.85f) {
                        drawCircle(
                            color = accent.copy(alpha = baseIntensity * 0.35f),
                            radius = 2.8.dp.toPx(),
                            center = target
                        )
                        drawCircle(
                            color = starTint.copy(alpha = baseIntensity * 0.75f),
                            radius = 1.2.dp.toPx(),
                            center = target
                        )
                    }
                }
            }

            // 3. Central Profile Core at (0, 0)
            val coreDiaDp = (graph.coreRadius * 2f).dp
            Box(
                modifier = Modifier
                    .offset(
                        x = (originDpX - graph.coreRadius).dp,
                        y = (originDpY - graph.coreRadius).dp
                    )
                    .size(coreDiaDp)
                    .graphicsLayer {
                        val s = 0.78f + 0.22f * coreReveal.value
                        scaleX = s
                        scaleY = s
                        alpha = coreReveal.value
                    }
                    .testTag("skill_core_node"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF070B16), CircleShape)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFE9D5FF),
                                    Color(0xFFA855F7),
                                    Color(0xFF7C3AED)
                                )
                            ),
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (skillCoreIcon.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF3B1D7A).copy(alpha = 0.6f),
                                            Color(0xFF0A0F1E)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = skillCoreIcon,
                                fontSize = (graph.coreRadius * 0.82f).sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        AvatarView(
                            avatarId = userAvatarId,
                            customAvatarUri = customAvatarUri,
                            size = coreDiaDp - 8.dp,
                            borderWidth = 0.dp,
                            borderColor = Color.Transparent
                        )
                    }
                }
            }

            // 4. Empty state caption below Core
            if (skills.isEmpty()) {
                Text(
                    text = if (isUk) "Натисніть + Додати навичку, щоб побудувати карту" else "Tap + Add Skill to start your Skill Map",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .width(260.dp)
                        .offset(
                            x = (originDpX - 130f).dp,
                            y = (originDpY + graph.coreRadius + 24f).dp
                        )
                )
            }

            // 5. Hexagonal Skill Nodes placed across the infinite world canvas
            graph.nodes.forEach { placement ->
                val skill = placement.skill
                val isPressed = pressedSkillId == skill.id
                val tapScale by animateFloatAsState(
                    targetValue = if (isPressed) 1.06f else 1f,
                    animationSpec = tween(durationMillis = 120),
                    label = "node_tap_scale_${skill.id}"
                )
                val nodeReveal = min(nodesReveal.value, nodeAppearAnim[skill.id]?.value ?: 1f)

                SkillHexagonNode(
                    skill = skill,
                    placement = placement,
                    isUk = isUk,
                    revealProgress = nodeReveal,
                    tapScale = tapScale,
                    onClick = {
                        if (pressedSkillId == null) {
                            pressedSkillId = skill.id
                            scope.launch {
                                delay(90L)
                                pressedSkillId = null
                                onOpenSkillDetail(skill)
                            }
                        }
                    },
                    modifier = Modifier.offset(
                        x = (originDpX + placement.left).dp,
                        y = (originDpY + placement.boundingTop).dp
                    )
                )
            }
        }

        // Soft top gradient so Map merges seamlessly into Profile's dark background without any box edge
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(14.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF05070D),
                            Color(0xFF05070D).copy(alpha = 0.50f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Top-left floating overlay (e.g. Map / List toggle)
        topStartOverlay?.invoke(this)
    }
}

@Composable
private fun SkillHexagonNode(
    skill: Skill,
    placement: SkillMapNodePlacement,
    isUk: Boolean,
    revealProgress: Float,
    tapScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = skill.accentColor
    val totalHeightDp = placement.height + placement.badgeProtrusion
    val hexShape = remember { hexagonComposeShape(0.11f) }
    val badgeShape = remember { hexagonComposeShape(0.14f) }

    val progressFraction = if (skill.maxXp > 0) {
        (skill.currentXp.toFloat() / skill.maxXp.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val progressPct = (progressFraction * 100f).toInt().coerceIn(0, 100)

    Box(
        modifier = modifier
            .width(placement.width.dp)
            .height(totalHeightDp.dp)
            .graphicsLayer {
                val baseScale = 0.72f + 0.28f * revealProgress
                scaleX = baseScale * tapScale
                scaleY = baseScale * tapScale
                alpha = revealProgress
            }
    ) {
        // Main Pointed-Top Hexagon Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(placement.height.dp)
                .align(Alignment.BottomCenter)
                .clip(hexShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
                .testTag("skill_card_${skill.id}")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val hexPath = buildPointedHexagonPath(size.width, size.height, cornerBlend = 0.11f)
                drawPath(
                    path = hexPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lerp(Color(0xFF0A0F1E), accent, 0.14f).copy(alpha = 0.94f),
                            Color(0xFF070B16).copy(alpha = 0.94f),
                            lerp(Color(0xFF070B16), accent, 0.08f).copy(alpha = 0.94f)
                        )
                    )
                )
                drawPath(
                    path = hexPath,
                    color = accent.copy(alpha = if (tapScale > 1.01f) 0.42f else 0.20f),
                    style = Stroke(width = 5.dp.toPx(), join = StrokeJoin.Round)
                )
                drawPath(
                    path = hexPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lerp(accent, Color.White, 0.25f).copy(alpha = 0.90f),
                            accent.copy(alpha = 0.55f),
                            lerp(accent, Color.White, 0.15f).copy(alpha = 0.85f)
                        )
                    ),
                    style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round)
                )
            }

            // Strictly 4 clean items placed in the wide flat-sided region above 0.77H taper
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = 20.dp,
                        bottom = 10.dp,
                        start = 8.dp,
                        end = 8.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.Top)
            ) {
                Text(
                    text = skill.localizedName(isUk),
                    color = Color(0xFFF8FAFC),
                    fontSize = 10.5.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF101729),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Lv. ${skill.level}",
                        color = Color(0xFFF1F5F9),
                        fontSize = 9.sp,
                        lineHeight = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                    )
                }

                val curStr = String.format("%,d", skill.currentXp)
                val maxStr = String.format("%,d", skill.maxXp)
                Text(
                    text = "$curStr / $maxStr XP",
                    color = Color(0xFFCBD5E1),
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF141D33))
                    ) {
                        if (progressFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFraction.coerceAtLeast(0.06f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                accent,
                                                lerp(accent, Color.White, 0.38f)
                                            )
                                        )
                                    )
                            )
                        }
                    }

                    Text(
                        text = "$progressPct%",
                        color = Color(0xFFF8FAFC),
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // Floating Top Hex Badge with Skill Icon ONLY
        Box(
            modifier = Modifier
                .size(width = 34.dp, height = 38.dp)
                .align(Alignment.TopCenter)
                .clip(badgeShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val badgePath = buildPointedHexagonPath(size.width, size.height, cornerBlend = 0.14f)
                drawPath(
                    path = badgePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lerp(Color(0xFF11182C), accent, 0.25f),
                            Color(0xFF090D1A)
                        )
                    )
                )
                drawPath(
                    path = badgePath,
                    color = accent.copy(alpha = 0.28f),
                    style = Stroke(width = 3.5.dp.toPx(), join = StrokeJoin.Round)
                )
                drawPath(
                    path = badgePath,
                    color = lerp(accent, Color.White, 0.2f).copy(alpha = 0.9f),
                    style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round)
                )
            }

            SkillNetworkIconGlyph(
                skill = skill,
                accentColor = lerp(accent, Color.White, 0.15f),
                iconSize = 19.dp
            )
        }
    }
}

@Composable
private fun SkillNetworkIconGlyph(
    skill: Skill,
    accentColor: Color,
    iconSize: Dp
) {
    when {
        (skill.id == "workouts" || skill.id == "running") && skill.iconEmoji == "💪" -> {
            Icon(
                imageVector = Icons.Default.FitnessCenter,
                contentDescription = skill.nameEn,
                tint = accentColor,
                modifier = Modifier.size(iconSize)
            )
        }
        skill.id == "cooking" && skill.iconEmoji == "👨‍🍳" -> {
            Icon(
                imageVector = Icons.Default.Restaurant,
                contentDescription = skill.nameEn,
                tint = accentColor,
                modifier = Modifier.size(iconSize)
            )
        }
        (skill.id == "programming" || skill.id == "coding") && skill.iconEmoji == "💻" -> {
            Icon(
                imageVector = Icons.Default.Code,
                contentDescription = skill.nameEn,
                tint = accentColor,
                modifier = Modifier.size(iconSize)
            )
        }
        skill.id == "reading" && skill.iconEmoji == "📖" -> {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = skill.nameEn,
                tint = accentColor,
                modifier = Modifier.size(iconSize)
            )
        }
        skill.id == "czech_language" && skill.iconEmoji == "🇨🇿" -> {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = skill.nameEn,
                tint = accentColor,
                modifier = Modifier.size(iconSize)
            )
        }
        skill.id == "english_language" && skill.iconEmoji == "🇬🇧" -> {
            Canvas(
                modifier = Modifier
                    .size(width = iconSize * 1.15f, height = iconSize * 0.78f)
                    .clip(RoundedCornerShape(3.dp))
            ) {
                val w = size.width
                val h = size.height
                drawRect(color = Color(0xFF012169), size = size)
                drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = 3.2f)
                drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = 3.2f)
                drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = 1.6f)
                drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = 1.6f)
                drawLine(Color.White, Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = 4.6f)
                drawLine(Color.White, Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 4.6f)
                drawLine(Color(0xFFC8102E), Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = 2.6f)
                drawLine(Color(0xFFC8102E), Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 2.6f)
            }
        }
        else -> {
            Text(
                text = skill.iconEmoji,
                fontSize = (iconSize.value * 0.85f).sp
            )
        }
    }
}
