package tarehart.rlbot.bots

import rlbot.commons.agents.Bot
import rlbot.commons.render.Color
import rlbot.commons.render.Renderer
import rlbot.flat.BallPredictionT
import rlbot.flat.GamePacketT
import rlbot.flat.MatchCommT
import rlbot.flat.PlayerLoadoutT
import tarehart.rlbot.AgentInput
import tarehart.rlbot.AgentOutput
import tarehart.rlbot.BotHouse
import tarehart.rlbot.input.Chronometer
import tarehart.rlbot.math.vector.Vector3
import tarehart.rlbot.physics.ArenaModel
import tarehart.rlbot.planning.GoalUtil
import tarehart.rlbot.planning.Plan
import tarehart.rlbot.planning.Posture
import tarehart.rlbot.planning.ZonePlan
import tarehart.rlbot.quickchat.QuickChatManager
import tarehart.rlbot.steps.WaitForActive
import tarehart.rlbot.tactics.GameMode
import tarehart.rlbot.tactics.GameModeSniffer
import tarehart.rlbot.tuning.BotLog
import tarehart.rlbot.ui.DisplayFlags
import tarehart.rlbot.ui.ScreenResolution
import java.time.Instant
import javax.swing.ButtonGroup
import javax.swing.JMenu
import javax.swing.JMenuBar
import javax.swing.JRadioButtonMenuItem


abstract class BaseBot(
    val playerIndex: Int,
    val team: Int,
    val name: String
)
    : Bot
{
    internal var currentPlan: Plan? = null
    private var previousPlan: Plan? = null
    internal var currentZonePlan: ZonePlan? = null
    private var previousSituation: String? = null
    internal var previousZonePlan: ZonePlan? = null

    private val chronometer = Chronometer()
    private var frameCount: Long = 0
    private var previousTime = Instant.now()
    private val planRenderer = Renderer(BotHouse.rlbot, "baseBotPlanRenderer$playerIndex")
    private var isGameModeInitialized = false
    internal val quickChatting = QuickChatManager(playerIndex, team)
    internal val renderer = Renderer(BotHouse.rlbot, "baseBotDefaultRenderer$playerIndex")

    var debugMode: Boolean = false
        get() = BotHouse.debugMode
    open var loaded = false
        get() = isGameModeInitialized
//    private val runningAverage = RunningAverage()


    private fun createMenuBar() : JMenuBar {
        val menuBar = JMenuBar()
        val menu = JMenu("View")
        val group = ButtonGroup()

        val defaultViewOption = JRadioButtonMenuItem("Default")
        defaultViewOption.isSelected = true
        group.add(defaultViewOption)
        menu.add(defaultViewOption)

        val performanceViewOption = JRadioButtonMenuItem("Performance")
        group.add(performanceViewOption)
        menu.add(performanceViewOption)

        menuBar.add(menu)
        return menuBar
    }

    override fun getInitialLoadout(): PlayerLoadoutT? {
        return null // Use default from loadout.toml
    }

    override fun onRetire() {
        BotHouse.unregisterBot(this)
    }

    override fun onMatchCommReceived(comm: MatchCommT?) {
        quickChatting.process(comm!!)
    }

    override fun getOutput(request: GamePacketT?, ballPrediction: BallPredictionT?): AgentOutput {

        val timeBefore = Instant.now()

        request ?: return AgentOutput()

        try {
            // Do nothing if we know nothing about our car
            if (request.players.size <= playerIndex || request.balls.size == 0) {
                return AgentOutput()
            }

            if (!isGameModeInitialized) {
                initializeGameMode()
                isGameModeInitialized = true
            }

            ArenaModel.GRAVITY = -request.matchInfo.worldGravityZ / Vector3.PACKET_DISTANCE_TO_CLASSIC

            val translatedInput = AgentInput(request, playerIndex, chronometer, frameCount++, this)
            val output = processInput(translatedInput)

            val elapsedMillis = java.time.Duration.between(timeBefore, Instant.now()).toMillis()
            if (elapsedMillis > 10) {
                BotLog.println("SLOW FRAME took $elapsedMillis ms!", playerIndex)
            }
//            runningAverage.takeSample(elapsedMillis.toDouble())
//            if (frameCount.rem(100) == 0L) {
//                BotLog.println("Average frame time: %.2fms".format(runningAverage.average), playerIndex)
//            }

            if (BotHouse.disableDriving) {
                return AgentOutput()
            }
            return output
        } catch (e: Exception) {
            e.printStackTrace()
            return AgentOutput()
        }
    }

    private fun initializeGameMode() {
        synchronized(lock) {
            val gameMode = GameModeSniffer.getGameMode()

            if (gameMode == GameMode.SOCCER) {
                ArenaModel.setSoccerWalls()
            } else if (gameMode == GameMode.DROPSHOT) {
                ArenaModel.setDropshotWalls()
            } else if (gameMode == GameMode.HOOPS) {
                ArenaModel.setHoopsWalls()
                GoalUtil.setHoopsGoals()
            }
        }
    }

    fun processInput(input: AgentInput): AgentOutput {
        BotLog.setTimeStamp(input.time)
        val output: AgentOutput

        if (input.matchInfo.matchEnded || input.myCarData.isDemolished) {
            currentPlan = Plan(Posture.MENU).withStep(WaitForActive())
            output = AgentOutput()
        } else {
            output = getOutput(input)
        }

        val posture = currentPlan?.posture ?: Posture.NEUTRAL
        val situation = currentPlan?.situation ?: ""
        if (situation != previousSituation) {
            BotLog.println("[Sitch] $situation", input.playerIndex)

            if (debugMode) {
                planRenderer.begin()

                if (DisplayFlags[DisplayFlags.DETAILED_PLAN] == 1) {
                    planRenderer.drawText2D(situation, 3f, 3f + 15 * playerIndex, 1f, Color.WHITE)
                }

                if (DisplayFlags[DisplayFlags.SIMPLE_PLAN] == 1) {
                    val screenX = ScreenResolution.getX()
                    val screenY = ScreenResolution.getY()
                    val postureColor = posture.color
                    planRenderer.drawText2D(posture.name, 0.3f * screenX, 0.65f * screenY + 15 * playerIndex, 1f, postureColor)
                }

                planRenderer.end()
            }
        }
        previousSituation = situation
        previousPlan = currentPlan

        return output
    }

    protected abstract fun getOutput(input: AgentInput): AgentOutput

    protected open fun roundInLimbo(input: AgentInput) { }

    companion object {
        val lock = Object()
    }
}
