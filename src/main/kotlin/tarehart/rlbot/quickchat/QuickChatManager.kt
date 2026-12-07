package tarehart.rlbot.quickchat

import rlbot.flat.MatchCommT
import tarehart.rlbot.BotHouse
import tarehart.rlbot.input.Chronometer
import tarehart.rlbot.time.GameTime

class QuickChatManager(private val playerIndex: Int, private val team: Int) {

    val latestTeamMessages = HashMap<Int, QuickChatRecord>()

    fun process(message: MatchCommT) {
        // Ignore other teams and self
        if (message.team.toInt() != team || message.index.toInt() == playerIndex) return

        // Do we understand this message?
        val quickChat = QuickChatValues.fromString(message.display) ?: return

        latestTeamMessages[message.index.toInt()] = QuickChatRecord(quickChat, chronometer.gameTime)
    }

    fun send(chatSelection: QuickChatValues, teamOnly: Boolean = true) {
        val message = MatchCommT().apply {
            this.index = playerIndex.toLong()
            this.display = chatSelection.displayMsg
            this.content = IntArray(0)
            this.team = team
            this.teamOnly = teamOnly
        }
        BotHouse.rlbot.sendMatchComm(message)
        distributeInternally(message)
    }

    fun hasLatestChatFromTeammate(chatSelection: QuickChatValues, moreRecentlyThan: GameTime): Boolean {
        for (chat in latestTeamMessages.values) {
            if (chat.time.isAfter(moreRecentlyThan) && chat.quickChat == chatSelection) {
                return true
            }
        }
        return false
    }

    companion object {

        val chronometer = Chronometer()
        private val allManagers = mutableListOf<QuickChatManager>()

        private fun distributeInternally(message: MatchCommT) {
            for (mgr in allManagers) {
                mgr.process(message)
            }
        }
    }
}
