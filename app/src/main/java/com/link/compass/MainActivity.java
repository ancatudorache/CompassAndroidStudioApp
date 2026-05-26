package com.link.compass;

import android.app.AlertDialog;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {


    Window window;
    private SensorManager sensorManager;
    private Sensor magnetometerSensor;
    private Sensor accelometerSensor;

    TextView azimuthTextView;
    ImageView compassFrontImageView;
    ImageView compassBackImageView;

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

        azimuthTextView=findViewById(R.id.azimuthTextView);
        compassFrontImageView=findViewById(R.id.compassFrontImageView);
        compassBackImageView=findViewById(R.id.compassBackImageView);


        sensorManager=(SensorManager)getSystemService(Context.SENSOR_SERVICE);
        magnetometerSensor=sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        accelometerSensor=sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);


        window=getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (magnetometerSensor !=null && accelometerSensor!=null){
            sensorManager.registerListener(this,magnetometerSensor,SensorManager.SENSOR_DELAY_NORMAL);
            sensorManager.registerListener(this,accelometerSensor,SensorManager.SENSOR_DELAY_NORMAL);

        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    int azimuth;
    float [] magneticField=new float[3];
    float [] acceleration=new float[3];

    float[]rotationMatrix=new float[9];
    float[]inclinationMatrix=new float[9];

    float[]orientation=new float[3];

    @Override
    public void onSensorChanged(SensorEvent event) {
        switch (event.sensor.getType()){
        case Sensor.TYPE_MAGNETIC_FIELD:
                System.arraycopy(event.values,0,magneticField,0,event.values.length);
                break;
            case Sensor.TYPE_ACCELEROMETER:
                System.arraycopy(event.values,0,acceleration,0,event.values.length);
                break;

        }

        if ( SensorManager.getRotationMatrix(rotationMatrix,inclinationMatrix,acceleration,magneticField)){
            float azimuthRad=SensorManager.getOrientation(rotationMatrix,orientation)[0];
            double azimuthDeg=Math.toDegrees(azimuthRad);

            azimuth=((int)azimuthDeg+360)%360;
            azimuthTextView.setText(String.valueOf(azimuth));
            compassFrontImageView.setRotation(-azimuth);
        }

    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }


    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.actionbar_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId()==R.id.help){


                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
                alertDialogBuilder.setTitle("Compass");
                alertDialogBuilder.setMessage("This is Compass app, part of the ITAcademy and LinkAcademy Android Development Program.\n\nAuthor: Vladimir Dresevic, Link Group");

                AlertDialog alertDialog = alertDialogBuilder.create();
                alertDialog.show();

                return true;}
        else
    return super.onOptionsItemSelected(item);
        }


}

