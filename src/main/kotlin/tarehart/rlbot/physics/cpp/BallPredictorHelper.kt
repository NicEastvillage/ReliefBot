package tarehart.rlbot.physics.cpp

import rlbot.flat.BallPredictionT
import tarehart.rlbot.math.BallSlice
import tarehart.rlbot.math.vector.Vector3
import tarehart.rlbot.physics.BallPath
import tarehart.rlbot.time.GameTime


object BallPredictorHelper {

    var latestRawBallPrediction: BallPredictionT? = null

    val EMPTY_PATH = BallPath(BallSlice(Vector3.ZERO, GameTime.zero(), Vector3.ZERO, Vector3.ZERO))

    fun predictPath(): BallPath {
        val raw = latestRawBallPrediction
        if (raw == null) {
            println("No ball prediction received. Cannot build BallPath!")
            return EMPTY_PATH
        }
        return BallPath(raw, endAtGoal = true)
    }
}
