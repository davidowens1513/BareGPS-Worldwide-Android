package ie.baregps.worldwide

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.location.LocationCompat
import org.json.JSONObject
import java.io.File

class RecordingForegroundService : Service() {
    private val healthHandler = Handler(Looper.getMainLooper())
    private val healthCheck = object : Runnable {
        override fun run() {
            if (!recordingPreferences(this@RecordingForegroundService).getBoolean(PREF_IS_RECORDING_ACTIVE, false)) return
            val permissionGranted = ContextCompat.checkSelfPermission(
                this@RecordingForegroundService,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
            val gpsEnabled = runCatching {
                (getSystemService(Context.LOCATION_SERVICE) as LocationManager)
                    .isProviderEnabled(LocationManager.GPS_PROVIDER)
            }.getOrDefault(false)
            when {
                !permissionGranted -> interruptRecording("Location permission was removed while GPX recording was active.")
                !gpsEnabled -> interruptRecording("GPS/location was switched off while GPX recording was active.")
                else -> healthHandler.postDelayed(this, HEALTH_CHECK_INTERVAL_MILLIS)
            }
        }
    }
    private var locationListener: LocationListener? = null
    private var recordingEngine: RecordingEngine? = null
    private var recordingStartedAtMillis = 0L
    private var minimumDistanceMeters = 8f
    private var maximumSamplingIntervalMillis = 6_000L
    private var minimumTimedSampleDistanceMeters = 3f

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val command = intent ?: restoredStartIntent()
        when (command?.action) {
            ACTION_START -> startRecording(command)
            ACTION_STOP -> stopRecording(stopService = true)
            ACTION_INTERRUPT -> interruptRecording(
                command.getStringExtra(EXTRA_INTERRUPTION_REASON)
                    ?: "Android interrupted GPX recording.",
            )
            ACTION_DISCARD -> {
                stopRecording(stopService = true)
                activeRecordingFile(this).delete()
                recordingDiagnosticsFile(this).delete()
                setRecordingActive(this, false)
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        stopRecording(stopService = false)
        super.onDestroy()
    }

    private fun startRecording(intent: Intent) {
        minimumDistanceMeters = intent.getFloatExtra(EXTRA_MINIMUM_DISTANCE_METERS, 8f)
        maximumSamplingIntervalMillis = intent.getLongExtra(EXTRA_MAXIMUM_SAMPLING_INTERVAL_MILLIS, 6_000L)
        minimumTimedSampleDistanceMeters = intent.getFloatExtra(EXTRA_MINIMUM_TIMED_SAMPLE_DISTANCE_METERS, 3f)
        saveRecordingPolicy(this, minimumDistanceMeters, maximumSamplingIntervalMillis, minimumTimedSampleDistanceMeters)

        if (intent.getBooleanExtra(EXTRA_RESET, false)) {
            activeRecordingFile(this).delete()
            recordingDiagnosticsFile(this).delete()
            recordingStartedAtMillis = System.currentTimeMillis()
        } else {
            recordingStartedAtMillis = System.currentTimeMillis()
        }
        recordingEngine = RecordingEngine(
            quality = TrackRecordingQuality.fromPolicy(
                minimumDistanceMeters = minimumDistanceMeters,
                maximumSamplingIntervalMillis = maximumSamplingIntervalMillis,
                minimumTimedSampleDistanceMeters = minimumTimedSampleDistanceMeters,
            ),
            initialSegments = readRecordedSegments(this),
            recordingStartedAtMillis = recordingStartedAtMillis,
        )

        createRecordingChannel()
        startForeground(NOTIFICATION_ID, recordingNotification())
        setRecordingActive(this, true)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            interruptRecording("Location permission is required to continue GPX recording.")
            return
        }

        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val isGpsProviderEnabled = runCatching {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        }.getOrDefault(false)

        if (!isGpsProviderEnabled) {
            interruptRecording("GPS/location is switched off, so GPX recording was stopped.")
            return
        }

        if (locationListener == null) {
            locationListener = LocationListener { location -> recordLocation(location) }
        }

        val listener = locationListener ?: return
        runCatching {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                maximumSamplingIntervalMillis,
                0f,
                listener,
            )
        }.onSuccess {
            healthHandler.removeCallbacks(healthCheck)
            healthHandler.postDelayed(healthCheck, HEALTH_CHECK_INTERVAL_MILLIS)
        }.onFailure {
            interruptRecording("Android could not continue receiving GPS locations.")
        }
    }

