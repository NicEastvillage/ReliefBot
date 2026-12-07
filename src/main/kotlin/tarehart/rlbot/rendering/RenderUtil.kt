package tarehart.rlbot.rendering

import rlbot.commons.render.Color
import rlbot.commons.render.Renderer
import tarehart.rlbot.input.CarData
import tarehart.rlbot.math.BallSlice
import tarehart.rlbot.math.Circle
import tarehart.rlbot.math.Plane
import tarehart.rlbot.math.VectorUtil
import tarehart.rlbot.math.vector.Vector2
import tarehart.rlbot.math.vector.Vector3
import tarehart.rlbot.physics.BallPath
import tarehart.rlbot.physics.DistancePlot
import tarehart.rlbot.time.Duration
import tarehart.rlbot.time.GameTime
import tarehart.rlbot.ui.DisplayFlags
import java.util.*
import kotlin.math.max
import kotlin.math.min


object RenderUtil {
    val STANDARD_BALL_PATH_COLOR: Color = Color.YELLOW

    fun drawSquare(renderer: Renderer, plane: Plane, extent: Number, color: Color) {

        val crosser = if (plane.normal.x == 0F && plane.normal.y == 0F) Vector3(1.0, 0.0, 0.0) else Vector3.UP
        val majorAxisNormalized = plane.normal.crossProduct(crosser)
        val minorAxis = plane.normal.crossProduct(majorAxisNormalized).scaled(extent.toFloat())
        val majorAxis = majorAxisNormalized.scaled(extent.toFloat())

        val p1 = (plane.position + majorAxis + minorAxis).toPacket()
        val p2 = (plane.position + majorAxis - minorAxis).toPacket()
        val p3 = (plane.position - majorAxis - minorAxis).toPacket()
        val p4 = (plane.position - majorAxis + minorAxis).toPacket()

        renderer.drawLine3D(p1, p2, color)
        renderer.drawLine3D(p2, p3, color)
        renderer.drawLine3D(p3, p4, color)
        renderer.drawLine3D(p4, p1, color)
    }

    fun drawImpact(renderer: Renderer, tipPosition: Vector3, force: Vector3, color: Color) {

        val extent = force.magnitude() / 8
        val crosser = if (force.x == 0F && force.y == 0F) Vector3(1.0, 0.0, 0.0) else Vector3.UP
        val forceNormal = force.normaliseCopy()
        val majorAxisNormalized = forceNormal.crossProduct(crosser)
        val minorAxis = forceNormal.crossProduct(majorAxisNormalized).scaled(extent)
        val majorAxis = majorAxisNormalized.scaled(extent)

        val p1 = (tipPosition - force + majorAxis + minorAxis).toPacket()
        val p2 = (tipPosition - force + majorAxis - minorAxis).toPacket()
        val p3 = (tipPosition - force - majorAxis - minorAxis).toPacket()
        val p4 = (tipPosition - force - majorAxis + minorAxis).toPacket()
        val tipPositionP = tipPosition.toPacket()

        renderer.drawLine3D(p1, tipPositionP, color)
        renderer.drawLine3D(p2, tipPositionP, color)
        renderer.drawLine3D(p3, tipPositionP, color)
        renderer.drawLine3D(p4, tipPositionP, color)
    }

    fun drawBallPath(renderer: Renderer, ballPath: BallPath, endTime: GameTime, color: Color, step: Int = 1) {
        if (DisplayFlags[DisplayFlags.BALL_PATH] == 1) {
            var prevSlice = ballPath.startPoint
            var slice: BallSlice
            var i = step
            while (prevSlice.time < endTime && i < ballPath.slices.size) {
                slice = ballPath.slices[i]

                renderer.drawLine3D(prevSlice.space.toPacket(), slice.space.toPacket(), color)
                i += step
                prevSlice = slice
            }
        }
    }

