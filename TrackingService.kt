package id.drivercompanion.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder

class TrackingService : Service(), LocationListener {
    private lateinit var manager: LocationManager
    override fun onCreate() {
        super.onCreate()
        val channel = "driver_tracking"
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(channel, "GPS Tracking", NotificationManager.IMPORTANCE_LOW))
        }
        val notification: Notification = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, channel)
            .setContentTitle("Driver Companion aktif").setContentText("Merekam perjalanan GPS").setSmallIcon(android.R.drawable.ic_menu_mylocation).build()
        else Notification.Builder(this).setContentTitle("Driver Companion aktif").setContentText("Merekam perjalanan GPS").setSmallIcon(android.R.drawable.ic_menu_mylocation).build()
        startForeground(41, notification)
        manager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        try { manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000L, 10f, this) } catch (_: SecurityException) { stopSelf() }
    }
    override fun onLocationChanged(location: Location) { Db(this).addPoint(location.latitude, location.longitude, location.accuracy, location.speed) }
    @Deprecated("Deprecated by Android") override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}
    override fun onDestroy() { if (::manager.isInitialized) manager.removeUpdates(this); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