    private fun interruptRecording(reason: String) {
        storeInterruptionReason(this, reason)
        stopRecording(stopService = true)
        sendBroadcast(Intent(ACTION_RECORDING_INTERRUPTED).setPackage(packageName))
    }

    private fun stopRecording(stopService: Boolean) {
        healthHandler.removeCallbacks(healthCheck)
        val listener = locationListener
        if (listener != null) {
            val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            runCatching { locationManager.removeUpdates(listener) }
        }
        locationListener = null
        recordingEngine = null
        if (stopService) {
            setRecordingActive(this, false)
            stopForeground(STOP_FOREGROUND_REMOVE)
            getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
            stopSelf()
        }
    }

    private fun restoredStartIntent(): Intent? {
        clearStaleActiveRecordingIfNeeded(this)
        if (!shouldRestoreActiveRecording(this)) return null
        val prefs = recordingPreferences(this)
        return Intent(this, RecordingForegroundService::class.java).apply {
            action = ACTION_START
            putExtra(EXTRA_RESET, false)
            putExtra(EXTRA_MINIMUM_DISTANCE_METERS, prefs.getFloat(PREF_MINIMUM_DISTANCE_METERS, 8f))
            putExtra(EXTRA_MAXIMUM_SAMPLING_INTERVAL_MILLIS, prefs.getLong(PREF_MAXIMUM_SAMPLING_INTERVAL_MILLIS, 6_000L))
            putExtra(EXTRA_MINIMUM_TIMED_SAMPLE_DISTANCE_METERS, prefs.getFloat(PREF_MINIMUM_TIMED_SAMPLE_DISTANCE_METERS, 3f))
        }
    }

    private fun recordLocation(location: Location) {
        val engine = recordingEngine ?: RecordingEngine(
            quality = TrackRecordingQuality.fromPolicy(
                minimumDistanceMeters = minimumDistanceMeters,
                maximumSamplingIntervalMillis = maximumSamplingIntervalMillis,
                minimumTimedSampleDistanceMeters = minimumTimedSampleDistanceMeters,
            ),
            initialSegments = readRecordedSegments(this),
            recordingStartedAtMillis = recordingStartedAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
        ).also { recordingEngine = it }
        val decision = engine.evaluate(location)
        runCatching { appendDiagnostic(this, location, decision) }
        decision.acceptedLocation?.let { trackLocation ->
            runCatching {
                appendLocation(this, trackLocation, segmentIndex = engine.segments.lastIndex.coerceAtLeast(0))
            }.onFailure {
                interruptRecording("Android could not save more GPX points. Check available storage before resuming.")
                return
            }
        }
        sendBroadcast(recordingLocationIntent(location, decision))
    }

    private fun recordingLocationIntent(location: Location, decision: RecordingSampleDecision): Intent =
        Intent(ACTION_POINT_RECORDED).apply {
            setPackage(packageName)
            putExtra(EXTRA_LOCATION_ACCEPTED, decision.accepted)
            putExtra(EXTRA_LOCATION_PROVIDER, location.provider)
            putExtra(EXTRA_LOCATION_LATITUDE, location.latitude)
            putExtra(EXTRA_LOCATION_LONGITUDE, location.longitude)
            putExtra(EXTRA_LOCATION_TIME, location.time)
            if (location.hasAccuracy()) putExtra(EXTRA_LOCATION_ACCURACY, location.accuracy)
            decision.rejectionReason?.let { putExtra(EXTRA_LOCATION_REJECTION_REASON, it) }
        }

