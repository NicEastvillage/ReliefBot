package tarehart.rlbot.steps.state

import rlbot.flat.DesiredGameStateT
import tarehart.rlbot.AgentOutput
import tarehart.rlbot.BotHouse
import tarehart.rlbot.TacticalBundle
import tarehart.rlbot.steps.StandardStep

class SetStateStep(private val gameState: DesiredGameStateT) : StandardStep() {
    override val situation = "Setting state"
    private var stateHasBeenSet = false

    override fun getOutput(bundle: TacticalBundle): AgentOutput? {
        if (stateHasBeenSet)
            return null

        BotHouse.rlbot.sendGameState(gameState)
        stateHasBeenSet = true
        return AgentOutput()
    }
}
