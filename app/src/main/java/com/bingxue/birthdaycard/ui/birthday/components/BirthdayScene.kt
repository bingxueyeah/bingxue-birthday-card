package com.bingxue.birthdaycard.ui.birthday.components

import android.util.Log
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.bingxue.birthdaycard.domain.model.Celebration
import com.bingxue.birthdaycard.ui.birthday.BirthdayUiState
import com.bingxue.birthdaycard.platform.BirthdayTrace
import com.pico.spatial.core.ecs.*
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.setAccessibilityActions
import com.pico.spatial.ui.foundation.layout.depth
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

class SceneObservation {
    var ready = false
    var visiblePaper = 0
    var opacity = 0f
    var bounds = "not measured"
    var problem: String? = null
    var generation = 0
    var sampledElapsedMs = 0.0
    fun json() = JSONObject().put("ready", ready).put("visiblePaper", visiblePaper)
        .put("paperOpacity", opacity).put("cakeBounds", bounds).put("problem", problem)
        .put("generation", generation).put("sampledElapsedMs", sampledElapsedMs)
}

private class SceneState {
    var owner: Entity? = null
    var fittedRoot: Entity? = null
    var cake: Entity? = null
    val templates = mutableListOf<Entity>()
    val papers = mutableListOf<Entity>()
    var placed = false
    var scale = 1f
}

private fun Entity.visit(block: (Entity) -> Unit) {
    block(this)
    getChildren().forEach { it.visit(block) }
}

