package tarehart.rlbot.bots

import rlbot.commons.desired.DesiredGameStateBuilder
import rlbot.flat.Vector3T
import tarehart.rlbot.AgentInput
import tarehart.rlbot.AgentOutput
import tarehart.rlbot.TacticalBundle
import tarehart.rlbot.hoops.HoopsZone
import tarehart.rlbot.intercept.strike.SideHitStrike
import tarehart.rlbot.math.vector.Vector3
import tarehart.rlbot.planning.Plan
import tarehart.rlbot.planning.SetPieces
import tarehart.rlbot.steps.blind.BlindStep
import tarehart.rlbot.steps.landing.LandGracefullyStep
import tarehart.rlbot.steps.state.ResetLoop
import tarehart.rlbot.steps.state.SetStateStep
import tarehart.rlbot.time.Duration
import kotlin.math.PI

class TargetBot(playerIndex: Int, team: Int, name: String) : BaseBot(playerIndex, team, name) {

    private val demolishTestLoop = ResetLoop(
        {
            DesiredGameStateBuilder(null)
                .ball(0) { it.locationX(5000f) }
                .car(0) {
                    it
                        .location(0f, -50f, 0f)
                        .velocity(0f, 10f, 0f)
                        .angularVelocity(0f, 0f, 0f)
                        .rotation(0f, Math.PI.toFloat() / 2, 0f)
                }
                .car(1) {
                    it
                        .location(30f, 40f, 0f)
                        .velocity(0f, 0f, 0f)
                        .angularVelocity(0f, 0f, 0f)
                        .rotation(0f, -Math.PI.toFloat() / 2, 0f)
                }
                .build()
        },
        Duration.ofSeconds(4.0)
    )

    private fun randomRotation() = ((Math.random() - 0.5) * Math.PI * 2).toFloat()

    private val orientationTestLoop = ResetLoop(
        {
            DesiredGameStateBuilder(null)
                .car(0) {
                    it
                        .location(35f, -50f, 30f)
                        .velocity(0f, 8f, 0f)
                        .angularVelocity(0f, 0f, 0f)
                        .rotation(randomRotation(), randomRotation(), randomRotation())
                }
                .build()
        },
        Duration.ofSeconds(3.0)
    )

    private fun randomSign() = if (Math.random() > 0.5) 1F else -1F
    private fun randomUniform(min: Float, max: Float) = (min + Math.random() * (max - min)).toFloat()

    private val CONVERSION = Vector3.PACKET_DISTANCE_TO_CLASSIC.toFloat()

    private fun vecFromClassic(x: Float, y: Float, z: Float): Vector3T = Vector3T().apply {
        this.x = -x * CONVERSION
        this.y = y * CONVERSION
        this.z = z * CONVERSION
    }

    private val aerialTestLoop = ResetLoop(
        {
            DesiredGameStateBuilder(null)
                .ball(0) {
                    val bsign = randomSign()
                    it
                        .location(
                            randomUniform(-3500F, -3000F) * bsign,
                            randomUniform(-500F, 500F),
                            randomUniform(150F, 500F)
                        )
                        .velocity(
                            randomUniform(1000F, 1500F) * bsign,
                            randomUniform(-500F, 500F),
                            randomUniform(1200F, 1500F)
                        )
                }
                .car(0) {
                    val csign = randomSign()
                    it
                        .location(
                            randomUniform(-1000f, 1000f),
                            randomUniform(-4500f, -4000f) * csign,
                            25f
                        )
                        .velocity(0F, 1000F * csign, 0F)
                        .angularVelocity(0F, 0F, 0F)
                        .rotation(0F, 0.5F * Math.PI.toFloat() * csign /* * csign */, 0F)
                }
                .build()
        },
        Duration.ofSeconds(5.0)
    )

    private val hoopKickoffLoop = ResetLoop({
        DesiredGameStateBuilder(null)
            .ball(0) {
                it
                    .location(0f, 0f, 98.34f)
                    .velocity(0f, 0f, 0f)
                    .angularVelocity(0f, 0f, 0f)
                    .rotation(0f, 0f, 0f)
            }
            .car(0) {
                val zone = HoopsZone.KICKOFF_BLUE_FORWARD_LEFT
                it
                    .location(vecFromClassic(zone.center.x, zone.center.y, zone.center.z))
                    .rotation(
                        0F,
                        (0.5F * Math.PI.toFloat() * if (zone.isBlueTeam) 1 else -1),
                        0F
                    )
                    .velocity(0F, 0F, 0F)
                    .angularVelocity(0F, 0F, 0F)
                    .boost(33.0F)
            }
            // Team member
            .car(1) {
                val zone = HoopsZone.KICKOFF_BLUE_FORWARD_RIGHT
                it
                    .location(vecFromClassic(zone.center.x, zone.center.y, zone.center.z))
                    .rotation(
                        0F,
                        (0.5F * Math.PI.toFloat() * if (zone.isBlueTeam) 1 else -1),
                        0F
                    )
                    .velocity(0F, 0F, 0F)
                    .angularVelocity(0F, 0F, 0F)
                    .boost(33.0F)
            }
            .car(2) {
                it.location(vecFromClassic(-50F, 0F, 0F))
            }
            .build()
    }, Duration.ofSeconds(3.5))

    private val carryLoop = ResetLoop({
        DesiredGameStateBuilder(null)
            .ball(0) {
                it
                    .location(vecFromClassic(50f, -90.013f, 2.9f))
                    .velocity(vecFromClassic(0f, 5f, 0f))
                    .angularVelocity(vecFromClassic(0f, 0f, 0f))
                    .rotation(0f, 0f, 0f)
            }
            .car(0) {
                it
                    .location(vecFromClassic(50f, -90f, 0.34f))
                    .velocity(vecFromClassic(0f, 5f, 0f))
                    .angularVelocity(vecFromClassic(0f, 0f, 0f))
                    .rotation(0f, (PI / 2).toFloat(), 0f)
                    .boost(33.0F)
            }
            .build()
    }, Duration.ofSeconds(30.0))