    private fun createRecordingChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "GPX Recording",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Keeps BareGPS Worldwide recording your GPX track."
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun recordingNotification(): Notification {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_gpx_recording)
            .setContentTitle("BareGPS Worldwide")
            .setContentText("Recording GPX track")
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        const val ACTION_START = "ie.baregps.worldwide.recording.START"
        const val ACTION_STOP = "ie.baregps.worldwide.recording.STOP"
        const val ACTION_DISCARD = "ie.baregps.worldwide.recording.DISCARD"
        const val ACTION_POINT_RECORDED = "ie.baregps.worldwide.recording.POINT_RECORDED"
        const val ACTION_RECORDING_INTERRUPTED = "ie.baregps.worldwide.recording.INTERRUPTED"
        const val ACTION_INTERRUPT = "ie.baregps.worldwide.recording.INTERRUPT"
        const val EXTRA_INTERRUPTION_REASON = "interruptionReason"
        const val EXTRA_RESET = "reset"
        const val EXTRA_MINIMUM_DISTANCE_METERS = "minimumDistanceMeters"
        const val EXTRA_MAXIMUM_SAMPLING_INTERVAL_MILLIS = "maximumSamplingIntervalMillis"
        const val EXTRA_MINIMUM_TIMED_SAMPLE_DISTANCE_METERS = "minimumTimedSampleDistanceMeters"
        const val EXTRA_LOCATION_ACCEPTED = "locationAccepted"
        const val EXTRA_LOCATION_PROVIDER = "locationProvider"
        const val EXTRA_LOCATION_LATITUDE = "locationLatitude"
        const val EXTRA_LOCATION_LONGITUDE = "locationLongitude"
        const val EXTRA_LOCATION_TIME = "locationTime"
        const val EXTRA_LOCATION_ACCURACY = "locationAccuracy"
        const val EXTRA_LOCATION_REJECTION_REASON = "locationRejectionReason"

        private const val CHANNEL_ID = "gpx_recording"
        private const val NOTIFICATION_ID = 1001
        private const val ACTIVE_RECORDING_FILE_NAME = "active-recording.jsonl"
        private const val RECORDING_DIAGNOSTICS_FILE_NAME = "active-recording-diagnostics.jsonl"
        private const val CORRUPT_RECORDING_BACKUP_FILE_NAME = "active-recording-corrupt-backup.jsonl"
        private const val RECORDING_PREFS = "gpx_recording_service"
        private const val PREF_IS_RECORDING_ACTIVE = "isRecordingActive"
        private const val PREF_MINIMUM_DISTANCE_METERS = "minimumDistanceMeters"
        private const val PREF_MAXIMUM_SAMPLING_INTERVAL_MILLIS = "maximumSamplingIntervalMillis"
        private const val PREF_MINIMUM_TIMED_SAMPLE_DISTANCE_METERS = "minimumTimedSampleDistanceMeters"
        private const val PREF_APP_LAST_UPDATE_TIME = "appLastUpdateTime"
        private const val PREF_RECORDING_STARTED_ELAPSED_REALTIME = "recordingStartedElapsedRealtime"
        private const val PREF_INTERRUPTION_REASON = "interruptionReason"
        private const val HEALTH_CHECK_INTERVAL_MILLIS = 15_000L

        fun activeRecordingFile(context: Context): File =
            File(context.filesDir, ACTIVE_RECORDING_FILE_NAME)

        fun recordingDiagnosticsFile(context: Context): File =
            File(context.filesDir, RECORDING_DIAGNOSTICS_FILE_NAME)

        fun readRecordingDiagnostics(context: Context): String =
            recordingDiagnosticsFile(context).takeIf { it.exists() }?.readText().orEmpty()

        fun isRecordingActive(context: Context): Boolean {
            clearStaleActiveRecordingIfNeeded(context)
            return recordingPreferences(context).getBoolean(PREF_IS_RECORDING_ACTIVE, false)
        }

        fun shouldRestoreActiveRecording(context: Context): Boolean =
            isRecordingActive(context)

