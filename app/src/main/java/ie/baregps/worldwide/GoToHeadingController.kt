package ie.baregps.worldwide

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.view.WindowManager
import kotlin.math.PI

class GoToHeadingController(
    context: Context,
    private val smoothingFactor: () -> Double,
    private val onHeadingChanged: () -> Unit,
) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val acceleration = FloatArray(3)
    private val magneticField = FloatArray(3)
    private var hasAcceleration = false
    private var hasMagneticField = false
    private var running = false

    var headingDegrees: Double? = null
        private set

    val compassAvailable: Boolean
        get() = rotationVector != null || (accelerometer != null && magnetometer != null)

    fun start() {
        if (running || !compassAvailable) return
        running = when {
            rotationVector != null ->
                sensorManager.registerListener(this, rotationVector, SensorManager.SENSOR_DELAY_UI)
            accelerometer != null && magnetometer != null -> {
                val accelerometerRegistered =
                    sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
                val magnetometerRegistered =
                    sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI)
                accelerometerRegistered && magnetometerRegistered
            }
            else -> false
        }
        if (!running) sensorManager.unregisterListener(this)
    }

    fun stop() {
        if (!running) return
        sensorManager.unregisterListener(this)
        running = false
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rotation = FloatArray(9)
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> SensorManager.getRotationMatrixFromVector(rotation, event.values)
            Sensor.TYPE_ACCELEROMETER -> {
                event.values.copyInto(acceleration, endIndex = 3)
                hasAcceleration = true
                if (!rotationMatrix(rotation)) return
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                event.values.copyInto(magneticField, endIndex = 3)
                hasMagneticField = true
                if (!rotationMatrix(rotation)) return
            }
            else -> return
        }

        val adjusted = FloatArray(9)
        val (axisX, axisY) = displayAxes()
        SensorManager.remapCoordinateSystem(rotation, axisX, axisY, adjusted)
        val orientation = FloatArray(3)
        SensorManager.getOrientation(adjusted, orientation)
        val rawHeading = orientation[0].toDouble() * 180.0 / PI
        headingDegrees = GoToNavigation.smoothedHeading(headingDegrees, rawHeading, smoothingFactor())
        onHeadingChanged()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun rotationMatrix(result: FloatArray): Boolean =
        hasAcceleration && hasMagneticField && SensorManager.getRotationMatrix(result, null, acceleration, magneticField)

    @Suppress("DEPRECATION")
    private fun displayAxes(): Pair<Int, Int> = when (windowManager.defaultDisplay.rotation) {
        Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
        Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
        Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
        else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
    }
}
