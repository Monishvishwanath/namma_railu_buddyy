package com.mindmatrix.nammarailubuddy;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import androidx.core.app.ActivityCompat;

import com.getcapacitor.BridgeActivity;

/**
 * Namma-Railu Buddy · MainActivity
 * ══════════════════════════════════════════════════════════════════
 * Extends Capacitor's BridgeActivity.
 * The WebView renders index.html and communicates with native
 * Android features (GPS, Notifications, Haptics) via Capacitor plugins.
 *
 * Place this file at:
 *   android/app/src/main/java/com/mindmatrix/nammarailubuddy/MainActivity.java
 * ══════════════════════════════════════════════════════════════════
 */
public class MainActivity extends BridgeActivity {

    private static final String TAG = "NammaRailu";
    private static final int LOCATION_PERMISSION_REQUEST = 1001;
    private static final int NOTIFICATION_PERMISSION_REQUEST = 1002;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestRequiredPermissions();
    }

    /**
     * Request GPS and Notification permissions at launch.
     * Background location is requested separately (Android 11+
     * requires it to be a separate runtime request).
     */
    private void requestRequiredPermissions() {
        // Fine location (foreground)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                new String[]{ Manifest.permission.ACCESS_FINE_LOCATION,
                               Manifest.permission.ACCESS_COARSE_LOCATION },
                LOCATION_PERMISSION_REQUEST
            );
        }

        // Post-notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    new String[]{ Manifest.permission.POST_NOTIFICATIONS },
                    NOTIFICATION_PERMISSION_REQUEST
                );
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            boolean granted = grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            Log.d(TAG, "Location permission: " + (granted ? "GRANTED" : "DENIED"));

            // After foreground location granted, request background location (Android 10+)
            if (granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (ActivityCompat.checkSelfPermission(this,
                        Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(
                        this,
                        new String[]{ Manifest.permission.ACCESS_BACKGROUND_LOCATION },
                        LOCATION_PERMISSION_REQUEST + 1
                    );
                }
            }
        }
    }

    /**
     * Called from JavaScript via Capacitor when the user sets a destination alarm.
     * Starts the GeofenceAlarmService as a foreground service.
     *
     * Usage from index.html JS (via Capacitor Plugins or a custom plugin):
     *   window.NammaRailu?.startAlarm({ destLat, destLng, radiusKm, destName });
     */
    public void startGeofenceAlarm(double destLat, double destLng,
                                   float radiusKm, String destName) {
        Intent intent = new Intent(this, GeofenceAlarmService.class);
        intent.putExtra(GeofenceAlarmService.EXTRA_DEST_LAT,  destLat);
        intent.putExtra(GeofenceAlarmService.EXTRA_DEST_LNG,  destLng);
        intent.putExtra(GeofenceAlarmService.EXTRA_RADIUS_KM, radiusKm);
        intent.putExtra(GeofenceAlarmService.EXTRA_DEST_NAME, destName);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
        Log.d(TAG, "GeofenceAlarmService started for: " + destName);
    }

    /**
     * Stops the GeofenceAlarmService.
     */
    public void stopGeofenceAlarm() {
        stopService(new Intent(this, GeofenceAlarmService.class));
        Log.d(TAG, "GeofenceAlarmService stopped.");
    }
}