    override fun getOutput(input: AgentInput): AgentOutput {
        return runCarryBotTest(input)
    }

    private fun runCarryBotTest(input: AgentInput): AgentOutput {
        val carryBot = input.allCars[1 - input.playerIndex]
        val distance = input.ballPosition.flatten().distance(carryBot.position.flatten())
        if (carryLoop.getDurationSinceReset(input.time).seconds > 1 && distance > 3) {
            carryLoop.reset(input.time)
        } else {
            carryLoop.check(input.time)
        }
        return AgentOutput()
    }

    private fun runHoopsKickoffTest(input: AgentInput): AgentOutput {

        if (hoopKickoffLoop.check(input.time)) {
            currentPlan = Plan()
                .withStep(BlindStep(Duration.ofMillis(1000), AgentOutput()))
                .withStep(
                    SetStateStep(
                        DesiredGameStateBuilder(null)
                            .ball(0) {
                                it.velocity(vecFromClassic(0F, 0F, 20F))
                            }
                            .build()
                    )
                )

        }
        currentPlan?.let {
            if (it.isComplete()) {
                currentPlan = null
            } else {
                it.getOutput(TacticalBundle.dummy(input))?.let { return it }
            }
        }
        return AgentOutput()
    }

    var aerialTestCounter = 0
    var aerialSuccessCounter = 0
    var aerialCollisionThisTest = false
    var ballWasValidated = false

    // Aerial integration test, can ReliefBot smash the ball in the air, every time.
    // Follow up test would be, can ReliefBot hit the ball at a target, i.e a point on goal or at a wall.
    // But that can be another test for a later time.
    private fun runAerialTest(input: AgentInput): AgentOutput {
        val car = input.myCarData

        if (input.playerIndex == 0) {
            val timeSinceLastTouch = input.time.toMillis() - (input.latestBallTouch?.time?.toMillis() ?: 0)
            // Check if we have hit the ball
            if (!aerialCollisionThisTest && input.latestBallTouch?.playerIndex == input.playerIndex &&
                timeSinceLastTouch < 100
            ) {
                aerialCollisionThisTest = true
                if (ballWasValidated) {
                    if (input.ballPosition.z > 10F) {
                        aerialSuccessCounter++
                    }
                    aerialTestCounter++
                }
                ballWasValidated = false
                aerialTestLoop.reset(input.time) // Reset early because we hit the ball, good job
                print("Touch Success: ")
                print(aerialSuccessCounter)
                print("/")
                println(aerialTestCounter)
            } else if (timeSinceLastTouch > 200) {
                aerialCollisionThisTest = false
            }

            if (!ballWasValidated) { // If the ball doesn't reach a certain height I wont count this test
                if (input.ballPosition.z > 10F) {
                    println("Ball validated")
                    ballWasValidated = true
                }
            }

            if (aerialTestLoop.check(input.time)) {
                if (ballWasValidated) aerialTestCounter++
                aerialCollisionThisTest = false
                print("Touch Success: ")
                print(aerialSuccessCounter)
                print("/")
                println(aerialTestCounter)
            }

            if (Plan.activePlanKt(currentPlan) == null) {
                currentPlan = SetPieces.jumpSuperHigh(10.0)
            }

            currentPlan?.let {
                if (it.isComplete()) {
                    currentPlan = null
                } else {
                    it.getOutput(TacticalBundle.dummy(input))?.let { return it }
                }
            }
        }

        return AgentOutput()
    }

    private fun runOrientationTest(input: AgentInput): AgentOutput {
        val car = input.myCarData

        orientationTestLoop.check(input.time)

        /* BotHouse.rlbot.sendGameState(
                DesiredGameStateBuilder(null)
                        .car(0) {
                            it
                                .velocity(packetVector(0f, 0f, 0f))
                                .location(packetVector(35F, -50F, 30F))
                        }
                        .build()
        ) */

        if (Plan.activePlanKt(currentPlan) == null) {
            currentPlan = Plan().withStep(LandGracefullyStep(facingFn = LandGracefullyStep.FACE_MOTION))
        }

        currentPlan?.let {
            if (it.isComplete()) {
                currentPlan = null
            } else {
                it.getOutput(TacticalBundle.dummy(input))?.let { return it }
            }
        }

        return AgentOutput()
    }

    private fun runDemolitionTest(input: AgentInput): AgentOutput {
        if (!input.matchInfo.roundActive) {
            return AgentOutput()
        }

        demolishTestLoop.check(input.time)

        if (Plan.activePlanKt(currentPlan) == null) {
            val enemy = input.getTeamRoster(input.team.opposite())[0]
            val distance = input.myCarData.position.distance(enemy.position)

            if (distance < 50) {
                currentPlan = SideHitStrike.jumpSideFlip(false, Duration.ofSeconds(0.2), false)
                //currentPlan = SetPieces.frontFlip()
//                currentPlan = Plan().unstoppable()
//                        .withStep(BlindStep(Duration.ofMillis(200), AgentOutput().withJump()))
//                        .withStep(BlindStep(Duration.ofMillis(50), AgentOutput()))
//                        .withStep(BlindStep(Duration.ofMillis(500), AgentOutput().withJump()))
//                        .withStep(LandGracefullyStep(LandGracefullyStep.FACE_BALL))
            }

            return AgentOutput().withThrottle(1.0).withBoost()
        }

        return currentPlan?.getOutput(TacticalBundle.dummy(input)) ?: AgentOutput()
    }
}

