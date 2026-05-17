package com.mindmatrix.nammarailubuddy;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

/**
 * Namma-Railu Buddy · BootReceiver
 * ════════════════════════════════════════════════════
 * Restarts the GeofenceAlarmService after device reboot
 * if an alarm was previously active.
 *
 * Place at:
 *   android/app/src/main/java/com/mindmatrix/nammarailubuddy/BootReceiver.java
 * ════════════════════════════════════════════════════
 */
public class BootReceiver extends BroadcastReceiver {
    private static final String TAG   = "NammaRailuBoot";
    private static final String PREFS = "NammaRailuAlarm";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean alarmWasActive = prefs.getBoolean("alarm_active", false);

        if (!alarmWasActive) return;

        double destLat   = Double.longBitsToDouble(prefs.getLong("dest_lat_bits",  0L));
        double destLng   = Double.longBitsToDouble(prefs.getLong("dest_lng_bits",  0L));
        float  radiusKm  = prefs.getFloat("radius_km",  5.0f);
        String destName  = prefs.getString("dest_name", "Destination");

        Log.d(TAG, "Boot received — restarting alarm for: " + destName);

        Intent serviceIntent = new Intent(context, GeofenceAlarmService.class);
        serviceIntent.putExtra(GeofenceAlarmService.EXTRA_DEST_LAT,  destLat);
        serviceIntent.putExtra(GeofenceAlarmService.EXTRA_DEST_LNG,  destLng);
        serviceIntent.putExtra(GeofenceAlarmService.EXTRA_RADIUS_KM, radiusKm);
        serviceIntent.putExtra(GeofenceAlarmService.EXTRA_DEST_NAME, destName);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }

    /** Call this from MainActivity/JS when alarm is set to persist across reboots. */
    public static void saveAlarmState(Context ctx, double destLat, double destLng,
                                      float radiusKm, String destName) {
        ctx.getSharedPreferences("NammaRailuAlarm", Context.MODE_PRIVATE)
           .edit()
           .putBoolean("alarm_active",   true)
           .putLong("dest_lat_bits",     Double.doubleToLongBits(destLat))
           .putLong("dest_lng_bits",     Double.doubleToLongBits(destLng))
           .putFloat("radius_km",        radiusKm)
           .putString("dest_name",       destName)
           .apply();
    }

    /** Call when alarm is cancelled. */
    public static void clearAlarmState(Context ctx) {
        ctx.getSharedPreferences("NammaRailuAlarm", Context.MODE_PRIVATE)
           .edit()
           .putBoolean("alarm_active", false)
           .apply();
    }
}