        fun setRecordingActive(context: Context, active: Boolean) {
            val editor = recordingPreferences(context).edit()
                .putBoolean(PREF_IS_RECORDING_ACTIVE, active)
            if (active) {
                editor
                    .putLong(PREF_APP_LAST_UPDATE_TIME, currentAppLastUpdateTime(context))
                    .putLong(PREF_RECORDING_STARTED_ELAPSED_REALTIME, SystemClock.elapsedRealtime())
            } else {
                editor.remove(PREF_RECORDING_STARTED_ELAPSED_REALTIME)
            }
            editor.apply()
        }

        fun discardActiveRecording(context: Context) {
            activeRecordingFile(context).delete()
            recordingDiagnosticsFile(context).delete()
            setRecordingActive(context, false)
            recordingPreferences(context).edit().remove(PREF_INTERRUPTION_REASON).apply()
            context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
        }

        fun markCurrentInstallSeen(context: Context) {
            recordingPreferences(context).edit()
                .putLong(PREF_APP_LAST_UPDATE_TIME, currentAppLastUpdateTime(context))
                .apply()
        }

        fun clearStaleActiveRecordingIfNeeded(context: Context) {
            val prefs = recordingPreferences(context)
            val currentAppLastUpdateTime = currentAppLastUpdateTime(context)
            val storedAppLastUpdateTime = prefs.getLong(PREF_APP_LAST_UPDATE_TIME, Long.MIN_VALUE)
            val appWasReinstalledOrUpdated = storedAppLastUpdateTime != currentAppLastUpdateTime
            val recordingStartedElapsedRealtime = prefs.getLong(PREF_RECORDING_STARTED_ELAPSED_REALTIME, -1L)
            val deviceRebootedSinceRecordingStarted =
                prefs.getBoolean(PREF_IS_RECORDING_ACTIVE, false) &&
                    recordingStartedElapsedRealtime > SystemClock.elapsedRealtime()

            if (prefs.getBoolean(PREF_IS_RECORDING_ACTIVE, false) &&
                (appWasReinstalledOrUpdated || deviceRebootedSinceRecordingStarted)
            ) {
                val reason = when {
                    deviceRebootedSinceRecordingStarted -> "The phone restarted while GPX recording was active."
                    else -> "BareGPS was updated while GPX recording was active."
                }
                activeRecordingFile(context).delete()
                recordingDiagnosticsFile(context).delete()
                context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
                prefs.edit()
                    .putBoolean(PREF_IS_RECORDING_ACTIVE, false)
                    .putLong(PREF_APP_LAST_UPDATE_TIME, currentAppLastUpdateTime)
                    .putString(PREF_INTERRUPTION_REASON, reason)
                    .remove(PREF_RECORDING_STARTED_ELAPSED_REALTIME)
                    .apply()
            } else if (appWasReinstalledOrUpdated) {
                prefs.edit().putLong(PREF_APP_LAST_UPDATE_TIME, currentAppLastUpdateTime).apply()
            }
        }

        fun storeInterruptionReason(context: Context, reason: String) {
            recordingPreferences(context).edit().putString(PREF_INTERRUPTION_REASON, reason).apply()
        }

        fun consumeInterruptionReason(context: Context): String? {
            val prefs = recordingPreferences(context)
            val reason = prefs.getString(PREF_INTERRUPTION_REASON, null)
            if (reason != null) prefs.edit().remove(PREF_INTERRUPTION_REASON).apply()
            return reason
        }