@Composable
fun BirthdayScene(celebration: Celebration, foreground: Boolean, observation: SceneObservation,
                  traceState: BirthdayUiState? = null) {
    val scene = remember { SceneState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current
    // LocalDensity converts design dp to view pixels only. SDK convertPosition owns meters.
    fun pixels(dpValue: Float) = with(density) { dpValue.dp.toPx() }
    SpatialView(modifier = Modifier.size(960.dp, 800.dp).depth(400.dp),
        initial = { content, _ ->
            val owner = Entity()
            val fittedRoot = Entity()
            content.addEntity(owner)
            owner.addChild(fittedRoot)
            scene.owner = owner
            scene.fittedRoot = fittedRoot
            try {
                val cake = Entity.loadSuspend("asset://models/birthday-cake.glb")
                fittedRoot.addChild(cake)
                scene.cake = cake
                // Read-only semantic identity; decorative geometry has no ray/physics input.
                cake.components.set(AccessibilityComponent(
                    label = "A pink birthday cake with cream icing and three glowing candles",
                    value = "Birthday cake").apply { isAccessibilityElement = true })
                content.setAccessibilityActions(cake, "birthday.cake") { }
                val colors = listOf("pink", "coral", "gold", "cream")
                for (kind in listOf("ribbon", "chip")) {
                    for (color in colors) {
                        val template = Entity.loadSuspend("asset://models/confetti-$kind-$color.glb")
                        fittedRoot.addChild(template)
                        template.visit { entity ->
                            entity.components.get<ModelComponent>()?.materials?.forEach { material ->
                                require(material is PhysicallyBasedMaterial) { "Unexpected paper material ${material.javaClass.simpleName}" }
                                material.setBlendingMode(BlendingMode.FADE)
                            }
                        }
                        template.enabled = false
                        scene.templates.add(template)
                    }
                }
                // 48 retained instances, eight loaded prototypes. No allocation per activation/frame.
                repeat(48) { index ->
                    val prototype = scene.templates[if (index % 6 == 0) 4 + (index / 6) % 4 else index % 4]
                    val paper = requireNotNull(prototype.clone(Entity.CloneOptions(
                        recursive = true, shouldShareMaterialInstance = true)))
                    fittedRoot.addChild(paper)
                    paper.components.set(OpacityControllerComponent(1f))
                    paper.enabled = false
                    scene.papers.add(paper)
                }
                val key = Entity().apply {
                    components.set(TransformComponent().apply { eulerAngles = EulerAngles(-35f, -30f, 0f) })
                    components.set(DirectionalLightComponent(Color4(1f, .93f, .84f, 1f), 8000f, false))
                }
                val fill = Entity().apply {
                    components.set(TransformComponent().apply { eulerAngles = EulerAngles(20f, 120f, 0f) })
                    components.set(DirectionalLightComponent(Color4(.94f, .96f, 1f, 1f), 2500f, false))
                }
                owner.addChild(key)
                owner.addChild(fill)
                observation.ready = true
                Log.i("BirthdayScene", "loaded cake=true prototypes=8 pool=48 colliders=0")
            } catch (error: Exception) {
                observation.problem = "${error.javaClass.simpleName}: ${error.message}"
                Log.e("BirthdayScene", "Scene initialization failed", error)
            }
        },
        update = update@{ content, _ ->
            val owner = scene.owner ?: return@update
            val cake = scene.cake ?: return@update
            fun position(x: Float, y: Float, zFromBack: Float): Vector3 = content.convertPosition(
                Vector3(pixels(x), pixels(y), pixels(zFromBack)),
                ViewCoordinateSpace.Local, content.localSpatialCoordinateSpace)
            if (!scene.placed) {
                val sourceBounds = cake.getVisualBounds(owner, recursive = true, enabledOnly = true)
                if (sourceBounds.isEmpty()) return@update
                val width = position(640f, 400f, 200f).x - position(320f, 400f, 200f).x
                if (width <= 0f) return@update
                val scale = width / (sourceBounds.max.x - sourceBounds.min.x)
                val transform = requireNotNull(cake.components.get<TransformComponent>())
                transform.scaleVector = Vector3(scale, scale, scale)
                transform.position = position(480f, 460f, 215f) - sourceBounds.center * scale
                val actual = cake.getVisualBounds(owner, recursive = true, enabledOnly = true)
                val leftBack = position(0f, 800f, 0f)
                val rightFront = position(960f, 0f, 400f)
                val contained = actual.min.x >= leftBack.x && actual.max.x <= rightFront.x &&
                    actual.min.y >= leftBack.y && actual.max.y <= rightFront.y &&
                    actual.min.z >= leftBack.z && actual.max.z <= rightFront.z
                observation.bounds = "min=${actual.min} max=${actual.max} scale=$scale contained=$contained"
                if (!contained) observation.problem = "Cake exceeds Volume bounds"
                scene.scale = scale
                scene.placed = true
                Log.i("BirthdayScene", observation.bounds)
            }
            val phase = (celebration.elapsedMs / 3000.0).coerceIn(0.0, 1.0)
            val opacity = if (celebration.running) min(1.0, (1.0 - phase) / .2).toFloat().coerceIn(0f, 1f) else 0f
            var visible = 0
            scene.papers.forEachIndexed { index, paper ->
                val side = index % 2
                val seed = (index * .61803398875) % 1.0
                val t = (phase * 1.13 - (index % 7) * .018).coerceIn(0.0, 1.0)
                val x = (if (side == 1) 774.0 else 90.0) +
                    (if (side == 1) -1.0 else 1.0) * (70.0 + seed * 205.0) * sin(PI * t * .9)
                val y = 530.0 - (240.0 + seed * 190.0) * sin(PI * t) + 190.0 * t * t
                // Inflate protected rectangles by the delivered 12.4dp rotation sphere.
                val protected = (y < 246 && x > 121 && x < 743) ||
                    (y > 543 && x > 171 && x < 693)
                val enabled = foreground && celebration.running && t > 0.0 && !protected && opacity > 0f
                paper.enabled = enabled
                if (enabled) {
                    val transform = requireNotNull(paper.components.get<TransformComponent>())
                    val scale = scene.scale
                    transform.scaleVector = Vector3(scale, scale, scale)
                    transform.position = position((x + 48).toFloat(), (y + 40).toFloat(),
                        (240 + seed * 130).toFloat())
                    transform.eulerAngles = EulerAngles((index * 47 + t * 420).toFloat(),
                        (index * 31 + t * 510).toFloat(), (index * 46 + t * (if (side == 1) -400 else 400)).toFloat())
                    paper.components.get<OpacityControllerComponent>()?.opacity = opacity
                    visible++
                }
            }
            observation.visiblePaper = visible
            observation.opacity = opacity
            observation.generation = celebration.generation
            observation.sampledElapsedMs = celebration.elapsedMs
            traceState?.let { BirthdayTrace.scene(it, visible, opacity) }
        })
    DisposableEffect(scene) {
        onDispose {
            scene.owner?.destroy()
            scene.owner = null
            scene.cake = null
            scene.templates.clear()
            scene.papers.clear()
            observation.ready = false
            observation.visiblePaper = 0
        }
    }
    DisposableEffect(scene, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                scene.papers.forEach { it.enabled = false }
                observation.visiblePaper = 0
                observation.opacity = 0f
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}
