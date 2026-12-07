package tarehart.rlbot.hoops.tacticalstate

import rlbot.commons.render.Color
import rlbot.commons.render.Renderer
import tarehart.rlbot.BotHouse
import tarehart.rlbot.TacticalBundle
import tarehart.rlbot.planning.Plan
import tarehart.rlbot.quickchat.QuickChatManager
import tarehart.rlbot.rendering.RenderUtil

class IdleState(private val quickChatting: QuickChatManager) : TacticalState {

    val idleRenderer = Renderer(BotHouse.rlbot, "hoopsIdleRenderer")

    override fun muse(bundle: TacticalBundle): TacticalState {
        val situation = bundle.tacticalSituation
        val input = bundle.agentInput
        if (input.ballPosition.flatten().isZero) {
            return KickoffState(quickChatting)
        }

        idleRenderer.begin()
        RenderUtil.drawPath(idleRenderer, situation.ballPath.slices.map {
            it.space
        }, Color.WHITE)
        idleRenderer.end()
        return this
    }

    override fun urgentPlan(bundle: TacticalBundle, currentPlan: Plan?) : Plan?{
        return null
    }

    override fun newPlan(bundle: TacticalBundle) : Plan {
        // println("I don't know what to do, empty plan for me")
        return Plan()
    }
}