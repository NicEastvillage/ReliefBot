package tarehart.rlbot.bots

import tarehart.rlbot.AgentInput
import tarehart.rlbot.tactics.TacticsAdvisor
import java.net.URI

class AdversityBot(team: Team, playerIndex: Int, matchcommsUrl: URI?) : TacticalBot(team, playerIndex, matchcommsUrl) {
    override fun getNewTacticsAdvisor(input: AgentInput): TacticsAdvisor {
        return AdversityBotTacticsAdvisor(input)
    }
}
