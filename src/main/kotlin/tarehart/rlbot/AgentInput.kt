package tarehart.rlbot

import rlbot.commons.render.Renderer
import rlbot.flat.AirState
import rlbot.flat.GamePacketT
import rlbot.flat.MatchInfoT
import rlbot.flat.MatchPhase
import rlbot.flat.PlayerInfoT
import tarehart.rlbot.bots.BaseBot
import tarehart.rlbot.bots.Team
import tarehart.rlbot.input.*
import tarehart.rlbot.math.vector.Vector3
import tarehart.rlbot.math.vector.Vector3.Companion.PACKET_DISTANCE_TO_CLASSIC
import tarehart.rlbot.routing.BoostAdvisor
import tarehart.rlbot.time.Duration
import tarehart.rlbot.time.GameTime
import java.lang.Math.cos
import java.lang.Math.sin

class AgentInput(
    request: GamePacketT,
    val playerIndex: Int,
    chronometer: Chronometer,
    frameCount: Long,
    val bot: BaseBot) {

    val allCars: List<CarData>
    val blueCars: List<CarData>
    val orangeCars: List<CarData>
    private val ourCar: CarData

    val blueScore: Int
    val orangeScore: Int
//    private val blueDemo: Int
//    private val orangeDemo: Int
    val ballPosition: Vector3
    val ballVelocity: Vector3
    val team: Team
    val ballSpin: Vector3
    var time: GameTime
    val matchInfo: MatchInfo
    val latestBallTouch: BallTouch?

    // We can do an unprotected get here because the car corresponding to our own color
    // will always be present because it's us.
    val myCarData: CarData
        get() = ourCar

    init {
        this.matchInfo = getMatchInfo(request.matchInfo)

        val ballPhysics = request.balls[0].physics

        // Flip the x-axis, same as all our other vector handling.
        // According to the game, when the spin vector is pointed at you, the ball is spinning clockwise.
        // However, we will invert this concept because the ode4j physics engine disagrees.
        this.ballSpin = Vector3.fromFlat(ballPhysics.angularVelocity)

        ballPosition = Vector3.fromFlat(ballPhysics.location)
        ballVelocity = Vector3.fromFlat(ballPhysics.velocity)

        chronometer.readInput(request.matchInfo.secondsElapsed.toDouble())
        time = chronometer.gameTime

        allCars = ArrayList(request.players.size)
        for (i in 0 until request.players.size) {
            allCars.add(convert(request.players[i], i, frameCount, bot.renderer))
        }

        val self = allCars[playerIndex]

        this.team = self.team

//        val blueCarInput = if (this.team == Team.BLUE) self else getSomeCar(allCars, Team.BLUE)
//        val orangeCarInput = if (this.team == Team.ORANGE) self else getSomeCar(allCars, Team.ORANGE)
//
        blueScore = request.teams[0].score.toInt()
        orangeScore = request.teams[1].score.toInt()
//        blueDemo = blueCarInput?.scoreInfo?.demolitions ?: 0
//        orangeDemo = orangeCarInput?.scoreInfo?.demolitions ?: 0


        blueCars = allCars.filter { it.team == Team.BLUE }
        orangeCars = allCars.filter { it.team == Team.ORANGE }

        val ourTeam = getTeamRoster(this.team)
        ourCar = ourTeam.first { it.playerIndex == playerIndex }

        BoostAdvisor.loadGameTickPacket(request, time)

        this.latestBallTouch = getLatestBallTouch(request)
    }

    fun getTeamRoster(team: Team): List<CarData> {
        return if (team == Team.BLUE) blueCars else orangeCars
    }

    fun getTeamScore(team: Team): Int {
        return if (team == Team.BLUE) blueScore else orangeScore
    }

    //returns every car in the current match except the one provided
    fun getAllOtherCars(indexFilter: Int): List<CarData> {
        return allCars.filter { it.playerIndex != indexFilter }
    }

    private fun getLatestBallTouch(request: GamePacketT): BallTouch? {

        val latestToucher = request.players.maxBy { p -> p.latestTouch?.gameSeconds ?: 0f }

        if (latestToucher != null && latestToucher.latestTouch != null) {
            val touch = latestToucher.latestTouch
            val ballTouch = BallTouch(
                team = teamFromLong(latestToucher.team),
                playerIndex = request.players.indexOf(latestToucher),
                time = GameTime.fromGameSeconds(latestToucher.latestTouch.gameSeconds),
                position = Vector3.fromFlat(touch.location),
                normal = Vector3(-touch.normal.x, touch.normal.y, touch.normal.z),
            )
            return ballTouch
        }

        return null
    }

    private fun getMatchInfo(info: MatchInfoT): MatchInfo {
        return MatchInfo(
                matchEnded = info.matchPhase == MatchPhase.Ended,
                overTime = info.isOvertime,
                roundActive = info.matchPhase == MatchPhase.Active,
                timeRemaining = Duration.ofSeconds(info.gameTimeRemaining.toDouble()),
                isKickoffPause = info.matchPhase == MatchPhase.Kickoff,
        )
    }

    private fun convert(playerInfo: PlayerInfoT, index: Int, frameCount: Long, renderer: Renderer): CarData {
        val orientation = convert(
                playerInfo.physics.rotation.pitch.toDouble(),
                playerInfo.physics.rotation.yaw.toDouble(),
                playerInfo.physics.rotation.roll.toDouble())

        val flatAngularVel = playerInfo.physics.angularVelocity

        // Multiply y and z by -1 to achieve a right handed coordinate system
        val angularVel = Vector3(flatAngularVel.x.toDouble(), -flatAngularVel.y.toDouble(), -flatAngularVel.z.toDouble())

        val spinNew = CarSpin(angularVel, orientation.matrix)

        val carHitbox = CarHitbox(
                playerInfo.hitbox.width / PACKET_DISTANCE_TO_CLASSIC,
                playerInfo.hitbox.length / PACKET_DISTANCE_TO_CLASSIC,
                playerInfo.hitbox.height / PACKET_DISTANCE_TO_CLASSIC,
                Vector3(
                        playerInfo.hitboxOffset.x / PACKET_DISTANCE_TO_CLASSIC,
                        0,
                        playerInfo.hitboxOffset.z / PACKET_DISTANCE_TO_CLASSIC)
        )

        return CarData(
                position = Vector3.fromFlat(playerInfo.physics.location),
                velocity = Vector3.fromFlat(playerInfo.physics.velocity),
                orientation = orientation,
                spin = spinNew,
                boost = playerInfo.boost,
                isSupersonic = playerInfo.isSupersonic,
                hasWheelContact = playerInfo.airState == AirState.OnGround,
                team = teamFromLong(playerInfo.team),
                playerIndex = index,
                time = time,
                frameCount = frameCount,
                isDemolished = playerInfo.demolishedTimeout > 0f,
                name = playerInfo.name,
                renderer = renderer,
                isBot = playerInfo.isBot,
                hitbox = carHitbox
        )
    }

    private fun convert(pitch: Double, yaw: Double, roll: Double): CarOrientation {

        val CP = cos(pitch)
        val SP = sin(pitch)
        val CY = cos(yaw)
        val SY = sin(yaw)
        val CR = cos(roll)
        val SR = sin(roll)

        val noseX = CP * CY * -1 // Multiply by -1 here to achieve a right handed coordinate system
        val noseY = CP * SY
        val noseZ = SP

        val roofX = (-CR * CY * SP - SR * SY) * -1 // Multiply by -1 here to achieve a right handed coordinate system
        val roofY = -CR * SY * SP + SR * CY
        val roofZ = CP * CR

        return CarOrientation(noseVector = Vector3(noseX, noseY, noseZ), roofVector = Vector3(roofX, roofY, roofZ))
    }

    companion object {
        fun teamFromLong(team: Long): Team {
            return if (team == 0L) Team.BLUE else Team.ORANGE
        }
    }
}
