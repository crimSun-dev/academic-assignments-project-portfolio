package com.example.dravenchenmodulesix;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Reads the ambient light sensor through SensorManager and writes each new
 * value to the screen and to Logcat (tag "LightSensor").
 *
 * In the Android Emulator, change the value under
 * Extended Controls (...) > Virtual sensors > Additional sensors > Light,
 * or from a terminal: adb emu sensor set light 500
 */
public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private static final String TAG = "LightSensor";

    // SensorManager is the system service that gives access to the hardware sensors
    private SensorManager sensorManager;
    private Sensor lightSensor;

    // UI elements from activity_main.xml
    private TextView textSensorInfo;
    private TextView textLux;
    private TextView textLevel;
    private TextView textStats;

    // Simple running stats so testers can see every update arrive
    private int readingCount = 0;
    private float minLux = Float.MAX_VALUE;
    private float maxLux = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        textSensorInfo = findViewById(R.id.textSensorInfo);
        textLux = findViewById(R.id.textLux);
        textLevel = findViewById(R.id.textLevel);
        textStats = findViewById(R.id.textStats);

        // 1. Get the SensorManager system service
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        // 2. Ask it for the default light sensor (null if the device has none)
        if (sensorManager != null) {
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        }

        if (lightSensor == null) {
            textSensorInfo.setText(R.string.no_light_sensor);
            textLux.setText(R.string.not_available);
            Log.w(TAG, "No light sensor found on this device");
        } else {
            textSensorInfo.setText(getString(R.string.sensor_info,
                    lightSensor.getName(), lightSensor.getVendor(), lightSensor.getMaximumRange()));
            Log.d(TAG, "Found sensor: " + lightSensor.getName()
                    + " (max range " + lightSensor.getMaximumRange() + " lx)");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 3. Register for updates only while the screen is visible
        if (lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
            Log.d(TAG, "Listener registered");
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // 4. Unregister so the sensor does not drain the battery in the background
        if (lightSensor != null) {
            sensorManager.unregisterListener(this);
            Log.d(TAG, "Listener unregistered");
        }
    }

    /**
     * Called by SensorManager every time the light sensor reports a new value.
     * A good place for a breakpoint: it pauses on each update.
     */
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_LIGHT) {
            return;
        }

        // values[0] holds the ambient light level in lux
        float lux = event.values[0];

        readingCount++;
        minLux = Math.min(minLux, lux);
        maxLux = Math.max(maxLux, lux);

        // Set the new value on screen
        textLux.setText(getString(R.string.lux_value, lux));
        textLevel.setText(LightLevel.describe(lux));
        textStats.setText(getString(R.string.stats, readingCount, minLux, maxLux));

        // Write the same value to the console (Logcat)
        Log.d(TAG, "Reading #" + readingCount + ": " + lux + " lx ("
                + LightLevel.describe(lux) + ")");
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        Log.d(TAG, "Accuracy changed to " + accuracy);
    }
}