        fun readRecordedSegments(context: Context): List<List<Location>> {
            val file = activeRecordingFile(context)
            if (!file.exists()) return emptyList()
            val segments = sortedMapOf<Int, MutableList<Location>>()
            var legacySegment = 0
            val sourceLines = runCatching { file.readLines() }.getOrElse {
                storeInterruptionReason(context, "The active GPX recording could not be read. The original file was retained in app storage.")
                return emptyList()
            }
            val validLines = mutableListOf<String>()
            sourceLines.forEach { line ->
                runCatching {
                    val json = JSONObject(line)
                    val segmentIndex = if (json.has("segment")) json.optInt("segment", 0) else legacySegment
                    val location = Location(json.optString("provider", LocationManager.GPS_PROVIDER)).apply {
                        latitude = json.getDouble("latitude")
                        longitude = json.getDouble("longitude")
                        time = json.optLong("time", System.currentTimeMillis())
                        if (json.has("altitude")) altitude = json.getDouble("altitude")
                        if (json.has("mslAltitude")) {
                            val mslAltitude = json.getDouble("mslAltitude")
                            altitude = mslAltitude
                            LocationCompat.setMslAltitudeMeters(this, mslAltitude)
                        }
                        if (json.has("accuracy")) accuracy = json.getDouble("accuracy").toFloat()
                        if (json.has("verticalAccuracy")) {
                            LocationAccuracySupport.setVerticalAccuracyIfSupported(
                                location = this,
                                verticalAccuracyMeters = json.getDouble("verticalAccuracy").toFloat(),
                            )
                        }
                    }
                    segments.getOrPut(segmentIndex) { mutableListOf() } += location
                    if (!json.has("segment")) legacySegment = segmentIndex
                    validLines += line
                }
            }
            if (validLines.size != sourceLines.size) {
                runCatching {
                    file.copyTo(File(context.filesDir, CORRUPT_RECORDING_BACKUP_FILE_NAME), overwrite = true)
                    file.writeText(validLines.joinToString(separator = "\n", postfix = if (validLines.isEmpty()) "" else "\n"))
                }
                storeInterruptionReason(
                    context,
                    if (validLines.isEmpty()) {
                        "The active GPX recording was damaged and no readable points could be recovered. The original file was retained in app storage."
                    } else {
                        "Damaged entries were removed from the active GPX recording. The readable points were preserved."
                    },
                )
            }
            return segments.values.map { it.toList() }
        }

        private fun appendLocation(context: Context, location: Location, segmentIndex: Int) {
            activeRecordingFile(context).appendText(location.toJsonLine(segmentIndex) + "\n")
        }

        private fun appendDiagnostic(context: Context, location: Location, decision: RecordingSampleDecision) {
            val json = JSONObject()
                .put("time", location.time)
                .put("provider", location.provider ?: LocationManager.GPS_PROVIDER)
                .put("latitude", location.latitude)
                .put("longitude", location.longitude)
                .put("accepted", decision.accepted)
                .put("startedNewSegment", decision.startedNewSegment)
            if (location.hasAccuracy()) json.put("accuracy", location.accuracy.toDouble())
            decision.rejectionReason?.let { json.put("rejectionReason", it) }
            recordingDiagnosticsFile(context).appendText(json.toString() + "\n")
        }

        private fun recordingPreferences(context: Context) =
            context.getSharedPreferences(RECORDING_PREFS, Context.MODE_PRIVATE)

        private fun currentAppLastUpdateTime(context: Context): Long =
            runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
            }.getOrDefault(0L)

        private fun saveRecordingPolicy(
            context: Context,
            minimumDistanceMeters: Float,
            maximumSamplingIntervalMillis: Long,
            minimumTimedSampleDistanceMeters: Float,
        ) {
            recordingPreferences(context).edit()
                .putFloat(PREF_MINIMUM_DISTANCE_METERS, minimumDistanceMeters)
                .putLong(PREF_MAXIMUM_SAMPLING_INTERVAL_MILLIS, maximumSamplingIntervalMillis)
                .putFloat(PREF_MINIMUM_TIMED_SAMPLE_DISTANCE_METERS, minimumTimedSampleDistanceMeters)
                .apply()
        }

        private fun Location.toJsonLine(segmentIndex: Int): String {
            val json = JSONObject()
                .put("provider", provider ?: LocationManager.GPS_PROVIDER)
                .put("segment", segmentIndex)
                .put("latitude", latitude)
                .put("longitude", longitude)
                .put("time", time)
            if (hasAltitude()) json.put("altitude", altitude)
            if (LocationCompat.hasMslAltitude(this)) {
                json.put("mslAltitude", LocationCompat.getMslAltitudeMeters(this))
            }
            if (hasAccuracy()) json.put("accuracy", accuracy.toDouble())
            LocationAccuracySupport.verticalAccuracyMetersOrNull(this)?.let { verticalAccuracy ->
                json.put("verticalAccuracy", verticalAccuracy.toDouble())
            }
            return json.toString()
        }
    }
}
