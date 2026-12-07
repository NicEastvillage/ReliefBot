package tarehart.rlbot.steps.state

import rlbot.flat.FloatT
import rlbot.flat.Vector3PartialT
import tarehart.rlbot.math.vector.Vector3

class StateVector(x: Number? = null, y: Number? = null, z:Number? = null): Vector3PartialT() {

    init {
        this.x = if (x != null) FloatT().apply { `val` = x.toFloat().times(-CONVERSION) } else null
        this.y = if (y != null) FloatT().apply { `val` = y.toFloat().times(CONVERSION) } else null
        this.z = if (z != null) FloatT().apply { `val` = z.toFloat().times(CONVERSION) } else null
    }

    companion object {
        val CONVERSION = Vector3.PACKET_DISTANCE_TO_CLASSIC.toFloat()
        val ZERO = StateVector(0, 0, 0)
    }
}
