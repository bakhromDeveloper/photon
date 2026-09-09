package app.bakhrom.photon.presentation.game

import app.bakhrom.photon.domain.model.Direction

/** Yo'nalishning ekrandagi burchagi: RIGHT = 0, keyin soat yo'nalishi bo'yicha. */
val Direction.angleDegrees: Float
    get() = when (this) {
        Direction.RIGHT -> 0f
        Direction.DOWN -> 90f
        Direction.LEFT -> 180f
        Direction.UP -> 270f
    }
