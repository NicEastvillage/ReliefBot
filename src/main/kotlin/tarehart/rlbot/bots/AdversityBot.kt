package tarehart.rlbot.bots

import tarehart.rlbot.AgentInput
import tarehart.rlbot.tactics.TacticsAdvisor

class AdversityBot(playerIndex: Int, team: Int, name: String) : TacticalBot(playerIndex, team, name) {
    override fun getNewTacticsAdvisor(input: AgentInput): TacticsAdvisor {
        return AdversityBotTacticsAdvisor(quickChatting)
    }
}
