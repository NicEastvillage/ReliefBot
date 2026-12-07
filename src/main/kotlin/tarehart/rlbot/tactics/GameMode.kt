package tarehart.rlbot.tactics

import rlbot.flat.MatchConfigurationT


enum class GameMode {
    SOCCER,
    DROPSHOT,
    HOOPS,
    SPIKE_RUSH,
    HEATSEEKER,
    GRIDIRON
}

object GameModeSniffer {

    private var gameMode: GameMode? = null

    fun initialize(config: MatchConfigurationT) {
        val mode = config.gameMode

        gameMode = if (mode == rlbot.flat.GameMode.Dropshot) {
            GameMode.DROPSHOT
        } else if (mode == rlbot.flat.GameMode.Hoops) {
            GameMode.HOOPS
        } else if (mode == rlbot.flat.GameMode.Heatseeker){
            GameMode.HEATSEEKER
        } else if (mode.toInt() == 6) {
            GameMode.GRIDIRON
        } else if (config.mutators.rumble == rlbot.flat.RumbleMutator.SpikeRush) {
            GameMode.SPIKE_RUSH
        } else {
            GameMode.SOCCER
        }
    }

    fun getGameMode(): GameMode {
        return gameMode ?: GameMode.SOCCER
    }
}