    fun drawPath(renderer: Renderer, points: List<Vector3>, color: Color, step: Int = 1) {
        if (points.size < 2) {
            return
        }

        if(DisplayFlags[DisplayFlags.CAR_PATH] == 1) {
            for (i in step until points.size step step) {
                renderer.drawLine3D(points[i - step].toPacket(), points[i].toPacket(), color)
            }
        }
    }

    fun drawSphere(renderer: Renderer, position: Vector3, radius: Number, color: Color) {
        val x = Vector3(radius, 0.0, 0.0)
        val y = Vector3(0.0, radius, 0.0)
        val z = Vector3(0.0, 0.0, radius)

        val diag = Vector3(1.0, 1.0, 1.0).scaledToMagnitude(radius).x
        val d1 = Vector3(diag, diag, diag)
        val d2 = Vector3(-diag, diag, diag)
        val d3 = Vector3(-diag, -diag, diag)
        val d4 = Vector3(-diag, diag, -diag)

        renderer.drawLine3D((position - x).toPacket(), (position + x).toPacket(), color)
        renderer.drawLine3D((position - y).toPacket(), (position + y).toPacket(), color)
        renderer.drawLine3D((position - z).toPacket(), (position + z).toPacket(), color)
        renderer.drawLine3D((position - d1).toPacket(), (position + d1).toPacket(), color)
        renderer.drawLine3D((position - d2).toPacket(), (position + d2).toPacket(), color)
        renderer.drawLine3D((position - d3).toPacket(), (position + d3).toPacket(), color)
        renderer.drawLine3D((position - d4).toPacket(), (position + d4).toPacket(), color)
    }

    fun drawCircle(renderer: Renderer, circle: Circle, height: Number, color: Color) {
        return drawRadarChart(renderer, circle.center, 16, height, color) { circle.radius }
    }

    fun drawRadarChart(renderer: Renderer, center: Vector2, numSegments: Int, height: Number, color: Color, radiusFunction: (Number) -> Float) {
        var radians = 0.0
        var cursor = Vector2(max(0.001F, radiusFunction(radians)), 0.0)
        val increment = 2 * Math.PI.toFloat() / numSegments

        while (radians < Math.PI * 2) {
            radians += increment
            val nextCursor = VectorUtil.rotateVector(cursor, increment).scaledToMagnitude(max(0.001F, radiusFunction(radians)))

            val current = center + cursor
            val next = center + nextCursor
            if (!(current - next).isZero) {
                renderer.drawLine3D(current.withZ(height).toPacket(), next.withZ(height).toPacket(), color)
            }
            cursor = nextCursor
        }
    }

    fun drawSphereOfInfluence(car: CarData, distancePlot: DistancePlot, duration: Duration) {
        drawRadarChart(car.renderer, car.position.flatten(), 64, car.position.z, Color.GREEN) {
            val direction = VectorUtil.rotateVector(Vector2(1, 0), it.toFloat())
            distancePlot.getMaximumRange(car, direction.withZ(0), duration) ?: 0F
        }
    }

    fun drawSphereSlice(renderer: Renderer, center: Vector3, radius: Float, sliceHeight: Float, color: Color) {

        val slice = Circle.getCircleFromSphereSlice(center, radius, sliceHeight) ?: return

        var cursor = Vector2(slice.radius, 0.0)
        var radians = 0.0
        val flatCenter = center.flatten()

        while (radians < Math.PI * 2) {
            radians += Math.PI / 8
            val nextCursor = VectorUtil.rotateVector(cursor, Math.PI.toFloat() / 8)
            renderer.drawLine3D((flatCenter + cursor).withZ(sliceHeight).toPacket(), (flatCenter + nextCursor).withZ(sliceHeight).toPacket(), color)
            cursor = nextCursor
        }
    }

    private val RAND = Random()

    fun randomColor(): Color {
        return Color.fromHSV(RAND.nextFloat(), 1F, 0.7F, 255)
    }

    private val RAINBOW_COLORS = listOf(Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.PURPLE)
    fun rainbowColor(index: Int): Color {
        return RAINBOW_COLORS[index % RAINBOW_COLORS.size]
    }

}
