package com.example.a20300663podometro;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventCallback;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.mikhaellopez.circularprogressbar.CircularProgressBar;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    LocationManager locationManager;
    SensorManager sensorManager;
    Sensor stepSensor;
    boolean running = false;
    final float accelerometer = 2f;
    float previous = 0f;
    TextView numStep; // Muestra el nuumero de pasos
    Location lastLocation;
    CircularProgressBar circularProgressBar;
    Button reset;
    int countStep = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        numStep = findViewById(R.id.tv_pasos);
        reset = findViewById(R.id.b_resetear);
        circularProgressBar = findViewById(R.id.circularProgressBar);

        loadData();
        resetStep();

    }

    private void resetStep() {
        reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                running = false;
                Toast.makeText(MainActivity.this, "Mantenga presionado para restablecer el contador de pasos", Toast.LENGTH_SHORT).show();
            }
        });

        reset.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                countStep = (int) previous;
                numStep.setText("0");
                running = true;
                return true;
            }
        });
    }

    private LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            if (lastLocation != null) {
                float distance = lastLocation.distanceTo(location);
                if (distance > 0.3f) {
                    //countStep++;
                    //numStep.setText(String.valueOf(countStep));
                    //circularProgressBar.setProgressWithAnimation(countStep);
                    //savedData();
                }
            }
            lastLocation = location;
        }

        @Override
        public void onFlushComplete(int requestCode) {
            LocationListener.super.onFlushComplete(requestCode);
        }

        @Override
        public void onProviderEnabled(@NonNull String provider) {
            LocationListener.super.onProviderEnabled(provider);
        }

        @Override
        public void onProviderDisabled(@NonNull String provider) {
            LocationListener.super.onProviderDisabled(provider);
        }

    };

    @Override
    protected void onResume() {
        super.onResume();
        running = true;
        if (stepSensor == null) {
            Toast.makeText(this, "No se detecto el sensor", Toast.LENGTH_SHORT).show();
        } else {
            sensorManager.registerListener(sensorListener, stepSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
        if (locationManager != null) {

            if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(sensorListener);
        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
        }
    }

    private final SensorEventListener sensorListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent sensorEvent) {
            if(running){
                float x = sensorEvent.values[0];
                float y = sensorEvent.values[1];
                float z = sensorEvent.values[2];

                float currentSteps = x - previous;
                if(currentSteps > accelerometer) {
                    countStep++;
                    numStep.setText(String.valueOf(countStep));
                    circularProgressBar.setProgressWithAnimation(countStep);
                    savedData();
                }

                previous = x;
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int i) {

        }
    };
    private void savedData() {
        sharedPreferences = getSharedPreferences("miPreferencia", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putFloat("clave1", countStep);
        editor.apply();
    }

    private void loadData(){
        sharedPreferences = getSharedPreferences("miPreferencia", Context.MODE_PRIVATE);
        float savedNumber = sharedPreferences.getFloat("clave1", countStep);
        Log.d("MainActivity",""+savedNumber);
        previous = savedNumber;
    }
}