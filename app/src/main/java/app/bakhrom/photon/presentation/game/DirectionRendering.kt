package app.bakhrom.photon.presentation.game

import app.bakhrom.photon.domain.model.Direction

/** On-screen angle of a direction: RIGHT = 0, then clockwise. */
val Direction.angleDegrees: Float
    get() = when (this) {
        Direction.RIGHT -> 0f
        Direction.DOWN -> 90f
        Direction.LEFT -> 180f
        Direction.UP -> 270f
    }
