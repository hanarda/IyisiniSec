package com.example.barkod.ui.showcase

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInRoot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class ShowcaseStep(
    val key: String,
    val title: String,
    val description: String,
    val targetKey: String, // Key to identify the UIs element
    val arrowPosition: ArrowPosition = ArrowPosition.TOP,
    val navigationRoute: String? = null
)

enum class ArrowPosition { TOP, BOTTOM }

data class TargetInfo(
    val coordinates: LayoutCoordinates,
    val rect: Rect
)


class ShowcaseManager {
    private val _targets = MutableStateFlow<Map<String, TargetInfo>>(emptyMap())
    val targets: StateFlow<Map<String, TargetInfo>> = _targets

    fun registerTarget(key: String, coordinates: LayoutCoordinates) {
        if (coordinates.isAttached) {
            val position = coordinates.positionInRoot()
            val size = coordinates.size
            val rect = Rect(
                left = position.x,
                top = position.y,
                right = position.x + size.width,
                bottom = position.y + size.height
            )
            val info = TargetInfo(coordinates, rect)
            _targets.value = _targets.value + (key to info)
        }
    }

    fun getTarget(key: String): TargetInfo? = _targets.value[key]
}
