package tarehart.rlbot

import rlbot.commons.agents.BotManager
import rlbot.commons.protocol.RLBotInterface
import tarehart.rlbot.physics.cpp.BallPredictorHelper
import tarehart.rlbot.quickchat.QuickChatManager
import tarehart.rlbot.routing.BoostAdvisor
import tarehart.rlbot.tactics.GameModeSniffer

class MyBotManager(
    rlbot: RLBotInterface,
) : BotManager(rlbot, "tarehart/reliefbot", ReliefFamilyFactory) {

    override fun initialize() {
        GameModeSniffer.initialize(matchConfig)
        BoostAdvisor.initialize(fieldInfo)
        super.initialize()
    }

    override fun processPacket() {
        QuickChatManager.chronometer.readInput(latestGamePacket.matchInfo.secondsElapsed.toDouble())
        BallPredictorHelper.latestRawBallPrediction = latestBallPrediction
        super.processPacket()
    }
}