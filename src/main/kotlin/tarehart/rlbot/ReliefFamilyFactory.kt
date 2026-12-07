package tarehart.rlbot

import rlbot.commons.agents.Bot
import rlbot.commons.agents.BotFactory
import rlbot.commons.protocol.RLBotInterface
import rlbot.flat.FieldInfoT
import rlbot.flat.MatchConfigurationT
import tarehart.rlbot.bots.AdversityBot
import tarehart.rlbot.bots.AirBudBot
import tarehart.rlbot.bots.BaseBot
import tarehart.rlbot.bots.CarryBot
import tarehart.rlbot.bots.ReliefBot
import tarehart.rlbot.bots.TargetBot

object ReliefFamilyFactory : BotFactory {
    override fun create(
        rlbot: RLBotInterface?,
        index: Int,
        team: Int,
        name: String,
        agentId: String,
        matchConfig: MatchConfigurationT?,
        fieldInfo: FieldInfoT?
    ): Bot {

        val newBot: BaseBot

        if (name.startsWith("AdversityBot")) {
            newBot = AdversityBot(index, team, name)
        } else if (name.startsWith("Air Bud")) {
            newBot = AirBudBot(index, team, name)
        } else if (name.startsWith("TargetBot")) {
            newBot = TargetBot(index, team, name)
        } else if (name.startsWith("CarryBot")) {
            newBot = CarryBot(index, team, name)
        } else {
            newBot = ReliefBot(index, team, name)
        }

        // TODO East: Custom loadout color for relief

        BotHouse.registerBot(newBot)

        return newBot
    }
}