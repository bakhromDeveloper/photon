package uz.bakhrom.photon.domain.usecase

import uz.bakhrom.photon.domain.model.BeamTrace
import uz.bakhrom.photon.domain.model.Cell
import uz.bakhrom.photon.domain.model.Puzzle
import uz.bakhrom.photon.domain.service.BeamSimulator

class TraceBeamUseCase {
    operator fun invoke(puzzle: Puzzle, cells: List<Cell>): BeamTrace =
        BeamSimulator.trace(puzzle, cells)
}
