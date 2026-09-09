package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.BeamTrace
import app.bakhrom.photon.domain.model.Cell
import app.bakhrom.photon.domain.model.Puzzle
import app.bakhrom.photon.domain.service.BeamSimulator

class TraceBeamUseCase {
    operator fun invoke(puzzle: Puzzle, cells: List<Cell>): BeamTrace =
        BeamSimulator.trace(puzzle, cells)
}
